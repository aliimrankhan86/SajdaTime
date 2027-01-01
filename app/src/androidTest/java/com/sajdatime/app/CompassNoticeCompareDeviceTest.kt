package com.sajdatime.app

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sajdatime.app.ui.SajdaViewModel
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.concurrent.thread
import kotlin.math.cos
import kotlin.math.sin

/**
 * Live 1.8.2 against 1.8.3, the same magnet readings for both (Ali, 31 Dec 2026: "Compare live 1.8.2 (main) and 1.8.3 side by
 * side on the emulator, using the same sensor values for both"). Which of them says "The compass needs calibrating", which
 * shows the arrow, and when.
 *
 * Only the real app judges here: MainActivity, its view model, the real CompassRepository, its checks and the Qibla screen.
 * What it cannot get from an emulator is a magnet chip that reports medium, low or uncalibrated: the emulator console sets
 * the field but always reports high, and Android's data injection mode drops the accuracy (every injected magnet reading
 * arrived as uncalibrated, with the emulator's own readings mixed in; tried 31 Dec 2026). So the compass listener's
 * registrations are kept from Android (the queue opened for each is closed before anything is delivered) and this test
 * delivers the readings itself, on the main thread, the way Android's SystemSensorManager does: a rotation vector 50 times a
 * second (stamped high, as Android stamps it, HANDOVER §15 lesson 200) and the magnet at the rate the version under test
 * asks for (`-e magnetUs`: 1.8.2 asks SENSOR_DELAY_NORMAL, 200000; 1.8.3 SENSOR_DELAY_UI, 66667), assuming a phone gives
 * an app about the rate it asks for (not measured on Ali's phones; `-e magnetUs 20000` gives both 50 a second, as a phone
 * whose own fusion runs the chip fast would). Each case's magnet reading carries
 * the field strength and accuracy the case names, along the direction of London's field, so the dip and the cross check
 * agree with the rotation vector and only the strength and the chip's report differ from case to case.
 *
 * The file is the same on both sides (it uses nothing 1.8.3 added), so it is copied unchanged into a checkout of `main` to
 * run there. It reaches two hidden framework members (the listener map, SensorEvent's constructor), so it needs
 * `am instrument --no-hidden-api-checks`. Run it only through `tools/compass-compare.sh`; a plain run of the suite skips it
 * (`-e compare true` is missing), and it refuses a real phone.
 *
 * "Cold" is a new activity and view model (the process stays: this test runs in it). "Reopen" is the activity stopped for
 * 3 s, as by Home, then resumed: 1.8.2 keeps its compass running in the background, 1.8.3 stops it and starts it again.
 */
