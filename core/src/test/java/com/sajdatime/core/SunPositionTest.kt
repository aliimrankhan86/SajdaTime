package com.sajdatime.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * The sun, checked three independent ways (20 Dec 2026): against the 2026 equinox and solstices, against adhan-java's own
 * sunrise and sunset (a separate implementation already checked against reference timetables), and against the published
 * Rasd al-Qibla days.
 */
class SunPositionTest {
    private val makkah = QiblaEngine.KAABA
    private val london = Coordinates(51.5072, -0.1276)
    private val jakarta = Coordinates(-6.2088, 106.8456)
    private val oslo = Coordinates(59.9139, 10.7522)

    @Test
    fun `the 2026 equinox and solstices`() {
        // Published moments (UTC): March equinox 20 Mar 14:46, June solstice 21 Jun 08:24, December solstice 21 Dec 20:50.
        assertEquals(0.0, SunPosition.at(Instant.parse("2026-03-20T14:46:00Z"), makkah).declination, 0.02)
        assertEquals(23.436, SunPosition.at(Instant.parse("2026-06-21T08:24:00Z"), makkah).declination, 0.01)
        assertEquals(-23.436, SunPosition.at(Instant.parse("2026-12-21T20:50:00Z"), makkah).declination, 0.01)
    }

    @Test
    fun `at adhan-java's sunrise and sunset the sun is 0_833 degrees below the horizon, everywhere`() {
        val prefs = CalculationPrefs(Sect.SUNNI, Madhab.SHAFII, CalcMethod.MUSLIM_WORLD_LEAGUE)
        for (place in listOf(makkah, london, jakarta, oslo)) {
            for (date in listOf(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 4, 10), LocalDate.of(2026, 7, 4), LocalDate.of(2026, 12, 20))) {
                val day = PrayerEngine.compute(place, date, prefs)
                if (day.approximatedFrom != null) continue
                val rise = SunPosition.at(day.times.getValue(PrayerSlot.SUNRISE)!!, place).elevation
                val set = SunPosition.at(day.sunset ?: continue, place).elevation
                // adhan rounds to the minute, and the sun moves up to 0.25 degrees a minute.
                assertEquals("$place $date sunrise", -0.833, rise, 0.35)
                assertEquals("$place $date sunset", -0.833, set, 0.35)
            }
        }
    }

    @Test
    fun `the azimuth is east in the morning, south at noon in London, west in the evening`() {
        val day = LocalDate.of(2026, 12, 20)
        val noon = SunPosition.at(day.atTime(12, 6).toInstant(ZoneOffset.UTC), london)
        assertEquals(180.0, noon.azimuth, 2.0)
        assertTrue(SunPosition.at(day.atTime(9, 0).toInstant(ZoneOffset.UTC), london).azimuth in 120.0..160.0)
        assertTrue(SunPosition.at(day.atTime(15, 0).toInstant(ZoneOffset.UTC), london).azimuth in 200.0..240.0)
    }

    @Test
    fun `Rasd al-Qibla 2026 falls on the published days, with the sun straight over the Kaaba`() {
        // Published: about 27/28 May at 12:18 and 15/16 July at 12:27 Makkah time (UTC+3).
        val (may, july) = SunPosition.rasdAlQibla(2026)
        val mayZ = may.atOffset(ZoneOffset.ofHours(3))
        val julyZ = july.atOffset(ZoneOffset.ofHours(3))
        assertTrue("$mayZ", mayZ.monthValue == 5 && mayZ.dayOfMonth in 27..28)
        assertTrue("$julyZ", julyZ.monthValue == 7 && julyZ.dayOfMonth in 15..16)
        assertEquals(12 * 60 + 18.0, mayZ.hour * 60 + mayZ.minute.toDouble(), 3.0)
        assertEquals(12 * 60 + 27.0, julyZ.hour * 60 + julyZ.minute.toDouble(), 3.0)
        assertTrue(SunPosition.at(may, makkah).elevation > 89.4)
        assertTrue(SunPosition.at(july, makkah).elevation > 89.4)
    }

    @Test
    fun `at Rasd al-Qibla the sun's bearing is the Qibla bearing, so shadows point away from it, far from Makkah`() {
        val may = SunPosition.rasdAlQibla(2026)[0]
        for (place in listOf(Coordinates(24.4672, 39.6111), Coordinates(30.0444, 31.2357), Coordinates(33.6844, 73.0479), london)) {
            val sky = SunPosition.at(may, place)
            if (sky.elevation < 0) continue
            val qibla = QiblaEngine.bearingToKaaba(place)
            assertEquals("$place", 0.0, QiblaEngine.relativeTurn(sky.azimuth, qibla), 0.6)
        }
    }

    @Test
    fun `the Rasd shadow check is offered only where it is true and readable`() {
        val may = SunPosition.rasdAlQibla(2026)[0]
        // Review figures: Mina 43 degrees off, Arafat 18, Jeddah 6.6, Taif 6.4. Sun too high within about 550 km.
        for (place in listOf(Coordinates(21.4131, 39.8730), Coordinates(21.3549, 39.9841), Coordinates(21.5433, 39.1728),
            Coordinates(21.2703, 40.4158), Coordinates(24.4672, 39.6111))) {
            assertTrue("$place", !SunPosition.rasdUsableFrom(place, may))
        }
        assertTrue("New York: sun below 3 degrees", !SunPosition.rasdUsableFrom(Coordinates(40.7128, -74.0060), may))
        for (place in listOf(london, Coordinates(30.0444, 31.2357), Coordinates(33.6844, 73.0479))) {
            assertTrue("$place", SunPosition.rasdUsableFrom(place, may))
        }
        // Planted-bug check M10 (20 Dec 2026): at the true moment the 80 degree rule already excludes every place where the
        // shadow is more than 1 degree off, so the 1 degree rule was never exercised. An hour late the sun has moved about
        // 15 degrees: the sun is still well up in London and Cairo, and the shadow check must be refused there.
        for (place in listOf(london, Coordinates(30.0444, 31.2357))) {
            assertTrue("$place an hour late", !SunPosition.rasdUsableFrom(place, may.plusSeconds(3_600)))
        }
    }

    @Test
    fun `turning from the sun to the Qibla`() {
        assertEquals(-35.0, SunPosition.turnFromSun(SunPosition.Sky(150.0, 30.0, 0.0), 115.0)!!, 1e-9)
        assertEquals(20.0, SunPosition.turnFromSun(SunPosition.Sky(100.0, 30.0, 0.0), 120.0)!!, 1e-9)
        assertNull("too low to see", SunPosition.turnFromSun(SunPosition.Sky(100.0, 3.0, 0.0), 120.0))
        assertNull("too high to judge", SunPosition.turnFromSun(SunPosition.Sky(100.0, 70.0, 0.0), 120.0))
    }

    @Test
    fun `the screen mentions Rasd al-Qibla in the three days before it and the hour after`() {
        val may = SunPosition.rasdAlQibla(2026)[0]
        assertEquals(may, SunPosition.upcomingRasd(may.minusSeconds(2 * 86_400)))
        assertEquals(may, SunPosition.upcomingRasd(may.plusSeconds(1_800)))
        assertNull(SunPosition.upcomingRasd(may.minusSeconds(5 * 86_400)))
        assertNull(SunPosition.upcomingRasd(may.plusSeconds(7_200)))
    }
}
