package com.sajdatime.core

import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot

/**
 * The magnet chip's field, smoothed in the WORLD frame, not the phone's.
 *
 * Why (Ali at the Kaaba, 19 Dec 2026: "calibration message all the time"): from 1.7.0 the raw field was smoothed in
 * the phone's own frame, per reading, then turned into a heading with the phone's CURRENT orientation. The chip is
 * read at 5 readings a second, so that smoothing trailed a turn by about three seconds. The fused heading had
 * already stopped, the magnet heading was still catching up, and [HeadingCrossCheck] read the gap as a fault. A
 * replay of the shipped chain at 5 readings a second (simulation, 19 Dec 2026) raised the notice about 1.6 s after
 * stopping from any turn of 45 degrees or more, and never at 10 a second or faster.
 *
 * Earth's field does not move when the phone turns, so once each reading is rotated into the world frame
 * (east, north, up, from the fused rotation matrix) the smoothing has nothing to trail: a turn changes nothing in the
 * average. Smoothing is by elapsed time, not by reading, so the chip's rate no longer matters either.
 *
 * Only a field that stays inconsistent with the fused direction (a magnet, steel, a chip that is wrong) moves
 * [gapDegrees] or [dipDegrees] once the phone is still, which is the thing the checks exist to catch. The limits
 * and hysteresis stay where they were (HeadingCrossCheck, CompassAccuracy.dipLooksWrong).
 *
 * Plain Kotlin, no Android types, for an iPhone version.
 */
class MagnetWorldField(private val tauMs: Double = TAU_MS) {
    private var east = 0.0
    private var north = 0.0
    private var up = 0.0
    private var firstMs: Long? = null
    private var lastMs = 0L

    /**
     * [rotation] is the device to world matrix, row-major, as Android's SensorManager gives it (east, north, up
     * rows). [x], [y], [z] are one raw field reading in microtesla. [nowMs] only has to rise from reading to reading.
     */
    fun update(rotation: FloatArray, x: Float, y: Float, z: Float, nowMs: Long) {
        val e = rotation[0] * x.toDouble() + rotation[1] * y + rotation[2] * z
        val n = rotation[3] * x.toDouble() + rotation[4] * y + rotation[5] * z
        val u = rotation[6] * x.toDouble() + rotation[7] * y + rotation[8] * z
        if (firstMs == null) {
            east = e; north = n; up = u
            firstMs = nowMs
            lastMs = nowMs
            return
        }
        val gone = (nowMs - lastMs).coerceAtLeast(0L)
        lastMs = nowMs
        val share = 1.0 - exp(-gone / tauMs)
        east += share * (e - east)
        north += share * (n - north)
        up += share * (u - up)
    }

    /** True once the average has had [SETTLE_MS] to form. Nothing is judged before that. */
    val settled: Boolean get() = firstMs?.let { lastMs - it >= SETTLE_MS } ?: false

    /**
     * How far the field's horizontal direction is clockwise of the fused rotation's north, in degrees, from -180 to
     * 180. Zero when the two agree. Its size is the gap [HeadingCrossCheck] judges.
     */
    val gapDegrees: Double get() = Math.toDegrees(atan2(east, north))

    /** How far the field points below the horizon, in degrees (down is positive). Same maths as [CompassAccuracy.fieldDipDegrees]. */
    val dipDegrees: Double get() = Math.toDegrees(atan2(-up, hypot(east, north)))

    companion object {
        /** Half a second of memory: long enough to average out chip noise, short enough to follow a real change. */
        const val TAU_MS = 500.0

        /** Three time constants: the average has reached 95% of where it is going. */
        const val SETTLE_MS = 1_500L
    }
}
