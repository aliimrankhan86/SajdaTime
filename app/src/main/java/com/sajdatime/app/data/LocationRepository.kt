package com.sajdatime.app.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.sajdatime.core.AppLocale
import com.sajdatime.core.Coordinates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/** A position for the Qibla screen only: where, Android's own 68% accuracy radius in metres, and whether it was precise. */
data class QiblaFix(val coordinates: Coordinates, val accuracyM: Double, val precise: Boolean, val atElapsedMs: Long)

/**
 * Approximate location, read on demand while the app is in the foreground. (Precise only for the Qibla near Makkah: [qiblaFix].)
 *
 * ponytail: platform LocationManager rather than Play Services FusedLocationProvider.
 * One fewer proprietary dependency, works on de-Googled devices, and coarse accuracy is
 * all prayer calculation needs (a few km shifts times by well under a minute).
 */
class LocationRepository(private val context: Context) {

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Returns the device's current approximate position, or null if permission is
     * missing, location is switched off, or no fix arrives within [timeoutMs].
     */
    @SuppressLint("MissingPermission")
    suspend fun currentLocation(timeoutMs: Long = 10_000): Coordinates? {
        if (!hasPermission()) return null
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java)
            ?: return null

        lastKnown(manager)?.let { return it.toCoordinates().keptApproximate() }

