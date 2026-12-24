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

    private val hotel = Coordinates(21.4155, 39.8320) // Ajyad, about 990 m from the Kaaba (Google Maps, 24 Dec 2026)
    private fun at(acc: Double, t: Long, where: Coordinates = hotel) = QiblaFix(where, acc, precise = true, atElapsedMs = t)
    private val shows = { f: QiblaFix -> QiblaGuidance.verdict(f.coordinates, f.accuracyM, true, true) == QiblaGuidance.Verdict.SHOW }
    private fun moved(metresNorth: Double) = Coordinates(hotel.latitude + metresNorth / 111_320.0, hotel.longitude)

    @Test
    fun `the settler stops only on two passing readings in a row that agree`() {
        val settler = QiblaRules.Settler(shows)
        assertFalse(settler.offer(at(120.0, 1)))
        assertFalse(settler.offer(at(35.0, 2))) // passes, but alone
        assertFalse(settler.offer(at(60.0, 3))) // fails: the run is broken
        assertFalse(settler.offer(at(30.0, 4)))
        assertTrue(settler.offer(at(32.0, 5))) // second passing reading in a row, same place
        assertEquals(32.0, settler.result()!!.accuracyM, 0.0) // carries the larger of the two errors
    }

    @Test
    fun `two passing readings that disagree do not confirm each other`() {
        val settler = QiblaRules.Settler(shows)
        assertFalse(settler.offer(at(30.0, 1)))
        assertFalse(settler.offer(at(30.0, 2, moved(150.0)))) // 150 m apart, more than 30 + 30
        assertTrue(settler.offer(at(30.0, 3, moved(150.0)))) // the later pair agrees
    }

    @Test
    fun `review round 4 case, one optimistic 38 m claim among towers no longer shows the hand`() {
        val settler = QiblaRules.Settler(shows)
        listOf(55.0, 48.0, 38.0).forEachIndexed { i, a -> assertFalse(settler.offer(at(a, i.toLong()))) }
        val result = settler.result()!!
        assertEquals(76.0, result.accuracyM, 0.0) // a lone 38 m claim counts as 76 m
        assertFalse(shows(result))
    }

    @Test
    fun `a lone precise claim is doubled, an approximate one is left alone so nothing changes far away`() {
        assertEquals(40.0, QiblaRules.lone(at(20.0, 0)).accuracyM, 0.0)
        assertEquals(2000.0, QiblaRules.lone(at(2000.0, 0)).accuracyM, 0.0)
    }

    @Test
    fun `after the waits a passing reading is never discarded for a more accurate failing one`() {
        val nearEdgeFails = at(20.0, 1, Coordinates(21.4225 - 0.59 / 111.32, 39.826167)) // 590 m: inside the Haram ring
        val gpsPasses = at(28.0, 2, Coordinates(21.4225 - 0.70 / 111.32, 39.826167)) // 700 m
        assertEquals(gpsPasses, QiblaRules.pick(listOf(gpsPasses, nearEdgeFails), shows))
        assertEquals(nearEdgeFails, QiblaRules.pick(listOf(nearEdgeFails, at(90.0, 3)), { false }))
        assertNull(QiblaRules.pick(emptyList(), shows))
    }

    @Test
    fun `the hand does not flicker when the accuracy figure wobbles across the 5 degree line`() {
        val good = at(35.0, 100_000L)
        val wobble = at(45.0, 120_000L) // same place, now just fails
        assertTrue(shows(good))
        assertFalse(shows(wobble))
        assertEquals(good, QiblaRules.keptFix(wobble, good, 121_000L, 60_000L, shows))
        // but the kept one still expires by its own clock
        assertEquals(wobble, QiblaRules.keptFix(wobble, good, 161_000L, 60_000L, shows))
        // and a reading from somewhere else replaces it at once (the person has moved)
        val elsewhere = at(45.0, 120_000L, moved(300.0))
        assertEquals(elsewhere, QiblaRules.keptFix(elsewhere, good, 121_000L, 60_000L, shows))
        // a new passing reading always wins
        val better = at(20.0, 120_000L)
        assertEquals(better, QiblaRules.keptFix(better, good, 121_000L, 60_000L, shows))
    }

    @Test
    fun `the 24 Dec hotel case, indoors about 1 km from the Kaaba, points once two readings under about 40 m agree`() {
        val settler = QiblaRules.Settler(shows)
        assertFalse(settler.offer(at(120.0, 1)))
        assertFalse(settler.offer(at(60.0, 2)))
        assertFalse(settler.offer(at(38.0, 3)))
        assertTrue(settler.offer(at(36.0, 4)))
        assertTrue(shows(settler.result()!!))
    }

    @Test
    fun `close to the Kaaba is said only from a fresh fix that is certainly within 25 km`() {
        assertTrue(QiblaRules.nearKaaba(at(15.0, 0))) // the Ajyad hotel
        assertTrue(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.4235, 39.8330), 2000.0, false, 0))) // approximate, in Makkah
        assertFalse(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.5433, 39.1728), 2000.0, false, 0))) // Jeddah, about 70 km
        assertTrue(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.3549, 39.9841), 15.0, true, 0))) // Arafat, about 18 km
        assertTrue(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.4131, 39.8730), 2000.0, false, 0))) // Mina, approximate
        assertFalse(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.62, 39.826), 2000.0, false, 0))) // 22 km + 2 x 2 km
        assertFalse(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.40, 39.45), 30.0, true, 0))) // Bahrah, about 39 km
        assertFalse(QiblaRules.nearKaaba(QiblaFix(Coordinates(21.85, 39.826), 2000.0, false, 0))) // about 47.5 km
        assertFalse(QiblaRules.nearKaaba(null)) // never from a saved place
    }
}
