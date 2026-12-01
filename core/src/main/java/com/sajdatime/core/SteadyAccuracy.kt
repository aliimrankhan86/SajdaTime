package com.sajdatime.core

/**
 * Turns the moment-to-moment compass verdict into one the screen can show without flickering.
 *
 * Why (Ali, 1 Dec 2026: "it shows calibrating message and it's not stable"): from 1.7.0 every sensor report went
 * straight to the screen. The only self-report that means anything is the magnet chip's calibrated flag (Android
 * stamps HIGH on every rotation vector reading, HANDOVER §15), and on some phones it jumps between low and high many
 * times a second, so the whole dial was swapped for the calibration notice and back.
 *
 * The self-report is judged over the last [WINDOW_MS], never one reading at a time. The first rule (same day) held a
 * pending change until it lasted two seconds, and one reading at the current level cancelled the wait: a chip low 88%
 * of the time kept the dial up for good, and the same flicker showed the dial or the notice for a whole minute
 * depending only on the first reading (independent review, 1 Dec 2026). The rule now, in plain words:
 * - **Physical evidence acts at once.** A field of the wrong strength, a field pointing the wrong way, or the fused and
 *   magnet headings disagreeing on a still phone ([disturbed]) means the direction is wrong now: the notice shows on
 *   the same reading. Those checks carry their own hysteresis.
 * - **Notice when the chip has doubted itself for at least half of the window.** A chip that stays low shows the
 *   notice within a second; a chip that flickers evenly shows the notice too, whichever reading came first.
 * - **Dial back when the window is at least three quarters good**, so the screen does not swap back and forth. In the
 *   first window, which is partly assumed, the dial comes back below half instead, so a chip doubtful between a quarter
 *   and half the time gets the dial (as MEDIUM) whichever reading the screen opened on.
 * - **"You are now facing the Kaaba" (HIGH) only after an unbroken [HOLD_HIGH_MS] of HIGH with at most a quarter of
 *   the window low**, and withdrawn once more than a quarter of the window was low or a medium report arrives (in the
 *   first window, on any doubtful reading). In between the dial shows as MEDIUM: direction,
 *   no facing claim, no buzz. A dip shorter than half a second in a good chip leaves the facing claim alone, so the
 *   line MEDIUM adds above the dial does not blink.
 * - **No compass, and the very first reading, act at once.** Before the first reading the window is taken to have
 *   held that reading.
 *
 * Plain Kotlin, no Android types, so an iPhone version can reuse it.
 */
class SteadyAccuracy(
    private val windowMs: Long = WINDOW_MS,
    private val holdHighMs: Long = HOLD_HIGH_MS,
) {
    // Times the self-report turned bad (true) or good (false); the oldest one may lie before the window.
    private val changes = ArrayDeque<Pair<Long, Boolean>>()
    private var started = false
    private var startedAtMs = 0L
    private var notice = false
    private var facing = false
    private var highSinceMs: Long? = null

    /**
     * [reported] is the level from the sensors' own reports only ([CompassAccuracy.fromSensorReports] with
     * disturbed = false). [disturbed] is the app's physical checks. Returns the level to show.
     */
    fun update(reported: CompassAccuracy, disturbed: Boolean, nowMs: Long): CompassAccuracy {
        if (reported == CompassAccuracy.UNAVAILABLE) {
            started = false
            changes.clear()
            highSinceMs = null
            return CompassAccuracy.UNAVAILABLE
        }
        val bad = reported.needsCalibration
        if (changes.lastOrNull()?.second != bad) changes.addLast(nowMs to bad)
        while (changes.size > 1 && changes[1].first <= nowMs - windowMs) changes.removeFirst()
        highSinceMs = if (reported == CompassAccuracy.HIGH && !disturbed) highSinceMs ?: nowMs else null

        val share = badShare(nowMs)
        // Until a whole window has been seen, part of it is only assumed, so no history is trusted: one threshold
        // decides the notice (the reading the screen opened on does not decide the session), and any doubtful
        // reading withdraws the facing claim at once.
        val young = nowMs - startedAtMs < windowMs
        if (!started) {
            started = true
            startedAtMs = nowMs
            notice = bad
            facing = reported == CompassAccuracy.HIGH
        } else if (!notice && share >= ENTER_NOTICE) {
            notice = true
        } else if (notice && (if (young) share < ENTER_NOTICE else share <= LEAVE_NOTICE)) {
            notice = false
        }
        if (disturbed || notice) {
            facing = false
            return CompassAccuracy.LOW
        }
        if (facing && (share > LEAVE_NOTICE || reported == CompassAccuracy.MEDIUM || young && bad)) facing = false
        val since = highSinceMs
        if (!facing && since != null && nowMs - since >= holdHighMs && share <= LEAVE_NOTICE) facing = true
        return if (facing) CompassAccuracy.HIGH else CompassAccuracy.MEDIUM
    }

    /** How much of the last [windowMs] the self-report was bad, from 0 to 1. */
    private fun badShare(nowMs: Long): Double {
        val start = nowMs - windowMs
        var bad = 0L
        // Before the first reading, the window is taken to have held it.
        changes.first().let { (at, isBad) -> if (at > start && isBad) bad += at - start }
        changes.forEachIndexed { i, (at, isBad) ->
            val from = maxOf(at, start)
            val to = changes.getOrNull(i + 1)?.first ?: nowMs
            if (isBad && to > from) bad += to - from
        }
        return bad.toDouble() / windowMs
    }

    companion object {
        /** Long enough to tell a flicker from a change; short against how long anyone looks at the dial. */
        const val WINDOW_MS = 2_000L

        /** A recovered chip must say HIGH this long, unbroken, before the facing claim and its buzz are allowed. */
        const val HOLD_HIGH_MS = 1_000L

        /** The chip doubted itself for at least half the window: the calibration notice. */
        const val ENTER_NOTICE = 0.5

        /** At most a quarter of the window doubtful: the dial comes back, and the facing claim may stay. */
        const val LEAVE_NOTICE = 0.25
    }
}
