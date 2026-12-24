package com.sajdatime.app.ui.qibla

import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.QiblaFixStatus
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaGuidance

/**
 * The Qibla screen's safety decisions as plain functions, so the JVM tests can prove them without a device
 * (QiblaRulesTest, 20 Dec 2026: Ali asked for evidence, not claims). The screen and the view model call these and
 * nothing else decides whether the hand is shown.
 */
internal object QiblaRules {

    /** Why the screen is not pointing yet, apart from the position's verdict, or null if nothing blocks it. */
    fun blocker(hasFix: Boolean, useSaved: Boolean, status: QiblaFixStatus): Blocker? = when {
        hasFix || useSaved -> null
        status == QiblaFixStatus.FAILED || status == QiblaFixStatus.NOT_ALLOWED -> Blocker.UNAVAILABLE
        else -> Blocker.FINDING
    }

    /** True when the hand, written bearing, distance, "facing" text and buzz must all be withheld. */
    fun withheld(blocker: Blocker?, verdict: QiblaGuidance.Verdict): Boolean =
        blocker != null || verdict != QiblaGuidance.Verdict.SHOW

    /**
     * The fix the screen keeps after a reading (review round 4, 24 Dec 2026). Both must be younger than [maxAgeMs] by their
     * own time. A new reading that [shows] wins. A new one that does not show the hand does not replace an old one that did,
     * if the two agree (each inside the other's error): the phone has not moved, only the accuracy figure wobbled, so the
     * hand stays instead of flickering off and on every 20 seconds at the 5 degree line. If they disagree, the person may
     * have moved: the new one wins, and the hand goes until it is good enough again.
     */
    fun keptFix(new: QiblaFix?, old: QiblaFix?, nowElapsedMs: Long, maxAgeMs: Long, shows: (QiblaFix) -> Boolean = { false }): QiblaFix? {
        val youngOld = old?.takeIf { nowElapsedMs - it.atElapsedMs < maxAgeMs }
        val youngNew = new?.takeIf { nowElapsedMs - it.atElapsedMs < maxAgeMs } ?: return youngOld
        if (shows(youngNew)) return youngNew
        if (youngOld != null && shows(youngOld) && agree(youngOld, youngNew)) return youngOld
        return youngNew
    }

    /** Two readings agree when each lies inside the other's error: their distance is at most the sum of their accuracies. */
    fun agree(a: QiblaFix, b: QiblaFix): Boolean = metresBetween(a.coordinates, b.coordinates) <= a.accuracyM + b.accuracyM

    /**
     * A lone reading's claim is counted at [LONE_FACTOR] times its stated error when it claims under [LONE_LIMIT_M]
     * (review round 4): among Makkah's towers a single GPS or Wi-Fi reading can claim 38 m while being 120 m out. Two
     * agreeing readings ([Settler]) are needed to keep the claimed figure. Approximate readings (Android's own 2 km blur)
     * are already conservative and are left alone, so nothing changes far from Makkah.
     */
    fun lone(fix: QiblaFix): QiblaFix =
        if (fix.accuracyM < LONE_LIMIT_M) fix.copy(accuracyM = fix.accuracyM * LONE_FACTOR) else fix

    /** After the waits, the reading to use: one that [passes] first (never discard a good one), else the most accurate. */
    fun pick(candidates: List<QiblaFix>, passes: (QiblaFix) -> Boolean): QiblaFix? =
        candidates.firstOrNull(passes) ?: candidates.minByOrNull { it.accuracyM }

    /**
     * Collects GPS readings while the phone settles (Ali, 24 Dec 2026: "as precise as possible ... near the Kaaba"). A first
     * GPS reading is often 30 to 50 m out and improves over 10 to 20 s. Stops only when TWO readings in a row pass and agree
     * with each other (review round 4: the best claim out of 20 is not a 99% bound, a confirmed one is far safer); the
     * confirmed fix carries the larger of the two errors. Without confirmation, [result] is the most accurate reading counted
     * as a [lone] one. No averaging: errors among tall buildings are not independent.
     */
    class Settler(private val passes: (QiblaFix) -> Boolean) {
        private var lastPassing: QiblaFix? = null
        private var best: QiblaFix? = null
        var confirmed: QiblaFix? = null
            private set

        /** Adds a reading; true when two passing readings in a row agree and listening can stop. */
        fun offer(fix: QiblaFix): Boolean {
            val current = best
            if (current == null || fix.accuracyM < current.accuracyM) best = fix
            if (!passes(fix)) {
                lastPassing = null
                return false
            }
            val previous = lastPassing
            if (previous != null && agree(previous, fix)) {
                confirmed = fix.copy(accuracyM = maxOf(fix.accuracyM, previous.accuracyM))
                return true
            }
            lastPassing = fix
            return false
        }

        fun result(): QiblaFix? = confirmed ?: best?.let(::lone)
    }

    private fun metresBetween(a: Coordinates, b: Coordinates): Double {
        val p1 = Math.toRadians(a.latitude)
        val p2 = Math.toRadians(b.latitude)
        val dp = p2 - p1
        val dl = Math.toRadians(b.longitude - a.longitude)
        val h = kotlin.math.sin(dp / 2).let { it * it } + kotlin.math.cos(p1) * kotlin.math.cos(p2) * kotlin.math.sin(dl / 2).let { it * it }
        return 2 * 6_371_008.8 * kotlin.math.asin(kotlin.math.sqrt(h))
    }

    const val LONE_FACTOR = 2.0
    const val LONE_LIMIT_M = 500.0

    /**
     * True when a fresh fix places the person within [NEAR_KAABA_M] of the Kaaba even at the far edge of its error, so the
     * screen may say "You are close to the Kaaba" (Ali, 24 Dec 2026: a message that tells people why there is no arrow).
     * Judged only from a fresh fix, never from a saved place, which may be from another city.
     */
    fun nearKaaba(fix: QiblaFix?): Boolean =
        fix != null &&
            com.sajdatime.core.QiblaEngine.distanceToKaabaKm(fix.coordinates) * 1000 +
            com.sajdatime.core.QiblaGuidance.CONFIDENCE_FACTOR * fix.accuracyM <= NEAR_KAABA_M

    /** Covers Mina, Muzdalifah and Arafat; beyond it "close" and "if you can see it" would not be true (review, 24 Dec). */
    const val NEAR_KAABA_M = 25_000.0

    /** The saved position once precise location is allowed: rounded to a [gridDegrees] grid, about 2 km at 0.02. */
    fun approximate(at: Coordinates, gridDegrees: Double = 0.02): Coordinates =
        Coordinates(Math.round(at.latitude / gridDegrees) * gridDegrees, Math.round(at.longitude / gridDegrees) * gridDegrees)
}
