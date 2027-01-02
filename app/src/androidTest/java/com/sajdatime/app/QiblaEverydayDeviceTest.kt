package com.sajdatime.app

import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.SajdaViewModel
import com.sajdatime.app.ui.qibla.QiblaRules
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaEngine
import com.sajdatime.core.QiblaGuidance
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.concurrent.thread
import kotlin.math.abs

/**
 * Everyday use on the real app (Ali, 30 Dec 2026: "who's gonna hold the app and wait 30 seconds"; HANDOVER 5.47, "Everyday
 * use"), the four emulator checks he asked for the same day: London points at once, the Ajyad hotel's second opening points
 * within 3 s, a jump from Madinah to Makkah shows no arrow until a fresh reading, and nothing is said in the first 3 s.
 *
 * The real MainActivity, its view model and Android's own location service, fed through test providers, and the screen read
 * as Compose's own semantics, the words TalkBack reads, ten times a second (a UI dump from the computer takes 2.5 s, too slow for
 * "within 3 s"). An arrow
 * is the turn line ("Turn right 23°", "You are now facing the Kaaba"), which is drawn only with the hand; the place it points
 * from is worked out from that line and "Facing N°".
 *
 * On an emulator it sets mock locations. And the compass checks the magnetic field against the one expected at the saved
 * place, which only the emulator console can set, so run it through `tools/qibla-motion-check.sh` (PARTS=everyday), which
 * sets the field and the location permission for each test and says which field it set (`-e everydayField`). In a plain
 * run of the whole suite each test is skipped: with the wrong field the calibration notice would fail it, and its test
 * places would be left as the saved place for the tests after it (the full run of 30 Dec 2026 hit both).
 *
 * A real phone too, asked for by name (`-e realPhone true -e everydayField makkah`, 31 Dec 2026: Ali asked for the Makkah
 * cases on his S23, where Android's real location cache answers, not the emulator's). Its magnet feels the field where it
 * really is, so the compass rightly asks for calibrating and no hand is drawn: there "an arrow" is the place the screen
 * would point from, the same QiblaRules decision the screen takes before it looks at the compass (QiblaScreen, withheld).
 * Before a phone run read HANDOVER §5.47, "Real phone, near Makkah": removing the test providers leaves the fake place as
 * the phone's passive and fused last location, which the live app reads for its saved place (lesson 216), and the phone's
 * clock may follow the fake place.
 */
