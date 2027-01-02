package com.sajdatime.app

import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.qibla.QiblaRules
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaEngine
import com.sajdatime.core.QiblaGuidance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/** The GPS recorder of the sideload test copy: that it stays there, and its recordings replayed (HANDOVER §11, 2 Jan 2027). */
class GpsRecorderTest {

    @Test
    fun the_recorder_is_in_the_sideload_copy_only_and_never_writes_a_position() {
        val src = File("src")
        val mentions = src.walk().filter { it.isFile && it.extension in setOf("kt", "xml") }
            .filter { "GpsRecorder" in it.readText() || "SajdaGps" in it.readText() }
            .map { it.relativeTo(src).path.substringBefore('/') }.toSet()
        assertEquals(setOf("sideload", "test"), mentions)
        val code = File(src, "sideload/java/com/sajdatime/app/GpsRecorderActivity.kt").readText()
        for (never in listOf("latitude", "longitude", "altitude", "bearing", "File", "openFile", "SharedPreferences", "http", "UsageCounts", "\$location", "toString"))
            assertFalse("the recorder mentions $never", never in code.replace("no file", ""))
        val gradle = File("build.gradle.kts").readText()
        assertEquals("another build takes the sideload folder in", 1, gradle.split("src/sideload").size - 1) // the test input line alone
    }

    /** [x] and [y]: metres from the first reading, x square to the Kaaba's direction. */
    private class Reading(val takenMs: Long, val comesMs: Long, val claimM: Double, val x: Double, val y: Double = 0.0, val speed: Double = 0.0)

    private class Result {
        var steps = 0; var ranOut = 0; var disagreed = 0; var away = 0; var longest = 0; var wrong = 0; var keptMs = 0L
        fun line() = "arrow ${steps / 20.0} s, WRONG ${wrong / 20.0} s, away ${ranOut + disagreed} times ($ranOut by running out, $disagreed by a reading that disagrees), " +
            "${away / 20.0} s in all, longest ${longest / 20.0} s; an arrow kept after an unanswered disagreeing reading: up to $keptMs ms"
    }

    private val hotel = Coordinates(21.4155, 39.8320) // Ajyad, as in QiblaRulesTest

    /** At the hotel, [x] metres square to the Kaaba's direction (where a distance turns the arrow most) and [y] towards it. */
    private fun place(x: Double, y: Double): Coordinates {
        val k = cos(Math.toRadians(hotel.latitude)) * 111_320.0
        val north = (QiblaEngine.KAABA.latitude - hotel.latitude) * 111_320.0
        val east = (QiblaEngine.KAABA.longitude - hotel.longitude) * k
        val d = hypot(north, east)
        return Coordinates(hotel.latitude + (x * east + y * north) / d / 111_320.0, hotel.longitude + (y * east - x * north) / d / k)
    }

    private fun shows(f: QiblaFix, now: Long) = QiblaRules.usable(f, now)?.let {
        QiblaGuidance.verdict(it.coordinates, it.accuracyM, f.precise, f.precise)
    } == QiblaGuidance.Verdict.SHOW

