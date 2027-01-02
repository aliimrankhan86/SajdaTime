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
    private class Reading(val takenMs: Long, val comesMs: Long, val claimM: Double, val x: Double, val y: Double = 0.0, val speed: Double = 0.0, val truly: Double = x)

    private class Result {
        var steps = 0; var ranOut = 0; var disagreed = 0; var notStray = 0; var unstarted = 0; var awayRanOut = 0; var awayTrue = 0; var awayLate = 0; var away = 0; var longest = 0; var wrong = 0; var keptMs = 0L
        // In the order they count: wrong, then all the time without an arrow that is not for a stray (Ali, 2 Jan 2027, "1A": wrong arrow time decides; blinks for a stray do not count against the fix).
        fun line() = "WRONG ${wrong / 20.0} s; away but for strays ${(unstarted + awayRanOut + awayTrue + awayLate) / 20.0} s " +
            "(before the first arrow ${unstarted / 20.0}, ran out $ranOut times ${awayRanOut / 20.0}, a true reading without a speed or after a gap $notStray times ${awayTrue / 20.0}, over 3 s after a stray ${awayLate / 20.0}); " +
            "listed only: away for a stray ${disagreed - notStray} times ${(away - awayRanOut - awayTrue - awayLate) / 20.0} s; arrow ${steps / 20.0} s, longest away ${longest / 20.0} s, " +
            "an arrow kept after an unanswered disagreeing reading up to $keptMs ms"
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
     * flattered). An arrow starts as in the app: where the last one was by one reading, elsewhere by two in a row that fit together. In 1.8.3 also by
     * one alone, the first of each search, which Android remembered (the very reading that ended the last arrow, too); not at the opening, and a search lasts 20 s and 5 s of pause. [truth]: where the phone was, to count an arrow over 5 degrees wrong.
     */
    private fun replay(readings: List<Reading>, fix: Boolean, truth: (Long) -> Coordinates, into: Result = Result()): Result {
        val start = readings.first().comesMs
        val end = readings.last().comesMs + 1_000L
        var held: QiblaFix? = null
        var floor = 0L
        var anchor: QiblaFix? = null
        fun search() = QiblaRules.Settler({ QiblaRules.holds(it, it.atElapsedMs + 300L) }, anchor)
        var settler: QiblaRules.Settler? = if (fix) null else search()
        var searchedFrom = start
        var lastLook = start - 2_000L
        var disagreedAt = -1L
        var begun = false
        var why = 0
        var run = 0
        var next = 0
        var now = start
        while (now <= end) {
            var byReading = false
            var byTrue = false
            val before = held
            held = held?.takeIf { shows(it, now) }
            while (next < readings.size && readings[next].comesMs <= now) {
                val r = readings[next++]
                fun near(at: Coordinates, takenMs: Long, metres: Double) = truth(takenMs).let { hypot((it.latitude - at.latitude) * 111_320.0, (it.longitude - at.longitude) * 103_600.0) } <= metres
                // For a stray: the reading that ended the arrow was one, or the arrow it ended was drawn from some.
                val isTrue = near(place(r.x, r.y), r.takenMs, 2 * r.claimM) && held?.let { near(it.coordinates, it.atElapsedMs, it.accuracyM) } != false
                val raw = QiblaFix(place(r.x, r.y), r.claimM, true, r.takenMs, speedMps = if (fix) r.speed else 0.0) // the rule before knows no speed
                val showing = held
                if (showing != null) {
                    // A newer reading that agrees again answers the doubt: that one was a stray, and nothing was kept too long.
                    if (QiblaRules.movedAway(showing, raw)) { if (disagreedAt < 0) disagreedAt = now } else if (raw.atElapsedMs > showing.atElapsedMs) disagreedAt = -1L
                }
                if (fix && showing != null && QiblaRules.closeIn(showing.coordinates)) { // further out, on a drive, 1.9.0 does as 1.8.3
                    held = QiblaRules.arrowAfter(showing, raw, now)
                    if (held == null) { floor = raw.atElapsedMs + 1; byReading = true; byTrue = isTrue; settler = null } else if (held !== showing) { anchor = held; disagreedAt = -1L } // the arrow moved on with it
                } else {
                    val look = now - lastLook >= 2_000L
                    if (look) lastLook = now
                    if (look && showing != null && QiblaRules.movedAway(showing, raw)) { held = null; floor = raw.atElapsedMs; byReading = true; byTrue = isTrue; settler = null }
                    val inHand = held
                    if (raw.atElapsedMs >= floor && inHand?.let { QiblaRules.holds(it, now) } != true) {
                        if (now - searchedFrom > 25_000L) settler = null
                        val one = if (!fix && settler == null) QiblaRules.confirm(raw, anchor) else QiblaRules.judged(raw, "gps", anchor)
                        val s = settler ?: search().also { settler = it; searchedFrom = now }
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
                if (abs((QiblaEngine.bearingToKaaba(arrow.coordinates) - QiblaEngine.bearingToKaaba(truth(now)) + 540) % 360 - 180) > 5) into.wrong++
            } else if (begun) {
                if (before != null) if (byReading) { into.disagreed++; if (byTrue) into.notStray++ } else into.ranOut++
                if (before != null) why = if (!byReading) 0 else if (byTrue) 1 else 2
                // A stray excuses 3 s: an arrow that does not come back after that is missing for another reason.
                if (why == 2 && run >= 60) into.awayLate++
                when (why) { 0 -> into.awayRanOut++; 1 -> into.awayTrue++ }
                into.away++; run++; into.longest = maxOf(into.longest, run)
            } else into.unstarted++
            now += 50L
        }
        return into
    }

    private class Line(val age: Long, val gap: Long, val claim: Double, val from: Double, val step: Double, val speed: Double)

    /** The lines tools/gps-record.sh saves: whole, in order, and none of them fake, or nothing. */
    private fun parse(text: String): List<Line> {
        val lines = text.trim().lines()
        assertTrue("the recording has no end line", lines.last().startsWith("end ${lines.size - 1} "))
        return lines.dropLast(1).mapIndexed { i, line ->
            val m = Regex("""n=(\d+) provider=gps age=(-?\d+) gap=(\d+) claim=([\d.]+) speed=(\S+) out=(\S+) from=([\d.]+) step=([\d.]+)""").matchEntire(line)
            assertTrue("line ${i + 1}: $line", m != null && m.groupValues[1].toInt() == i + 1)
            m!!.destructured.let { (_, age, gap, claim, speed, out, from, step) -> Line(age.toLong(), gap.toLong(), claim.toDouble(), from.toDouble(), step.toDouble(), QiblaRules.trustedSpeed(speed.toDoubleOrNull() ?: 0.0, out.toDoubleOrNull())) }
        }
    }

    /** On one clock, in parts where the recorder was closed for over 30 s. [claim] and [far] change a reading; [seed]: each in some
     * direction; in the one the metres from the reading before (step) allow, to the left or the right of it. */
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
                val between = l.step.takeIf { l.from > 0 && before > 0 }?.let { (l.from * l.from + before * before - it * it) / (2 * l.from * before) }
                turn = if (between == null) random.nextDouble(0.0, 2 * PI) else turn + acos(between.coerceIn(-1.0, 1.0)) * if (random.nextBoolean()) 1 else -1
            }
            before = l.from
            parts.last() += Reading(at, comes, claim(l.claim), l.from * far * cos(turn), l.from * far * sin(turn), l.speed * far)
        }
        return parts.filter { it.size > 1 }
    }

    /**
     * For a phone that moved. The recording does not hold its way (and cannot: it was tried), so it is laid out straight past the hotel,
     * to and fro within a kilometre: each reading its true distance from the one before, up to five in a row between a jump away and a jump back (further
     * than the pace of their neighbours and twice the claims explain) as strays that far behind. A jump with no way back is taken for a move and printed as undecided.
     * A slow walk looks quicker than it was: the scatter of its readings adds to the way. With each reading, where the phone then was.
     */
    private var undecided = 0

    private fun laidOut(lines: List<Line>, claim: (Double) -> Double): List<List<Reading>> {
        val pace = lines.indices.map { i -> (maxOf(1, i - 3)..minOf(lines.lastIndex, i + 3)).map { lines[it].step * 1000 / maxOf(1L, lines[it].gap) }.sorted().let { it[it.size / 2] } }
        fun jumps(i: Int) = i in 1..lines.lastIndex && lines[i].step > pace[i] * lines[i].gap / 1000 * 1.5 + 2 * (lines[i].claim + lines[i - 1].claim)
        undecided = 0
        val parts = mutableListOf(mutableListOf<Reading>())
        var at = 1_000_000L
        var comes = 0L
        var way = 0.0
        var until = -1 // the reading that is back
        var aside = 0.0
        lines.forEachIndexed { i, l ->
            at += l.gap
            comes = maxOf(comes, at + l.age.coerceAtLeast(0))
            val back = i == until
            if (!back && i > until && jumps(i)) {
                val k = (i + 1..i + 5).firstOrNull { jumps(it) }
                if (k == null) undecided++ else { until = k; aside = l.step }
            }
            val stray = i < until
            way += if (stray || back) pace[i] * l.gap / 1000 else if (i == 0) 0.0 else l.step
            val x = abs((way + 1_000) % 4_000 - 2_000) - 1_000
            if (l.gap > 30_000L) parts += mutableListOf<Reading>()
            parts.last() += Reading(at, comes, claim(l.claim), if (stray) x - aside else x, speed = l.speed, truly = x)
        }
        return parts.filter { it.size > 1 }
    }

    /** The rule before and the fix. [lay]: the phone lay still, in the middle of its readings; else it was where [Reading.truly] says. */
    private fun both(parts: List<List<Reading>>, lay: Boolean): List<Result> {
        val still = parts.flatten().let { all -> place(all.map { it.x }.sorted()[all.size / 2], all.map { it.y }.sorted()[all.size / 2]) }
        fun truth(part: List<Reading>): (Long) -> Coordinates = if (lay) { _ -> still } else { t ->
            val n = part.indexOfLast { it.takenMs <= t }.coerceIn(0, part.size - 2)
            val (a, b) = part.subList(n, n + 2)
            place(a.truly + (b.truly - a.truly) * ((t - a.takenMs).toDouble() / maxOf(1L, b.takenMs - a.takenMs)).coerceIn(0.0, 2.0), 0.0)
        }
        return listOf(false, true).map { fix -> Result().also { sum -> parts.forEach { replay(it, fix, truth(it), sum) } } }
    }

    /**
     * SAJDA_GPS_LOG=<whole path> [SAJDA_GPS_STILL=1, if the phone lay still] ./gradlew :app:testDebugUnitTest --tests '*GpsRecorderTest*' --rerun -i | grep REPLAY
     * Read WRONG first, then the blinks: the fix blinks on a stray on purpose. "Kept" is 0 for the fix by its very rule, so that says nothing about it.
     * Only distances are recorded, from the first reading and from the one before, so the way is not known; for a phone that lay still it is done again with each reading in some direction (harsher than true: a poor first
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
        val moving = lines.drop(1).filter { it.gap > 0 && it.step * 1_000 / it.gap > 2 } // over 2 m/s by the distance
        println("REPLAY readings while moving: ${moving.size}, without a speed: ${moving.count { it.speed == 0.0 }}; others: ${lines.size - moving.size}, without a speed: ${(lines - moving.toSet()).count { it.speed == 0.0 }}")
        println("REPLAY change of the distance, one reading to the next, m: ${lines.zipWithNext { a, b -> Math.round(abs(b.from - a.from) * 10) / 10.0 }.spread()}")
        val usual = lines.map { it.claim }.sorted()[lines.size / 2]
        for (target in listOf(null, 10.0, 15.0, 17.0, 18.0, 19.0).filter { it == null || it >= usual }) { // only ever rougher
            val grow = (target ?: usual) / usual
            if (!lay && target == null) laidOut(lines) { it }.let { all -> println("REPLAY strays: ${all.flatten().count { it.x != it.truly }}; jumps undecided: $undecided${if (undecided > 0) " (so nothing is decided from this recording)" else ""}") }
            // Rougher, as among towers: the claim alone lifted (kind: the position stays as good as here), or the position with it.
            val ways = if (target == null) listOf("as recorded" to (1.0 to { c: Double -> c })) else listOfNotNull(
                "usual claim $target m, positions as here" to (1.0 to { c: Double -> c + target - usual }),
                ("usual claim $target m, positions rougher with it" to (grow to { c: Double -> c * grow })).takeIf { lay },
            )
            for ((name, way) in ways) for (seed in if (lay) listOf(null, 1, 2) else listOf(null)) {
                both(if (lay) readings(lines, way.first, seed, way.second) else laidOut(lines, way.second), lay).zip(listOf("before", "fix   ")).forEach { (r, which) ->
                    println("REPLAY $name${seed?.let { ", directions $it" } ?: ""}, $which: ${r.line()}")
                }
            }
        }
    }

    /** With the metres from the reading before, the made up directions keep them. */
    @Test
    fun known_steps_are_kept() {
        val parts = readings(parse("n=1 provider=gps age=0 gap=0 claim=5.0 speed=none out=none from=0.0 step=0.0\nn=2 provider=gps age=0 gap=1000 claim=5.0 speed=none out=none from=30.0 step=30.0\n" +
            "n=3 provider=gps age=0 gap=1000 claim=5.0 speed=none out=none from=40.0 step=50.0\nend 3 id=1 minutes=0 largest=1000"), seed = 1)
        val (_, b, c) = parts.single()
        assertEquals(50.0, hypot(c.x - b.x, c.y - b.y), 1e-6)
    }

    /** A drive, one reading in nine 150 m off: the wrong arrow time is counted for a phone that moves, too. */
    @Test
    fun a_drive_is_laid_out_and_judged() {
        fun drive(speed: String) = parse((0 until 200).joinToString("\n") { i ->
            "n=${i + 1} provider=gps age=300 gap=${if (i == 0) 0 else 1000} claim=4.0 speed=$speed out=none from=${i * 11.0} step=${if (i == 0) 0.0 else if (i % 9 == 8 || (i % 9 == 0)) 150.0 else 11.0}"
        } + "\nend 200 id=1 minutes=3 largest=1000")
        val parts = laidOut(drive("11.0")) { it }
        assertEquals("the strays are found", 22, parts.single().count { it.x != it.truly })
        val (before, fix) = both(parts, lay = false)
        assertEquals("the fix points from no stray", 0, fix.wrong)
        assertTrue("blinks for them, and for nothing else: ${fix.line()}", fix.disagreed in 15..22 && fix.ranOut == 0 && fix.notStray == 0)
        assertTrue("the rule before is wrong from some: ${before.line()}", before.wrong > 0)
        // Two and three in a row at the same false place are strays too.
        val inARow = parse((0 until 100).joinToString("\n") { i ->
            val s = when { i == 0 -> 0.0; i % 20 == 10 || i % 20 == 13 -> 150.0; else -> 11.0 }
            "n=${i + 1} provider=gps age=300 gap=${if (i == 0) 0 else 1000} claim=4.0 speed=11.0 out=0.5 from=${i * 11.0} step=$s"
        } + "\nend 100 id=1 minutes=1 largest=1000")
        val rows = laidOut(inARow) { it }
        assertEquals(15, rows.single().count { it.x != it.truly })
        assertEquals(0, undecided)
        both(rows, lay = false).let { (b, f) ->
            assertEquals("no drop for a true reading: ${f.line()}", 0, f.notStray)
            assertTrue("wrong for less time than before: ${b.line()} / ${f.line()}", f.wrong < b.wrong)
        }
        assertEquals("a speed the phone doubts is none", 0.0, parse("n=1 provider=gps age=1 gap=0 claim=4.0 speed=11.0 out=4.0 from=0.0 step=0.0\nend 1 id=1").single().speed, 0.0)
        val fast = parse((0 until 60).joinToString("\n") { i -> "n=${i + 1} provider=gps age=300 gap=${if (i == 0) 0 else 1000} claim=4.0 speed=none out=none from=${i * 20.0} step=${if (i == 0) 0.0 else 20.0}" } + "\nend 60 id=1 minutes=0 largest=1000")
        both(laidOut(fast) { it }, lay = false).let { (b, f) -> assertTrue("without a speed the fix has hardly an arrow, and the replay shows it. Before: ${b.line()}. Fix: ${f.line()}", f.steps * 5 < b.steps) }
    }

    /** The replay itself, on made up recordings whose answers are known. */
    @Test
    fun the_replay_tells_the_two_apart() {
        fun log(claim: (Int) -> Double, from: (Int) -> Double) = readings(parse((0 until 120).joinToString("\n") {
            "n=${it + 1} provider=gps age=300 gap=${if (it == 0) 0 else 1000} claim=${claim(it)} speed=none out=none from=${from(it)} step=${if (it == 0) 0.0 else abs(from(it) - from(it - 1))}"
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
            "n=${it + 1} provider=gps age=300 gap=${if (it == 0) 0 else 2000} claim=4.0 speed=11.0 out=none from=${it * 22.0} step=${if (it == 0) 0.0 else 22.0}"
        } + "\nend 30 id=1 minutes=0 largest=2000"))
        both(drive, lay = false)[1].let { assertEquals("a car, every second reading missing: the speed keeps it", 0, it.ranOut + it.disagreed); assertTrue(it.steps > 900); assertEquals(0L, it.keptMs) }
        val (moveBefore, moveFix) = both(log({ 10.0 }, { if (it < 63) 0.0 else 500.0 }), lay = false)
        assertEquals("a move: dropped once", 1, moveFix.disagreed)
        assertTrue("the rule before keeps it longer: ${moveBefore.keptMs}", moveBefore.keptMs > moveFix.keptMs)
    }
}
