package com.sajdatime.core

/**
 * Turns the moment-to-moment compass verdict into one the screen can show without flickering.
 *
 * Why (Ali, 1 Dec 2026: "it shows calibrating message and it's not stable"): from 1.7.0 every sensor report went
 * straight to the screen. Android's own accuracy report for the magnet chip jumps between low, medium and high many
 * times a second on some phones (the S23 Ultra on 13 Nov 2026 asked for calibration from that report alone, in a
 * field the app's own checks passed), and each jump swapped the whole dial for the calibration notice and back.
 *
 * The rule, in plain words:
 * - **Physical evidence acts at once.** A field of the wrong strength, a field pointing the wrong way, or the fused and
 *   magnet headings disagreeing on a still phone ([disturbed]) means the direction is wrong now. Those checks already
 *   carry their own hysteresis, so they do not flicker, and the calibration notice appears on the same reading.
 * - **The sensor's self-report must hold before it changes the screen.** Worse for [HOLD_WORSE_MS] before the screen
 *   steps down, better for [HOLD_BETTER_MS] before it steps up (to the lowest level seen while waiting). A report that
 *   only flickers never moves the screen.
 * - **While a worse report is waiting, the facing claim is withheld at once.** HIGH shows as MEDIUM during the wait,
 *   so "You are now facing the Kaaba" and its buzz are never given on a reading the phone itself is doubting. The
 *   dial stays, which is what keeps the screen steady.
 * - **No compass, and the very first reading, act at once.** There is nothing on screen yet to keep steady.
 *
 * Never shows a better level than the sensors and checks allow for longer than the wait for a worse self-report, and
 * never better than MEDIUM during it. Plain Kotlin, no Android types, so an iPhone version can reuse it.
 */
class SteadyAccuracy(
    private val holdWorseMs: Long = HOLD_WORSE_MS,
    private val holdBetterMs: Long = HOLD_BETTER_MS,
) {
    /** The level the screen settled on (before the facing cap; see [update]). */
    var settled: CompassAccuracy = CompassAccuracy.UNKNOWN
        private set

    private var waitingSinceMs: Long? = null
    private var waitingWorse = false
    private var waitingLevel: CompassAccuracy = CompassAccuracy.UNKNOWN

    /**
     * [reported] is the level from the sensors' own reports only ([CompassAccuracy.fromSensorReports] with
     * disturbed = false). [disturbed] is the app's physical checks. Returns the level to show.
     */
    fun update(reported: CompassAccuracy, disturbed: Boolean, nowMs: Long): CompassAccuracy {
        val target = if (disturbed && reported != CompassAccuracy.UNAVAILABLE) CompassAccuracy.LOW else reported
        val immediate = disturbed ||
            target == CompassAccuracy.UNAVAILABLE ||
            settled == CompassAccuracy.UNAVAILABLE ||
            settled == CompassAccuracy.UNKNOWN
        if (target == settled || immediate) {
            settled = target
            waitingSinceMs = null
            return settled
        }

        val worse = target < settled
        val since = waitingSinceMs
        if (since == null || waitingWorse != worse) {
            waitingSinceMs = nowMs
            waitingWorse = worse
            waitingLevel = target
        } else {
            // Stepping up goes only as far as the whole wait allows; stepping down goes to the latest report.
            waitingLevel = if (worse) target else minOf(waitingLevel, target)
            if (nowMs - since >= if (worse) holdWorseMs else holdBetterMs) {
                settled = waitingLevel
                waitingSinceMs = null
                return settled
            }
        }
        return if (worse && settled == CompassAccuracy.HIGH) CompassAccuracy.MEDIUM else settled
    }

    companion object {
        /** Long enough to ride out a self-report that flickers; short against how long anyone looks at the dial. */
        const val HOLD_WORSE_MS = 2_000L

        /** A recovered reading must stay recovered this long, so the dial does not come back only to leave again. */
        const val HOLD_BETTER_MS = 1_000L
    }
}