    /**
     * The recording as if it had been made at the hotel, in 50 ms steps. [fix]: as in 1.9.0. Otherwise as in 1.8.3, in short: one reading looked at
     * every 2 s, and each renewal a new search. A model, not the app's loop. Left out on both sides: the network, Android's cache, the
     * 250 ms the loop may be late, and the time the GPS takes to start again (1.8.3 pays that at each renewal, so its running out is
     * flattered). An arrow starts as in the app: where the last one was by one reading, elsewhere by two in a row that fit together (on both sides as in the code now); in 1.8.3 also from the very reading that ended the last one. [still]: where the phone lay, if it did, to count an arrow over 5 degrees wrong.
     */
    private fun replay(readings: List<Reading>, fix: Boolean, still: Coordinates?, into: Result = Result()): Result {
        val start = readings.first().comesMs
        val end = readings.last().comesMs + 1_000L
        val right = still?.let { QiblaEngine.bearingToKaaba(it) }
        var held: QiblaFix? = null
        var floor = 0L
        var anchor: QiblaFix? = null
        var endedBy: QiblaFix? = null
        var settler: QiblaRules.Settler? = null
        var lastLook = start - 2_000L
        var disagreedAt = -1L
        var begun = false
        var run = 0
        var next = 0
        var now = start
        while (now <= end) {
            var byReading = false
            val before = held
            held = held?.takeIf { shows(it, now) }
            while (next < readings.size && readings[next].comesMs <= now) {
                val r = readings[next++]
                val raw = QiblaFix(place(r.x, r.y), r.claimM, true, r.takenMs, speedMps = if (fix) r.speed else 0.0) // the rule before knows no speed
                val showing = held
                if (showing != null) {
                    // A newer reading that agrees again answers the doubt: that one was a stray, and nothing was kept too long.
                    if (QiblaRules.movedAway(showing, raw)) { if (disagreedAt < 0) disagreedAt = now } else if (raw.atElapsedMs > showing.atElapsedMs) disagreedAt = -1L
                }
                if (fix && showing != null && QiblaRules.closeIn(showing.coordinates)) { // further out, on a drive, 1.9.0 does as 1.8.3
                    held = QiblaRules.arrowAfter(showing, raw, now)
                    if (held == null) { floor = raw.atElapsedMs + 1; byReading = true; settler = null } else if (held !== showing) { anchor = held; disagreedAt = -1L } // the arrow moved on with it
                } else {
                    val look = now - lastLook >= 2_000L
                    if (look) lastLook = now
                    if (look && showing != null && QiblaRules.movedAway(showing, raw)) { held = null; floor = raw.atElapsedMs; byReading = true; endedBy = raw; settler = null }
                    val inHand = held
                    if (raw.atElapsedMs >= floor && inHand?.let { QiblaRules.holds(it, now) } != true) {
                        val one = if (raw === endedBy) QiblaRules.confirm(raw, anchor) else QiblaRules.judged(raw, "gps", anchor)
                        val s = settler ?: QiblaRules.Settler({ QiblaRules.holds(it, it.atElapsedMs + 300L) }, anchor).also { settler = it }
                        val new = one.takeIf { QiblaRules.holds(it, now) } ?: if (s.offer(raw)) s.confirmed?.takeIf { QiblaRules.holds(it, now) } else null
                        if (new != null) {
                            held = QiblaRules.keptFix(new.copy(heldFromMs = now), inHand, now, QiblaRules.SHOWN_MAX_MS) { shows(it, now) }
                            anchor = held
                            settler = null
                        }
                    }
                }
            }
            val arrow = held
            if (arrow == null || byReading) disagreedAt = -1L
            if (disagreedAt >= 0) into.keptMs = maxOf(into.keptMs, now - disagreedAt)
            if (arrow != null) {
                begun = true; into.steps++; run = 0
                if (right != null && abs((QiblaEngine.bearingToKaaba(arrow.coordinates) - right + 540) % 360 - 180) > 5) into.wrong++
            } else if (begun) {
                if (before != null) if (byReading) into.disagreed++ else into.ranOut++
                into.away++; run++; into.longest = maxOf(into.longest, run)
            }
            now += 50L
        }
        return into
    }

    private class Line(val age: Long, val gap: Long, val claim: Double, val from: Double, val step: Double?, val speed: Double)

    /** The lines tools/gps-record.sh saves: whole, in order, and none of them fake, or nothing. */
    private fun parse(text: String): List<Line> {
        val lines = text.trim().lines()
        assertTrue("the recording has no end line", lines.last().startsWith("end ${lines.size - 1} "))
        return lines.dropLast(1).mapIndexed { i, line ->
            val m = Regex("""n=(\d+) provider=gps age=(-?\d+) gap=(\d+) claim=([\d.]+) speed=(\S+) from=([\d.]+)(?: step=([\d.]+))?""").matchEntire(line)
            assertTrue("line ${i + 1}: $line", m != null && m.groupValues[1].toInt() == i + 1)
            m!!.destructured.let { (_, age, gap, claim, speed, from, step) -> Line(age.toLong(), gap.toLong(), claim.toDouble(), from.toDouble(), step.toDoubleOrNull(), speed.toDoubleOrNull() ?: 0.0) }
        }
    }