        // No cached fix, so ask for a single one. Never a continuous subscription.
        val fresh = withTimeoutOrNull(timeoutMs) { requestSingleFix(manager) }
        return fresh?.toCoordinates()?.keptApproximate()
    }

    /**
     * The saved position stays approximate even after precise location is allowed for the Qibla: with that permission
     * Android hands this method precise fixes too, and they would be saved, used for prayer times and sent to the town name
     * lookup (independent review, 20 Dec 2026). Rounded to a 0.02° grid, about 2 km, the size of Android's own approximate
     * blur. Prayer times move by well under a minute across that.
     */
    private fun Coordinates.keptApproximate(): Coordinates =
        if (!hasPrecisePermission()) this else com.sajdatime.app.ui.qibla.QiblaRules.approximate(this, SAVED_GRID_DEGREES)

    /**
     * Best-effort city name for display. Purely cosmetic — an empty result never blocks
     * prayer calculation, which only needs the coordinates.
     */
    suspend fun cityName(coordinates: Coordinates): String = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext ""
        runCatching {
            @Suppress("DEPRECATION")
            // AppLocale rather than the device locale, so the city name is in the same
            // language as everything around it. On an Arabic phone the device locale gave
            // "سلاو، المملكة المتحدة" as the only non-English text on an English screen,
            // and the Open-Meteo fallback in CityLookup already asks for English, so the
            // two halves of the same feature disagreed. Reversible: if translations land
            // and someone would rather see their town in their own script regardless of
            // app language, this is the line to change.
            // Wrapped: below Android 13 a language picked in the app lives only in AppLocale.wrap
            // (19 Oct 2026); the bare application context would answer with the phone's language.
            Geocoder(context, AppLocale.of(AppLocale.wrap(context)))
                .getFromLocation(coordinates.latitude, coordinates.longitude, 1)
                ?.firstOrNull()
                // Shared with CityLookup so a place found automatically and the same place
                // found by searching are named identically. See PlaceName.kt for why the
                // old chain showed a tester his county.
                ?.placeLabel()
                .orEmpty()
        }.getOrDefault("")
    }

    @SuppressLint("MissingPermission")
    private fun lastKnown(manager: LocationManager): Location? =
        listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
            // Ignore stale fixes: a week-old position could be a different country.
            .filter { System.currentTimeMillis() - it.time < STALE_FIX_MS }
            .maxByOrNull { it.time }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(manager: LocationManager, only: String? = null): Location? =
        suspendCancellableCoroutine { continuation ->
            val provider = only ?: when {
                manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                    LocationManager.NETWORK_PROVIDER
                manager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                    LocationManager.GPS_PROVIDER
                else -> null
            }
            if (provider == null || (provider == LocationManager.GPS_PROVIDER && !hasPrecisePermission() &&
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.S)
            ) {
                // Before Android 12 the GPS provider needs precise permission and throws without it (review, 20 Dec 2026).
                continuation.resume(null)
                return@suspendCancellableCoroutine
            }

            try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                continuation.invokeOnCancellation { signal.cancel() }
                manager.getCurrentLocation(
                    provider,
                    signal,
                    context.mainExecutor,
                ) { location -> if (continuation.isActive) continuation.resume(location) }
            } else {
                @Suppress("DEPRECATION")
                val listener = object : android.location.LocationListener {
                    override fun onLocationChanged(location: Location) {
                        manager.removeUpdates(this)
                        if (continuation.isActive) continuation.resume(location)
                    }

                    override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) = Unit
                    override fun onProviderEnabled(p: String) = Unit
                    override fun onProviderDisabled(p: String) = Unit
                }
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, context.mainLooper)
            }
            } catch (_: SecurityException) {
                // A provider the granted permission does not cover: no fix, never a crash.
                if (continuation.isActive) continuation.resume(null)
            }
        }

    private fun Location.toCoordinates() = Coordinates(latitude, longitude)

    /**
     * Listens to the GPS for up to [windowMs] while it settles and returns its most accurate reading, stopping early once that
     * is good enough to point the way (`QiblaRules.Settler`, 24 Dec 2026). One reading a second, removed on return or cancel.
     */
    @SuppressLint("MissingPermission")
    private suspend fun settleGps(
        manager: LocationManager,
        windowMs: Long,
        goodEnough: (QiblaFix) -> Boolean,
        asFix: (Location) -> QiblaFix,
    ): QiblaFix? {
        val settler = com.sajdatime.app.ui.qibla.QiblaRules.Settler(goodEnough)
        var listener: android.location.LocationListener? = null
        try {
            withTimeoutOrNull(windowMs) {
                suspendCancellableCoroutine<Unit> { continuation ->
                    val l = object : android.location.LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (location.hasAccuracy() && settler.offer(asFix(location)) && continuation.isActive) {
                                continuation.resume(Unit)
                            }
                        }

                        @Deprecated("Needed below Android 10")
                        override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) = Unit
                        override fun onProviderEnabled(p: String) = Unit
                        override fun onProviderDisabled(p: String) = Unit
                    }
                    listener = l
                    try {
                        manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, l, context.mainLooper)
                    } catch (_: SecurityException) {
                        if (continuation.isActive) continuation.resume(Unit)
                    }
                }
            }
        } finally {
            listener?.let { manager.removeUpdates(it) }
        }
        return settler.result()
    }

    /** True if the person allowed precise location (Android 12+ lets them allow approximate only). */
    fun hasPrecisePermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * A fresh position for the Qibla only, with Android's own accuracy figure. Never the stored position and never a fix
     * older than [QIBLA_RECENT_MS] unless no new reading comes: on 20 Dec 2026 a stale or blurred fix put Ali on the wrong side of the Kaaba. With precise
     * permission the GPS is asked only after the ordinary reading falls short, and listened to until it settles. Nothing is kept: the result
     * lives in the screen's state and goes when the Qibla screen closes.
     */
    @SuppressLint("MissingPermission")
    suspend fun qiblaFix(timeoutMs: Long = 20_000, goodEnough: (QiblaFix) -> Boolean = { false }): QiblaFix? {
        if (!hasPermission()) return null
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java) ?: return null
        val precise = hasPrecisePermission()
        val recent = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .filter { it.hasAccuracy() && ageMs(it) < QIBLA_RECENT_MS }
            .minByOrNull { it.accuracy }
        fun Location.asFix() = QiblaFix(toCoordinates(), accuracy.toDouble(), precise, elapsedRealtimeNanos / 1_000_000L)
        // The ordinary (network) reading first. The GPS is asked only when that is not good enough to point the way from
        // here, which in practice means near Makkah (review round 3, 20 Dec 2026): far away nothing precise is read. A lone
        // precise-looking network reading (Wi-Fi) is counted at twice its claim (QiblaRules.lone, review round 4). Its wait
        // is shorter when the GPS may follow, so the whole search stays near half a minute.
        val ordinaryWait = if (precise) ORDINARY_WAIT_BEFORE_GPS_MS else timeoutMs
        val ordinary = withTimeoutOrNull(ordinaryWait) { requestSingleFix(manager) }?.takeIf { it.hasAccuracy() }
            ?.asFix()?.let(com.sajdatime.app.ui.qibla.QiblaRules::lone)
        if (ordinary != null && goodEnough(ordinary)) return ordinary
        val gps = if (precise && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            settleGps(manager, GPS_SETTLE_MS, goodEnough) { it.asFix() }
        } else {
            null
        }
        // A new reading wins; a recent one only when none came, and only if it is still recent now, after the waits.
        // Every fix carries its own time, never "now" (review rounds 2 and 3).
        return com.sajdatime.app.ui.qibla.QiblaRules.pick(listOfNotNull(gps, ordinary), goodEnough)
            ?: recent?.takeIf { ageMs(it) < QIBLA_RECENT_MS }?.asFix()?.let(com.sajdatime.app.ui.qibla.QiblaRules::lone)
    }

    private fun ageMs(location: Location): Long =
        (android.os.SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000L

    private companion object {
        const val STALE_FIX_MS = 24L * 60 * 60 * 1000
        const val QIBLA_RECENT_MS = 10_000L
        const val GPS_SETTLE_MS = 20_000L
        const val ORDINARY_WAIT_BEFORE_GPS_MS = 10_000L
        const val SAVED_GRID_DEGREES = 0.02
    }
}
