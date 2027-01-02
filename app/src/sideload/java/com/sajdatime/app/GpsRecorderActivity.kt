package com.sajdatime.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import java.util.Locale

/**
 * How a real phone's GPS speaks: how often, how its claimed accuracy wobbles, and whether it jumps (Ali, 2 Jan 2027: "Yes, record real
 * GPS data from my phones tomorrow"). For the blink near Makkah (HANDOVER §11). In the sideload test copy only: this folder is in
 * no other build, and GpsRecorderTest keeps it so. Opened by tools/gps-record.sh, never from the app.
 *
 * It asks for the GPS exactly as the Qibla screen does near Makkah (LocationRepository.qiblaGpsReadings: once a second, no distance), or
 * with "every" 0 as fast as the GPS speaks, to see what the second leaves out (Android skips readings that come sooner);
 * only while this screen is in front. One log line a reading, never a position: only the distance from the first one and from the one before. Kept in
 * memory so a walk without the cable can be written out again afterwards; no file, nothing sent, and gone when the app closes.
 */
class GpsRecorderActivity : Activity(), LocationListener {
    private lateinit var text: TextView
    private var inFront = false
    private val manager by lazy { getSystemService(LocationManager::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        text = TextView(this).apply { textSize = 22f; gravity = Gravity.CENTER; setPadding(48, 48, 48, 48) }
        setContentView(text)
        // Android hands the first intent back when it makes the screen anew or opens it from Recents: acted on again, it would
        // wipe the recording and start a shorter one under the same name.
        if (savedInstanceState == null && intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0) act(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        act(intent)
        if (inFront) listen()
    }

    /** "new": a new recording under that name. "again": all of it into the log once more, a little at a time so none is dropped. */
    private fun act(intent: Intent) {
        intent.getStringExtra("new")?.let { lines.clear(); first = null; last = null; lastMs = 0L; largestGapMs = 0L; id = it; everyMs = intent.getLongExtra("every", 1_000L) }
        if (intent.getBooleanExtra("again", false)) {
            val end = "end ${lines.size} id=$id minutes=${first?.let { (lastMs - it.elapsedRealtimeNanos / 1_000_000L) / 60_000L } ?: 0} largest=$largestGapMs every=$everyMs"
            (lines + end).chunked(50).forEachIndexed { n, part ->
                text.postDelayed({ part.forEach { Log.i(TAG, "again $it") } }, n * 100L)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        inFront = true
        listen()
    }

    @SuppressLint("MissingPermission")
    private fun listen() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            text.text = "Location is not allowed for the test copy."
            return
        }
        // Asked for though it may be switched off: Android starts it when it is switched on. Asked twice it stays one request.
        manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, everyMs, 0f, this, mainLooper)
        show()
    }

    override fun onStop() {
        inFront = false
        manager.removeUpdates(this)
        super.onStop()
    }

    override fun onLocationChanged(location: Location) {
        if (!location.hasAccuracy()) return
        val start = first ?: location.also { first = it }
        val atMs = location.elapsedRealtimeNanos / 1_000_000L
        val line = String.format(
            Locale.ROOT, "n=%d provider=%s age=%d gap=%d claim=%.1f speed=%s out=%s from=%.1f step=%.1f%s",
            lines.size + 1, location.provider, SystemClock.elapsedRealtime() - atMs, if (lastMs == 0L) 0L else atMs - lastMs, location.accuracy,
            if (location.hasSpeed()) String.format(Locale.ROOT, "%.1f", location.speed) else "none",
            // How far out the phone says that speed may be: the app refuses one over 3 m/s (QiblaRules.trustedSpeed).
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && location.hasSpeedAccuracy()) String.format(Locale.ROOT, "%.1f", location.speedAccuracyMetersPerSecond) else "none",
            start.distanceTo(location),
            last?.distanceTo(location) ?: 0f,
            @Suppress("DEPRECATION") if (location.isFromMockProvider) " fake" else "",
        )
        if (lastMs != 0L) largestGapMs = maxOf(largestGapMs, atMs - lastMs)
        lastMs = atMs
        last = location
        lines += line
        Log.i(TAG, "id=$id $line")
        show()
    }

    private fun show() {
        if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            text.text = "Location is switched off on this phone.\nSwitch it on, and recording starts."
        } else text.text = "Recording the GPS.\n\n${lines.size} readings\n\nKeep this screen open.\nNo position is kept."
    }

    @Deprecated("Needed below Android 10")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    override fun onProviderEnabled(provider: String) = show()
    override fun onProviderDisabled(provider: String) = show()

    private companion object {
        const val TAG = "SajdaGps"
        val lines = mutableListOf<String>()
        var first: Location? = null
        /** For the metres from the reading before (Ali, 2 Jan 2027: "1A 2A for now"). In memory only, like [first]. */
        var last: Location? = null
        var lastMs = 0L
        var largestGapMs = 0L
        var id = "none"
        var everyMs = 1_000L
    }
}
