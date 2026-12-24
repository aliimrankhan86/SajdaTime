package com.sajdatime.app

import com.sajdatime.app.data.QiblaFix
import com.sajdatime.app.ui.QiblaFixStatus
import com.sajdatime.app.ui.qibla.Blocker
import com.sajdatime.app.ui.qibla.QiblaRules
import com.sajdatime.core.Coordinates
import com.sajdatime.core.QiblaEngine
import com.sajdatime.core.QiblaGuidance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

/** The Qibla screen's safety decisions (QiblaRules), proved on the JVM. 20 Dec 2026, HANDOVER 5.47. */
class QiblaRulesTest {
    private val fix = QiblaFix(Coordinates(51.5, -0.12), 20.0, precise = true, atElapsedMs = 100_000L)

    @Test
    fun `nothing points before a fresh fix, unless the person chose the saved place`() {
        assertEquals(Blocker.FINDING, QiblaRules.blocker(hasFix = false, useSaved = false, status = QiblaFixStatus.FINDING))
        assertEquals(Blocker.UNAVAILABLE, QiblaRules.blocker(false, false, QiblaFixStatus.FAILED))
        assertEquals(Blocker.UNAVAILABLE, QiblaRules.blocker(false, false, QiblaFixStatus.NOT_ALLOWED))
        assertNull(QiblaRules.blocker(false, true, QiblaFixStatus.FAILED))
        assertNull(QiblaRules.blocker(false, true, QiblaFixStatus.NOT_ALLOWED))
        for (status in QiblaFixStatus.values()) assertNull("$status", QiblaRules.blocker(true, false, status))
    }

    @Test
    fun `the hand shows only with no blocker and a SHOW verdict, in every combination`() {
        for (blocker in listOf<Blocker?>(null) + Blocker.values()) for (verdict in QiblaGuidance.Verdict.values()) {
            val shown = !QiblaRules.withheld(blocker, verdict)
            assertEquals("$blocker $verdict", blocker == null && verdict == QiblaGuidance.Verdict.SHOW, shown)
        }
    }

    @Test
    fun `a fix is kept only while younger than a minute by its own time`() {
        assertEquals(fix, QiblaRules.keptFix(fix, null, 159_999L, 60_000L))
        assertNull(QiblaRules.keptFix(fix, null, 160_000L, 60_000L))
        assertEquals(fix, QiblaRules.keptFix(null, fix, 150_000L, 60_000L)) // failed retry keeps a young fix
        assertNull(QiblaRules.keptFix(null, fix, 170_000L, 60_000L)) // and drops an old one
        val newer = fix.copy(atElapsedMs = 200_000L)
        assertEquals(newer, QiblaRules.keptFix(newer, fix, 210_000L, 60_000L)) // a new reading always wins
        assertNull(QiblaRules.keptFix(null, null, 0L, 60_000L))
    }

    @Test
    fun `saved positions stay approximate, about 2 km, and prayer-time places barely move`() {
        val clockTowers = Coordinates(21.41943, 39.82651)
        val saved = QiblaRules.approximate(clockTowers)
        assertEquals(21.42, saved.latitude, 1e-9)
        assertEquals(39.82, saved.longitude, 1e-9)
        // Never more than half a grid step away: at most about 1.1 km north-south and 1.0 km east-west here.
        for (lat in listOf(-60.0, -21.4, 0.0, 21.4, 51.5, 69.6)) for (lon in listOf(-179.99, -0.12, 39.83, 106.85, 179.99)) {
            val p = Coordinates(lat + 0.0137, lon + 0.0071)
            val q = QiblaRules.approximate(p)
            assertTrue(abs(q.latitude - p.latitude) <= 0.0100001 && abs(q.longitude - p.longitude) <= 0.0100001)
        }
        // The rounding must not change the Qibla far away by any meaningful amount: London moves under 0.02 degrees.
        val london = Coordinates(51.5072, -0.1276)
        assertTrue(abs(QiblaEngine.bearingToKaaba(london) - QiblaEngine.bearingToKaaba(QiblaRules.approximate(london))) < 0.02)
    }

    @Test
    fun `the 20 Dec field case end to end, the coarse fix that turned the hand 95 degrees is never shown`() {
        val coarseEastOfKaaba = Coordinates(21.4235, 39.8330) // where 1.8.2 thought Ali was, roughly
        val verdict = QiblaGuidance.verdict(coarseEastOfKaaba, 2000.0, preciseFix = false, precisePermission = false)
        assertTrue(QiblaRules.withheld(QiblaRules.blocker(true, false, QiblaFixStatus.HAVE), verdict))
        assertFalse(QiblaRules.withheld(null, QiblaGuidance.Verdict.SHOW))
    }

    @Test
    fun `the GPS settler keeps the most accurate reading and stops once it is good enough`() {
        fun at(acc: Double, t: Long) = QiblaFix(Coordinates(21.4150, 39.8300), acc, precise = true, atElapsedMs = t)
        val settler = QiblaRules.Settler { it.accuracyM <= 15.0 }
        assertFalse(settler.offer(at(48.0, 1)))
        assertFalse(settler.offer(at(30.0, 2)))
        assertFalse(settler.offer(at(60.0, 3))) // a worse later reading never replaces a better one
        assertEquals(30.0, settler.best!!.accuracyM, 0.0)
        assertTrue(settler.offer(at(12.0, 4)))
        assertEquals(4L, settler.best!!.atElapsedMs)
    }

    @Test
    fun `the 24 Dec hotel case, indoors about 1 km from the Kaaba, points once GPS settles under about 40 m`() {
        val hotel = Coordinates(21.4155, 39.8320) // Ajyad, about 970 m south east of the Haram (Google Maps, 24 Dec 2026)
        val good = { f: QiblaFix -> QiblaGuidance.verdict(f.coordinates, f.accuracyM, true, true) == QiblaGuidance.Verdict.SHOW }
        val settler = QiblaRules.Settler(good)
        assertFalse(settler.offer(QiblaFix(hotel, 120.0, true, 1)))
        assertFalse(settler.offer(QiblaFix(hotel, 60.0, true, 2)))
        assertTrue(settler.offer(QiblaFix(hotel, 35.0, true, 3)))
    }
}
