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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * A position for the Qibla screen only: where, Android's own 68% accuracy radius in metres, and whether it was precise.
 * [heldFromMs]: when the screen took it as its reading (SajdaViewModel), from which it must hold for the lead to point at
 * all (QiblaRules.usable); a reading not yet taken counts from its own time.
 */
data class QiblaFix(
    val coordinates: Coordinates,
    val accuracyM: Double,
    val precise: Boolean,
    val atElapsedMs: Long,
    val heldFromMs: Long = atElapsedMs,
    val speedMps: Double = 0.0,
)

/** The saved place's source reading: where (kept approximate) and when Android took it, for QiblaRules.offersSavedPlace. */
data class PlaceReading(val coordinates: Coordinates, val atElapsedMs: Long)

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
    suspend fun currentLocation(timeoutMs: Long = 10_000): PlaceReading? {
        if (!hasPermission()) return null
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java)
            ?: return null

        lastKnown(manager)?.let { return it.toPlaceReading() }

        // No cached fix, so ask for a single one. Never a continuous subscription.
        val fresh = withTimeoutOrNull(timeoutMs) { requestSingleFix(manager) }
        return fresh?.toPlaceReading()
    }

    private fun Location.toPlaceReading() = PlaceReading(toCoordinates().keptApproximate(), elapsedRealtimeNanos / 1_000_000L)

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

    /** Near Makkah only, where it is used (QiblaRules.movedOn). Only from the GPS, and it must stay so: what has a speed can take an arrow along. 0 where it says nothing. Stays on the phone, like the rest of the reading. */
    private fun Location.gpsSpeed(): Double =
        if (provider == LocationManager.GPS_PROVIDER && hasSpeed() && com.sajdatime.app.ui.qibla.QiblaRules.approximateCannotPoint(toCoordinates())) {
            com.sajdatime.app.ui.qibla.QiblaRules.trustedSpeed(
                speed.toDouble(), if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && hasSpeedAccuracy()) speedAccuracyMetersPerSecond.toDouble() else null,
            )
        } else 0.0

    private fun Location.toCoordinates() = Coordinates(latitude, longitude)

    /**
     * Listens to the GPS for up to [windowMs] while it settles and returns its most accurate reading, stopping early once that
     * is good enough to point the way (`QiblaRules.Settler`, 24 Dec 2026), or on the first reading that agrees with the
     * [anchor] (30 Dec 2026). One reading a second, removed on return or cancel.
     */
    @SuppressLint("MissingPermission")
    private suspend fun settleGps(
        manager: LocationManager,
        windowMs: Long,
        goodEnough: (QiblaFix) -> Boolean,
        anchor: QiblaFix?,
        accept: (QiblaFix) -> Boolean = { true },
        asFix: (Location) -> QiblaFix,
    ): QiblaFix? {
        val settler = com.sajdatime.app.ui.qibla.QiblaRules.Settler(goodEnough, anchor)
        var listener: android.location.LocationListener? = null
        try {
            withTimeoutOrNull(windowMs) {
                suspendCancellableCoroutine<Unit> { continuation ->
                    val l = object : android.location.LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (location.hasAccuracy() && asFix(location).let { accept(it) && settler.offer(it) } && continuation.isActive) {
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
     * A position for the Qibla only, with Android's own accuracy figure and its own time. A ladder, all of it on the phone
     * (Ali, 30 Dec 2026: "they just want to know where the Qibla is", messages only when it is really hard; design by Fable):
     * 1. What the phone already knows (`getLastKnownLocation`, from the GPS, the network and, on Android 12+, the fused
     *    provider), each judged with its age by the caller ([goodEnough] ages it, QiblaRules.aged). In everyday use this
     *    points at once. It is passed to [onReading] straight away.
     * 2. If that is not enough: a fresh network reading and, with precise permission, the GPS: together when [gpsAtOnce]
     *    (near Makkah, where only the GPS can be good enough), otherwise the GPS only if the network reading falls short
     *    (review round 3, restored after the review of 30 Dec 2026: far from Makkah nothing precise is read). The first that
     *    is good enough ends the search; each is passed to [onReading] as it comes.
     * Precise looking readings are counted at twice their claim (QiblaRules.lone). Only GPS readings may keep their claim by
     * agreeing with the [anchor] (QiblaRules.confirm): a network reading stamped now can come from a Wi-Fi scan taken at
     * the anchor's own spot, since Android throttles scans, so its agreement proves nothing (review, 30 Dec 2026). Of the
     * readings placed near Makkah only the GPS's own can point: every other one speaks only (QiblaRules.notGps, 1.9.0).
     * After a move was seen: no reading from before [notBeforeMs] (the phone's cache included), and none [rejects] refuses
     * (QiblaRules.backAtOld), is offered at any step (review, 30 Dec 2026). Near Makkah none from before
     * [nearMakkahNotBeforeMs] (the screen's opening) either, a fresh request that Android answers from its cache included.
     * Nothing is saved: the result lives in the view model's memory.
     */
    @SuppressLint("MissingPermission")
    suspend fun qiblaFix(
        timeoutMs: Long = 20_000,
        anchor: QiblaFix? = null,
        gpsAtOnce: Boolean = false,
        goodEnough: (QiblaFix) -> Boolean = { false },
        onReading: (QiblaFix) -> Unit = {},
        notBeforeMs: Long = 0L,
        rejects: (QiblaFix) -> Boolean = { false },
        nearMakkahNotBeforeMs: Long = 0L,
    ): QiblaFix? {
        if (!hasPermission()) return null
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java) ?: return null
        val precise = hasPrecisePermission()
        val rules = com.sajdatime.app.ui.qibla.QiblaRules
        // Never better than Android's own 2 km blur without precise location (QiblaRules.honest, review of fab53b0).
        fun Location.asFix() = rules.honest(QiblaFix(toCoordinates(), accuracy.toDouble(), precise, elapsedRealtimeNanos / 1_000_000L, speedMps = gpsSpeed()))
        fun Location.judged() = rules.judged(asFix(), provider, anchor)
        val providers = buildList {
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }
        val readings = providers
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .filter { it.hasAccuracy() && ageMs(it) < KNOWN_MAX_MS }
            // After the phone was seen to move, nothing it knew from before is used again (review, 30 Dec 2026): the old
            // reading would point the old arrow straight back.
            .filter { it.elapsedRealtimeNanos / 1_000_000L >= notBeforeMs }
            // Near Makkah nothing cached from before [nearMakkahNotBeforeMs] either: the moment the Qibla screen opened (31 Dec
            // 2026; at first the app's start, final review of 30 Dec 2026). The phone's cache can hold a reading from before
            // a taxi ride: after the app was swiped away or killed, or one another app took while this app stayed open with
            // the Qibla screen closed. Only there: far away an approximate user's cached position is all Android gives for
            // up to 10 minutes.
            .filter { it.elapsedRealtimeNanos / 1_000_000L >= nearMakkahNotBeforeMs || !rules.approximateCannotPoint(it.toCoordinates()) }
            // The old-place guard is for network readings only (review of fab53b0): a GPS fix is taken now, not from a scan.
            .filter { it.provider == LocationManager.GPS_PROVIDER || !rejects(it.judged()) }
            .map { it.judged() }
            .toMutableList()
        rules.pick(readings, goodEnough)?.let { known ->
            onReading(known)
            if (goodEnough(known)) return known
        }
        return coroutineScope {
            val first = CompletableDeferred<QiblaFix?>()
            // A fresh request can still be answered from the provider's cache (up to about 10 s old), so the same two floors
            // apply here as to the known readings above (final review, 30 Dec 2026).
            fun tooOld(fix: QiblaFix) = fix.atElapsedMs < notBeforeMs ||
                (fix.atElapsedMs < nearMakkahNotBeforeMs && rules.approximateCannotPoint(fix.coordinates))
            fun offer(fix: QiblaFix, gps: Boolean) {
                // A fresh request can still be answered from the provider's cache of the old place (review, 30 Dec 2026); the
                // old-place guard is for network readings only (review of fab53b0).
                if (tooOld(fix) || (!gps && rejects(fix))) return
                readings += fix
                onReading(fix)
                if (goodEnough(fix)) first.complete(fix)
            }
            val useGps = precise && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            // Shorter when the GPS waits for it, so the whole search stays near half a minute (review round 3).
            val ordinaryWait = if (useGps && !gpsAtOnce) ORDINARY_WAIT_BEFORE_GPS_MS else timeoutMs
            val ordinary = launch {
                withTimeoutOrNull(ordinaryWait) {
                    val single = requestSingleFix(manager)?.takeIf { it.hasAccuracy() } ?: return@withTimeoutOrNull
                    val fix = single.judged()
                    if (!tooOld(fix)) {
                        offer(fix, single.provider == LocationManager.GPS_PROVIDER)
                    } else if (rules.approximateCannotPoint(fix.coordinates)) {
                        // Near Makkah, answered from Android's cache of before the screen's opening: wait for a newer network
                        // reading (31 Dec 2026), so the screen soon has a reading to speak from ("getting a more exact
                        // position") rather than only "finding". Like every network reading there it speaks only, never
                        // points (QiblaRules.notGps); the GPS, started at once near Makkah, brings the reading that points.
                        qiblaCheck(gps = false, newerThanMs = maxOf(notBeforeMs, nearMakkahNotBeforeMs), timeoutMs = ordinaryWait)
                            ?.let { offer(rules.judged(it, LocationManager.NETWORK_PROVIDER, anchor), gps = false) }
                    }
                }
            }
            val gps = if (useGps) {
                launch {
                    // A good ordinary reading ends the search first, and this is cancelled before the GPS is ever asked.
                    if (!gpsAtOnce) ordinary.join()
                    settleGps(manager, GPS_SETTLE_MS, goodEnough, anchor, accept = { !tooOld(it) }) {
                        it.asFix()
                    }?.let { offer(it, gps = true) }
                }
            } else {
                null
            }
            launch {
                listOfNotNull(ordinary, gps).joinAll()
                first.complete(null)
            }
            val found = first.await()
            coroutineContext.cancelChildren()
            // A good reading wins; otherwise the most accurate, which the caller judges and keeps searching after.
            found ?: rules.pick(readings, goodEnough)
        }
    }

    /**
     * One NEW reading while the Qibla screen already points, only to see whether the phone has moved beyond the reading in
     * hand (QiblaRules.movedAway; 30 Dec 2026); also the search's network reading when Android answered it from a cache
     * older than a floor ([qiblaFix], 31 Dec 2026). Listens, one reading a second, until a reading newer than [newerThanMs]
     * comes, so a cached copy of the reading in hand is never taken for a new one (review, 30 Dec 2026). The GPS when [gps]
     * and precise location is allowed, otherwise the network. Null if none comes within [timeoutMs]. Never saved.
     */
    @SuppressLint("MissingPermission")
    suspend fun qiblaCheck(gps: Boolean, newerThanMs: Long, timeoutMs: Long = 4_000): QiblaFix? {
        if (!hasPermission()) return null
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java) ?: return null
        val precise = hasPrecisePermission()
        val provider = when {
            gps && precise && manager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            else -> return null
        }
        var listener: android.location.LocationListener? = null
        try {
            return withTimeoutOrNull(timeoutMs) {
                suspendCancellableCoroutine<QiblaFix?> { continuation ->
                    val l = object : android.location.LocationListener {
                        override fun onLocationChanged(location: Location) {
                            val at = location.elapsedRealtimeNanos / 1_000_000L
                            if (location.hasAccuracy() && at > newerThanMs && continuation.isActive) {
                                continuation.resume(
                                    com.sajdatime.app.ui.qibla.QiblaRules.honest(QiblaFix(location.toCoordinates(), location.accuracy.toDouble(), precise, at, speedMps = location.gpsSpeed())),
                                )
                            }
                        }

                        @Deprecated("Needed below Android 10")
                        override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) = Unit
                        override fun onProviderEnabled(p: String) = Unit
                        override fun onProviderDisabled(p: String) = Unit
                    }
                    listener = l
                    try {
                        manager.requestLocationUpdates(provider, 1_000L, 0f, l, context.mainLooper)
                    } catch (_: SecurityException) {
                        if (continuation.isActive) continuation.resume(null)
                    }
                }
            }
        } finally {
            listener?.let { manager.removeUpdates(it) }
        }
    }

    /** Whether the phone's GPS is switched on at all. */
    fun gpsIsOn(): Boolean = runCatching {
        ContextCompat.getSystemService(context, LocationManager::class.java)?.isProviderEnabled(LocationManager.GPS_PROVIDER)
    }.getOrNull() == true

    /**
     * The GPS's own readings, at most one a second (Android leaves out any that come sooner after the last), for as long as this is collected (2 Jan 2027): close to the Kaaba, while the Qibla screen
     * is open, so a showing arrow is renewed without starting the GPS anew each time (QiblaRules.carried). The listener goes
     * when the collector is cancelled. Never fails: where the GPS cannot be listened to (no precise permission, no GPS, refused by
     * the phone) it ends at once, and the caller goes back to its own checks.
     */
    @SuppressLint("MissingPermission")
    fun qiblaGpsReadings(): Flow<QiblaFix> = callbackFlow {
        val manager = ContextCompat.getSystemService(context, LocationManager::class.java)
        val listener = object : android.location.LocationListener {
            override fun onLocationChanged(location: Location) {
                if (!location.hasAccuracy()) return
                trySend(QiblaFix(location.toCoordinates(), location.accuracy.toDouble(), true, location.elapsedRealtimeNanos / 1_000_000L, speedMps = location.gpsSpeed()))
            }

            @Deprecated("Needed below Android 10")
            override fun onStatusChanged(p: String?, s: Int, e: android.os.Bundle?) = Unit
            override fun onProviderEnabled(p: String) = Unit
            override fun onProviderDisabled(p: String) = Unit
        }
        if (manager == null || !hasPrecisePermission() || LocationManager.GPS_PROVIDER !in manager.allProviders) {
            close()
        } else {
            try {
                manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, listener, context.mainLooper)
            } catch (_: RuntimeException) {
                close()
                // Wider than the SecurityException caught elsewhere here: those ask only
                // a provider that is enabled at that moment, this one may ask for a GPS that is switched off.
            }
        }
        awaitClose { manager?.removeUpdates(listener) }
    }

    private fun ageMs(location: Location): Long =
        (android.os.SystemClock.elapsedRealtimeNanos() - location.elapsedRealtimeNanos) / 1_000_000L

    private companion object {
        const val STALE_FIX_MS = 24L * 60 * 60 * 1000
        const val GPS_SETTLE_MS = 20_000L
        const val ORDINARY_WAIT_BEFORE_GPS_MS = 10_000L

        /** Older than this, what the phone knows is not even offered: aged, it could not point the way anywhere. */
        const val KNOWN_MAX_MS = 30L * 60 * 1000
        const val SAVED_GRID_DEGREES = 0.02
    }
}
