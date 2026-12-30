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
        // At the hotel, within 5 km of the Kaaba, a reading passes only at twice its claim (review of fab53b0).
        val settler = QiblaRules.Settler(shows)
        assertFalse(settler.offer(at(120.0, 1)))
        assertFalse(settler.offer(at(18.0, 2))) // passes (36 m), but alone
        assertFalse(settler.offer(at(60.0, 3))) // fails: the run is broken
        assertFalse(settler.offer(at(16.0, 4)))
        assertTrue(settler.offer(at(17.0, 5))) // second passing reading in a row, same place
        assertEquals(34.0, settler.result()!!.accuracyM, 0.0) // twice the larger of the two errors
    }

    @Test
    fun `two passing readings that disagree do not confirm each other`() {
        val settler = QiblaRules.Settler(shows)
        assertFalse(settler.offer(at(15.0, 1)))
        assertFalse(settler.offer(at(15.0, 2, moved(100.0)))) // 100 m apart, more than 15 + 15
        assertTrue(settler.offer(at(15.0, 3, moved(100.0)))) // the later pair agrees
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
    fun `the 24 Dec hotel case, indoors about 1 km from the Kaaba, points once two readings under about 21 m agree`() {
        // Since the review of fab53b0 a confirmed reading within 5 km keeps twice its claim: the 38 m indoor readings of
        // 24 Dec no longer point (76 m), two of about 20 m do (40 m, inside the 43 m the 5 degree rule allows here).
        val settler = QiblaRules.Settler(shows)
        assertFalse(settler.offer(at(120.0, 1)))
        assertFalse(settler.offer(at(38.0, 2)))
        assertFalse(settler.offer(at(36.0, 3)))
        assertFalse(settler.offer(at(20.0, 4)))
        assertTrue(settler.offer(at(19.0, 5)))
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

    // --- Everyday use (Ali, 30 Dec 2026): point at once when it is safe, ask only when it is really hard ---------------

    private fun shows(f: QiblaFix, now: Long): Boolean =
        QiblaRules.aged(f, now).let { QiblaGuidance.verdict(it.coordinates, it.accuracyM, f.precise, f.precise) } ==
            QiblaGuidance.Verdict.SHOW

    @Test
    fun `an old reading is trusted less the older it is, walking for a minute, then as fast as a plane`() {
        val f = QiblaFix(Coordinates(51.5, -0.12), 20.0, true, 0L)
        assertEquals(20.0, QiblaRules.aged(f, 0L).accuracyM, 1e-9)
        assertEquals(40.0, QiblaRules.aged(f, 10_000L).accuracyM, 1e-9)
        assertEquals(140.0, QiblaRules.aged(f, 60_000L).accuracyM, 1e-9)
        assertEquals(390.0, QiblaRules.aged(f, 61_000L).accuracyM, 1e-9)
        assertEquals(140.0 + 250.0 * 540, QiblaRules.aged(f, 600_000L).accuracyM, 1e-6)
        assertEquals(20.0, QiblaRules.aged(f, -5_000L).accuracyM, 1e-9) // a clock oddity never makes it better
    }

    @Test
    fun `London, approximate, points at once from what the phone knew minutes ago`() {
        val london = QiblaFix(Coordinates(51.507, -0.128), 2_000.0, false, 0L)
        assertTrue(shows(london, 0L))
        assertTrue(shows(london, 5 * 60_000L)) // five minutes old: still far inside 5 degrees
        assertFalse(shows(london, 60 * 60_000L)) // an hour old: could be a flight away, so a new reading is taken
    }

    @Test
    fun `a hotel near the Haram points from a good fresh reading, and needs a new one within seconds`() {
        val hotel = QiblaFix(Coordinates(21.4155, 39.8320), 10.0, true, 0L) // Ajyad, about 1 km from the Kaaba
        assertTrue(shows(hotel, 0L))
        assertFalse(shows(hotel, 60_000L)) // a minute later it may have been carried down the street
    }

    @Test
    fun `beside the Kaaba nothing points, however fresh or exact`() {
        val haram = QiblaFix(Coordinates(21.4210, 39.8262), 5.0, true, 0L)
        assertEquals(QiblaGuidance.Verdict.AT_HARAM, QiblaGuidance.verdict(haram.coordinates, 5.0, true, true))
        assertFalse(shows(haram, 0L))
    }

    @Test
    fun `a reading from Madinah never points in Makkah after the train, nor London after a flight to Jeddah`() {
        val madinah = QiblaFix(Coordinates(24.4672, 39.6111), 20.0, true, 0L)
        // Kept in memory, judged in Makkah three hours later: its error has grown far past what Makkah allows.
        val inMakkah = QiblaRules.aged(madinah, 3 * 60 * 60_000L)
        assertFalse(QiblaGuidance.verdict(Coordinates(21.4155, 39.8320), inMakkah.accuracyM, true, true) == QiblaGuidance.Verdict.SHOW)
        val london = QiblaFix(Coordinates(51.507, -0.128), 2_000.0, false, 0L)
        val afterFlight = QiblaRules.aged(london, 6 * 60 * 60_000L)
        assertTrue(afterFlight.accuracyM > 5_000_000.0)
        assertFalse(QiblaGuidance.verdict(london.coordinates, afterFlight.accuracyM, false, false) == QiblaGuidance.Verdict.SHOW)
    }

    @Test
    fun `a reading that agrees with the last trusted one keeps its claim, one that does not is counted twice`() {
        val anchor = QiblaFix(Coordinates(21.4155, 39.8320), 15.0, true, 0L)
        val wifi = QiblaFix(Coordinates(21.41565, 39.83205), 20.0, true, 600_000L) // about 17 m away
        // Within 5 km of the Kaaba the doubled count stays even when it agrees (review of fab53b0): 2 x 20, not 20.
        assertEquals(40.0, QiblaRules.confirm(wifi, anchor).accuracyM, 1e-9)
        val elsewhere = QiblaFix(Coordinates(21.4165, 39.8320), 20.0, true, 600_000L) // about 110 m away
        assertEquals(40.0, QiblaRules.confirm(elsewhere, anchor).accuracyM, 1e-9)
        assertEquals(40.0, QiblaRules.confirm(wifi, null).accuracyM, 1e-9)
        val approximate = QiblaFix(Coordinates(21.42, 39.83), 2_000.0, false, 0L)
        assertEquals(2_000.0, QiblaRules.confirm(approximate, anchor).accuracyM, 1e-9) // never made better than it claims
    }

    @Test
    fun `the GPS stops on its first reading that agrees with the last trusted one`() {
        val anchor = QiblaFix(Coordinates(21.4155, 39.8320), 15.0, true, 0L)
        val settler = QiblaRules.Settler({ it.accuracyM < 30.0 }, anchor)
        assertTrue(settler.offer(QiblaFix(Coordinates(21.41555, 39.83202), 12.0, true, 1_000L)))
        // Within 5 km: the new reading at twice its claim (24 m) against the anchor's judged 15 m (review of fab53b0).
        assertEquals(24.0, settler.confirmed!!.accuracyM, 1e-9)
        val fresh = QiblaRules.Settler({ it.accuracyM < 30.0 }) // no anchor: two agreeing readings, as before
        assertFalse(fresh.offer(QiblaFix(Coordinates(21.41555, 39.83202), 12.0, true, 1_000L)))
    }

    @Test
    fun `while it looks, a not good enough reading is still finding, and is called not good enough only after`() {
        assertTrue(QiblaRules.finding(Blocker.FINDING, QiblaGuidance.Verdict.SHOW, searching = true))
        assertTrue(QiblaRules.finding(null, QiblaGuidance.Verdict.IMPROVE_FIX, searching = true))
        assertFalse(QiblaRules.finding(null, QiblaGuidance.Verdict.IMPROVE_FIX, searching = false))
        assertFalse(QiblaRules.finding(null, QiblaGuidance.Verdict.NEED_PRECISE, searching = true)) // a real ask, said at once
        assertFalse(QiblaRules.finding(null, QiblaGuidance.Verdict.AT_HARAM, searching = true))
    }

    // --- Review of the everyday change (30 Dec 2026) -------------------------------------------------------------------

    @Test
    fun `the GPS does not stop on a passing reading that disagrees with the last trusted one`() {
        val anchor = QiblaFix(Coordinates(21.4155, 39.8320), 15.0, true, 0L)
        val settler = QiblaRules.Settler({ it.accuracyM < 30.0 }, anchor)
        // About 200 m north: passing on its own claim, but not where the trusted reading was, so it needs a second.
        assertFalse(settler.offer(QiblaFix(Coordinates(21.4173, 39.8320), 12.0, true, 1_000L)))
        assertNull(settler.confirmed)
    }

    @Test
    fun `a reading stopped only by its age counts as none, so far away it never asks for precise location`() {
        val london = QiblaFix(Coordinates(51.507, -0.128), 2_000.0, false, 0L)
        assertTrue(QiblaRules.usable(london, 61_000L) != null) // a minute old in London still points (no 60 s cut-off)
        assertEquals(QiblaGuidance.Verdict.SHOW, QiblaRules.usable(london, 61_000L)!!.let {
            QiblaGuidance.verdict(it.coordinates, it.accuracyM, false, false)
        })
        assertNull(QiblaRules.usable(london, 20 * 60_000L)) // 20 minutes old: no arrow, and no "allow precise location"
        assertNull(QiblaRules.usable(london, 31 * 60_000L)) // past the cap
        val haram = QiblaFix(Coordinates(21.4210, 39.8262), 5.0, true, 0L)
        assertTrue(QiblaRules.usable(haram, 0L) != null)
        assertNull(QiblaRules.usable(haram, 120_000L)) // was "at the Haram" only while fresh
        // Rough from the start is kept, so "not good enough" can be said about it.
        val rough = QiblaFix(Coordinates(21.4155, 39.8320), 150.0, true, 0L)
        assertEquals(150.0, QiblaRules.usable(rough, 0L)!!.accuracyM, 1e-9)
        assertNull(QiblaRules.usable(null, 0L))
    }

    @Test
    fun `once a search has failed with nothing usable, the screen says it could not read the position`() {
        assertEquals(Blocker.UNAVAILABLE, QiblaRules.blocker(false, false, QiblaFixStatus.HAVE, searchFailed = true))
        assertEquals(Blocker.FINDING, QiblaRules.blocker(false, false, QiblaFixStatus.HAVE, searchFailed = false))
        assertNull(QiblaRules.blocker(true, false, QiblaFixStatus.HAVE, searchFailed = true))
        assertNull(QiblaRules.blocker(false, true, QiblaFixStatus.HAVE, searchFailed = true))
    }

    @Test
    fun `the GPS starts at once only near Makkah, where an approximate reading cannot point`() {
        assertTrue(QiblaRules.approximateCannotPoint(Coordinates(21.4155, 39.8320))) // Ajyad
        assertTrue(QiblaRules.approximateCannotPoint(Coordinates(21.3549, 39.9841))) // Arafat, 18 km
        assertFalse(QiblaRules.approximateCannotPoint(Coordinates(21.5433, 39.1728))) // Jeddah, 70 km
        assertFalse(QiblaRules.approximateCannotPoint(Coordinates(24.4672, 39.6111))) // Madinah
        assertFalse(QiblaRules.approximateCannotPoint(Coordinates(51.5074, -0.1278))) // London
    }

    // Movement while the screen is open (30 Dec 2026): an instant jump left the old arrow up to 59° wrong.
    private val ajyadHotel = Coordinates(21.4155, 39.8320)
    private val clockTowersMove = Coordinates(21.4194, 39.8265)

    @Test
    fun a_newer_reading_650_m_away_means_the_phone_has_moved() {
        val held = QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 100_000)
        assertTrue(QiblaRules.movedAway(held, QiblaFix(clockTowersMove, 8.0, precise = true, atElapsedMs = 102_000)))
    }

    @Test
    fun the_same_place_read_again_has_not_moved() {
        val held = QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 100_000)
        assertFalse(QiblaRules.movedAway(held, QiblaFix(Coordinates(21.41555, 39.83205), 10.0, precise = true, atElapsedMs = 102_000)))
    }

    @Test
    fun a_cached_copy_or_older_reading_proves_nothing() {
        val held = QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 100_000)
        assertFalse(QiblaRules.movedAway(held, QiblaFix(clockTowersMove, 8.0, precise = true, atElapsedMs = 100_000)))
        assertFalse(QiblaRules.movedAway(held, QiblaFix(clockTowersMove, 8.0, precise = true, atElapsedMs = 90_000)))
    }

    @Test
    fun one_optimistic_tower_reading_does_not_drop_a_confirmed_fix() {
        // Claims 38 m, really 70 m off: counted at twice its claim (lone), it still agrees with the held reading.
        val held = QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 100_000)
        val nearby = Coordinates(21.4155 + 70.0 / 111_320.0, 39.8320)
        assertFalse(QiblaRules.movedAway(held, QiblaFix(nearby, 38.0, precise = true, atElapsedMs = 101_000)))
    }

    @Test
    fun walking_pace_is_allowed_by_the_ageing_but_a_car_is_not() {
        val held = QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 100_000)
        fun north(m: Double) = Coordinates(21.4155 + m / 111_320.0, 39.8320)
        // 10 s later: walking 14 m agrees; a car at 20 m/s, 200 m, does not.
        assertFalse(QiblaRules.movedAway(held, QiblaFix(north(14.0), 8.0, precise = true, atElapsedMs = 110_000)))
        assertTrue(QiblaRules.movedAway(held, QiblaFix(north(200.0), 8.0, precise = true, atElapsedMs = 110_000)))
    }

    @Test
    fun after_a_move_a_reading_that_still_describes_the_old_place_is_refused_for_two_minutes() {
        val from = QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 100_000)
        val to = QiblaFix(clockTowersMove, 8.0, precise = true, atElapsedMs = 102_000)
        val staleWifi = QiblaFix(ajyadHotel, 30.0, precise = true, atElapsedMs = 104_000)
        assertTrue(QiblaRules.backAtOld(from, to, staleWifi))
        assertFalse(QiblaRules.backAtOld(from, to, QiblaFix(clockTowersMove, 20.0, precise = true, atElapsedMs = 104_000)))
        assertFalse(QiblaRules.backAtOld(from, to, staleWifi.copy(atElapsedMs = 102_000 + QiblaRules.BACK_AT_OLD_MS)))
    }

    @Test
    fun movement_is_checked_within_300_km_of_the_kaaba_only() {
        assertTrue(QiblaRules.checksMovement(ajyadHotel))
        assertTrue(QiblaRules.checksMovement(Coordinates(21.5433, 39.1728))) // Jeddah
        assertFalse(QiblaRules.checksMovement(Coordinates(24.4672, 39.6111))) // Madinah, about 340 km
        assertFalse(QiblaRules.checksMovement(Coordinates(51.5074, -0.1278))) // London
    }

    // Review of fab53b0, 30 Dec 2026.
    @Test
    fun the_phone_default_stays_the_old_point_the_live_watch_knows() {
        fun field(name: String) = com.sajdatime.app.data.SettingsRepository::class.java.getDeclaredField(name)
            .apply { isAccessible = true }.getDouble(null)
        assertEquals(QiblaEngine.MAKKAH_FALLBACK.latitude, field("DEFAULT_LATITUDE"), 0.0)
        assertEquals(QiblaEngine.MAKKAH_FALLBACK.longitude, field("DEFAULT_LONGITUDE"), 0.0)
    }

    @Test
    fun within_5_km_two_agreeing_gps_readings_keep_the_doubled_count() {
        val settler = QiblaRules.Settler(passes = { true })
        assertFalse(settler.offer(QiblaFix(ajyadHotel, 10.0, precise = true, atElapsedMs = 1_000)))
        assertTrue(settler.offer(QiblaFix(ajyadHotel, 10.0, precise = true, atElapsedMs = 2_000)))
        assertEquals(20.0, settler.confirmed!!.accuracyM, 0.0)
    }

    @Test
    fun beyond_5_km_two_agreeing_gps_readings_keep_their_claim() {
        val aziziyahHere = Coordinates(21.4100, 39.8840)
        val settler = QiblaRules.Settler(passes = { true })
        settler.offer(QiblaFix(aziziyahHere, 10.0, precise = true, atElapsedMs = 1_000))
        assertTrue(settler.offer(QiblaFix(aziziyahHere, 10.0, precise = true, atElapsedMs = 2_000)))
        assertEquals(10.0, settler.confirmed!!.accuracyM, 0.0)
    }

    @Test
    fun within_5_km_agreeing_with_the_anchor_doubles_the_new_reading_never_the_anchor_again() {
        val anchor = QiblaFix(ajyadHotel, 20.0, precise = true, atElapsedMs = 1_000) // already a judged, doubled reading
        assertEquals(20.0, QiblaRules.confirm(QiblaFix(ajyadHotel, 10.0, precise = true, atElapsedMs = 2_000), anchor).accuracyM, 0.0)
        assertEquals(30.0, QiblaRules.confirm(QiblaFix(ajyadHotel, 15.0, precise = true, atElapsedMs = 2_000), anchor).accuracyM, 0.0)
    }

    @Test
    fun without_precise_location_a_reading_is_never_better_than_2_km() {
        assertEquals(2_000.0, QiblaRules.honest(QiblaFix(ajyadHotel, 30.0, precise = false, atElapsedMs = 0)).accuracyM, 0.0)
        assertEquals(30.0, QiblaRules.honest(QiblaFix(ajyadHotel, 30.0, precise = true, atElapsedMs = 0)).accuracyM, 0.0)
        assertEquals(3_000.0, QiblaRules.honest(QiblaFix(ajyadHotel, 3_000.0, precise = false, atElapsedMs = 0)).accuracyM, 0.0)
    }

    @Test
    fun near_makkah_a_reading_is_dropped_when_the_screen_closes_elsewhere_kept() {
        assertNull(QiblaRules.keptOnClose(QiblaFix(ajyadHotel, 10.0, precise = true, atElapsedMs = 0)))
        val london = QiblaFix(Coordinates(51.5074, -0.1278), 2_000.0, precise = false, atElapsedMs = 0)
        assertEquals(london, QiblaRules.keptOnClose(london))
        assertNull(QiblaRules.keptOnClose(null))
    }

    @Test
    fun the_saved_place_is_offered_while_finding_only_beyond_240_km() {
        assertTrue(QiblaRules.offersSavedPlace(Coordinates(51.5074, -0.1278))) // London
        assertTrue(QiblaRules.offersSavedPlace(Coordinates(24.4672, 39.6111))) // Madinah, about 340 km
        assertFalse(QiblaRules.offersSavedPlace(Coordinates(21.5433, 39.1728))) // Jeddah, about 73 km
        assertFalse(QiblaRules.offersSavedPlace(null))
    }

    // Final review, 30 Dec 2026: a rough anchor must not make a good reading count worse than it would alone.
    @Test
    fun a_rough_anchor_never_makes_a_good_reading_count_worse_than_alone() {
        val anchor = QiblaFix(ajyadHotel, 40.0, precise = true, atElapsedMs = 1_000)
        assertEquals(20.0, QiblaRules.confirm(QiblaFix(ajyadHotel, 10.0, precise = true, atElapsedMs = 2_000), anchor).accuracyM, 0.0)
        val settler = QiblaRules.Settler(passes = { it.accuracyM <= 45.0 }, anchor = QiblaFix(ajyadHotel, 60.0, precise = true, atElapsedMs = 1_000))
        assertTrue(settler.offer(QiblaFix(ajyadHotel, 20.0, precise = true, atElapsedMs = 2_000)))
        assertEquals(40.0, settler.confirmed!!.accuracyM, 0.0) // 2 x 20, not the anchor's 60
    }

    // Beyond 5 km, where the anchor can still help: a rough anchor caps at the reading alone, and an anchored result that
    // fails keeps the GPS listening (before, one agreeing reading stopped it with the anchor's 60 m).
    @Test
    fun beyond_five_km_a_rough_anchor_caps_at_alone_and_a_failing_result_keeps_listening() {
        val north10km = Coordinates(QiblaEngine.KAABA.latitude + 10_000.0 / 111_320.0, QiblaEngine.KAABA.longitude)
        fun at(m: Double, t: Long) = QiblaFix(north10km, m, precise = true, atElapsedMs = t)
        assertEquals(30.0, QiblaRules.confirm(at(20.0, 2_000), at(30.0, 1_000)).accuracyM, 0.0) // the anchor helps: 30, not 40
        assertEquals(40.0, QiblaRules.confirm(at(20.0, 2_000), at(60.0, 1_000)).accuracyM, 0.0) // capped at alone, not 60
        val settler = QiblaRules.Settler(passes = { it.accuracyM <= 30.0 }, anchor = at(60.0, 1_000))
        assertFalse(settler.offer(at(20.0, 2_000))) // anchored 40 m fails: keep listening
        assertTrue(settler.offer(at(20.0, 3_000))) // two agreeing readings
        assertEquals(20.0, settler.confirmed!!.accuracyM, 0.0)
    }
}
