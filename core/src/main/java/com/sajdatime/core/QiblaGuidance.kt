package com.sajdatime.core

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Whether the hand can be trusted from this position, and if not, what to say instead.
 *
 * Why (Ali at the Kaaba, 20 Dec 2026, HANDOVER §5.47): the compass agreed with Google Maps within a few degrees, but the hand
 * was 95° wrong because the position was. A position error of e metres, d metres from the Kaaba, can turn the bearing by up
 * to atan(e / d). Far away that is nothing; near the Kaaba it is everything. Ali: "any miscalculation is not affordable".
 *
 * The rule, the same for everyone:
 * - The error used is [CONFIDENCE_FACTOR] times the fix's own reported accuracy. Android reports accuracy as the radius that
 *   holds the true position 68% of the time (Location.getAccuracy). For a round normal error, twice that radius holds it about
 *   99% of the time (1 - e^(-(2 x 1.51)^2 / 2) = 0.989).
 * - The hand is shown only if that error can turn the bearing by [MAX_ERROR_DEGREES] or less, measured by working the
 *   bearing out all round the error circle ([worstCaseErrorDegrees]). Near the Kaaba's antipode every direction converges
 *   too; the measurement covers that by itself.
 * - Never inside [HARAM_RADIUS_M] of the Kaaba.
 * - A position with no reported accuracy (a searched city, a stored position) counts as [UNKNOWN_ACCURACY_M].
 *
 * This covers the position only. The compass has its own checks (CompassAccuracy, HeadingCrossCheck); nothing on a phone can
 * promise the compass is within 5°, which is why the disclaimer stays.
 *
 * Plain Kotlin, no Android types, for an iPhone version.
 */
object QiblaGuidance {

    enum class Verdict {
        /** The hand is trustworthy from here. */
        SHOW,

        /** At or beside Masjid al-Haram with a good fix: no phone is precise enough, face the Kaaba or follow the rows. */
        AT_HARAM,

        /** Too rough to point the way, and precise location is not allowed: ask for it. */
        NEED_PRECISE,

        /** Precise location is allowed but this fix is not good enough yet (indoors, just started): keep trying. */
        IMPROVE_FIX,
    }

    const val MAX_ERROR_DEGREES = 5.0
    const val CONFIDENCE_FACTOR = 2.0
    const val UNKNOWN_ACCURACY_M = 10_000.0

    /** From the Kaaba out to the edges of the Haram's courtyards and the Clock Towers' plaza, with room to spare. */
    const val HARAM_RADIUS_M = 600.0

    private const val SAMPLES = 720
    private const val SAMPLING_ALLOWANCE_DEGREES = 0.05
    private const val EARTH_RADIUS_M = 6_371_008.8
    private const val HALF_CIRCUMFERENCE_M = PI * EARTH_RADIUS_M

    /**
     * The most the position's error can turn the bearing, in degrees, measured rather than estimated: the bearing is worked
     * out from [SAMPLES] points on the circle of radius 2 x accuracy around [from], on the same sphere as [QiblaEngine], and
     * the largest change is returned plus [SAMPLING_ALLOWANCE_DEGREES]. 180 when the circle reaches the Kaaba or its antipode.
     *
     * Why measured (independent review, 20 Dec 2026): the textbook atan(error / distance) is not a true upper bound. It was
     * 0.02° short at 343 m, 0.09° short at 230 km, and a third short at London, where convergence of the meridians adds to it.
     */
    fun worstCaseErrorDegrees(from: Coordinates, accuracyM: Double?): Double {
        val error = CONFIDENCE_FACTOR * (accuracyM ?: UNKNOWN_ACCURACY_M)
        val d = QiblaEngine.distanceToKaabaKm(from) * 1000
        if (d <= error || HALF_CIRCUMFERENCE_M - d <= error) return 180.0
        val centre = QiblaEngine.bearingToKaaba(from)
        var worst = 0.0
        for (i in 0 until SAMPLES) {
            val b = QiblaEngine.bearingToKaaba(destination(from, 360.0 * i / SAMPLES, error))
            worst = maxOf(worst, abs(QiblaEngine.relativeTurn(centre, b)))
        }
        return worst + SAMPLING_ALLOWANCE_DEGREES
    }

    /**
     * [from] the position, [accuracyM] its reported accuracy (null if unknown), [preciseFix] true if it came with precise
     * location, [precisePermission] true if the app may ask for one.
     *
     * Inside [HARAM_RADIUS_M] the hand is never shown, however good the fix claims to be: among the towers GPS reflects off
     * the buildings and the reported accuracy is often optimistic (review, 20 Dec 2026), and there the mosque itself gives
     * the direction.
     */
    fun verdict(from: Coordinates, accuracyM: Double?, preciseFix: Boolean, precisePermission: Boolean): Verdict {
        val d = QiblaEngine.distanceToKaabaKm(from) * 1000
        val margin = CONFIDENCE_FACTOR * (accuracyM ?: UNKNOWN_ACCURACY_M)
        if (preciseFix && d + margin <= HARAM_RADIUS_M) return Verdict.AT_HARAM
        if (d - margin > HARAM_RADIUS_M && worstCaseErrorDegrees(from, accuracyM) <= MAX_ERROR_DEGREES) return Verdict.SHOW
        // Not shown, and not certainly at the Haram either (a rough fix that might or might not be): no claim about where
        // the person is, only that the position is not good enough (review round 2, 20 Dec 2026).
        return if (precisePermission) Verdict.IMPROVE_FIX else Verdict.NEED_PRECISE
    }

    private fun destination(from: Coordinates, bearingDegrees: Double, metres: Double): Coordinates {
        val a = metres / EARTH_RADIUS_M
        val b = Math.toRadians(bearingDegrees)
        val p1 = Math.toRadians(from.latitude)
        val l1 = Math.toRadians(from.longitude)
        val p2 = asin(sin(p1) * cos(a) + cos(p1) * sin(a) * cos(b))
        val l2 = l1 + atan2(sin(b) * sin(a) * cos(p1), cos(a) - sin(p1) * sin(p2))
        return Coordinates(Math.toDegrees(p2), Math.toDegrees(l2))
    }

    /** Roughly how far out the hand is trusted with a fix of [accuracyM] (planar, for notes only; the rule measures). */
    fun trustedFromM(accuracyM: Double): Double =
        CONFIDENCE_FACTOR * accuracyM / sin(Math.toRadians(MAX_ERROR_DEGREES))
}