    /** On one clock, in parts where the recorder was closed for over 30 s. [claim] and [far] change a reading; [seed]: each in some
     * direction; where the metres from the reading before are known (step), in the one those allow, to the left or the right of it. */
    private fun readings(lines: List<Line>, far: Double = 1.0, seed: Int? = null, claim: (Double) -> Double = { it }): List<List<Reading>> {
        val random = seed?.let { Random(it) }
        val parts = mutableListOf(mutableListOf<Reading>())
        var at = 1_000_000L
        var comes = 0L
        var turn = 0.0
        var before = 0.0
        for (l in lines) {
            at += l.gap
            comes = maxOf(comes, at + l.age.coerceAtLeast(0))
            if (l.gap > 30_000L) parts += mutableListOf<Reading>()
            if (random != null) {
                val between = l.step?.takeIf { l.from > 0 && before > 0 }?.let { (l.from * l.from + before * before - it * it) / (2 * l.from * before) }
                turn = if (between == null) random.nextDouble(0.0, 2 * PI) else turn + acos(between.coerceIn(-1.0, 1.0)) * if (random.nextBoolean()) 1 else -1
            }
            before = l.from
            parts.last() += Reading(at, comes, claim(l.claim), l.from * far * cos(turn), l.from * far * sin(turn), l.speed * far)
        }
        return parts.filter { it.size > 1 }
    }

    private fun both(parts: List<List<Reading>>, lay: Boolean): List<Result> {
        val still = if (!lay) null else parts.flatten().let { all -> place(all.map { it.x }.sorted()[all.size / 2], all.map { it.y }.sorted()[all.size / 2]) }
        return listOf(false, true).map { fix -> Result().also { sum -> parts.forEach { replay(it, fix, still, sum) } } }
    }

    /**
     * SAJDA_GPS_LOG=<whole path> [SAJDA_GPS_STILL=1, if the phone lay still] ./gradlew :app:testDebugUnitTest --tests '*GpsRecorderTest*' --rerun -i | grep REPLAY
     * Read WRONG first, then the blinks: the fix blinks on a stray on purpose. "Kept" is 0 for the fix by its very rule, so that says nothing about it.
     * Only the distance from the first reading is recorded, so jumps to the side look smaller than they are and both rules look
     * steadier; for a phone that lay still it is done again with each reading in some direction (harsher than true: a poor first
     * reading becomes a ring of strays). Where the two do not agree, nothing is decided.
     */
    @Test
    fun a_recording_replayed_through_the_rule_before_and_the_fix() {
        val file = System.getenv("SAJDA_GPS_LOG")
        assumeTrue("no recording given", file != null)
        val lay = System.getenv("SAJDA_GPS_STILL") == "1"
        val lines = parse(File(file!!).readText())
        assertTrue("only ${lines.size} readings", lines.size >= 30)
        fun List<Number>.spread() = sortedBy { it.toDouble() }.let { "smallest ${it.first()}, usual ${it[size / 2]}, 9 in 10 under ${it[size * 9 / 10]}, largest ${it.last()}" }
        println("REPLAY ${lines.size} readings, ${if (lay) "the phone lay still" else "the phone moved"}")
        println("REPLAY gaps ms: ${lines.drop(1).map { it.gap }.spread()}; over 1.5 s: ${lines.count { it.gap > 1_500 }}")
        println("REPLAY late ms: ${lines.map { it.age }.spread()}")
        println("REPLAY claims m: ${lines.map { it.claim }.spread()}; up and down ${lines.zipWithNext { a, b -> b.claim.compareTo(a.claim) }.filter { it != 0 }.zipWithNext().count { (a, b) -> a != b }} times")
        println("REPLAY readings without a speed: ${lines.count { it.speed == 0.0 }}")
        println("REPLAY change of the distance, one reading to the next, m: ${lines.zipWithNext { a, b -> Math.round(abs(b.from - a.from) * 10) / 10.0 }.spread()}")
        val usual = lines.map { it.claim }.sorted()[lines.size / 2]
        for (target in listOf(null, 10.0, 15.0, 17.0, 18.0, 19.0).filter { it == null || it >= usual }) { // only ever rougher
            val grow = (target ?: usual) / usual
            // Rougher, as among towers: the claim alone lifted (kind: the position stays as good as here), or the position with it.
            val ways = if (target == null) listOf("as recorded" to (1.0 to { c: Double -> c })) else listOf(
                "usual claim $target m, positions as here" to (1.0 to { c: Double -> c + target - usual }),
                "usual claim $target m, positions rougher with it" to (grow to { c: Double -> c * grow }),
            )
            for ((name, way) in ways) for (seed in if (lay) listOf(null, 1, 2) else listOf(null)) {
                both(readings(lines, way.first, seed, way.second), lay).zip(listOf("before", "fix   ")).forEach { (r, which) ->
                    println("REPLAY $name${seed?.let { ", directions $it" } ?: ""}, $which: ${r.line()}")
                }
            }
        }
    }

