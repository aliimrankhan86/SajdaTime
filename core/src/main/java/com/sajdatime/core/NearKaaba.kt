package com.sajdatime.core

import kotlin.math.atan

/**
 * When the phone's position is too rough to give a direction to a place this close.
 *
 * SajdaTime holds a coarse position on purpose (no precise location permission). A coarse fix can be out by about
 * [COARSE_ERROR_KM], and the bearing to a place a few kilometres away swings wildly over an error that size:
 * at 2 km from the Kaaba a 2 km error can turn the hand any way round, and still 22 degrees at 5 km. The
 * compass would be working perfectly and the hand would still point the wrong way, with full confidence
 * (Fable's review, 19 Dec 2026). The app must never show a wrong direction, so inside [RADIUS_KM] it says so and
 * asks the person to face the Kaaba itself, which anyone this close can see.
 *
 * Outside it the direction is still shown, and can still be some degrees out until the position is better than
 * coarse (see [worstCaseErrorDegrees]); that is a limit of the position, not of this rule.
 *
 * Plain Kotlin, no Android types, for an iPhone version.
 */
object NearKaaba {
    /** About how far out an Android coarse fix can be. */
    const val COARSE_ERROR_KM = 2.0

    /** Inside this the hand is not shown. */
    const val RADIUS_KM = 5.0

    /** The most a coarse position may turn the bearing before "you are now facing the Kaaba" and its buzz are withheld. */
    const val FACING_TOLERANCE_DEGREES = 4.0

    fun isTooClose(distanceKm: Double?): Boolean = distanceKm != null && distanceKm < RADIUS_KM

    /**
     * Whether the position is good enough to say "you are now facing the Kaaba" and buzz. The dial's own tolerance is a
     * few degrees, so the claim needs a bearing that a coarse fix cannot turn by more than that: about 29 km out. Between
     * [RADIUS_KM] and there (Aziziyah, Mina, Jeddah's edge is beyond it) the hand is shown, because it is still the
     * best direction available, but the app does not claim the person is facing the Kaaba.
     */
    fun canConfirmFacing(distanceKm: Double?): Boolean =
        distanceKm == null || worstCaseErrorDegrees(distanceKm) <= FACING_TOLERANCE_DEGREES

    /** The most a position out by [errorKm] can turn the bearing to a place [distanceKm] away, in degrees. */
    fun worstCaseErrorDegrees(distanceKm: Double, errorKm: Double = COARSE_ERROR_KM): Double =
        if (distanceKm <= errorKm) 180.0 else Math.toDegrees(atan(errorKm / distanceKm))
}
