package com.sajdatime.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Replays a phone turning and stopping against a perfectly healthy compass, at the chip's real rates, through the
 * same two steps the app uses (MagnetWorldField then HeadingCrossCheck.updateGap). The 5 readings a second case is
 * the one that raised a false calibration notice after every turn in 1.7.0 to 1.8.2.
 *
 * A flat phone turned about the vertical axis. Heading is the top edge's, degrees clockwise from north.
 */
class MagnetWorldFieldTest {
    private fun rotation(heading: Double): FloatArray {
        val c = cos(Math.toRadians(heading)).toFloat()
        val s = sin(Math.toRadians(heading)).toFloat()
        return floatArrayOf(c, s, 0f, -s, c, 0f, 0f, 0f, 1f)
    }

    /** The field a healthy chip reads when the top edge faces [heading]: horizontal [h], down [v] microtesla. */
    private fun field(heading: Double, h: Double = 33.0, v: Double = 20.0): FloatArray {
        val p = Math.toRadians(heading)
        return floatArrayOf((-h * sin(p)).toFloat(), (h * cos(p)).toFloat(), (-v).toFloat())
    }

    private class Run(val everDisagreed: Boolean, val gapAtEnd: Double)

    /** Still for 2 s, a turn of [turnDegrees] at [degreesPerSecond], then still for [afterMs]. [chipOffset] is how far out the chip's own idea of north is. */
    private fun replay(
        hz: Int,
        turnDegrees: Double,
        degreesPerSecond: Double = 90.0,
        afterMs: Long = 8_000,
        chipOffset: Double = 0.0,
    ): Run {
        val world = MagnetWorldField()
        val check = HeadingCrossCheck()
        val step = 1000L / hz
        val turnMs = (turnDegrees / degreesPerSecond * 1000).toLong()
        var t = 0L
        var disagreed = false
        while (t < 2_000 + turnMs + afterMs) {
            val heading = when {
                t < 2_000 -> 100.0
                t < 2_000 + turnMs -> 100.0 + turnDegrees * (t - 2_000) / turnMs
                else -> 100.0 + turnDegrees
            }
            val f = field(heading + chipOffset)
            world.update(rotation(heading), f[0], f[1], f[2], t)
            check.updateGap(QiblaEngine.normalise(heading), world.gapDegrees, world.settled, t)
            if (check.disagrees) disagreed = true
            t += step
        }
        return Run(disagreed, world.gapDegrees)
    }

    @Test
    fun `a healthy compass never raises the notice after a turn, at any chip rate`() {
        for (hz in listOf(5, 10, 20, 50, 100)) {
            for (turn in listOf(20.0, 45.0, 90.0, 180.0, 270.0)) {
                assertFalse("$hz Hz, turn $turn", replay(hz, turn).everDisagreed)
            }
        }
    }

    @Test
    fun `a quick turn does not raise it either`() {
        for (hz in listOf(5, 10, 50)) assertFalse("$hz Hz", replay(hz, 180.0, degreesPerSecond = 360.0).everDisagreed)
    }

    @Test
    fun `a chip that is really 32 degrees out, as the S23 was on 13 Nov, still raises the notice`() {
        for (hz in listOf(5, 10, 50)) {
            val run = replay(hz, 90.0, chipOffset = 32.0)
            assertTrue("$hz Hz", run.everDisagreed)
            assertEquals(32.0, abs(run.gapAtEnd), 0.5)
        }
    }

    @Test
    fun `a chip 15 degrees out is inside the limit and passes`() {
        assertFalse(replay(5, 90.0, chipOffset = 15.0).everDisagreed)
    }

    @Test
    fun `it is not settled, so nothing is judged, until a second and a half of readings`() {
        val world = MagnetWorldField()
        val f = field(100.0)
        var t = 0L
        while (t < 1_400) { world.update(rotation(100.0), f[0], f[1], f[2], t); t += 200 }
        assertFalse(world.settled)
        world.update(rotation(100.0), f[0], f[1], f[2], 1_600)
        assertTrue(world.settled)
    }

    @Test
    fun `the dip of a healthy field survives a tilt, where smoothing in the phone's own frame did not`() {
        // Phone tipped from flat to 60 degrees up over half a second, field read at 5 a second.
        val world = MagnetWorldField()
        var t = 0L
        var worst = 0.0
        while (t < 6_000) {
            val tilt = if (t < 2_000) 0.0 else minOf(60.0, (t - 2_000) / 500.0 * 60.0)
            val a = Math.toRadians(tilt)
            // pitch about the device x axis: device y and z mix
            val c = cos(a).toFloat(); val s = sin(a).toFloat()
            val rot = floatArrayOf(1f, 0f, 0f, 0f, c, -s, 0f, s, c)
            // the world field (east 0, north 33, up -20) seen from the device is the transpose applied to it
            val x = rot[3] * 33f + rot[6] * -20f
            val y = rot[4] * 33f + rot[7] * -20f
            val z = rot[5] * 33f + rot[8] * -20f
            world.update(rot, x, y, z, t)
            if (world.settled) worst = maxOf(worst, abs(world.dipDegrees - Math.toDegrees(Math.atan2(20.0, 33.0))))
            t += 200
        }
        assertEquals(0.0, worst, 0.01)
    }
}
