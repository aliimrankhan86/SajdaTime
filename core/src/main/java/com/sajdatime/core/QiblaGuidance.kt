package com.sajdatime.core

import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.min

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
 * - The hand is shown only if that error can turn the bearing by [MAX_ERROR_DEGREES] or less.
 * - Distance is taken to the nearer of the Kaaba and its antipode, because every direction converges there too.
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

    private const val EARTH_RADIUS_M = 6_371_008.8
    private const val HALF_CIRCUMFERENCE_M = PI * EARTH_RADIUS_M

    /** The most the position's error can turn the bearing, in degrees. 180 when the error could put you on the other side. */
    fun worstCaseErrorDegrees(distanceM: Double, accuracyM: Double?): Double {
        val error = CONFIDENCE_FACTOR * (accuracyM ?: UNKNOWN_ACCURACY_M)
        val clear = min(distanceM, HALF_CIRCUMFERENCE_M - distanceM)
        return if (clear <= error) 180.0 else Math.toDegrees(atan(error / clear))
    }

    /**
     * [distanceM] to the Kaaba. [accuracyM] the fix's reported accuracy, null if unknown. [preciseFix] true if it came with
     * precise location. [precisePermission] true if the app may ask for a precise fix.
     */
    fun verdict(distanceM: Double, accuracyM: Double?, preciseFix: Boolean, precisePermission: Boolean): Verdict {
        if (worstCaseErrorDegrees(distanceM, accuracyM) <= MAX_ERROR_DEGREES) return Verdict.SHOW
        val margin = CONFIDENCE_FACTOR * (accuracyM ?: UNKNOWN_ACCURACY_M)
        if (preciseFix && distanceM + margin <= HARAM_RADIUS_M) return Verdict.AT_HARAM
        return if (precisePermission) Verdict.IMPROVE_FIX else Verdict.NEED_PRECISE
    }

    /** How far out the hand is trusted with a fix of [accuracyM]: the distance where the worst case reaches the limit. */
    fun trustedFromM(accuracyM: Double): Double =
        CONFIDENCE_FACTOR * accuracyM / kotlin.math.tan(Math.toRadians(MAX_ERROR_DEGREES))
}
