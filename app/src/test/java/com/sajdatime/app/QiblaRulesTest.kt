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
        // Rough from the start is kept, so "not good enough" can be said about it (judged as it will be 3 s on, 31 Dec 2026).
        val rough = QiblaFix(Coordinates(21.4155, 39.8320), 150.0, true, 0L)
        assertEquals(156.0, QiblaRules.usable(rough, 0L)!!.accuracyM, 1e-9)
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
        val now = 10L * 60 * 60 * 1000
        val read = now - 10 * 60_000L // set from a reading 10 minutes ago in this session
        assertTrue(QiblaRules.offersSavedPlace(Coordinates(51.5074, -0.1278), read, now)) // London
        assertTrue(QiblaRules.offersSavedPlace(Coordinates(24.4672, 39.6111), read, now)) // Madinah, about 340 km
        assertFalse(QiblaRules.offersSavedPlace(Coordinates(21.5433, 39.1728), read, now)) // Jeddah, about 73 km
        assertFalse(QiblaRules.offersSavedPlace(null, read, now))
    }

    // Ali, 31 Dec 2026: offered while finding only when the saved place came from a reading under 30 minutes old in this
    // app session; a searched city or a place from an earlier session is offered only after the search fails.
    @Test
    fun the_saved_place_is_offered_while_finding_only_from_a_recent_reading_in_this_session() {
        val london = Coordinates(51.5074, -0.1278)
        val now = 10L * 60 * 60 * 1000
        assertTrue(QiblaRules.offersSavedPlace(london, now, now))
        assertTrue(QiblaRules.offersSavedPlace(london, now - 29 * 60_000L, now))
        assertFalse(QiblaRules.offersSavedPlace(london, now - 30 * 60_000L, now))
        assertFalse(QiblaRules.offersSavedPlace(london, now - 31 * 60_000L, now))
        assertFalse(QiblaRules.offersSavedPlace(london, null, now)) // a searched city, or set before this session
    }

    // --- Steady or not at all (Ali, 31 Dec 2026): near Makkah a 3 s lead, judged the same by the search and the screen ---

    private fun pointsOnScreen(f: QiblaFix, now: Long): Boolean =
        QiblaRules.usable(f, now)?.let { QiblaGuidance.verdict(it.coordinates, it.accuracyM, f.precise, f.precise) } ==
            QiblaGuidance.Verdict.SHOW

    @Test
    fun the_lead_is_3_s_near_makkah_and_8_s_elsewhere() {
        assertEquals(3_000L, QiblaRules.leadMs(QiblaFix(ajyadHotel, 10.0, true, 0L)))
        assertEquals(3_000L, QiblaRules.leadMs(QiblaFix(Coordinates(21.4224779 - 3_000.0 / 111_320.0, 39.8251832), 10.0, true, 0L)))
        assertEquals(8_000L, QiblaRules.leadMs(QiblaFix(Coordinates(51.5074, -0.1278), 2_000.0, false, 0L)))
    }

    @Test
    fun at_ajyad_claims_of_10_15_and_18_m_point_steadily_25_m_gets_the_notice() {
        // At this point (985 m from the Kaaba) the 5° rule allows a counted 42.5 m: 2 x claim + 6 m (3 s at walking pace)
        // must fit, so up to about 18.25 m points steadily (with the old 8 s lead about 13 m, while up to 21 m flashed).
        val taken = 1_000_000L
        for ((claim, points) in listOf(10.0 to true, 15.0 to true, 18.0 to true, 25.0 to false)) {
            // A lone GPS reading, counted at twice its claim within 5 km of the Kaaba (kept: QiblaRules.amongTowers).
            val fix = QiblaRules.lone(QiblaFix(ajyadHotel, claim, true, taken))
            assertEquals(2 * claim, fix.accuracyM, 1e-9)
            // The search stops on it exactly when the screen points from it: one rule in both places.
            assertEquals("$claim m: the search", points, QiblaRules.holds(fix, taken))
            val shown = (0..300).map { pointsOnScreen(fix, taken + it * 100L) } // every 100 ms for 30 s
            if (points) {
                // Shown at once and without a break for at least the lead: renewing has that long to bring the next one.
                assertTrue("$claim m: steady for 3 s", shown.take(31).all { it })
            } else {
                assertTrue("$claim m: never an arrow", shown.none { it })
            }
        }
    }

    @Test
    fun no_claim_near_makkah_ever_flashes_and_the_search_agrees_with_the_screen() {
        val taken = 1_000_000L
        val step = 250L // screen reads every 250 ms for 30 s (finer steps only made this test slow)
        for (place in listOf(ajyadHotel, Coordinates(21.4224779 - 3_000.0 / 111_320.0, 39.8251832))) {
            var claim = 2.0
            while (claim <= 80.0) {
                val fix = QiblaRules.lone(QiblaFix(place, claim, true, taken))
                val shown = (0..120).map { pointsOnScreen(fix, taken + it * step) }
                val first = shown.indexOf(true)
                if (first >= 0) {
                    // Shown from the moment it is taken, in one unbroken run of at least the lead, and never again after.
                    assertEquals("$claim m at $place starts at once", 0, first)
                    val run = shown.indexOf(false).let { if (it < 0) shown.size else it }
                    assertTrue("$claim m at $place: shown only ${run * step} ms", run * step >= QiblaRules.LEAD_NEAR_MS)
                    assertTrue("$claim m at $place: shown again after going", shown.drop(run).none { it })
                }
                assertEquals("$claim m at $place: the search and the screen disagree", first == 0, QiblaRules.holds(fix, taken))
                claim += 0.5
            }
        }
    }

    @Test
    fun at_ajyad_a_claim_that_cannot_hold_the_lead_is_a_rough_reading_not_none() {
        // 19 to 21 m pointed for a moment before (2 x claim fits 42.5 m now, not in 3 s): the screen must say "not exact
        // enough" about it, not "could not read" as if there were no reading (review, 31 Dec 2026).
        for (claim in listOf(19.0, 20.0, 21.0)) {
            val fix = QiblaRules.lone(QiblaFix(ajyadHotel, claim, true, 1_000_000L))
            val judged = QiblaRules.usable(fix, 1_000_000L)
            assertTrue("$claim m", judged != null)
            assertEquals("$claim m", QiblaGuidance.Verdict.IMPROVE_FIX,
                QiblaGuidance.verdict(judged!!.coordinates, judged.accuracyM, true, true))
        }
    }

    @Test
    fun a_reading_taken_in_by_the_screen_after_its_own_time_still_holds_for_the_lead_or_does_not_point() {
        // A reading from the phone's cache, taken in 2 s after it was made: judged from that moment.
        val made = 1_000_000L
        val heldFrom = made + 2_000L
        for (claim in listOf(10.0, 15.0, 16.0, 17.0)) {
            val fix = QiblaRules.lone(QiblaFix(ajyadHotel, claim, true, made)).copy(heldFromMs = heldFrom)
            val shown = (0..200).map { pointsOnScreen(fix, heldFrom + it * 50L) }
            if (shown.first()) assertTrue("$claim m", shown.take(QiblaRules.LEAD_NEAR_MS.toInt() / 50 + 1).all { it })
            else assertTrue("$claim m", shown.none { it })
        }
        // Good when made, too old by the time it was taken in: it counts as none (no "not good enough", no precise question).
        val late = QiblaRules.lone(QiblaFix(ajyadHotel, 10.0, true, made)).copy(heldFromMs = made + 9_000L)
        assertNull(QiblaRules.usable(late, made + 9_000L))
    }

    /**
     * The Qibla screen at the Ajyad hotel for 40 s in 50 ms steps, as SajdaViewModel and LocationRepository.qiblaFix work
     * together, in short. Android hands each GPS reading over [lateMs] late (by turns). [keeps]: as since 2 Jan 2027, the GPS
     * listened to throughout and a showing arrow kept by QiblaRules.carried. Not [keeps]: as before, each renewal a new search that
     * stops the GPS on a good reading, judges it again as the screen takes it, a moment later, and waits for the network (no
     * use near Makkah) if it fell short then. Left out: the cache and the settling before a first arrow. [silentFromMs]: no reading after it.
     */
    private fun screenOver(claims: List<Double>, lateMs: List<Long>, keeps: Boolean, networkMs: Long = 20_000L, silentFromMs: Long = Long.MAX_VALUE): List<Boolean> {
        val start = 1_000_000L
        var held: QiblaFix? = null
        var searchedFrom = start
        var waitsUntil = 0L
        var clock = start
        fun search() = QiblaRules.Settler({ QiblaRules.holds(it, clock + 50L) }, held)
        var settler = search()
        val arrivals = (0 until 40).filter { it * 1_000L < silentFromMs }.associate { n ->
            val taken = start + n * 1_000L
            ((taken + lateMs[n % lateMs.size] - start) / 50L).toInt() to QiblaFix(ajyadHotel, claims[n % claims.size], true, taken)
        }
        return (0 until 800).map { step ->
            val now = start + step * 50L
            clock = now
            val showing = held?.takeIf { pointsOnScreen(it, now) }
            val raw = arrivals[step]
            if (keeps && showing != null) {
                raw?.let { QiblaRules.carried(it, showing, now) }?.let { held = it }
            } else if (now >= waitsUntil && raw != null && raw.atElapsedMs >= searchedFrom - 1_000L && held?.let { QiblaRules.holds(it, now) } != true) {
                // The start as in the app (judged, then Settler), with nothing in memory on a first visit. Before the fix one reading was enough.
                val new = if (!keeps) QiblaRules.lone(raw) else QiblaRules.judged(raw, "gps", held).takeIf { QiblaRules.holds(it, now + 50L) }
                    ?: if (settler.offer(raw)) settler.confirmed!! else null
                if (new != null && QiblaRules.holds(new, now)) {
                    val taken = now + 5L // the hand over to the screen
                    held = QiblaRules.keptFix(new.copy(heldFromMs = taken), held, taken, QiblaRules.SHOWN_MAX_MS) { pointsOnScreen(it, taken) }
                    waitsUntil = now + if (QiblaRules.holds(new, taken)) 1_000L else networkMs
                    searchedFrom = waitsUntil
                    settler = search()
                }
            }
            held?.let { pointsOnScreen(it, now) } == true
        }
    }

    private fun breaks(shown: List<Boolean>): Int = shown.drop(shown.indexOf(true).coerceAtLeast(0)).count { !it }

    @Test
    fun an_arrow_near_makkah_is_kept_by_readings_that_come_late() {
        // 2 Jan 2027: at 18 m the arrow went off and on with fresh readings at hand. 17 m twice first, which has more to spare: that starts one
        // (one 17 m and then only 18 m handed over late gives the notice; before the fix it gave an arrow for a few seconds, off and on).
        for (claims in listOf(listOf(17.0, 17.0) + List(38) { 18.0 }, listOf(16.0, 18.0, 18.0, 18.0), listOf(17.0, 18.0, 18.0), listOf(17.0, 17.0, 21.0))) {
            for (late in listOf(listOf(100L), listOf(300L), listOf(600L), listOf(50L, 250L, 400L), listOf(50L, 950L, 300L, 700L))) {
                for (network in listOf(200L, 3_000L, 20_000L)) {
                    val now = screenOver(claims, late, keeps = true, networkMs = network)
                    assertTrue("$claims, late by $late ms: an arrow", now.any { it })
                    assertEquals("$claims, late by $late ms, network after $network ms", 0, breaks(now))
                }
            }
        }
        val before = screenOver(listOf(17.0) + List(39) { 18.0 }, listOf(300L), keeps = false)
        assertTrue("the old way loses it: otherwise this test proves nothing", breaks(before) > 0)
    }

    @Test
    fun what_was_steady_near_makkah_stays_steady_and_starts_no_later() {
        for (claim in listOf(10.0, 15.0, 17.0, 18.0)) for (late in listOf(0L, 100L, 200L)) {
            val before = screenOver(listOf(claim), listOf(late), keeps = false)
            val after = screenOver(listOf(claim), listOf(late), keeps = true)
            assertTrue("$claim m: an arrow", before.any { it } && after.any { it })
            assertTrue("$claim m, $late ms late: a second later at most, for the second reading", after.indexOf(true) - before.indexOf(true) in 0..20)
            assertEquals("$claim m, $late ms late", 0, breaks(after))
        }
    }

    @Test
    fun keeping_an_arrow_never_starts_one_and_rough_claims_still_get_the_notice() {
        for (claim in listOf(19.0, 21.0, 25.0)) for (late in listOf(0L, 300L, 900L)) {
            assertTrue("$claim m never starts one", screenOver(listOf(claim), listOf(late), keeps = true).none { it })
            // A good start, then rough claims only: the arrow ends by the age of the good reading, as if nothing had come.
            val rough = screenOver(listOf(17.0, 17.0) + List(38) { claim }, listOf(100L), keeps = true)
            assertTrue(rough.any { it })
            assertEquals("17 m, then $claim m", screenOver(listOf(17.0), listOf(100L), keeps = true, silentFromMs = 2_000L), rough)
        }
    }

    @Test
    fun when_the_gps_goes_silent_the_arrow_ends_as_it_did_before() {
        for (claim in listOf(10.0, 15.0, 18.0)) {
            val shown = screenOver(listOf(claim), listOf(100L), keeps = true, silentFromMs = 10_000L)
            val last = QiblaRules.lone(QiblaFix(ajyadHotel, claim, true, 1_009_000L))
            val end = (0..60_000L step 50L).first { !pointsOnScreen(last, 1_009_000L + it) } + 9_000L
            assertEquals("$claim m: gone when the last reading ages out", end, shown.lastIndexOf(true) * 50L + 50L)
        }
    }

    @Test
    fun what_may_keep_an_arrow_near_makkah() {
        val t = 1_000_000L
        val showing = QiblaRules.lone(QiblaFix(ajyadHotel, 17.0, true, t)).copy(heldFromMs = t)
        val now = t + 3_200L
        fun raw(claim: Double, at: Coordinates = ajyadHotel, taken: Long = t + 3_000L) = QiblaFix(at, claim, true, taken)
        val kept = QiblaRules.carried(raw(18.0), showing, now)!!
        assertEquals("counted double, as everywhere within 5 km", 36.0, kept.accuracyM, 1e-9)
        assertEquals("it keeps the arrow's own start", t, kept.heldFromMs)
        assertNull("19 m could not start an arrow, so it may not keep one", QiblaRules.carried(raw(19.0), showing, now))
        assertNull("the same reading again", QiblaRules.carried(raw(17.0, taken = t), showing, now))
        assertNull("the one in hand points no more", QiblaRules.carried(raw(10.0, taken = t + 20_000L), showing, t + 20_000L))
        assertNull("rougher now than the one in hand: the arrow would end earlier", QiblaRules.carried(raw(18.0, taken = t + 500L), showing, t + 600L))
        fun south(m: Double) = Coordinates(ajyadHotel.latitude - m / 111_320.0, ajyadHotel.longitude)
        assertNull("70 m away: the phone has moved (40 m aged and 20)", QiblaRules.carried(raw(10.0, at = south(70.0)), showing, now))
        // A reading delivered so late that it is past the 5 degree line by now.
        assertNull(QiblaRules.carried(raw(18.0, taken = t + 1L), showing, t + 4_200L))
        // 35 m nearer the Kaaba the line is nearer too: counts no worse than the one showing, yet past 5 degrees there by now.
        val nearer = Coordinates(ajyadHotel.latitude + 25.0 / 111_320.0, ajyadHotel.longitude - 25.0 / 103_600.0)
        val sixteen = QiblaRules.lone(QiblaFix(ajyadHotel, 16.0, true, t)).copy(heldFromMs = t)
        assertTrue("the one showing still points", pointsOnScreen(sixteen, t + 4_900L))
        assertNull(QiblaRules.carried(raw(16.0, at = nearer, taken = t + 100L), sixteen, t + 4_900L))
        assertTrue("in time it does", QiblaRules.carried(raw(16.0, at = nearer, taken = t + 100L), sixteen, t + 4_000L) != null)
        // Further than 3 km out nothing is kept this way, whatever it claims.
        val jeddah = Coordinates(21.4858, 39.1925)
        val there = QiblaFix(jeddah, 20.0, true, t)
        assertNull(QiblaRules.carried(QiblaFix(jeddah, 10.0, true, t + 1_000L), there, t + 1_100L))
        // At the Haram no reading points, so none keeps an arrow.
        val edge = Coordinates(21.4225 - 300.0 / 111_320.0, 39.8262)
        assertNull(QiblaRules.carried(raw(5.0, at = edge), QiblaFix(edge, 10.0, true, t), now))
    }

    @Test
    fun one_reading_that_disagrees_takes_the_arrow_away_whatever_came_before() {
        val t = 1_000_000L
        val showing = QiblaRules.lone(QiblaFix(ajyadHotel, 10.0, true, t)).copy(heldFromMs = t)
        val away = QiblaFix(clockTowersMove, 10.0, true, t + 1_000L)
        assertNull("the first one", QiblaRules.arrowAfter(showing, away, t + 1_100L))
        val renewed = QiblaRules.arrowAfter(showing, QiblaFix(ajyadHotel, 10.0, true, t + 1_000L), t + 1_100L)!!
        assertEquals("one that agrees renews it", t + 1_000L, renewed.atElapsedMs)
        assertNull("and the next one that does not ends it", QiblaRules.arrowAfter(renewed, away.copy(atElapsedMs = t + 2_000L), t + 2_100L))
        assertEquals("a rough one that fits both places changes nothing", showing, QiblaRules.arrowAfter(showing, QiblaFix(ajyadHotel, 400.0, true, t + 1_000L), t + 1_100L))
        assertEquals("nor one from before", showing, QiblaRules.arrowAfter(showing, away.copy(atElapsedMs = t - 500L), t + 100L))
    }

    @Test
    fun one_gps_reading_by_itself_starts_no_arrow_near_makkah_unless_the_last_place_agrees() {
        val now = 1_000_000L
        val shows = { f: QiblaFix -> QiblaRules.holds(f, now) }
        val fresh = QiblaFix(ajyadHotel, 8.0, true, now)
        val anchor = QiblaFix(ajyadHotel, 20.0, true, now - 20_000L)
        val stray = fresh.copy(coordinates = Coordinates(ajyadHotel.latitude - 200.0 / 111_320.0, ajyadHotel.longitude))
        assertTrue("so is the stray", shows(QiblaRules.lone(stray)))
        assertTrue("good enough by its claim: otherwise this proves nothing", shows(QiblaRules.lone(fresh)))
        assertFalse("nothing known before", shows(QiblaRules.judged(fresh, "gps", null)))
        assertTrue("where the arrow last was", shows(QiblaRules.judged(fresh, "gps", anchor)))
        assertFalse("a stray, or a new place: two must agree first", shows(QiblaRules.judged(stray, "gps", anchor)))
        val settler = QiblaRules.Settler(shows, anchor)
        assertFalse(settler.offer(stray))
        assertTrue("and two that agree do start it", settler.offer(stray.copy(atElapsedMs = now + 1_000L)))
        // The end of a 20 s search: true readings too rough to pass, and one reflection with the best claim.
        val search = QiblaRules.Settler(shows)
        repeat(5) { search.offer(QiblaFix(ajyadHotel, 25.0, true, now - 5_000L + it * 1_000L)) }
        assertFalse("a rough one is given as it is, for the notice", shows(search.result()!!))
        assertEquals("with its own figure", 50.0, search.result()!!.accuracyM, 0.0)
        assertFalse(search.offer(stray))
        assertFalse("the best claim alone draws no arrow", shows(search.result()!!))
        val london = QiblaFix(Coordinates(51.5074, -0.1278), 15.0, true, now)
        assertTrue("away from Makkah one is enough, as before", shows(QiblaRules.judged(london, "gps", null)))
        assertTrue(shows(QiblaRules.Settler({ false }).also { it.offer(london) }.result()!!))
    }

    /**
     * Accuracy wins (Ali, 2 Jan 2027). A model, not the loop itself (the device tests do that), over 60 made up walks, rides, strays and
     * silences near Makkah in 50 ms steps: readings 0.4 to 2.5 s apart, up to 0.9 s late, claims of 5 to 60 m. The start of an
     * arrow is the real one (QiblaRules.judged on the reading Android remembers, Settler on the new ones, the floor after a drop). Beside it the
     * way before, with its own arrows (60 and not more because of the time: about 25 s, 300 took 125): one look every 2 s, and after a drop a start from the very reading that made it.
     */
    @Test
    fun near_makkah_no_arrow_outlives_a_reading_that_disagrees() {
        val (new, old) = modelled(listOf(20270102, 1, 2, 3), passing = false)
        assertTrue("enough to mean something", new.sumOf { it.steps } > 10_000 && new.sumOf { it.drops } > 40 && old.sumOf { it.drops } > 20)
        println("over 5 degrees wrong, of the steps with an arrow: now ${new.sumOf { it.wrongSteps }} of ${new.sumOf { it.steps }}, before ${old.sumOf { it.wrongSteps }} of ${old.sumOf { it.steps }}; worst ${new.maxOf { it.worst }}, before ${old.maxOf { it.worst }}")
        assertEquals("never over 5 degrees wrong", 0, new.sumOf { it.wrongSteps })
        assertTrue("the way before was wrong far more: otherwise this proves nothing", old.sumOf { it.wrongSteps } > 100 && old.maxOf { it.worst } > 7)
    }

    /**
     * Driving past the Kaaba 700 m off, where a distance turns the arrow most: a stray behind a fast car can fit its speed for one
     * reading, so here it is not never, only far less than before (2 Jan 2027).
     */
    @Test
    fun driving_past_close_in_the_arrow_is_wrong_far_less_than_before() {
        val (new, old) = modelled(listOf(1, 2, 3), passing = true)
        println("passing close in, over 5 degrees wrong: now ${new.sumOf { it.wrongSteps }} of ${new.sumOf { it.steps }}, before ${old.sumOf { it.wrongSteps }} of ${old.sumOf { it.steps }}; worst ${new.maxOf { it.worst }}, before ${old.maxOf { it.worst }}")
        assertTrue(new.sumOf { it.steps } > 2_000)
        assertTrue(new.sumOf { it.wrongSteps } * 5 < old.sumOf { it.wrongSteps })
    }

    private class Way(val fix: Boolean) {
        var arrow: QiblaFix? = null
        var anchor: QiblaFix? = null
        var floor = 0L
        var looked = 0L
        var settler: QiblaRules.Settler? = null
        var droppedBy: QiblaFix? = null
        var drops = 0
        var wrongSteps = 0
        var worst = 0.0
        var steps = 0

        fun take(reading: QiblaFix, now: Long) {
            val had = arrow
            if (had != null) {
                val after = when {
                    fix -> QiblaRules.arrowAfter(had, reading, now)
                    now - looked < 2_000L -> had
                    else -> had.takeUnless { QiblaRules.movedAway(had, reading) }.also { looked = now }
                }
                arrow = after
                if (after != null) { if (after !== had) anchor = after; return }
                if (fix) assertTrue("only a reading that disagrees ends it", QiblaRules.movedAway(had, reading))
                drops++
                droppedBy = reading
                floor = reading.atElapsedMs + if (fix) 1 else 0
                settler = null
                if (fix) return
            }
            if (reading.atElapsedMs < floor) return
            val passes = { f: QiblaFix -> QiblaRules.holds(f, now) }
            // Before: the remembered reading, the very one that ended the last arrow, was enough counted double; else two that agree.
            val remembered = if (fix || reading !== droppedBy) QiblaRules.judged(reading, "gps", anchor) else QiblaRules.confirm(reading, anchor)
            val s = settler ?: QiblaRules.Settler({ QiblaRules.holds(it, it.atElapsedMs + 300L) }, anchor).also { settler = it }
            val start = remembered.takeIf(passes) ?: if (s.offer(reading)) s.confirmed?.takeIf(passes) else null
            if (start != null) {
                arrow = start.copy(heldFromMs = now)
                anchor = arrow
                looked = now
                settler = null
            }
        }
    }

    /** [passing]: along a line 700 m south of the Kaaba; otherwise from the hotel straight away from it. */
    private fun modelled(seeds: List<Int>, passing: Boolean): Pair<List<Way>, List<Way>> {
        fun along(metres: Double, side: Double) = if (passing) {
            Coordinates(QiblaEngine.KAABA.latitude - (700.0 + side) / 111_320.0, QiblaEngine.KAABA.longitude + (metres - 400.0) / 103_600.0)
        } else {
            Coordinates(ajyadHotel.latitude - metres / 111_320.0, ajyadHotel.longitude + side / 103_600.0)
        }
        val new = mutableListOf<Way>()
        val old = mutableListOf<Way>()
        for (seed in seeds) {
          val random = kotlin.random.Random(seed)
          val speeds = kotlin.random.Random(seed + 1)
          repeat(15) { run ->
            var x = 0.0
            val speed = random.nextDouble(0.0, 34.0).takeIf { random.nextBoolean() } ?: 0.0
            var at = 1_000_000L
            var handedOver = at
            val readings = List(40) {
                val gap = random.nextLong(400, 2_500)
                at += gap
                x += speed * gap / 1000.0
                val stray = if (random.nextInt(100) < 15) random.nextDouble(-200.0, 200.0) else 0.0
                val place = along(x + stray, random.nextDouble(-8.0, 8.0))
                QiblaFix(place, random.nextDouble(5.0, if (random.nextBoolean()) 18.0 else 60.0), true, at, speedMps = if (run % 3 == 0) 0.0 else maxOf(0.0, speed + speeds.nextDouble(-1.0, 1.0))) to
                    maxOf(handedOver + 1, at + random.nextLong(20, 900)).also { handedOver = it } // late, but in order
            }
            val ways = listOf(Way(true).also { new += it }, Way(false).also { old += it })
            val delivered = mutableListOf<QiblaFix>()
            var next = 0
            var checked: QiblaFix? = null
            var now = readings.first().second
            while (now <= readings.last().second + 2_000L) {
                ways.forEach { w -> w.arrow = w.arrow?.takeIf { pointsOnScreen(it, now) } }
                while (next < readings.size && readings[next].second <= now) {
                    val reading = readings[next++].first
                    delivered += reading
                    ways.forEach { it.take(reading, now) }
                }
                val truly = QiblaEngine.bearingToKaaba(along(speed * (now - 1_000_000L) / 1000.0, 0.0))
                for (w in ways) w.arrow?.let { a ->
                    w.steps++
                    val off = abs(QiblaEngine.relativeTurn(truly, QiblaEngine.bearingToKaaba(a.coordinates)))
                    w.worst = maxOf(w.worst, off)
                    if (off > 5) w.wrongSteps++
                }
                ways[0].arrow?.let { arrow ->
                    if (arrow !== checked) {
                        checked = arrow
                        assertTrue("run $run: too rough to start one", QiblaRules.holds(arrow, arrow.atElapsedMs))
                        assertTrue("run $run: past 5 degrees at its age", pointsOnScreen(arrow, now))
                    }
                    assertTrue("run $run: a newer reading disagrees", delivered.none { QiblaRules.movedAway(arrow, it) })
                    ways[0].droppedBy?.let { assertTrue("run $run: an arrow from the reading that ended the last one", arrow.atElapsedMs > it.atElapsedMs) }
                }
                now += 50L
            }
        }
        }
        return new to old
    }

    /** A car at 40 km/h with claims of 4 m: 11 m from one reading to the next, where 4 + 4 m do not reach (2 Jan 2027). */
    @Test
    fun close_to_the_kaaba_readings_from_a_car_start_and_keep_the_arrow() {
        val t = 1_000_000L
        fun on(metres: Double, claim: Double, seconds: Int) =
            QiblaFix(Coordinates(ajyadHotel.latitude - metres / 111_320.0, ajyadHotel.longitude), claim, true, t + seconds * 1_000L)
        fun settler() = QiblaRules.Settler({ QiblaRules.holds(it, t + 1_100L) })
        val car = settler()
        assertFalse(car.offer(on(0.0, 4.0, 0)))
        assertTrue("11 m on", car.offer(on(11.0, 4.0, 1)))
        assertEquals("counted double", 8.0, car.confirmed!!.accuracyM, 0.0)
        assertEquals(on(11.0, 4.0, 1).coordinates, car.confirmed!!.coordinates)
        assertFalse("40 m on: a stray, or too fast to tell", settler().run { offer(on(0.0, 4.0, 0)); offer(on(40.0, 4.0, 1)) })
        val silent = QiblaRules.Settler({ QiblaRules.holds(it, t + 18_100L) })
        silent.offer(on(0.0, 15.0, 0))
        assertFalse("18 s of silence and a reading 95 m away: the first no longer points, so it vouches for nothing", silent.offer(on(95.0, 15.0, 18)))
        val showing = on(0.0, 8.0, 0).copy(heldFromMs = t)
        val kept = QiblaRules.arrowAfter(showing, on(15.0, 4.0, 1), t + 1_100L)!!
        assertEquals("the arrow moves on with the car", on(15.0, 4.0, 1).coordinates, kept.coordinates)
        assertEquals(8.0, kept.accuracyM, 0.0)
        assertEquals(t, kept.heldFromMs)
        assertNull("19 m on it is a move", QiblaRules.arrowAfter(showing, on(19.0, 4.0, 1), t + 1_100L))
    }

    /** The GPS's own speed tells a car from a stray (QiblaRules.movedOn, 2 Jan 2027). */
    @Test
    fun the_speed_the_gps_measures_keeps_a_cars_arrow_and_no_strays() {
        val t = 1_000_000L
        fun on(metres: Double, seconds: Int, speed: Double, claim: Double = 4.0) =
            QiblaFix(Coordinates(ajyadHotel.latitude - metres / 111_320.0, ajyadHotel.longitude), claim, true, t + seconds * 1_000L, speedMps = speed)
        fun after(first: QiblaFix, second: QiblaFix) = QiblaRules.arrowAfter(QiblaRules.lone(first), second, second.atElapsedMs + 100L)
        assertNull("40 km/h, one reading missing, no speed: looks like a move", after(on(0.0, 0, 0.0), on(22.0, 2, 0.0)))
        assertEquals(on(22.0, 2, 11.0).coordinates, after(on(0.0, 0, 11.0), on(22.0, 2, 11.0))!!.coordinates)
        assertTrue("60 km/h, claims of 3 m, one missing", after(on(0.0, 0, 16.7, 3.0), on(33.4, 2, 16.7, 3.0)) != null)
        assertTrue("120 km/h", after(on(0.0, 0, 33.0), on(33.0, 1, 33.0)) != null)
        assertNull("standing still, a stray with a speed of its own", after(on(0.0, 0, 0.0), on(40.0, 1, 30.0)))
        assertNull("in the car, a stray", after(on(0.0, 0, 11.0), on(120.0, 1, 11.0)))
        // Between towers: a reading too rough to take over, and the car driven on. Speed does not excuse the old arrow.
        assertNull("80 km/h, then a claim of 20 m", after(on(0.0, 0, 22.0), on(88.0, 4, 22.0, 20.0)))
        assertNull("a tunnel, then a stray 220 m the wrong way", after(on(0.0, 0, 22.0, 3.0), on(-220.0, 10, 22.0, 3.0)))
        val tunnel = QiblaRules.Settler({ QiblaRules.holds(it, t + 10_100L) })
        tunnel.offer(on(0.0, 0, 22.0, 3.0))
        assertFalse("nor does it start one", tunnel.offer(on(-220.0, 10, 22.0, 3.0)))
        val start = QiblaRules.Settler({ QiblaRules.holds(it, t + 1_100L) })
        assertFalse(start.offer(on(0.0, 0, 33.0)))
        assertTrue("and two readings start one", start.offer(on(33.0, 1, 33.0)))
        // Beyond 3 km speed counts for nothing: as in 1.8.3.
        val far = Coordinates(QiblaEngine.KAABA.latitude - 0.1, QiblaEngine.KAABA.longitude)
        val a = QiblaFix(far, 4.0, true, t, speedMps = 33.0)
        val b = a.copy(coordinates = Coordinates(far.latitude - 30.0 / 111_320.0, far.longitude), atElapsedMs = t + 1_000L)
        assertTrue(QiblaRules.movedOn(a, b))
        assertFalse("which within 3 km it would not be", QiblaRules.movedOn(on(0.0, 0, 33.0), on(30.0, 1, 33.0)))
    }

    /** Speeds a phone might get wrong (the other session's Fable, 2 Jan 2027). */
    @Test
    fun a_false_speed_lets_no_stray_in_from_far_off() {
        val t = 1_000_000L
        fun on(metres: Double, ms: Long, speed: Double) =
            QiblaFix(Coordinates(ajyadHotel.latitude - metres / 111_320.0, ajyadHotel.longitude), 4.0, true, t + ms, speedMps = speed)
        fun after(first: QiblaFix, second: QiblaFix) = QiblaRules.arrowAfter(QiblaRules.lone(first), second, second.atElapsedMs + 100L)
        assertNull("both claim 1000 m/s, a reflection 150 m off", after(on(0.0, 0, 1_000.0), on(150.0, 2_500, 1_000.0)))
        assertTrue("what the limit allows", after(on(0.0, 0, 1_000.0), on(100.0, 2_500, 1_000.0)) != null)
        assertNull("only the stray has a speed", after(on(0.0, 0, 0.0), on(60.0, 2_500, 30.0)))
        assertNull("only the one before had, from the drive that has just ended", after(on(0.0, 0, 30.0), on(60.0, 2_500, 0.0)))
        assertEquals(11.0, QiblaRules.trustedSpeed(11.0, null), 0.0)
        assertEquals(11.0, QiblaRules.trustedSpeed(11.0, 0.5), 0.0)
        for ((speed, error) in listOf(11.0 to 5.0, -1.0 to null, Double.NaN to null, Double.POSITIVE_INFINITY to null, 11.0 to Double.NaN, 0.0 to 0.1)) {
            assertEquals("$speed, out by $error", 0.0, QiblaRules.trustedSpeed(speed, error), 0.0)
        }
    }

    /** Good when taken, a fraction too late to draw from: it still vouches for the next, and never draws an arrow itself. */
    @Test
    fun on_a_first_visit_readings_a_little_late_still_start_an_arrow() {
        for (claims in listOf(listOf(17.0, 18.0, 18.0), listOf(16.0, 18.0, 18.0, 18.0), listOf(18.0, 17.0))) for (late in listOf(100L, 300L, 600L)) {
            val first = screenOver(claims, listOf(late), keeps = true).indexOf(true)
            assertTrue("$claims, $late ms late: first arrow at ${first * 50} ms", first in 0..100)
        }
        var now = 1_000_300L
        val search = QiblaRules.Settler({ QiblaRules.holds(it, now) })
        assertFalse(search.offer(QiblaFix(ajyadHotel, 18.0, true, 1_000_000L)))
        now += 1_000L
        assertFalse("18 m, 0.3 s late, twice: still the notice", search.offer(QiblaFix(ajyadHotel, 18.0, true, 1_001_000L)))
        now += 1_000L
        assertFalse("19 m vouches for nothing", QiblaRules.Settler({ QiblaRules.holds(it, now) }).run {
            offer(QiblaFix(ajyadHotel, 19.0, true, 1_001_000L)); offer(QiblaFix(ajyadHotel, 17.0, true, 1_002_000L))
        })
        val stray = QiblaRules.Settler({ QiblaRules.holds(it, now) })
        stray.offer(QiblaFix(ajyadHotel, 18.0, true, 1_001_000L))
        assertFalse("a late one vouches for no stray", stray.offer(QiblaFix(Coordinates(ajyadHotel.latitude - 60.0 / 111_320.0, ajyadHotel.longitude), 10.0, true, 1_002_000L)))
        assertTrue(search.offer(QiblaFix(ajyadHotel, 17.0, true, 1_002_000L)))
        assertEquals(34.0, search.confirmed!!.accuracyM, 0.0)
    }

    /** Dropped at the 3 km line: two readings out there start the next arrow, with no 20 s of search. */
    @Test
    fun beyond_three_km_two_readings_from_a_car_end_the_search_too() {
        val t = 1_000_000L
        fun out(metres: Double, seconds: Int) = QiblaFix(Coordinates(QiblaEngine.KAABA.latitude - metres / 111_195.0, QiblaEngine.KAABA.longitude), 4.0, true, t + seconds * 1_000L)
        val search = QiblaRules.Settler({ QiblaRules.holds(it, t + 1_100L) })
        assertFalse(search.offer(out(3_010.0, 0)))
        assertTrue(search.offer(out(3_021.0, 1)))
    }

    /** Driving out across the 3 km line (QiblaRules.closeIn): the arrow goes along. */
    @Test
    fun a_car_driving_out_takes_its_arrow_along() {
        val t = 1_000_000L
        fun out(metres: Double) = Coordinates(QiblaEngine.KAABA.latitude + metres / 111_195.0, QiblaEngine.KAABA.longitude)
        val last = QiblaFix(out(2_995.0), 8.0, true, t, heldFromMs = t)
        val first = QiblaFix(out(3_008.0), 4.0, true, t + 1_000L)
        val kept = QiblaRules.arrowAfter(last, first, t + 1_100L)!!
        assertEquals(first.coordinates, kept.coordinates)
        assertFalse("and from there on nothing listens", QiblaRules.listensOn(kept, null, atHaram = false))
        val before = QiblaFix(out(3_008.0), 8.0, true, t, heldFromMs = t, speedMps = 11.0)
        val inside = QiblaFix(out(2_986.0), 4.0, true, t + 2_000L, speedMps = 11.0)
        assertEquals("and in", inside.coordinates, QiblaRules.carried(inside, before, t + 2_100L)!!.coordinates)
        assertNull("not a stray from out there", QiblaRules.carried(inside.copy(coordinates = out(2_900.0)), before, t + 2_100L))
        val stray = first.copy(coordinates = out(6_000.0))
        assertNull("a stray out there ends the arrow as any other", QiblaRules.arrowAfter(last, stray, t + 1_100L))
    }

    /** All of 2 Jan 2027 ends 3 km from the Kaaba; further out as in 1.8.3. */
    @Test
    fun further_out_one_gps_reading_still_points_and_nothing_listens() {
        for ((km, close) in listOf(2.9 to true, 3.1 to false, 20.0 to false)) {
            val place = Coordinates(QiblaEngine.KAABA.latitude + km * 1000 / 111_195.0, QiblaEngine.KAABA.longitude)
            val fix = QiblaFix(place, 10.0, true, 1_000_000L)
            assertEquals("$km km", close, QiblaRules.closeIn(place))
            assertEquals("$km km: listens", close, QiblaRules.listensOn(fix, null, atHaram = false))
            assertEquals("$km km: one reading points", !close, QiblaRules.holds(QiblaRules.judged(fix, "gps", null), 1_000_000L))
            assertEquals("$km km: after a search", !close, QiblaRules.holds(QiblaRules.Settler({ false }).also { it.offer(fix) }.result()!!, 1_000_000L))
        }
    }

    @Test
    fun the_gps_is_listened_to_only_close_to_the_kaaba() {
        val makkah = QiblaFix(ajyadHotel, 20.0, true, 1L)
        val london = Coordinates(51.5, -0.12)
        val jeddah = Coordinates(21.4858, 39.1925)
        assertTrue(QiblaRules.listensOn(makkah, null, atHaram = false))
        assertTrue("a saved place in Makkah, nothing read yet", QiblaRules.listensOn(null, ajyadHotel, atHaram = false))
        assertTrue("landed in Makkah with London saved", QiblaRules.listensOn(makkah, london, atHaram = false))
        assertFalse("at the Haram", QiblaRules.listensOn(makkah, ajyadHotel, atHaram = true))
        assertFalse("home in London with Makkah still saved", QiblaRules.listensOn(QiblaFix(london, 20.0, true, 1L), ajyadHotel, atHaram = false))
        assertFalse("driven out of the ring", QiblaRules.listensOn(QiblaFix(jeddah, 20.0, true, 1L), ajyadHotel, atHaram = false))
        assertFalse(QiblaRules.listensOn(null, london, atHaram = false))
        assertFalse(QiblaRules.listensOn(null, null, atHaram = false))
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

    // --- 1.9.0 (Ali, 31 Dec 2026): near Makkah a reading that is not the GPS's own speaks but never points ---------------

    @Test
    fun near_makkah_a_network_reading_never_points_whatever_it_claims() {
        val t = 1_000_000L
        val places = mapOf(
            "the Haram" to Coordinates(21.4210, 39.8262),
            "Ajyad" to ajyadHotel,
            "3 km south" to Coordinates(QiblaEngine.KAABA.latitude - 3_000.0 / 111_320.0, QiblaEngine.KAABA.longitude),
            "Arafat" to Coordinates(21.3549, 39.9841),
            "40 km north" to Coordinates(QiblaEngine.KAABA.latitude + 40_000.0 / 111_320.0, QiblaEngine.KAABA.longitude),
        )
        for ((name, place) in places) for (claim in listOf(1.0, 5.0, 20.0, 300.0, 499.0, 500.0, 1_999.0)) {
            val judged = QiblaRules.notGps(QiblaFix(place, claim, precise = true, atElapsedMs = t))
            assertEquals("$name, $claim m", 2_000.0, judged.accuracyM, 0.0)
            assertFalse("$name, $claim m ends the search", QiblaRules.holds(judged, t))
            for (age in listOf(0L, 3_000L, 30_000L)) assertFalse("$name, $claim m points", pointsOnScreen(judged, t + age))
            // Kept as a rough reading, so the screen has something to say; never "you are at the Haram" from a Wi-Fi scan.
            val seen = QiblaRules.usable(judged, t)!!
            assertEquals("$name, $claim m", QiblaGuidance.Verdict.IMPROVE_FIX, QiblaGuidance.verdict(seen.coordinates, seen.accuracyM, true, true))
        }
        // The same claim from the GPS still points at Ajyad, so the rule is about the source, not the place.
        assertTrue(pointsOnScreen(QiblaRules.confirm(QiblaFix(ajyadHotel, 15.0, precise = true, atElapsedMs = t), null), t))
        // Never made better than it claims, and it still lets the screen say "You are close to the Kaaba".
        assertEquals(3_000.0, QiblaRules.notGps(QiblaFix(ajyadHotel, 3_000.0, precise = true, atElapsedMs = t)).accuracyM, 0.0)
        assertTrue(QiblaRules.nearKaaba(QiblaRules.notGps(QiblaFix(ajyadHotel, 20.0, precise = true, atElapsedMs = t))))
    }

    /** The edge of the ring (about 46 km): outside it a network reading points, inside it never, with no gap between (Fable). */
    @Test
    fun a_network_reading_points_exactly_where_an_approximate_one_could() {
        val sides = mutableSetOf<Boolean>()
        val edges = mutableMapOf<Int, Int>() // the first distance outside the ring, by direction
        for (turn in 0 until 8) for (m in 40_000..50_000 step 100) {
            val a = Math.toRadians(turn * 45.0)
            val place = Coordinates(
                QiblaEngine.KAABA.latitude + m * kotlin.math.cos(a) / 111_320.0,
                QiblaEngine.KAABA.longitude + m * kotlin.math.sin(a) / (111_320.0 * kotlin.math.cos(Math.toRadians(QiblaEngine.KAABA.latitude))),
            )
            val outside = !QiblaRules.approximateCannotPoint(place)
            sides += outside
            if (outside) edges.putIfAbsent(turn * 45, m)
            for (claim in listOf(1.0, 20.0, 499.0)) {
                val fix = QiblaRules.notGps(QiblaFix(place, claim, precise = true, atElapsedMs = 0L))
                assertEquals("$m m, ${turn * 45}°, $claim m", outside, pointsOnScreen(fix, 0L))
            }
        }
        assertEquals("the edge is within 40 to 50 km", setOf(true, false), sides)
        assertTrue("the edge, by direction: $edges", edges.size == 8 && edges.values.all { it in 46_200..46_700 })
    }

    @Test
    fun nothing_but_the_gps_points_anywhere_within_45_km_whatever_android_calls_the_source() {
        val perLon = 111_320.0 * kotlin.math.cos(Math.toRadians(QiblaEngine.KAABA.latitude))
        for (m in listOf(0.0, 300.0, 700.0, 1_500.0, 5_000.0, 10_000.0, 20_000.0, 30_000.0, 45_000.0)) {
            for ((north, east) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
                val place = Coordinates(QiblaEngine.KAABA.latitude + north * m / 111_320.0, QiblaEngine.KAABA.longitude + east * m / perLon)
                for (provider in listOf("network", "fused", "passive", "something new", null)) for (precise in listOf(true, false)) {
                    val fix = QiblaRules.honest(QiblaFix(place, 5.0, precise, atElapsedMs = 0L))
                    // Even with an anchor at the very same spot.
                    val judged = QiblaRules.judged(fix, provider, anchor = fix)
                    val verdict = QiblaGuidance.verdict(place, judged.accuracyM, precise, true)
                    val what = "$provider at $m m ($north, $east), precise $precise: $verdict"
                    assertFalse(what, verdict == QiblaGuidance.Verdict.SHOW || verdict == QiblaGuidance.Verdict.AT_HARAM)
                }
            }
        }
    }

    @Test
    fun only_a_reading_android_calls_gps_leans_on_the_last_trusted_one() {
        val london = Coordinates(51.5074, -0.1278)
        val anchor = QiblaFix(london, 50.0, precise = true, atElapsedMs = 0L)
        val fix = anchor.copy(atElapsedMs = 1_000L)
        assertEquals(android.location.LocationManager.GPS_PROVIDER, "gps")
        assertEquals(50.0, QiblaRules.judged(fix, "gps", anchor).accuracyM, 0.0)
        assertEquals(100.0, QiblaRules.judged(fix, "gps", null).accuracyM, 0.0)
        for (provider in listOf("network", "fused", "passive", "something new", null)) {
            assertEquals("$provider", 100.0, QiblaRules.judged(fix, provider, anchor).accuracyM, 0.0)
        }
        // In the Haram the GPS still says so.
        val haram = QiblaFix(Coordinates(21.4210, 39.8262), 10.0, precise = true, atElapsedMs = 0L)
        val judged = QiblaRules.judged(haram, "gps", null)
        assertEquals(QiblaGuidance.Verdict.AT_HARAM, QiblaGuidance.verdict(judged.coordinates, judged.accuracyM, true, true))
    }

    @Test
    fun an_old_scan_far_from_a_held_gps_reading_takes_the_arrow_away_rather_than_moving_it() {
        // Accepted (Fable, 1 Jan 2027): no arrow until the GPS answers again, never the old hotel's arrow.
        val now = 1_001_000L
        val held = QiblaRules.lone(QiblaFix(ajyadHotel, 8.0, precise = true, atElapsedMs = 1_000_000L))
        val oldHotel = Coordinates(ajyadHotel.latitude - 3_000.0 / 111_320.0, ajyadHotel.longitude)
        val stale = QiblaRules.judged(QiblaFix(oldHotel, 20.0, precise = true, atElapsedMs = now), "network", null)
        assertTrue(pointsOnScreen(held, now))
        val kept = QiblaRules.keptFix(stale, held, now, QiblaRules.SHOWN_MAX_MS) { pointsOnScreen(it, now) }!!
        assertEquals(stale, kept)
        assertFalse(pointsOnScreen(kept, now))
        // After a short move the old-place guard lets a 2 km reading through; it cannot point.
        val to = QiblaFix(clockTowersMove, 8.0, precise = true, atElapsedMs = now)
        val back = QiblaRules.judged(QiblaFix(ajyadHotel, 30.0, precise = true, atElapsedMs = now + 2_000), "network", null)
        assertFalse(QiblaRules.backAtOld(held, to, back))
        assertFalse(pointsOnScreen(back, now + 2_000))
    }

    @Test
    fun away_from_makkah_a_network_reading_counts_as_before() {
        for (place in listOf(Coordinates(21.5433, 39.1728), Coordinates(24.4672, 39.6111), Coordinates(51.5074, -0.1278))) {
            for (claim in listOf(20.0, 300.0, 800.0, 2_000.0)) {
                val fix = QiblaFix(place, claim, precise = true, atElapsedMs = 0L)
                assertEquals("$place, $claim m", QiblaRules.lone(fix), QiblaRules.notGps(fix))
                assertTrue("$place, $claim m points", pointsOnScreen(QiblaRules.notGps(fix), 0L))
            }
        }
    }

    @Test
    fun a_network_reading_near_makkah_neither_replaces_a_good_gps_reading_nor_is_chosen_over_one() {
        val gps = QiblaRules.lone(QiblaFix(ajyadHotel, 10.0, precise = true, atElapsedMs = 1_000_000L))
        val wifi = QiblaRules.notGps(QiblaFix(ajyadHotel, 5.0, precise = true, atElapsedMs = 1_001_000L))
        assertEquals(gps, QiblaRules.keptFix(wifi, gps, 1_001_000L, QiblaRules.SHOWN_MAX_MS) { pointsOnScreen(it, 1_001_000L) })
        assertEquals(gps, QiblaRules.pick(listOf(wifi, gps)) { QiblaRules.holds(it, 1_001_000L) })
        // Even when both fall short, the GPS's figure is the one kept.
        val rough = QiblaRules.lone(QiblaFix(ajyadHotel, 60.0, precise = true, atElapsedMs = 1_001_000L))
        assertEquals(rough, QiblaRules.pick(listOf(wifi, rough)) { false })
    }
}
