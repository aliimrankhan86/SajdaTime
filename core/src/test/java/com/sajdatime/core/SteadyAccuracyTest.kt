package com.sajdatime.core

import com.sajdatime.core.CompassAccuracy.HIGH
import com.sajdatime.core.CompassAccuracy.LOW
import com.sajdatime.core.CompassAccuracy.MEDIUM
import com.sajdatime.core.CompassAccuracy.UNAVAILABLE
import com.sajdatime.core.CompassAccuracy.UNKNOWN
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SteadyAccuracyTest {
    /**
     * Runs [ms] of readings: the chip's flag as [flagAt] gives it, changing at the magnet's rate (every 200 ms),
     * the screen updated every 20 ms (the rotation vector's rate). Returns what was shown, one entry per 20 ms.
     */
    private fun run(
        steady: SteadyAccuracy,
        from: Long,
        ms: Long,
        disturbedAt: (Long) -> Boolean = { false },
        flagAt: (Long) -> CompassAccuracy,
    ): List<CompassAccuracy> {
        val shown = mutableListOf<CompassAccuracy>()
        var t = from
        while (t < from + ms) {
            shown += steady.update(flagAt(t / 200 * 200), disturbedAt(t), t)
            t += 20
        }
        return shown
    }

    private fun List<CompassAccuracy>.share(level: CompassAccuracy) = count { it == level }.toDouble() / size
    private fun List<CompassAccuracy>.noticeSwaps() = zipWithNext().count { (a, b) -> (a == LOW) != (b == LOW) }

    @Test
    fun `the first reading shows at once, good or bad`() {
        assertEquals(HIGH, SteadyAccuracy().update(HIGH, disturbed = false, nowMs = 0))
        assertEquals(LOW, SteadyAccuracy().update(LOW, disturbed = false, nowMs = 0))
        assertEquals(MEDIUM, SteadyAccuracy().update(MEDIUM, disturbed = false, nowMs = 0))
        assertEquals(UNAVAILABLE, SteadyAccuracy().update(UNAVAILABLE, disturbed = false, nowMs = 0))
    }

    @Test
    fun `a calibrated chip shows the facing level throughout`() {
        assertEquals(1.0, run(SteadyAccuracy(), 0, 60_000) { HIGH }.share(HIGH), 0.0)
    }

    @Test
    fun `a chip that stays uncalibrated shows the notice throughout (the Redmi, 1 Dec 2026)`() {
        assertEquals(1.0, run(SteadyAccuracy(), 0, 60_000) { LOW }.share(LOW), 0.0)
    }

    @Test
    fun `a chip low most of the time gets the notice, though a good reading comes every two seconds`() {
        // The review's case A: low except one 200 ms high every 1.8 s. The first rule kept the dial up for good.
        val shown = run(SteadyAccuracy(), 0, 60_000) { t -> if (t % 1_800 < 200) HIGH else LOW }
        assertTrue(shown.drop(100).all { it == LOW })
    }

    @Test
    fun `an even flicker gives the same screen whichever reading came first`() {
        // The review's cases B and C: high and low every 200 ms. The first rule showed the dial for a minute in one
        // and the notice for a minute in the other. Even doubt is doubt: the notice, within two seconds.
        val startsHigh = run(SteadyAccuracy(), 0, 60_000) { t -> if (t / 200 % 2 == 0L) HIGH else LOW }
        val startsLow = run(SteadyAccuracy(), 0, 60_000) { t -> if (t / 200 % 2 == 0L) LOW else HIGH }
        assertTrue(startsHigh.drop(100).all { it == LOW })
        assertTrue(startsLow.all { it == LOW })
    }

    @Test
    fun `a chip good most of the time gets the dial back, though it opened on a low reading`() {
        // The review's case D: high 80% of the time. The first rule never brought the dial back.
        val shown = run(SteadyAccuracy(), 0, 60_000) { t -> if (t % 1_000 < 200) LOW else HIGH }
        assertTrue(shown.drop(100).all { it == MEDIUM })
    }

    @Test
    fun `brief dips in a good chip neither take the dial away nor blink the facing claim`() {
        // A single 200 ms low every 3 s, from the end of the first window: never more than a quarter of the window.
        val shown = run(SteadyAccuracy(), 0, 60_000) { t -> if (t % 3_000 in 2_000 until 2_200) LOW else HIGH }
        assertEquals(1.0, shown.share(HIGH), 0.0)
    }

    @Test
    fun `a genuine loss of calibration shows the notice within a second, and the facing claim goes first`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        val shown = run(steady, 5_000, 3_000) { LOW }
        // Facing kept for at most half a second, the dial for at most a second, then the notice.
        assertTrue(shown.take(26).all { it == HIGH })
        assertTrue(shown.subList(26, 50).all { it == MEDIUM })
        assertTrue(shown.drop(50).all { it == LOW })
    }

    @Test
    fun `after calibrating, the dial and the facing claim come back together after a second and a half`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { LOW }
        val shown = run(steady, 5_000, 3_000) { HIGH }
        assertTrue(shown.take(74).all { it == LOW })
        assertTrue(shown.drop(76).all { it == HIGH })
    }

    @Test
    fun `physical evidence of a wrong field asks for calibration on the same reading`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        assertEquals(LOW, steady.update(HIGH, disturbed = true, nowMs = 5_000))
    }

    @Test
    fun `after a magnet goes, the dial returns at once but the facing claim waits a second`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        run(steady, 5_000, 3_000, disturbedAt = { true }) { HIGH }
        val shown = run(steady, 8_000, 2_000) { HIGH }
        assertTrue(shown.take(50).all { it == MEDIUM })
        assertTrue(shown.drop(50).all { it == HIGH })
    }

    @Test
    fun `a medium report withdraws the facing claim at once`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        assertEquals(MEDIUM, steady.update(MEDIUM, disturbed = false, nowMs = 5_000))
    }

    @Test
    fun `an uneven random flicker swaps the screen far less often than it flickers`() {
        // High and low each lasting 0.1 to 1.5 s at random, as the S23 Ultra's flag did on 13 Nov 2026.
        val random = java.util.Random(1)
        val flips = mutableListOf<Pair<Long, CompassAccuracy>>()
        var t = 0L
        var level = HIGH
        while (t < 61_000) {
            flips += t to level
            t += 100 + random.nextInt(1_400)
            level = if (level == HIGH) LOW else HIGH
        }
        val flag = { at: Long -> flips.last { it.first <= at }.second }
        val shown = run(SteadyAccuracy(), 0, 60_000, flagAt = flag)
        // Count the flag changes the screen actually saw (the flag is read every 200 ms).
        val flagChanges = (0 until 300).map { flag(it * 200L) }.zipWithNext().count { (a, b) -> a != b }
        val screenChanges = shown.zipWithNext().count { (a, b) -> a != b }
        assertTrue("notice swaps ${shown.noticeSwaps()} of $flagChanges flag changes", shown.noticeSwaps() * 5 < flagChanges)
        assertTrue("screen changes $screenChanges of $flagChanges flag changes", screenChanges * 3 < flagChanges)
    }

    @Test
    fun `a chip doubtful between a quarter and half the time gets the same steady dial whichever reading it opened on`() {
        // 40% low: 200 ms of every 500. The first full rule kept the notice for the whole minute when it opened low.
        val opensLow = run(SteadyAccuracy(), 0, 60_000) { t -> if (t % 500 < 200) LOW else HIGH }
        val opensHigh = run(SteadyAccuracy(), 0, 60_000) { t -> if (t % 500 >= 300) LOW else HIGH }
        for (shown in listOf(opensLow, opensHigh)) assertTrue(shown.drop(100).all { it == MEDIUM })
    }

    @Test
    fun `the facing claim comes back only when the window is three quarters good again`() {
        // Review, 1 Dec 2026: it used to come back a second after high resumed, with 30% of the window still low.
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        run(steady, 5_000, 600) { LOW }
        val shown = run(steady, 5_600, 2_000) { HIGH }
        // 5,600 to 7,080: the 600 ms low is still more than a quarter of the window.
        assertTrue(shown.take(75).all { it == MEDIUM })
        // From 7,100 the low has left the window down to a quarter: facing again.
        assertTrue(shown.drop(75).all { it == HIGH })
    }

    @Test
    fun `one good opening reading is not a good history`() {
        val steady = SteadyAccuracy()
        assertEquals(HIGH, steady.update(HIGH, disturbed = false, nowMs = 0))
        assertEquals(MEDIUM, steady.update(LOW, disturbed = false, nowMs = 200))
    }

    @Test
    fun `after losing the compass, the next reading starts afresh`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        assertEquals(UNAVAILABLE, steady.update(UNAVAILABLE, disturbed = false, nowMs = 5_000))
        // No good history carried over: a doubtful first reading shows the notice at once.
        assertEquals(LOW, steady.update(LOW, disturbed = false, nowMs = 5_020))
    }

    @Test
    fun `losing the compass shows at once`() {
        val steady = SteadyAccuracy()
        run(steady, 0, 5_000) { HIGH }
        assertEquals(UNAVAILABLE, steady.update(UNAVAILABLE, disturbed = false, nowMs = 5_000))
    }

    @Test
    fun `nothing heard yet counts as doubt`() {
        assertEquals(LOW, SteadyAccuracy().update(UNKNOWN, disturbed = false, nowMs = 0))
    }
}
