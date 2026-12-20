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

    /** The fix the screen may keep: the new one, else the old one, and either only while younger than [maxAgeMs] by its own time. */
    fun keptFix(new: QiblaFix?, old: QiblaFix?, nowElapsedMs: Long, maxAgeMs: Long): QiblaFix? =
        (new ?: old)?.takeIf { nowElapsedMs - it.atElapsedMs < maxAgeMs }

    /** The saved position once precise location is allowed: rounded to a [gridDegrees] grid, about 2 km at 0.02. */
    fun approximate(at: Coordinates, gridDegrees: Double = 0.02): Coordinates =
        Coordinates(Math.round(at.latitude / gridDegrees) * gridDegrees, Math.round(at.longitude / gridDegrees) * gridDegrees)
}