    /** With the metres from the reading before, the made up directions keep them. */
    @Test
    fun known_steps_are_kept() {
        val parts = readings(parse("n=1 provider=gps age=0 gap=0 claim=5.0 speed=none from=0.0 step=0.0\nn=2 provider=gps age=0 gap=1000 claim=5.0 speed=none from=30.0 step=30.0\n" +
            "n=3 provider=gps age=0 gap=1000 claim=5.0 speed=none from=40.0 step=50.0\nend 3 id=1 minutes=0 largest=1000"), seed = 1)
        val (_, b, c) = parts.single()
        assertEquals(50.0, hypot(c.x - b.x, c.y - b.y), 1e-6)
    }

    /** The replay itself, on made up recordings whose answers are known. */
    @Test
    fun the_replay_tells_the_two_apart() {
        fun log(claim: (Int) -> Double, from: (Int) -> Double) = readings(parse((0 until 120).joinToString("\n") {
            "n=${it + 1} provider=gps age=300 gap=${if (it == 0) 0 else 1000} claim=${claim(it)} speed=none from=${from(it)}"
        } + "\nend 120 id=1 minutes=1 largest=1000"))
        val (roughBefore, roughFix) = both(log({ if (it < 3) 17.0 else 18.0 }, { 0.0 }), lay = true)
        assertTrue("there is an arrow at all", roughFix.steps > 1_000)
        assertEquals("lying still at 18 m, the fix never loses it", 0, roughFix.ranOut + roughFix.disagreed)
        assertTrue("the rule before does", roughBefore.ranOut > 0)
        val (strayBefore, strayFix) = both(log({ 10.0 }, { if (it % 7 == 5) 120.0 else 0.0 }), lay = true)
        assertEquals("strays: the fix is never wrong", 0, strayFix.wrong)
        assertTrue("and blinks for it", strayFix.disagreed >= 11)
        assertTrue("the rule before points from some", strayBefore.wrong > 0)
        assertTrue("a stray answered by the next reading is not an arrow kept too long", strayBefore.keptMs <= 1_000)
        val drive = readings(parse((0 until 30).joinToString("\n") {
            "n=${it + 1} provider=gps age=300 gap=${if (it == 0) 0 else 2000} claim=4.0 speed=11.0 from=${it * 22.0}"
        } + "\nend 30 id=1 minutes=0 largest=2000"))
        both(drive, lay = false)[1].let { assertEquals("a car, every second reading missing: the speed keeps it", 0, it.ranOut + it.disagreed); assertTrue(it.steps > 900); assertEquals(0L, it.keptMs) }
        val (moveBefore, moveFix) = both(log({ 10.0 }, { if (it < 63) 0.0 else 500.0 }), lay = false)
        assertEquals("a move: dropped once", 1, moveFix.disagreed)
        assertTrue("the rule before keeps it longer: ${moveBefore.keptMs}", moveBefore.keptMs > moveFix.keptMs)
    }
}