@RunWith(AndroidJUnit4::class)
class QiblaEverydayDeviceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private lateinit var scenario: ActivityScenario<MainActivity>
    private var putRotationBack: () -> Unit = {}

    /** Where the test providers say the phone is: latitude, longitude, GPS and network accuracy in metres. */
    @Volatile private var here = doubleArrayOf(0.0, 0.0, 0.0, 0.0)
    @Volatile private var drivesFrom: (() -> Coordinates)? = null
    /** How long after it was taken a GPS reading is handed over. */
    @Volatile private var lateMs = 0L
    @Volatile private var driveSpeed = { 0f }
    @Volatile private var networkHere = Coordinates(0.0, 0.0)

    /** The fused provider too: always on a real phone, on the emulator only where a test turns it on. */
    @Volatile private var feedsFused = false
    @Volatile private var feeding = true
    /** No readings, as a GPS gives none when nothing asks: Android's last known position then ages. */
    @Volatile private var paused = false
    private var feeder: Thread? = null

    /** When the last GPS reading was handed to Android, for the report when an arrow goes (HANDOVER §11, the 18 m blink). */
    @Volatile private var gpsFedAt = 0L

    /** When set, the GPS claims to give in turn, one a reading, in place of the fixed one. */
    @Volatile private var gpsClaims: List<Double>? = null

    /** The pauses between readings, by turns. */
    @Volatile private var pausesMs = listOf(1_000L)
    private var pause = 0

    private val london = Coordinates(51.5074, -0.1278)
    private val madinah = Coordinates(24.4672, 39.6111)
    private val ajyad = Coordinates(21.4155, 39.8320) // the hotel point in QiblaRulesTest, about 970 m from the Kaaba

    private fun fieldSetFor(place: String) = assumeTrue(
        "run by tools/qibla-motion-check.sh PARTS=everyday, which sets the $place field",
        InstrumentationRegistry.getArguments().getString("everydayField") == place,
    )

    private val realPhone = InstrumentationRegistry.getArguments().getString("realPhone") == "true"

    /** Only on an emulator run by the script, or a real phone asked for by name: otherwise every test is skipped and nothing is touched. */
    private val runs = (Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish" || realPhone) &&
        InstrumentationRegistry.getArguments().getString("everydayField") != null

    /**
     * On a real phone Google's fused location holds where the phone really is, and the app reads its last position
     * (LocationRepository.qiblaFix), so it is given the test place too.
     */
    private val providerNames = if (realPhone) listOf("gps", "network", "fused") else listOf("gps", "network")

    @Before
    fun providers() {
        assumeTrue("emulator only, run by tools/qibla-motion-check.sh PARTS=everyday (it sets mock locations), or -e realPhone true", runs)
        DeviceSupport.shell("appops set 2000 android:mock_location allow")
        for (p in providerNames) {
            val said = DeviceSupport.shell("cmd location providers add-test-provider $p") +
                DeviceSupport.shell("cmd location providers set-test-provider-enabled $p true")
            // A refused provider would keep answering with where the phone really is (review, 31 Dec 2026).
            if (realPhone) assertTrue("the phone refused the $p test provider: $said", said.isBlank())
        }
        putRotationBack = DeviceSupport.holdUpright()
    }

    @After
    fun putBack() {
        if (!runs) return
        feeding = false
        feeder?.join(5_000)
        try {
            if (!realPhone) DeviceSupport.shell("appops set ${instrumentation.targetContext.packageName} android:mock_location default")
            feeder?.join(3_000)
            if (::scenario.isInitialized) scenario.close()
            putRotationBack()
        } finally {
            // The device's own location again, whatever failed above: on a real phone every app reads these providers, and
            // on the emulator later tests (QiblaSensorDeviceTest) would read a test place.
            for (p in providerNames + "fused") DeviceSupport.shell("cmd location providers remove-test-provider $p")
            // As a phone has it unless a developer allowed mock locations to the shell (Ali's S23: default, deny).
            if (realPhone) DeviceSupport.shell("appops set 2000 android:mock_location default")
        }
    }

    /** A reading a second from each provider, as a GPS gives them, for as long as the test runs. */
    private fun feed(at: Coordinates, gpsM: Double, networkM: Double, networkAt: Coordinates = at) {
        networkHere = networkAt
        here = doubleArrayOf(at.latitude, at.longitude, gpsM, networkM)
        if (feeder != null) return
        feeder = thread(isDaemon = true) {
            var turn = 0
            var given: List<Double>? = null
            while (feeding) {
                if (paused) {
                    Thread.sleep(200)
                    continue
                }
                val (feedLat, feedLon, fixedGps, net) = here.toList()
                val moving = drivesFrom?.invoke() // where the car is at this very moment
                val lat = moving?.latitude ?: feedLat
                val lon = moving?.longitude ?: feedLon
                if (gpsClaims !== given) turn = 0 // each list from its start
                given = gpsClaims
                val gps = given?.let { it[turn++ % it.size] } ?: fixedGps
                val networkHere = networkHere
                // No GPS accuracy given: no GPS reading, as indoors.
                if (lateMs > 0 && !gps.isNaN()) {
                    gpsWithSpeed(lat, lon, gps, 0f)
                } else if (moving != null) {
                    gpsWithSpeed(lat, lon, gps, driveSpeed())
                } else if (!gps.isNaN()) {
                    DeviceSupport.shell("cmd location providers set-test-provider-location gps --location $lat,$lon --accuracy $gps")
                    gpsFedAt = SystemClock.elapsedRealtime()
                }
                // No network accuracy given: no network reading, so a request for one waits.
                if (!net.isNaN()) DeviceSupport.shell("cmd location providers set-test-provider-location network --location ${networkHere.latitude},${networkHere.longitude} --accuracy $net")
                // Fused follows [at], not networkAt, so on a real phone the ride test's old hotel comes from network alone.
                if ((realPhone || feedsFused) && !(gps.isNaN() && net.isNaN())) {
                    DeviceSupport.shell("cmd location providers set-test-provider-location fused --location $lat,$lon --accuracy ${listOf(gps, net).filterNot { it.isNaN() }.min()}")
                }
                Thread.sleep(pausesMs[pause++ % pausesMs.size])
            }
        }
        Thread.sleep(3_000) // Android has a last known position from both before the app asks
    }

    /** A GPS reading with a speed, which the shell's command cannot give (drive allows this app to, and takes it back). */
    private fun gpsWithSpeed(lat: Double, lon: Double, claimM: Double, speedMps: Float) {
        instrumentation.targetContext.getSystemService(android.location.LocationManager::class.java).setTestProviderLocation(
            "gps",
            android.location.Location("gps").apply {
                latitude = lat; longitude = lon; accuracy = claimM.toFloat(); speed = speedMps
                time = System.currentTimeMillis(); elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos() - lateMs * 1_000_000L
            },
        )
    }

    private fun report(message: String) {
        instrumentation.sendStatus(2, Bundle().apply { putString("stream", "\neveryday: $message\n") })
    }

    private lateinit var activity: MainActivity
    private lateinit var viewModel: SajdaViewModel

    /** Read from any thread: the state is a StateFlow. */
    private fun model(): SajdaViewModel = viewModel

    private fun text(id: Int, vararg args: Any) = instrumentation.targetContext.getString(id, *args)

    private fun waitUntil(what: String, millis: Long, done: () -> Boolean) {
        val end = SystemClock.elapsedRealtime() + millis
        while (!done()) {
            assertTrue("waited ${millis / 1000} s for $what", SystemClock.elapsedRealtime() < end)
            Thread.sleep(100)
        }
    }

    /**
     * Every Compose semantics node on screen, read in the app's own process on its main thread: a few milliseconds, where
     * walking the accessibility tree took about a second a time while the dial was turning (first run, 30 Dec 2026). Queued
     * behind the app's own work, not after it falls idle (ActivityScenario.onActivity waits for idle, which a dial redrawn
     * with every compass reading seldom is): a main thread that really stops still shows here as a long gap.
     */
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
        nodes.flatMap { n ->
            n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
        }
    }

    /** Taps a tab by its label, as a finger would: the click of the node that carries it. */
    private fun tap(label: Int) = waitUntil("the ${text(label)} tab", 10_000) {
        onSemantics { nodes ->
            var tab = nodes.firstOrNull { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == text(label) } }
            while (tab != null && tab.config.getOrNull(SemanticsActions.OnClick) == null) tab = tab.parent
            tab?.config?.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true
        }
    }

    /** Started afresh: a new activity and view model, so nothing from an earlier opening is in memory. */
    private fun launchAt(place: Coordinates) {
        scenario = ActivityScenario.launch(MainActivity::class.java)
        scenario.onActivity {
            activity = it
            viewModel = ViewModelProvider(it)[SajdaViewModel::class.java]
        }
        waitUntil("the app to load", 15_000) { !model().state.value.loading }
        // The saved place follows the phone when the app comes to the front; the compass checks its field against it.
        waitUntil("the saved place to be ${place.latitude}, ${place.longitude}", 20_000) {
            val saved = model().state.value.settings.coordinates ?: return@waitUntil false
            val metres = FloatArray(1)
            android.location.Location.distanceBetween(saved.latitude, saved.longitude, place.latitude, place.longitude, metres)
            metres[0] < 5_000f // saved on a 2 km grid (LocationRepository.keptApproximate)
        }
    }

    // ---- reading the screen ----------------------------------------------------------------------------------------------

    /** Every text a notice on the Qibla screen can show (QiblaLocated), up to the first placeholder. */
    private val noticeWords by lazy {
        listOf(
            R.string.qibla_finding_fix, R.string.qibla_finding_fix_near, R.string.qibla_calibrate, R.string.qibla_fix_not_good,
            R.string.qibla_fix_not_good_near, R.string.qibla_fix_unavailable,
            // Added on the release branch the same day; by name, so this test builds on either side of that merge.
            instrumentation.targetContext.resources.getIdentifier("qibla_fix_not_allowed", "string", instrumentation.targetContext.packageName),
            R.string.qibla_need_precise, R.string.qibla_need_precise_near, R.string.qibla_near_title, R.string.qibla_near_why,
            R.string.qibla_haram_title, R.string.qibla_haram_why, R.string.qibla_at_haram, R.string.qibla_try_again,
            R.string.qibla_use_saved, R.string.qibla_use_precise, R.string.qibla_sensor_missing,
        // On a real phone the calibration notice is the right answer to its own magnet, not a notice about the test place.
        ).filter { it != 0 && !(realPhone && it == R.string.qibla_calibrate) }.map { instrumentation.targetContext.resources.getString(it).substringBefore('%').trim() }
    }

    private fun notices(on: List<String>) = on.filter { t -> noticeWords.any { it.isNotEmpty() && t.startsWith(it) } }

    private fun pattern(id: Int) = Regex(
        instrumentation.targetContext.resources.getString(id).split("%1\$d").joinToString("(\\d+)") { Regex.escape(it) },
    )
    private val facingNow by lazy { pattern(R.string.qibla_heading_now) }
    private val turnRight by lazy { pattern(R.string.qibla_turn_right) }
    private val turnLeft by lazy { pattern(R.string.qibla_turn_left) }

    /** The bearing the arrow points along, from the turn line and "Facing N°"; null when there is no arrow. */
    private fun arrowBearing(on: List<String>): Int? {
        val heading = on.firstNotNullOfOrNull { facingNow.matchEntire(it) }?.groupValues?.get(1)?.toInt() ?: return null
        val turn = on.firstNotNullOfOrNull { t ->
            turnRight.matchEntire(t)?.let { it.groupValues[1].toInt() }
                ?: turnLeft.matchEntire(t)?.let { -it.groupValues[1].toInt() }
                ?: if (t == text(R.string.qibla_facing)) 0 else null
        } ?: return null
        return Math.floorMod(heading + turn, 360)
    }

    private fun bearingFrom(place: Coordinates) = QiblaEngine.wholeDegrees(QiblaEngine.bearingToKaaba(place))

    private fun apart(a: Int, b: Int) = abs(Math.floorMod(a - b + 180, 360) - 180)

    /**
     * One reading of the screen, with what the view model held at that moment, to explain any wait. [pointsAlong]: the
     * bearing from the place the screen would point from, or null when it withholds the arrow (QiblaScreen: the same fix,
     * verdict and blocker), whatever the compass says.
     */
    private class Seen(val atMs: Long, val texts: List<String>, val haveFix: Boolean, val compass: String, val pointsAlong: Int?, val gpsAgeMs: Long, val fromOutside: Boolean)

    /** The arrow's bearing in [s]: the drawn one on the emulator, the place the screen would point from on a real phone. */
    private fun arrowAlong(s: Seen): Int? = if (realPhone) s.pointsAlong else arrowBearing(s.texts)

    /**
     * One reading of the screen and the view model, [t0] being when the watch began. On a real phone an arrow here is the
     * view model's decision, not the drawing: it does not prove the Qibla screen is composed, and it ages the reading at
     * this moment where the screen ages it at its last tick, up to a second earlier.
     */
    private fun look(t0: Long): Seen {
        val state = model().state.value
        val now = SystemClock.elapsedRealtime()
        val fix = QiblaRules.usable(state.qiblaFix, now)
        val blocker = QiblaRules.blocker(fix != null, state.qiblaUseSaved, state.qiblaFixStatus, state.qiblaSearchFailed)
        // The screen asks for a place first when it has none of its own (QiblaScreen: qibla == null or the default place).
        val along = (fix?.coordinates ?: state.settings.coordinates)
            ?.takeUnless { state.qiblaBearing == null || state.settings.usingDefaultLocation }
            ?.takeUnless { QiblaRules.withheld(blocker, QiblaGuidance.verdict(it, fix?.accuracyM, fix?.precise == true, state.precisePermission)) }
            ?.let(::bearingFrom)
        state.qiblaFix?.let(::noteStray)
        return Seen(now - t0, texts(), state.qiblaFix != null, state.compassAccuracy.name, along, now - gpsFedAt, fix != null && !QiblaRules.approximateCannotPoint(fix.coordinates))
    }

    /** On a real phone: readings in hand from outside the ring the fakes are in, with what each source held then. No place in it. */
    private val strays = mutableListOf<String>()

    private fun noteStray(fix: QiblaFix) {
        if (!realPhone || strays.size >= 3 || QiblaRules.approximateCannotPoint(fix.coordinates)) return
        val manager = instrumentation.targetContext.getSystemService(android.location.LocationManager::class.java)
        strays += "claims ${fix.accuracyM} m; " + (providerNames + "passive").joinToString { p ->
            val l = runCatching { manager.getLastKnownLocation(p) }.getOrNull()
            "$p: " + if (l == null) "nothing" else "${l.provider}, ${if (l.isFromMockProvider) "fake" else "REAL"}, ${if (l.elapsedRealtimeNanos / 1_000_000 == fix.atElapsedMs) "the one in hand" else "another"}"
        }
    }

    /** Opens the Qibla tab and reads the screen every 100 ms for [forMs], from the moment of the tap. */
    private fun openQiblaAndWatch(forMs: Long): List<Seen> {
        tap(R.string.nav_qibla)
        return openWatchFor(forMs)
    }

    /** When the first arrow along [bearing] (within 3°) was on screen, in ms after the tap; null if never. */
    private fun firstArrow(seen: List<Seen>, bearing: Int) =
        seen.firstOrNull { s -> arrowAlong(s)?.let { apart(it, bearing) <= 3 } == true }?.atMs

    /** When the view model first held a reading and the compass first reported each accuracy, for the report. */
    private fun timeline(seen: List<Seen>) =
        "reading in hand at ${seen.firstOrNull { it.haveFix }?.atMs ?: "never"} ms, compass " +
            seen.distinctBy { it.compass }.joinToString { "${it.compass} at ${it.atMs} ms" }

    /** Nothing said in the first 3 s: every sample before then without a notice. */
    private fun assertQuietFirst(seen: List<Seen>, where: String) {
        val early = seen.filter { it.atMs < 3_000 }
        val said = early.firstOrNull { notices(it.texts).isNotEmpty() }
        report("$where: ${early.size} readings of the screen in the first 3 s, ${if (said == null) "no notice" else "notice at ${said.atMs} ms: ${notices(said.texts)}"}")
        assertTrue("$where: said ${said?.let { notices(it.texts) }} at ${said?.atMs} ms", said == null)
        assertTrue("$where: the screen was read only ${early.size} times in 3 s", early.size >= 10)
    }

    // ---- the four checks -------------------------------------------------------------------------------------------------

    /** Approximate location only, as far from Makkah (the script revokes precise first): the arrow at once, twice. */
    @Test
    fun londonPointsAtOnce() {
        fieldSetFor("london")
        feed(london, 30.0, 30.0)
        launchAt(london)
        val first = openQiblaAndWatch(5_000)
        val at = firstArrow(first, bearingFrom(london))
        report("London, first opening after a fresh start: arrow at ${at ?: "never"} ms; ${timeline(first)}")
        assertQuietFirst(first, "London, first opening")
        assertTrue("London: an arrow within 3 s of opening, first at $at ms", at != null && at <= 3_000)

        tap(R.string.nav_times)
        Thread.sleep(10_000)
        val second = openQiblaAndWatch(5_000)
        val again = firstArrow(second, bearingFrom(london))
        report("London, second opening 10 s later: arrow at ${again ?: "never"} ms; ${timeline(second)}")
        assertQuietFirst(second, "London, second opening")
        assertTrue("London, second opening: an arrow within 3 s, first at $again ms", again != null && again <= 3_000)
    }

    /**
     * The Ajyad hotel, precise location allowed. The first opening points from a good reading. The second, after the first
     * reading has aged past use, gets readings of 15 m. Within 5 km of the Kaaba a reading keeps twice its claim even when it
     * agrees with the last trusted one (QiblaRules.amongTowers, review of fab53b0: 25 m readings, 50 m doubled, no longer
     * point here, where about 42 m is the limit), so the 15 m readings count as 30 m and must stay so.
     */
    @Test
    fun ajyadSecondOpeningPointsWithinThreeSeconds() {
        fieldSetFor("makkah")
        feed(ajyad, 8.0, 30.0)
        launchAt(ajyad)
        val first = openQiblaAndWatch(30_000)
        val at = firstArrow(first, bearingFrom(ajyad))
        report("Ajyad, first opening: arrow at ${at ?: "never"} ms; ${timeline(first)}")
        assertTrue("Ajyad, first opening: an arrow within 30 s", at != null)

        // Away for 30 s with no readings, as on a real phone where nothing keeps the GPS on: the reading in memory and the
        // phone's last known one have both aged past use (QiblaRules.aged: 2 m/s), so the second opening must ask anew.
        tap(R.string.nav_times)
        paused = true
        feed(ajyad, 15.0, 15.0)
        Thread.sleep(30_000)
        paused = false
        val second = openQiblaAndWatch(8_000)
        val again = firstArrow(second, bearingFrom(ajyad))
        val claim = model().state.value.qiblaFix?.accuracyM
        report("Ajyad, second opening 30 s later, readings of 15 m: arrow at ${again ?: "never"} ms, reading in hand claims $claim m; ${timeline(second)}")
        assertQuietFirst(second, "Ajyad, second opening")
        assertTrue("Ajyad, second opening: an arrow within 3 s, first at $again ms", again != null && again <= 3_000)
        assertEquals("within 5 km the 15 m reading keeps twice its claim, anchor or not", 30.0, claim!!, 0.5)
    }

    /**
     * Final review, 30 Dec 2026: near Makkah the reading is dropped when the screen closes, but Android's last known GPS
     * position still holds it. 3 km south of the Kaaba, closed for 40 s with no new readings (a taxi ride), the reopened
     * screen must not point from that cached reading: no arrow until a fresh one comes.
     */
    @Test
    fun nearMakkahAClosedScreenDoesNotPointFromTheCachedReading() {
        fieldSetFor("makkah")
        val south3km = Coordinates(QiblaEngine.KAABA.latitude - 3_000.0 / 111_320.0, QiblaEngine.KAABA.longitude)
        feed(south3km, 10.0, 30.0)
        launchAt(south3km)
        val first = openQiblaAndWatch(30_000)
        assertTrue("3 km: an arrow on the first opening", firstArrow(first, bearingFrom(south3km)) != null)
        // Paused before the close, so no reading lands after it (one in flight would be newer than the close, and rightly used).
        paused = true
        Thread.sleep(3_000)
        tap(R.string.nav_times)
        Thread.sleep(40_000)
        val again = openQiblaAndWatch(8_000)
        val arrow = again.firstOrNull { s -> arrowAlong(s) != null }
        report("3 km, reopened after 40 s closed with no new readings: ${if (arrow == null) "no arrow" else "an arrow at ${arrow.atMs} ms"}; ${timeline(again)}")
        paused = false
        assertTrue("an arrow from the cached, dropped reading at ${arrow?.atMs} ms: ${arrow?.texts}", arrow == null)
        // Not a hollow pass: with fresh readings again the arrow comes back, so the compass and the screen were ready.
        val fresh = openWatchFor(20_000)
        assertTrue("3 km: an arrow once fresh readings come again", firstArrow(fresh, bearingFrom(south3km)) != null)
    }

    /**
     * The same after the app was swiped away or killed (final review, 30 Dec 2026, QiblaRules: nothing near Makkah from
     * before the app's start): 3 km south of the Kaaba, the phone's cache holds a good reading taken before this start, and
     * nothing newer comes. A new activity and view model, as after a new process, must not point from it.
     */
    @Test
    fun nearMakkahANewStartDoesNotPointFromAReadingTakenBeforeIt() {
        fieldSetFor("makkah")
        val south3km = Coordinates(QiblaEngine.KAABA.latitude - 3_000.0 / 111_320.0, QiblaEngine.KAABA.longitude)
        feed(south3km, 10.0, 30.0)
        launchAt(south3km) // the saved place follows, so the second start need not wait for it
        scenario.close()
        paused = true
        Thread.sleep(3_000) // a feeder pass in flight lands first: on a real phone each of its shell commands takes a moment
        launchAt(south3km)
        val seen = openQiblaAndWatch(8_000)
        val arrow = seen.firstOrNull { s -> arrowAlong(s) != null }
        report("3 km, a new start with only a reading from before it: ${if (arrow == null) "no arrow" else "an arrow at ${arrow.atMs} ms"}; ${timeline(seen)}")
        paused = false
        assertTrue("an arrow from a reading taken before the start at ${arrow?.atMs} ms: ${arrow?.texts}", arrow == null)
        val fresh = openWatchFor(20_000)
        assertTrue("3 km: an arrow once fresh readings come", firstArrow(fresh, bearingFrom(south3km)) != null)
    }

    /**
     * Ali, 31 Dec 2026: the app already open with the Qibla screen closed, another app's GPS reading taken 40 s ago in a taxi,
     * then the Qibla screen opened, 3 km south of the Kaaba. The reading is newer than the app's start and than any drop,
     * so only the opening's own time can refuse it (SajdaViewModel.qiblaOpenedAt): no arrow until a fresh reading.
     */
    @Test
    fun nearMakkahAReadingFromBeforeTheOpeningIsNotUsed() {
        fieldSetFor("makkah")
        val south3km = Coordinates(QiblaEngine.KAABA.latitude - 3_000.0 / 111_320.0, QiblaEngine.KAABA.longitude)
        feed(south3km, 10.0, 30.0)
        launchAt(south3km) // open on Times; the readings keep coming, as another app's would
        Thread.sleep(3_000)
        paused = true
        Thread.sleep(40_000)
        val seen = openQiblaAndWatch(8_000)
        val arrow = seen.firstOrNull { s -> arrowAlong(s) != null }
        report("3 km, Qibla opened with only a reading from 40 s before the opening: ${if (arrow == null) "no arrow" else "an arrow at ${arrow.atMs} ms"}; ${timeline(seen)}")
        paused = false
        assertTrue("an arrow from a reading taken before the opening at ${arrow?.atMs} ms: ${arrow?.texts}", arrow == null)
        val fresh = openWatchFor(20_000)
        assertTrue("3 km: an arrow once fresh readings come", firstArrow(fresh, bearingFrom(south3km)) != null)
    }

    /**
     * Ali, 31 Dec 2026: "a steady arrow or the notice, never a flash". At the Ajyad hotel GPS claims of 10, 15 and 18 m
     * point and stay (a 3 s lead near Makkah, judged the same by the search and the screen, QiblaRules.usable and holds);
     * 25 m never points and the notice shows. A GPS reading every second, the screen read every 100 ms for 20 s each, and
     * the main thread must keep answering throughout.
     */
    @Test
    fun ajyadClaimsPointSteadilyOrGiveTheNotice() {
        fieldSetFor("makkah")
        for ((claim, points) in listOf(10.0 to true, 15.0 to true, 18.0 to true, 25.0 to false)) {
            feed(ajyad, claim, 60.0)
            launchAt(ajyad)
            val seen = openQiblaAndWatch(20_000)
            val worstGap = seen.zipWithNext { a, b -> b.atMs - a.atMs }.maxOrNull() ?: 0L
            val first = seen.indexOfFirst { arrowAlong(it) != null }
            val without = if (first < 0) emptyList() else seen.drop(first).filter { arrowAlong(it) == null }
            val breaks = without.size
            report("Ajyad, GPS claims of $claim m: arrow first at ${seen.getOrNull(first)?.atMs ?: "never"} ms, $breaks reads " +
                "without it after that, longest gap between reads $worstGap ms; ${timeline(seen)}")
            without.take(3).forEach { report("  without the arrow at ${it.atMs} ms, last GPS reading ${it.gpsAgeMs} ms old, the screen said ${it.texts}") }
            assertTrue("$claim m: the screen stopped answering for $worstGap ms", worstGap <= 700)
            if (points) {
                assertTrue("$claim m: an arrow within 5 s, first at ${seen.getOrNull(first)?.atMs} ms", first >= 0 && seen[first].atMs <= 5_000)
                assertEquals("$claim m: reads without the arrow after it showed (a flash)", 0, breaks)
            } else {
                assertTrue("$claim m: an arrow at ${seen.getOrNull(first)?.atMs} ms", first < 0)
                assertTrue("$claim m: the notice at the end: ${seen.last().texts}", notices(seen.last().texts).isNotEmpty())
            }
            tap(R.string.nav_times)
            scenario.close()
        }
    }

    /**
     * An arrow that shows near Makkah is kept while the GPS claims wobble and no network answers (2 Jan 2027, QiblaRules.carried):
     * before, a renewal refused by a fraction of a second left the search waiting for a network that could not help anyway.
     */
    @Test
    fun ajyadAWobblingClaimWithoutNetworkKeepsTheArrow() {
        fieldSetFor("makkah")
        for (claims in listOf(listOf(16.0, 18.0, 18.0, 18.0), listOf(17.0, 18.0, 18.0), listOf(17.0, 17.0, 21.0))) {
            gpsClaims = claims
            feed(ajyad, claims.first(), Double.NaN)
            launchAt(ajyad)
            val seen = openQiblaAndWatch(20_000)
            val first = seen.indexOfFirst { arrowAlong(it) != null }
            val without = if (first < 0) emptyList() else seen.drop(first).filter { arrowAlong(it) == null }
            report("Ajyad, GPS claims of $claims m in turn, no network: arrow first at ${seen.getOrNull(first)?.atMs ?: "never"} ms, " +
                "${without.size} reads without it after that; ${timeline(seen)}")
            without.take(3).forEach { report("  without the arrow at ${it.atMs} ms, last GPS reading ${it.gpsAgeMs} ms old, the screen said ${it.texts}") }
            assertTrue("$claims m: an arrow within 8 s", first >= 0 && seen[first].atMs <= 8_000)
            assertEquals("$claims m: reads without the arrow after it showed (a flash)", 0, without.size)
            tap(R.string.nav_times)
            scenario.close()
        }
    }

    /**
     * A real GPS does not speak like a clock: pauses of 0.4 to 2.5 s between readings (2 Jan 2027). At 10 and 15 m the arrow must
     * stay all the same. Not 18 m: 2.5 s without a reading, and how long handing it over takes, is more than 18 m can bridge (3.25 s).
     */
    @Test
    fun ajyadReadingsAtUnevenTimesKeepTheArrow() {
        fieldSetFor("makkah")
        pausesMs = listOf(400L, 2_500L, 1_000L, 400L, 1_800L)
        for (claim in listOf(10.0, 15.0)) {
            feed(ajyad, claim, Double.NaN)
            launchAt(ajyad)
            val seen = openQiblaAndWatch(25_000)
            val first = seen.indexOfFirst { arrowAlong(it) != null }
            val without = if (first < 0) emptyList() else seen.drop(first).filter { arrowAlong(it) == null }
            report("Ajyad, $claim m at uneven times, no network: arrow first at ${seen.getOrNull(first)?.atMs ?: "never"} ms, ${without.size} reads without it after that")
            without.take(3).forEach { report("  without the arrow at ${it.atMs} ms, last GPS reading ${it.gpsAgeMs} ms old, the screen said ${it.texts}") }
            assertTrue("$claim m: an arrow within 8 s", first >= 0 && seen[first].atMs <= 8_000)
            assertEquals("$claim m: reads without the arrow after it showed (a flash)", 0, without.size)
            tap(R.string.nav_times)
            scenario.close()
        }
    }

    /**
     * A move near Makkah with the screen open (2 Jan 2027, QiblaRules.arrowAfter), three times each. Accuracy wins over
     * steadiness (Ali): the first GPS reading from elsewhere takes the old arrow away, be it a stray, a real move, or one reading and then
     * silence. After a stray the right arrow is back with the next readings, and no arrow ever points from the stray's place.
     */
    @Test
    fun nearMakkahTheFirstReadingFromElsewhereEndsTheOldArrow() {
        fieldSetFor("makkah")
        val beyond = Coordinates(21.4100, 39.8840) // Aziziyah, 6 km from the Kaaba, as the script's move part
        feed(ajyad, 10.0, Double.NaN)
        launchAt(ajyad)
        tap(R.string.nav_qibla)
        val old = bearingFrom(ajyad)
        fun oldArrow() = arrowAlong(look(SystemClock.elapsedRealtime()))?.let { apart(it, old) <= 3 } == true
        fun gps(at: Coordinates) = DeviceSupport.shell("cmd location providers set-test-provider-location gps --location ${at.latitude},${at.longitude} --accuracy 10.0")
        fun goneAfter(): Long {
            val t0 = SystemClock.elapsedRealtime()
            while (oldArrow()) {
                assertTrue("the old arrow was still there 6 s after the move", SystemClock.elapsedRealtime() - t0 < 6_000)
                Thread.sleep(50)
            }
            return SystemClock.elapsedRealtime() - t0
        }
        for (round in 1..3) {
            waitUntil("the arrow from Ajyad, round $round", 20_000) { oldArrow() }
            Thread.sleep(3_000)
            // On a second of its own, and quiet for a second after: Android leaves out a reading that comes less than about a
            // second after the last, so one squeezed in between two others was never handed over and proved nothing (2 Jan 2027).
            paused = true
            Thread.sleep(1_500)
            gps(beyond)
            val t0 = SystemClock.elapsedRealtime()
            val stray = goneAfter()
            Thread.sleep(1_000)
            paused = false
            var fromTheStray = 0
            var backMs = -1L
            while (SystemClock.elapsedRealtime() - t0 < 5_000) {
                val arrow = arrowAlong(look(SystemClock.elapsedRealtime()))
                if (arrow != null && apart(arrow, bearingFrom(beyond)) <= 3) fromTheStray++
                if (backMs < 0 && arrow != null && apart(arrow, old) <= 3) backMs = SystemClock.elapsedRealtime() - t0
                Thread.sleep(50)
            }
            here = doubleArrayOf(beyond.latitude, beyond.longitude, 10.0, Double.NaN)
            val moved = goneAfter()
            waitUntil("the arrow from the new place, round $round", 15_000) { arrowAlong(look(SystemClock.elapsedRealtime()))?.let { apart(it, bearingFrom(beyond)) <= 3 } == true }
            here = doubleArrayOf(ajyad.latitude, ajyad.longitude, 10.0, Double.NaN)
            waitUntil("the arrow from Ajyad again, round $round", 15_000) { oldArrow() }
            Thread.sleep(3_000)
            paused = true
            Thread.sleep(1_500)
            gps(beyond)
            val silent = goneAfter()
            paused = false
            report("Move near Makkah, round $round: a stray reading, arrow gone after $stray ms and back at $backMs ms; a real move, old arrow gone after $moved ms; " +
                "one reading and then silence, gone after $silent ms")
            assertTrue("a stray reading: $stray ms", stray <= 1_000)
            assertEquals("arrows pointing from the stray's place", 0, fromTheStray)
            assertTrue("the right arrow back after the stray: $backMs ms", backMs in 0..4_000)
            assertTrue("a real move: $moved ms", moved <= 2_200) // up to a second until the next reading
            assertTrue("one reading and then silence: $silent ms", silent <= 1_000)
            here = doubleArrayOf(ajyad.latitude, ajyad.longitude, 10.0, Double.NaN)
        }
        // The GPS switched off with the arrow showing: the network still shows a real move.
        waitUntil("the arrow from Ajyad, before the GPS goes off", 15_000) { oldArrow() }
        Thread.sleep(3_000)
        here = doubleArrayOf(beyond.latitude, beyond.longitude, Double.NaN, 20.0)
        networkHere = beyond
        DeviceSupport.shell("cmd location providers set-test-provider-enabled gps false")
        try {
            val gone = goneAfter()
            report("GPS switched off and a move only the network sees: old arrow gone after $gone ms")
        } finally {
            DeviceSupport.shell("cmd location providers set-test-provider-enabled gps true")
        }
    }

    /**
     * The first opening at the Ajyad hotel, nothing in memory, no network, claims that wobble between 16 and 18 m and readings handed over a
     * little late (2 Jan 2027): an 18 m one is then too late to draw from, and the better one between has only that to vouch for it.
     */
    @Test
    fun ajyadAFirstVisitWithLateReadingsStillGetsItsArrow() {
        fieldSetFor("makkah")
        assumeTrue("emulator only: it allows the app itself to set positions", !realPhone)
        DeviceSupport.shell("appops set ${instrumentation.targetContext.packageName} android:mock_location allow")
        val said = mutableListOf<String>()
        for (claims in listOf(listOf(17.0, 18.0, 18.0), listOf(16.0, 18.0, 18.0, 18.0))) for (late in listOf(100L, 300L, 600L)) {
            gpsClaims = claims
            lateMs = late
            feed(ajyad, 18.0, 30.0) // the network only for the saved place
            launchAt(ajyad)
            here = doubleArrayOf(ajyad.latitude, ajyad.longitude, 18.0, Double.NaN)
            val seen = openQiblaAndWatch(20_000)
            val first = seen.indexOfFirst { arrowAlong(it) != null }
            val without = if (first < 0) 0 else seen.drop(first).count { arrowAlong(it) == null }
            report("First visit, GPS claims of $claims m, $late ms late: arrow first at ${seen.getOrNull(first)?.atMs ?: "never"} ms, $without of ${seen.size} reads without it after that")
            if (first < 0 || seen[first].atMs > 8_000 || without > 0) said += "$claims, $late ms late: first at ${seen.getOrNull(first)?.atMs}, $without without it"
            tap(R.string.nav_times)
            scenario.close()
        }
        assertTrue("$said", said.isEmpty())
    }

    /**
     * In a car near Makkah two readings in a row lie further apart than they claim, and some never come. An arrow all the same, as in
     * 1.8.3 (the first forms of the rules of 2 Jan 2027 left it for 2 to 56% of the time), and none wrong: close to the Kaaba, out across
     * the 3 km line where those rules end (QiblaRules.closeIn), and on the motorway. The GPS gives its speed, as a phone's does (QiblaRules.movedOn).
     */
    @Test
    fun inACarNearMakkahTheArrowStaysAndIsRight() {
        val missing = listOf(1_000L, 1_000L, 1_000L, 2_000L) // one in five
        for (measured in listOf(
            drive("40 km/h, one in five missing", ajyad, 11.0, gaps = missing),
            drive("60 km/h, claims of 3 m", ajyad, 16.7, 3.0),
            drive("80 km/h, one in five missing", ajyad, 22.0, gaps = missing),
            drive("120 km/h", ajyad, 33.0),
            drive("40 km/h out across the 3 km line, one in five missing", south(2.85), 11.0, gaps = missing),
            drive("80 km/h out across the 3 km line, one in five missing", south(2.7), 22.0, gaps = missing),
            drive("40 km/h in across the 3 km line, one in five missing", south(3.15), -11.0, gaps = missing),
            drive("100 km/h, 20 km out", south(20.0), 28.0),
        )) {
            val (said, share, worst) = measured
            assertTrue(said, share >= 0.9)
            assertTrue(said, worst <= 6) // 5 by the rule, and a degree for reading the dial
        }
    }

    private fun south(km: Double) = Coordinates(QiblaEngine.KAABA.latitude - km / 111.195, QiblaEngine.KAABA.longitude)

    /** 30 s in a car from [start], south east (a [speed] under 0: back, north west): the share of reads with an arrow, and the most one was off. */
    private fun drive(where: String, start: Coordinates, speed: Double, claim: Double = 4.0, gaps: List<Long> = listOf(1_000L)): Triple<String, Double, Int> {
        fieldSetFor("makkah")
        assumeTrue("emulator only: it allows the app itself to set positions", !realPhone)
        DeviceSupport.shell("appops set ${instrumentation.targetContext.packageName} android:mock_location allow")
        feed(start, claim, 30.0) // the network too, for the saved place to follow; none during the drive
        Thread.sleep(3_000) // feed waits only the first time; without this the app could open on the last drive's end (2 Jan 2027, 2 runs of 5)
        launchAt(start)
        here = doubleArrayOf(start.latitude, start.longitude, claim, Double.NaN)
        tap(R.string.nav_qibla)
        waitUntil("an arrow before driving off, $where", 15_000) { arrowAlong(look(SystemClock.elapsedRealtime())) != null }
        pausesMs = gaps
        val t0 = SystemClock.elapsedRealtime()
        // East as well as away, so that an old arrow would show as a wrong one.
        // Picks up speed as a car does, 3 m/s in each second.
        val top = kotlin.math.abs(speed)
        fun speedNow() = minOf(top, 3.0 * (SystemClock.elapsedRealtime() - t0) / 1000.0)
        fun driven() = ((SystemClock.elapsedRealtime() - t0) / 1000.0).let { s -> if (s < top / 3) 1.5 * s * s else top * s - top * top / 6 }
        fun now(): Coordinates = (driven() * (if (speed < 0) -1 else 1) * 0.7071).let {
            Coordinates(start.latitude - it / 111_195.0, start.longitude + it / 103_600.0)
        }
        driveSpeed = { speedNow().toFloat() }
        drivesFrom = { now() }
        var reads = 0
        var arrows = 0
        var worst = 0
        var away = 0
        var longest = 0L
        var goneAt = 0L
        while (SystemClock.elapsedRealtime() - t0 < 30_000) {
            reads++
            val at = SystemClock.elapsedRealtime()
            val arrow = arrowAlong(look(at))
            if (arrow != null) {
                arrows++
                worst = maxOf(worst, apart(arrow, bearingFrom(now())))
                goneAt = 0L
            } else {
                if (goneAt == 0L) { goneAt = at; away++ }
                longest = maxOf(longest, SystemClock.elapsedRealtime() - goneAt)
            }
            Thread.sleep(100)
        }
        drivesFrom = null
        pausesMs = listOf(1_000L)
        val said = "In a car, $where, 30 s: an arrow in $arrows of $reads reads (${arrows * 100 / reads}%), away $away times, longest $longest ms, at most $worst degrees off"
        report(said)
        tap(R.string.nav_times)
        scenario.close()
        return Triple(said, arrows.toDouble() / reads, worst)
    }

    /** This app's own GPS requests as Android lists them, the ones Android calls inactive (app in the background) included. */
    private fun gpsRequests(): Int = DeviceSupport.shell("dumpsys location").lines()
        .dropWhile { it.trim() != "gps provider [mock]:" && it.trim() != "gps provider:" }.drop(1)
        .takeWhile { !it.trim().startsWith("last location=") } // the history of old requests comes further down
        .count { "/${instrumentation.targetContext.packageName}" in it && "Request[" in it }

    /**
     * Near Makkah the GPS is listened to for as long as the Qibla screen is open (2 Jan 2027), and not a moment longer: another
     * tab, the home screen and a dark screen end it, three times over, and in London it never starts.
     */
    @Test
    fun theGpsIsListenedToOnlyWhileTheQiblaIsOpenNearMakkah() {
        fieldSetFor("makkah")
        val app = instrumentation.targetContext.packageName
        fun toFront() = DeviceSupport.shell("am start -W -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n $app/com.sajdatime.app.MainActivity")
        fun steadyArrow(where: String) {
            waitUntil("an arrow, $where", 15_000) { arrowAlong(look(SystemClock.elapsedRealtime())) != null }
            waitUntil("only the steady listening, $where", 5_000) { gpsRequests() == 1 }
            repeat(5) { assertEquals("$where: GPS requests while the arrow shows", 1, gpsRequests()) }
        }
        feed(ajyad, 15.0, 60.0)
        launchAt(ajyad)
        assertEquals("on Times, before the Qibla was opened", 0, gpsRequests())
        for (round in 1..3) {
            tap(R.string.nav_qibla)
            steadyArrow("round $round")
            tap(R.string.nav_times)
            waitUntil("no GPS request on Times, round $round", 2_000) { gpsRequests() == 0 }
            tap(R.string.nav_qibla)
            steadyArrow("round $round, back on Qibla")
            DeviceSupport.shell("input keyevent KEYCODE_HOME")
            waitUntil("no GPS request from the home screen, round $round", 5_000) { gpsRequests() == 0 }
            toFront()
            steadyArrow("round $round, back from the home screen")
            DeviceSupport.shell("input keyevent KEYCODE_SLEEP")
            try {
                waitUntil("no GPS request with the screen off, round $round", 5_000) { gpsRequests() == 0 }
                Thread.sleep(3_000)
                assertEquals("still none", 0, gpsRequests())
            } finally {
                DeviceSupport.shell("input keyevent KEYCODE_WAKEUP")
                DeviceSupport.shell("wm dismiss-keyguard")
            }
            steadyArrow("round $round, screen on again")
            // Closed while a search and the steady listening are both alive: claims too rough to point.
            feed(ajyad, 40.0, 60.0)
            waitUntil("a search beside the listening, round $round", 30_000) { gpsRequests() == 2 }
            tap(R.string.nav_times)
            waitUntil("no GPS request after closing in a search, round $round", 2_000) { gpsRequests() == 0 }
            feed(ajyad, 15.0, 60.0)
            Thread.sleep(2_000)
            report("GPS round $round: one request with the arrow, two in a search, none on Times, at home, with the screen off, or after closing in a search")
        }
        scenario.close()
        feed(london, 30.0, 30.0)
        Thread.sleep(3_000)
        launchAt(london)
        tap(R.string.nav_qibla)
        val until = SystemClock.elapsedRealtime() + 15_000
        var asked = 0
        while (SystemClock.elapsedRealtime() < until) {
            asked = maxOf(asked, gpsRequests())
            Thread.sleep(200)
        }
        report("London, 15 s with the Qibla open: at most $asked GPS requests")
        assertEquals("London: no GPS", 0, asked)
    }

    /**
     * Madinah, then Makkah. A phone cannot cover the 340 km in seconds, and the rule ages a kept reading at airliner speed
     * (250 m/s after a minute), so the jump here is given the time it takes the Madinah reading to age past use (about two
     * minutes there; a train takes two and a half hours). Every arrow after the jump must point from Makkah, never from Madinah.
     * First, for the record only: what an instant jump (impossible on a real phone) shows while the screen stays open.
     */
    @Test
    fun madinahToMakkahShowsNoArrowUntilAFreshReading() {
        fieldSetFor("makkah")
        feed(madinah, 8.0, 30.0)
        launchAt(madinah)
        val fromMadinah = bearingFrom(madinah)
        val fromAjyad = bearingFrom(ajyad)
        val start = openQiblaAndWatch(15_000)
        assertTrue("Madinah: an arrow from Madinah within 15 s", firstArrow(start, fromMadinah) != null)

        feed(ajyad, 8.0, 30.0)
        val t0 = SystemClock.elapsedRealtime()
        var stillMadinah = 0L
        while (SystemClock.elapsedRealtime() - t0 < 15_000) {
            if (arrowAlong(look(t0))?.let { apart(it, fromMadinah) <= 3 } == true) stillMadinah = SystemClock.elapsedRealtime() - t0
            Thread.sleep(200)
        }
        report("INFO, an instant jump with the screen open (not possible on a phone): the Madinah arrow was still shown " +
            "${stillMadinah / 1000.0} s after it, by design (Madinah is beyond QiblaRules.MOVE_CHECK_RADIUS_M, so nothing more is read while the reading in hand holds; it is renewed " +
            "8 s before its age stops it, about 2 minutes after it was taken)")

        tap(R.string.nav_times)
        Thread.sleep(130_000)
        val after = openQiblaAndWatch(10_000)
        val wrong = after.firstOrNull { s -> arrowAlong(s)?.let { apart(it, fromAjyad) > 3 } == true }
        val right = firstArrow(after, fromAjyad)
        report("Madinah to Makkah, reopened after 130 s: arrow from Makkah at ${right ?: "never"} ms; " +
            "arrows from anywhere else: ${if (wrong == null) "none" else "at ${wrong.atMs} ms, along ${arrowAlong(wrong)}°"}")
        assertTrue("an arrow not from Makkah at ${wrong?.atMs} ms: ${wrong?.texts}", wrong == null)
        assertTrue("an arrow from Makkah after the fresh reading", right != null)
        assertQuietFirst(after, "Makkah after the jump")
    }

    /**
     * A search that has to run: the Ajyad hotel with readings too rough to point from (150 m GPS, 300 m network). For the
     * first 3 s nothing is said and nothing points; then only that it is getting a more exact position.
     */
    @Test
    fun nothingIsSaidInTheFirstThreeSeconds() {
        fieldSetFor("makkah")
        feed(ajyad, 150.0, 300.0)
        launchAt(ajyad)
        val seen = openQiblaAndWatch(8_000)
        assertQuietFirst(seen, "Ajyad, rough readings")
        assertTrue("no arrow from a rough reading", seen.none { arrowAlong(it) != null })
        val finding = text(R.string.qibla_finding_fix_near)
        val said = seen.firstOrNull { finding in it.texts }?.atMs
        report("Ajyad, rough readings: '$finding' first at ${said ?: "never"} ms")
        assertTrue("then it says it is getting a more exact position, by 6 s (first at $said ms)", said != null && said <= 6_000)
    }

    /**
     * The review of 30 Dec 2026 found the renewal loop could spin on the main thread for up to 8 s, every cycle near Makkah:
     * judged at now, the phone's cached copy of the reading in hand ended each search at once. Here the Ajyad hotel with the
     * screen open and then 20 s with no new readings, as indoors: the screen must keep answering (read at least every
     * 0.7 s, where the freeze gave gaps of seconds), and point again once readings come back.
     */
    @Test
    fun theScreenKeepsAnsweringWhileTheReadingIsRenewed() {
        fieldSetFor("makkah")
        feed(ajyad, 10.0, 30.0)
        launchAt(ajyad)
        val first = openQiblaAndWatch(30_000)
        assertTrue("Ajyad: an arrow within 30 s", firstArrow(first, bearingFrom(ajyad)) != null)

        paused = true
        val t0 = SystemClock.elapsedRealtime()
        var last = t0
        var worstGap = 0L
        var reads = 0
        var arrowUntil = 0L
        while (SystemClock.elapsedRealtime() - t0 < 20_000) {
            val seen = look(t0)
            val now = SystemClock.elapsedRealtime()
            worstGap = maxOf(worstGap, now - last)
            last = now
            reads++
            if (arrowAlong(seen) != null) arrowUntil = now - t0
            Thread.sleep(100)
        }
        paused = false
        val back = openWatchFor(10_000).let { seen -> seen.firstOrNull { arrowAlong(it) != null }?.atMs }
        report("Ajyad, 20 s without readings, screen open: read $reads times, longest gap $worstGap ms; the arrow lasted " +
            "${arrowUntil / 1000.0} s of it; once readings came back, an arrow at ${back ?: "never"} ms")
        assertTrue("the screen stopped answering for $worstGap ms", worstGap <= 700)
        // 10 m, counted 20: past the 5 degree line 11.2 s after the last reading. Listening on must not keep an old arrow longer.
        assertTrue("the arrow lasted $arrowUntil ms without a reading", arrowUntil <= 13_000)
        assertTrue("an arrow once readings came back", back != null)
    }

    /**
     * Only GPS readings may lean on the last trusted one (second review, 30 Dec 2026): a network reading stamped now can
     * come from a Wi-Fi scan taken at the anchor's own spot. The Ajyad hotel's second opening with only network readings of
     * 25 m (as indoors, no GPS): alone each counted as 50 m in 1.8.3, too rough there, so no arrow. With the anchor applied to network
     * readings too, this pointed at once. Since 1.9.0 the 2 km count (QiblaRules.notGps) alone keeps the arrow away here, so the
     * anchor rule itself is held by QiblaRulesTest, only_a_reading_android_calls_gps_leans_on_the_last_trusted_one.
     */
    @Test
    fun aWifiReadingAloneDoesNotLeanOnTheLastTrustedOne() {
        fieldSetFor("makkah")
        feed(ajyad, 8.0, 30.0)
        launchAt(ajyad)
        assertTrue("Ajyad: an arrow within 30 s", firstArrow(openQiblaAndWatch(30_000), bearingFrom(ajyad)) != null)

        tap(R.string.nav_times)
        paused = true
        feed(ajyad, Double.NaN, 25.0)
        Thread.sleep(30_000)
        paused = false
        val second = openQiblaAndWatch(8_000)
        val arrow = second.firstOrNull { arrowAlong(it) != null }?.atMs
        report("Ajyad, second opening with network readings only: arrow at ${arrow ?: "never"} ms; ${timeline(second)}")
        assertQuietFirst(second, "Ajyad, network only")
        assertTrue("a network reading leaned on the anchor and pointed at $arrow ms", arrow == null)
    }

    /**
     * 1.9.0 (Ali, 31 Dec 2026): near Makkah a network reading speaks but never points, however good its claim, since it can
     * come from a Wi-Fi scan taken before a ride. A first opening at the Ajyad hotel with network readings of 5 m and no GPS:
     * no arrow, and words that need a reading in hand. Then the GPS answers, and the arrow comes. Watched for 40 s to cover
     * a second search (about 25 s). Checked both ways on 1 Jan 2027: with lone in place of notGps it fails, an arrow at
     * 967 ms; with notGps it passes.
     */
    @Test
    fun nearMakkahNetworkReadingsAloneSpeakButNeverPoint() {
        fieldSetFor("makkah")
        // One GPS reading here first, well before the opening (which refuses it near Makkah): otherwise Android still holds
        // the emulator's own GPS place, London, and an arrow from there would say nothing about the rule (review, 1 Jan 2027).
        // Fused too (1 Jan 2027): Android's own name for it must not count as the GPS either. From Android 12.
        if (!realPhone && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            DeviceSupport.shell("cmd location providers add-test-provider fused")
            DeviceSupport.shell("cmd location providers set-test-provider-enabled fused true")
            feedsFused = true
        }
        feed(ajyad, 8.0, 5.0)
        Thread.sleep(3_000)
        feed(ajyad, Double.NaN, 5.0)
        launchAt(ajyad)
        Thread.sleep(4_000)
        val seen = openQiblaAndWatch(40_000)
        val first = seen.firstOrNull { arrowAlong(it) != null }
        val arrow = first?.let { "${it.atMs} ms along ${arrowAlong(it)}° (from the hotel it is ${bearingFrom(ajyad)}°)" }
        report("Ajyad, first opening with network readings only: arrow at ${arrow ?: "never"}; ${timeline(seen)}")
        // The Samsung, 2 Jan 2027: once an arrow along the phone's real place, by a real reading among the fakes. Right for the
        // app (the rule is for readings near Makkah), but it proves nothing, so it still fails, and says which it was.
        assertTrue(
            if (first?.fromOutside != true) "a network reading pointed at $arrow" else "disturbed, not the rule: pointed at $arrow from a position outside the ring, which no fake was ($strays). Run it again",
            arrow == null,
        )
        assertTrue("never said it is getting a more exact position", seen.any { text(R.string.qibla_finding_fix_near) in it.texts })

        feed(ajyad, 8.0, 5.0)
        assertTrue("an arrow once the GPS answered", firstArrow(openWatchFor(20_000), bearingFrom(ajyad)) != null)
    }

    /**
     * 1.9.0, the ride the rule is for: now at the Ajyad hotel, but Wi-Fi still answers, stamped now, from a scan taken at the
     * old hotel 3 km south (Android throttles scans). No GPS for 15 s, as indoors, then the GPS answers at Ajyad while Wi-Fi
     * goes on naming the old place. Never an arrow along the old hotel's bearing, at any moment; the arrow along Ajyad's
     * comes with the GPS. With lone in place of notGps it must fail with the old hotel's arrow.
     */
    @Test
    fun nearMakkahAfterARideWifiStillAtTheOldHotelNeverPointsItsWay() {
        fieldSetFor("makkah")
        val oldHotel = Coordinates(QiblaEngine.KAABA.latitude - 3_000.0 / 111_320.0, QiblaEngine.KAABA.longitude)
        feed(ajyad, 8.0, 5.0) // replaces the emulator's own GPS place, as above
        Thread.sleep(3_000)
        feed(ajyad, Double.NaN, 5.0, networkAt = oldHotel)
        launchAt(ajyad)
        Thread.sleep(4_000)
        val indoors = openQiblaAndWatch(15_000)
        feed(ajyad, 8.0, 5.0, networkAt = oldHotel)
        val outside = openWatchFor(25_000)
        val old = bearingFrom(oldHotel)
        val wrong = (indoors + outside).mapNotNull(::arrowAlong).filter { apart(it, bearingFrom(ajyad)) > 3 }.distinct()
        val early = indoors.mapNotNull(::arrowAlong).distinct()
        val right = firstArrow(outside, bearingFrom(ajyad))
        report("After a ride: with Wi-Fi only, arrows along ${early.ifEmpty { "none" }}; arrow along Ajyad's ${bearingFrom(ajyad)}° ${right ?: "never"} ms after the GPS answered; any other bearing ${wrong.ifEmpty { "none" }} (the old hotel's is $old°)")
        assertTrue("pointed along $wrong, the old hotel's is $old°", wrong.isEmpty())
        assertTrue("a network reading pointed along $early", early.isEmpty())
        assertTrue("no arrow after the GPS answered", right != null)
    }

    /** Reads the screen every 100 ms for [forMs] without tapping anything. */
    private fun openWatchFor(forMs: Long): List<Seen> {
        val t0 = SystemClock.elapsedRealtime()
        val seen = mutableListOf<Seen>()
        while (SystemClock.elapsedRealtime() - t0 < forMs) {
            seen += look(t0)
            Thread.sleep(100)
        }
        return seen
    }
}
