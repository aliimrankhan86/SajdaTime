package com.sajdatime.core

import com.sajdatime.core.CompassAccuracy.HIGH
import com.sajdatime.core.CompassAccuracy.LOW
import com.sajdatime.core.CompassAccuracy.MEDIUM
import com.sajdatime.core.CompassAccuracy.UNAVAILABLE
import com.sajdatime.core.CompassAccuracy.UNKNOWN
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SteadyAccuracyTest {
    /** Feeds the same verdict every 20 ms (the rotation vector's rate) and returns the shown levels. */
    private fun feed(
        steady: SteadyAccuracy,
        reported: CompassAccuracy,
        from: Long,
        ms: Long,
        disturbed: Boolean = false,
    ): List<CompassAccuracy> {
        val shown = mutableListOf<CompassAccuracy>()
        var t = from
        while (t < from + ms) { shown += steady.update(reported, disturbed, t); t += 20 }
        return shown
    }

    private fun settledAt(level: CompassAccuracy): SteadyAccuracy =
        SteadyAccuracy().also { feed(it, level, from = 0, ms = 100) }

    @Test
    fun `the first reading shows at once, good or bad`() {
        assertEquals(HIGH, SteadyAccuracy().update(HIGH, disturbed = false, nowMs = 0))
        assertEquals(LOW, SteadyAccuracy().update(LOW, disturbed = false, nowMs = 0))
        assertEquals(UNAVAILABLE, SteadyAccuracy().update(UNAVAILABLE, disturbed = false, nowMs = 0))
    }

    @Test
    fun `a self-report that flickers to low never takes the dial away`() {
        // The complaint of 1 Dec 2026: high, then low for a moment, many times a second.
        val steady = settledAt(HIGH)
        var t = 100L
        val shown = mutableListOf<CompassAccuracy>()
        repeat(50) {
            shown += feed(steady, LOW, from = t, ms = 300); t += 300
            shown += feed(steady, HIGH, from = t, ms = 300); t += 300
        }
        assertFalse("the calibration notice must not appear", shown.any { it.needsCalibration })
    }

    @Test
    fun `while a worse self-report waits, the facing claim is withheld at once`() {
        val steady = settledAt(HIGH)
        val shown = feed(steady, LOW, from = 100, ms = 1_000)
        assertFalse("no facing claim on a doubted reading", shown.any { it.allowsArrival })
        assertEquals(MEDIUM, shown.first())
    }

    @Test
    fun `a self-report that stays low asks for calibration after two seconds`() {
        val steady = settledAt(HIGH)
        val shown = feed(steady, LOW, from = 100, ms = 2_500)
        val firstNotice = shown.indexOfFirst { it.needsCalibration }
        assertEquals(SteadyAccuracy.HOLD_WORSE_MS / 20, firstNotice.toLong())
        assertEquals(LOW, shown.last())
    }

    @Test
    fun `physical evidence of a wrong field asks for calibration on the same reading`() {
        val steady = settledAt(HIGH)
        assertEquals(LOW, steady.update(HIGH, disturbed = true, nowMs = 100))
    }

    @Test
    fun `recovery must hold for a second before the dial comes back`() {
        val steady = settledAt(LOW)
        val shown = feed(steady, HIGH, from = 100, ms = 1_500)
        assertEquals(SteadyAccuracy.HOLD_BETTER_MS / 20, shown.indexOfFirst { it == HIGH }.toLong())
        assertFalse(shown.take(49).any { it.allowsHeading })
    }

    @Test
    fun `recovery after a magnet waits too, and steps up only as far as the whole wait allows`() {
        val steady = SteadyAccuracy()
        steady.update(HIGH, disturbed = true, nowMs = 0)
        // Medium for half the wait, then high: the dial returns at medium, not high.
        feed(steady, MEDIUM, from = 20, ms = 500)
        val shown = feed(steady, HIGH, from = 520, ms = 600)
        assertEquals(MEDIUM, shown.last())
        assertEquals(HIGH, feed(steady, HIGH, from = 1_120, ms = 1_100).last())
    }

    @Test
    fun `a brief good moment inside a bad spell does not bring the dial back`() {
        val steady = settledAt(LOW)
        val shown = mutableListOf<CompassAccuracy>()
        var t = 100L
        repeat(20) {
            shown += feed(steady, HIGH, from = t, ms = 600); t += 600
            shown += feed(steady, LOW, from = t, ms = 100); t += 100
        }
        assertFalse(shown.any { it.allowsHeading })
    }

    @Test
    fun `losing the compass shows at once`() {
        assertEquals(UNAVAILABLE, settledAt(HIGH).update(UNAVAILABLE, disturbed = false, nowMs = 100))
    }

    @Test
    fun `waiting for the magnet at the start is still unknown`() {
        assertEquals(UNKNOWN, SteadyAccuracy().update(UNKNOWN, disturbed = false, nowMs = 0))
    }
}