@RunWith(AndroidJUnit4::class)
class CompassNoticeCompareDeviceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val args = InstrumentationRegistry.getArguments()
    private val context = instrumentation.targetContext
    private val runs = (Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish") && args.getString("compare") == "true"

    // What the phone feels: London's field (about 49 uT, dip 67 down, as tools/qibla-motion-check.sh sets it) scaled to
    // [fieldUt], lying flat, its top [heading] degrees clockwise of north, turning at [turnRate] degrees a second. The
    // magnet's accuracy report is [accuracy], its rate [magnetPeriodNs] (`-e magnetUs`: what the version under test asks for).
    @Volatile private var fieldUt = LONDON_UT
    @Volatile private var liftDeg = 0.0
    @Volatile private var accuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
    @Volatile private var turnRate = 0.0
    @Volatile private var heading = 0.0
    // Its top edge raised [pitchDeg] from flat (picking it up), moving at [pitchRate] degrees a second; and chip noise, a
    // random [noiseUt] (one standard deviation) on each axis of each magnet reading, from a fixed seed.
    @Volatile private var pitchDeg = 0.0
    @Volatile private var pitchRate = 0.0
    @Volatile private var noiseUt = 0.0
    private val noise = java.util.Random(31_12_2026L)
    @Volatile private var feeding = true
    @Volatile private var compass: SensorEventListener? = null
    @Volatile private var nextVectorNs = Long.MAX_VALUE
    @Volatile private var nextMagnetNs = Long.MAX_VALUE
    private val delivered = java.util.concurrent.ConcurrentHashMap<Int, Int>()
    private var sender: Thread? = null
    private var feeder: Thread? = null
    /** Puts Android's own listener map back, with whatever else registered meanwhile (a later test hears Android again). */
    private var restoreListeners: () -> Unit = {}
    private val magnetPeriodNs = (args.getString("magnetUs") ?: "66667").toLong() * 1_000
    private val appSensors: SensorManager by lazy { context.applicationContext.getSystemService(SensorManager::class.java) }
    private val vector: Sensor by lazy { appSensors.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)!! }
    private val magnet: Sensor by lazy { appSensors.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)!! }
    private val main = Handler(Looper.getMainLooper())
    private val newEvent by lazy { SensorEvent::class.java.getDeclaredConstructor(Int::class.javaPrimitiveType).apply { isAccessible = true } }

    private lateinit var scenario: ActivityScenario<MainActivity>
    private lateinit var activity: MainActivity
    private lateinit var viewModel: SajdaViewModel

    private val version by lazy { context.packageManager.getPackageInfo(context.packageName, 0).versionName }

    @Before
    fun hook() {
        assumeTrue("emulator only, run by tools/compass-compare.sh (-e compare true)", runs)
        // London from the test providers, so both versions save London and 1.8.3 has a good fresh fix.
        DeviceSupport.shell("appops set 2000 android:mock_location allow")
        for (p in listOf("gps", "network")) {
            DeviceSupport.shell("cmd location providers add-test-provider $p")
            DeviceSupport.shell("cmd location providers set-test-provider-enabled $p true")
        }
        feeder = thread(isDaemon = true) {
            while (feeding) {
                DeviceSupport.shell("cmd location providers set-test-provider-location gps --location 51.5074,-0.1278 --accuracy 8")
                DeviceSupport.shell("cmd location providers set-test-provider-location network --location 51.5074,-0.1278 --accuracy 30")
                Thread.sleep(1_000)
            }
        }
        // The compass listener's registrations never reach Android: the queue Android opens for each is closed before the
        // main thread could deliver anything from it, so the listener hears only this test (both versions register on the
        // main thread, the rotation vector first, then the magnet).
        val listeners = appSensors.javaClass.getDeclaredField("mSensorListeners").apply { isAccessible = true }
        val dispose = Class.forName("android.hardware.SystemSensorManager\$BaseEventQueue").getDeclaredMethod("dispose").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        val real = listeners.get(appSensors) as HashMap<SensorEventListener, Any>
        val hooked = object : HashMap<SensorEventListener, Any>(real) {
            override fun put(key: SensorEventListener, value: Any): Any? {
                if (!key.javaClass.name.contains("CompassRepository")) return super.put(key, value)
                dispose.invoke(value)
                val now = SystemClock.elapsedRealtimeNanos()
                if (key !== compass) {
                    compass = key
                    delivered.clear()
                    nextVectorNs = now + VECTOR_PERIOD_NS
                    nextMagnetNs = Long.MAX_VALUE
                } else {
                    nextMagnetNs = now + magnetPeriodNs // about one period, as a chip's first reading after it is switched on
                }
                return null
            }
        }
        listeners.set(appSensors, hooked)
        restoreListeners = {
            synchronized(hooked) {
                real.clear()
                real.putAll(hooked)
                listeners.set(appSensors, real)
            }
        }
        sender = thread(isDaemon = true, name = "sensors") {
            var last = SystemClock.elapsedRealtimeNanos()
            while (feeding) {
                val now = SystemClock.elapsedRealtimeNanos()
                heading = (heading + turnRate * (now - last) / 1e9).mod(360.0)
                // Only while tilting, so a reset to flat between cases is never written over.
                if (pitchRate != 0.0) pitchDeg += pitchRate * (now - last) / 1e9
                last = now
                val to = compass
                if (to != null) {
                    // Kept up in the background too: Android stops a background app's continuous sensors only once its
                    // uid goes idle, about a minute later, so 1.8.2's compass, which keeps listening, hears a short Home.
                    if (now >= nextVectorNs) {
                        nextVectorNs += VECTOR_PERIOD_NS
                        send(to, vector, rotationVector(heading, pitchDeg), SensorManager.SENSOR_STATUS_ACCURACY_HIGH, now)
                    }
                    if (now >= nextMagnetNs) {
                        nextMagnetNs += magnetPeriodNs
                        send(to, magnet, field(heading, pitchDeg).map { it + (noise.nextGaussian() * noiseUt).toFloat() }.toFloatArray(), accuracy, now)
                    }
                }
                SystemClock.sleep(2)
            }
        }
    }

    @After
    fun putBack() {
        if (!runs) return
        feeding = false
        try {
            sender?.join(2_000)
            feeder?.join(3_000)
            if (::scenario.isInitialized) scenario.close()
        } finally {
            instrumentation.runOnMainSync { restoreListeners() }
            for (p in listOf("gps", "network")) DeviceSupport.shell("cmd location providers remove-test-provider $p")
            DeviceSupport.shell("appops set 2000 android:mock_location default")
        }
    }

    /**
     * One reading delivered on the main thread exactly as Android's SystemSensorManager delivers it: onAccuracyChanged
     * first when the accuracy differs from the last one for that sensor (0 before the first), then onSensorChanged.
     */
    private fun send(to: SensorEventListener, sensor: Sensor, values: FloatArray, accuracy: Int, timestampNs: Long) {
        val event = newEvent.newInstance(values.size) as SensorEvent
        values.copyInto(event.values)
        event.sensor = sensor
        event.accuracy = accuracy
        event.timestamp = timestampNs
        main.post {
            if (compass !== to) return@post
            if ((delivered[sensor.type] ?: 0) != accuracy) {
                delivered[sensor.type] = accuracy
                to.onAccuracyChanged(sensor, accuracy)
            }
            to.onSensorChanged(event)
        }
    }

    /**
     * The phone's top [degrees] clockwise of north and raised [pitch] degrees from flat: a turn about the vertical by minus
     * that angle, after a tilt about the phone's own x axis (the quaternion product of the two).
     */
    private fun rotationVector(degrees: Double, pitch: Double): FloatArray {
        val z = -Math.toRadians(degrees) / 2
        val x = Math.toRadians(pitch) / 2
        return floatArrayOf((cos(z) * sin(x)).toFloat(), (sin(z) * sin(x)).toFloat(), (sin(z) * cos(x)).toFloat(), (cos(z) * cos(x)).toFloat(), 0f)
    }

    /**
     * London's field (north and down) scaled to [fieldUt] and raised [liftDeg] towards the horizon, in the axes of the phone
     * of [rotationVector]: the world field turned back by the phone's rotation (its transpose).
     */
    private fun field(degrees: Double, pitch: Double): FloatArray {
        val dip = Math.atan2(-LONDON_V, LONDON_H) - Math.toRadians(liftDeg)
        val north = fieldUt * cos(dip)
        val up = -fieldUt * sin(dip)
        val h = Math.toRadians(degrees)
        val p = Math.toRadians(pitch)
        return floatArrayOf((-north * sin(h)).toFloat(), (cos(h) * cos(p) * north + sin(p) * up).toFloat(), (-cos(h) * sin(p) * north + cos(p) * up).toFloat())
    }

    private fun report(line: String) = instrumentation.sendStatus(2, Bundle().apply { putString("stream", "\n$line\n") })

    // ---- the screen, read as TalkBack reads it, every 0.1 s or as fast as it answers (as QiblaEverydayDeviceTest) -----------------------------

    private fun <T> onSemantics(read: (List<SemanticsNode>) -> T): T {
        var result: T? = null
        instrumentation.runOnMainSync {
            val found = mutableListOf<SemanticsNode>()
            fun walk(node: SemanticsNode) {
                found += node
                node.children.forEach(::walk)
            }
            fun views(v: View): List<View> = if (v is ViewGroup) listOf(v) + (0 until v.childCount).flatMap { views(v.getChildAt(it)) } else listOf(v)
            views(activity.window.decorView).filterIsInstance<ViewRootForTest>().forEach { walk(it.semanticsOwner.unmergedRootSemanticsNode) }
            result = read(found)
        }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    private fun texts(): List<String> = onSemantics { nodes ->
        nodes.flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() }
    }

    private fun waitUntil(what: String, millis: Long, done: () -> Boolean) {
        val end = SystemClock.elapsedRealtime() + millis
        while (!done()) {
            assertTrue("waited ${millis / 1000} s for $what", SystemClock.elapsedRealtime() < end)
            Thread.sleep(100)
        }
    }

    private fun tap(label: Int) = waitUntil("the ${context.getString(label)} tab", 10_000) {
        onSemantics { nodes ->
            var tab = nodes.firstOrNull { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == context.getString(label) } }
            while (tab != null && tab.config.getOrNull(SemanticsActions.OnClick) == null) tab = tab.parent
            tab?.config?.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true
        }
    }

    private val calibrate by lazy { context.getString(R.string.qibla_calibrate).substringBefore('.') }
    private val facing by lazy { Regex(context.getString(R.string.qibla_heading_now).split("%1\$d").joinToString("\\d+") { Regex.escape(it) }) }

    /** "A" the arrow (its "Facing N°" line is drawn only with the hand), "C" the calibrating notice, "-" neither. */
    private fun shown(): Char {
        val t = texts()
        return when {
            t.any { it.startsWith(calibrate) } -> 'C'
            t.any { facing.matches(it) } -> 'A'
            else -> '-'
        }
    }

    private class Look(val atMs: Long, val shown: Char, val compass: String)

    private fun watch(forMs: Long, during: (Long) -> Unit = {}): List<Look> {
        val t0 = SystemClock.elapsedRealtime()
        val seen = mutableListOf<Look>()
        while (true) {
            val at = SystemClock.elapsedRealtime() - t0
            if (at > forMs) return seen
            during(at)
            seen += Look(at, shown(), viewModel.state.value.compassAccuracy.name)
            SystemClock.sleep(100)
        }
    }

    private fun launch() {
        if (::scenario.isInitialized) scenario.close()
        scenario = ActivityScenario.launch(MainActivity::class.java)
        scenario.onActivity {
            activity = it
            viewModel = ViewModelProvider(it)[SajdaViewModel::class.java]
            // An emulator's screen went to sleep twice in a 30 minute run, whatever its timeout (31 Dec 2026).
            it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        waitUntil("the app to load", 15_000) { !viewModel.state.value.loading }
        waitUntil("the saved place to be London", 20_000) {
            val saved = viewModel.state.value.settings.coordinates ?: return@waitUntil false
            val metres = FloatArray(1)
            android.location.Location.distanceBetween(saved.latitude, saved.longitude, 51.5074, -0.1278, metres)
            metres[0] < 5_000f
        }
    }

    /** The turn: still for 3 s from the opening, then a quarter turn clockwise in 1 s, then still. */
    private val turnAt = 3_000L
    private val turnEnd = 4_000L
    private fun turning(enabled: Boolean): (Long) -> Unit = { at ->
        turnRate = if (enabled && at in turnAt until turnEnd) 90.0 else 0.0
    }

    /**
     * One line per look-through: the first arrow and first notice in ms from the tap (or the return), what showed at the end
     * and since when, how often the screen swapped between them, and for a turn the first notice after it ended.
     */
    private fun summary(seen: List<Look>, turned: Boolean): String {
        val end = seen.last().shown
        var since = seen.last().atMs
        for (l in seen.asReversed()) if (l.shown == end) since = l.atMs else break
        val swaps = seen.zipWithNext().count { (a, b) -> a.shown != b.shown && a.shown != '-' && b.shown != '-' }
        // Only a notice that replaced an arrow shown just before the turn counts as one the turn brought.
        val arrowBefore = seen.lastOrNull { it.atMs < turnAt }?.shown == 'A'
        val afterTurn = if (turned && arrowBefore) seen.firstOrNull { it.atMs > turnAt && it.shown == 'C' }?.let { it.atMs - turnEnd } else null
        val compass = seen.map { it.compass }.zipWithNext().filter { (a, b) -> a != b }.joinToString(">") { it.second }
        return "firstArrow=${seen.firstOrNull { it.shown == 'A' }?.atMs} firstNotice=${seen.firstOrNull { it.shown == 'C' }?.atMs} " +
            "end=$end since=$since swaps=$swaps noticeAfterTurn=$afterTurn compass=${seen.first().compass}>$compass " +
            "strip=${seen.joinToString("") { it.shown.toString() }}"
    }

    // ---- 0: the compass hears this test and nothing else --------------------------------------------------------------------

    /** A medium chip at London's field: the compass must settle on MEDIUM and never say HIGH, which only Android's own readings could bring. */
    @Test
    fun theCompassHearsOnlyThisTest() {
        fieldUt = LONDON_UT
        accuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        launch()
        tap(R.string.nav_qibla)
        val seen = watch(5_000)
        report("hook|$version|${summary(seen, false)}")
        assertTrue("a reading from Android reached the compass: ${seen.map { it.compass }.distinct()}", seen.none { it.compass == "HIGH" })
        assertTrue("the compass did not settle on MEDIUM: ${seen.last().compass}", seen.last().compass == "MEDIUM")
    }

    /** Home for 3 s and back: the activity stopped, as Home stops it, then resumed. */
    private fun homeAndBack() {
        scenario.moveToState(Lifecycle.State.CREATED)
        SystemClock.sleep(3_000)
        scenario.moveToState(Lifecycle.State.RESUMED)
    }

    // ---- 1: every case, both versions -----------------------------------------------------------------------------------

    @Test
    fun everyCase() {
        val fields = (args.getString("fields") ?: "25,28,31,33,40,49,57,65,79").split(",").map { it.trim().toDouble() }
        val accuracies = (args.getString("accuracies") ?: "3,2,1,0").split(",").map { it.trim().toInt() }
        val motions = (args.getString("motions") ?: "still,turn").split(",")
        for (motion in motions) for (a in accuracies) for (f in fields) {
            val turn = motion == "turn"
            val forMs = if (turn) 9_000L else 6_000L
            fieldUt = f
            accuracy = a
            launch()
            tap(R.string.nav_qibla)
            val cold = watch(forMs, turning(turn))
            report("case|$version|magnetUs=${magnetPeriodNs / 1000}|$f|$a|$motion|cold|${summary(cold, turn)}")
            homeAndBack()
            val reopen = watch(forMs, turning(turn))
            report("case|$version|magnetUs=${magnetPeriodNs / 1000}|$f|$a|$motion|reopen|${summary(reopen, turn)}")
        }
    }

    // ---- 3: a healthy phone again, after a figure of eight ----------------------------------------------------------------

    /** Each case opens unhealthy, then at 5 s the phone is healthy again; the arrow's return is timed from that moment. */
    @Test
    fun recovery() {
        data class Case(val name: String, val badUt: Double, val badAccuracy: Int, val goodUt: Double, val eight: Boolean)
        val cases = listOf(
            Case("chip uncalibrated, then calibrated", LONDON_UT, 0, LONDON_UT, false),
            Case("chip low, then high", LONDON_UT, 1, LONDON_UT, false),
            Case("figure of eight, chip uncalibrated while moving, high once still", LONDON_UT, 0, LONDON_UT, true),
            Case("field 79 uT, then 49", 79.0, 3, LONDON_UT, false),
            Case("field 25 uT, then 49", 25.0, 3, LONDON_UT, false),
            Case("field 25 uT, then 34 (between the 25% and 35% limits)", 25.0, 3, 34.0, false),
        )
        for (c in cases) {
            fieldUt = c.badUt
            accuracy = c.badAccuracy
            launch()
            tap(R.string.nav_qibla)
            val before = watch(5_000)
            if (c.eight) {
                // Side to side, 90 degrees a second, for 4 s: the dial's own turning, the chip still uncalibrated.
                val swing = watch(4_000) { at -> turnRate = if ((at / 1000) % 2 == 0L) 90.0 else -90.0 }
                report("recovery|$version|${c.name}|while moving: ${summary(swing, false)}")
                turnRate = 0.0
            }
            fieldUt = c.goodUt
            accuracy = 3
            val after = watch(10_000)
            report("recovery|$version|${c.name}|before: end=${before.last().shown} | after: ${summary(after, false)}")
            if (after.last().shown != 'A') {
                // Still no arrow: does leaving and coming back clear it?
                homeAndBack()
                report("recovery|$version|${c.name}|after Home and back: ${summary(watch(6_000), false)}")
                tap(R.string.nav_times)
                SystemClock.sleep(1_000)
                tap(R.string.nav_qibla)
                report("recovery|$version|${c.name}|after another tab and back: ${summary(watch(6_000), false)}")
            }
        }
    }

    // ---- 4: a healthy phone, a short magnetic disturbance ------------------------------------------------------------------

    /**
     * A healthy chip (high, London's field) with the screen showing the arrow, then for a moment a field that is not
     * Earth's, as walking past steel or a car gives: stronger, or pointing nearer the horizon, then normal again. 1.8.3 reads
     * the magnet three times as often and smooths the dip over half a second, so it may see a short disturbance 1.8.2 averaged
     * away. Reported, not asserted: either answer is the finding.
     */
    @Test
    fun briefDisturbance() {
        data class Case(val name: String, val ut: Double, val lift: Double, val forMs: Long)
        val cases = listOf(
            Case("field 1.5x (74 uT) for 0.5 s", LONDON_UT * 1.5, 0.0, 500),
            Case("field 1.5x (74 uT) for 1 s", LONDON_UT * 1.5, 0.0, 1_000),
            Case("field 1.5x (74 uT) for 2 s", LONDON_UT * 1.5, 0.0, 2_000),
            Case("field 2x (98 uT) for 0.5 s", LONDON_UT * 2, 0.0, 500),
            Case("field 2x (98 uT) for 1 s", LONDON_UT * 2, 0.0, 1_000),
            Case("field 30 degrees nearer the horizon for 0.5 s", LONDON_UT, 30.0, 500),
            Case("field 30 degrees nearer the horizon for 1 s", LONDON_UT, 30.0, 1_000),
            Case("field 30 degrees nearer the horizon for 2 s", LONDON_UT, 30.0, 2_000),
        )
        for (c in cases) {
            fieldUt = LONDON_UT
            liftDeg = 0.0
            accuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
            launch()
            tap(R.string.nav_qibla)
            val seen = watch(12_000) { at ->
                val during = at in 5_000L until 5_000L + c.forMs
                fieldUt = if (during) c.ut else LONDON_UT
                liftDeg = if (during) c.lift else 0.0
            }
            val after = seen.filter { it.atMs >= 5_000 }
            val notice = after.filter { it.shown == 'C' }
            report(
                "disturb|$version|${c.name}|arrow before=${seen.lastOrNull { it.atMs < 5_000 }?.shown == 'A'} " +
                    "notice=${notice.isNotEmpty()} from=${notice.firstOrNull()?.let { it.atMs - 5_000 }} " +
                    "to=${notice.lastOrNull()?.let { it.atMs - 5_000 }} end=${seen.last().shown} strip=${after.joinToString("") { it.shown.toString() }}",
            )
        }
    }

    // ---- 4b: a field near the limit with chip noise, and picking the phone up ----------------------------------------------

    /**
     * Two things the steady, noiseless cases above cannot show (Fable's review, 31 Dec 2026). Noise: a chip's readings wander
     * a little; both versions average the strength over the same number of readings, but 1.8.3 gets three times as many a
     * second, so near the limit it may cross it sooner. Picking up: the phone tilted from flat towards upright, where 1.8.2
     * averaged the field in the phone's own frame and so trails a tilt as it trailed a turn. Reported, not asserted.
     */
    @Test
    fun noiseAndPickUp() {
        data class Case(val name: String, val ut: Double, val sigma: Double, val pitchTo: Double, val forMs: Long)
        val cases = listOf(
            Case("32.3 uT (half a microtesla inside the limit), noise 1 uT, 60 s", 32.3, 1.0, 0.0, 60_000),
            Case("33 uT (just inside the limit), noise 1 uT, 30 s", 33.0, 1.0, 0.0, 30_000),
            Case("33 uT, noise 0.3 uT, 30 s", 33.0, 0.3, 0.0, 30_000),
            Case("45 uT (a normal room), noise 1 uT, 30 s", 45.0, 1.0, 0.0, 30_000),
            Case("picked up 40 degrees in 1 s at 3 s", LONDON_UT, 0.0, 40.0, 10_000),
            Case("picked up 70 degrees in 1 s at 3 s", LONDON_UT, 0.0, 70.0, 10_000),
        ).filter { c -> args.getString("only")?.let { c.name.startsWith(it) } ?: true }
        for (c in cases) {
            fieldUt = c.ut
            noiseUt = c.sigma
            pitchDeg = 0.0
            accuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
            launch()
            tap(R.string.nav_qibla)
            val seen = watch(c.forMs) { at -> pitchRate = if (c.pitchTo != 0.0 && at in turnAt until turnEnd) c.pitchTo else 0.0 }
            pitchRate = 0.0
            val judged = seen.filter { it.atMs >= 3_000 }
            val notice = judged.count { it.shown == 'C' }
            report(
                "noise|$version|${c.name}|first notice after 3 s=${judged.firstOrNull { it.shown == 'C' }?.atMs} " +
                    "notice in $notice of ${judged.size} reads, end=${seen.last().shown} strip=${judged.joinToString("") { it.shown.toString() }}",
            )
            // Back to flat for the next case without a jump: a new activity starts from the flat phone.
            pitchDeg = 0.0
        }
        noiseUt = 0.0
    }

    private companion object {
        // Earth's field near London as the motion script sets it (tools/qibla-motion-check.sh): horizontal, vertical (down).
        const val LONDON_H = 19.3
        const val LONDON_V = -45.3
        val LONDON_UT = Math.hypot(LONDON_H, LONDON_V)
        const val VECTOR_PERIOD_NS = 20_000_000L // SENSOR_DELAY_GAME, what both versions ask of the rotation vector
    }
}
