package com.sajdatime.core

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Close to the date line adhan can answer for the day next to the one asked for (1 Jan 2027, lesson 223): Samoa and Tonga
 * all year, Fiji for months. Each place below is checked on every day of a year, in its own zone.
 */
class DateLineTest {

    private data class Place(val name: String, val at: Coordinates, val zone: ZoneId)

    private val places = listOf(
        Place("Apia", Coordinates(-13.8333, -171.7667), ZoneId.of("Pacific/Apia")),
        Place("Nukualofa", Coordinates(-21.1394, -175.2049), ZoneId.of("Pacific/Tongatapu")),
        Place("Suva", Coordinates(-18.1248, 178.4501), ZoneId.of("Pacific/Fiji")),
        Place("Labasa", Coordinates(-16.4167, 179.3833), ZoneId.of("Pacific/Fiji")),
        Place("Taveuni, east of 180", Coordinates(-16.85, -179.97), ZoneId.of("Pacific/Fiji")),
        Place("Kiritimati", Coordinates(1.87, -157.43), ZoneId.of("Pacific/Kiritimati")),
        Place("Chatham Islands", Coordinates(-43.95, -176.55), ZoneId.of("Pacific/Chatham")),
        Place("Anadyr", Coordinates(64.73, 177.5), ZoneId.of("Asia/Anadyr")),
        Place("Funafuti", Coordinates(-8.52, 179.19), ZoneId.of("Pacific/Funafuti")),
        Place("Adak, the other side", Coordinates(51.88, -176.65), ZoneId.of("America/Adak")),
        Place("Pago Pago, the other side", Coordinates(-14.27, -170.7), ZoneId.of("Pacific/Pago_Pago")),
        Place("Auckland", Coordinates(-36.8509, 174.7645), ZoneId.of("Pacific/Auckland")),
        // East of 175, so calculated the 10 degree way every day.
        Place("Tauranga", Coordinates(-37.6878, 176.1651), ZoneId.of("Pacific/Auckland")),
        Place("Napier", Coordinates(-39.4928, 176.912), ZoneId.of("Pacific/Auckland")),
        Place("Gisborne", Coordinates(-38.6623, 178.0176), ZoneId.of("Pacific/Auckland")),
    )

    @Test
    fun `every day of the year has its own day's times either side of the date line`() {
        for (place in places) for (method in listOf(CalcMethod.MUSLIM_WORLD_LEAGUE, CalcMethod.JAFARI)) {
            val prefs = CalculationPrefs(method = method)
            val days = PrayerEngine.computeRange(place.at, LocalDate.of(2027, 1, 1), 366, prefs, place.zone)
            for (day in days) {
                val dhuhr = day[PrayerSlot.DHUHR].atZone(place.zone)
                assertEquals("${place.name}: the Dhuhr of ${day.date}", day.date, dhuhr.toLocalDate())
                assertTrue("${place.name} ${day.date}: Dhuhr at $dhuhr", dhuhr.hour in 11..14)
                assertEquals("${place.name} ${day.date}: out of order", day.ordered.map { it.second }.sorted(), day.ordered.map { it.second })
                assertNull("${place.name} ${day.date}: borrowed times", day.approximatedFrom)
                if (method == CalcMethod.MUSLIM_WORLD_LEAGUE) assertEquals("${place.name} ${day.date}: sunset", day[PrayerSlot.MAGHRIB], day.sunset)
            }
            // No day skipped or given twice, the crossing days included: each Dhuhr a day after the last, within a minute or two.
            days.zipWithNext { a, b ->
                val gap = Duration.between(a[PrayerSlot.DHUHR], b[PrayerSlot.DHUHR]).toMinutes()
                assertTrue("${place.name} ${b.date}: $gap minutes after the day before", gap in 1437..1443)
            }
        }
    }

    /** Aladhan, Muslim World League, read 1 Jan 2027: whole days on their own dates, in and out of the 5 degree band, both sides. */
    @Test
    fun `Samoa, Fiji and Tonga match Aladhan on the day itself`() {
        for ((name, date, clock) in ALADHAN) {
            val place = places.first { it.name == name }
            val day = PrayerEngine.compute(place.at, LocalDate.parse(date), CalculationPrefs(method = CalcMethod.MUSLIM_WORLD_LEAGUE), place.zone)
            day.ordered.map { it.second }.zip(clock.split(" ")).forEach { (at, hhmm) ->
                val apart = Duration.between(LocalDateTime.parse("${date}T$hhmm").atZone(place.zone).toInstant(), at).toMinutes()
                assertTrue("$name $date $hhmm: $apart minutes", apart in -2..2)
            }
        }
    }

    @Test
    fun `after midnight in Samoa last night's Isha is still the current prayer`() {
        val apia = places.first()
        val oneInTheMorning: Instant = LocalDateTime.parse("2027-01-10T01:00").atZone(apia.zone).toInstant()
        assertEquals(PrayerSlot.ISHA, PrayerEngine.currentPrayer(apia.at, CalculationPrefs(), oneInTheMorning, apia.zone))
    }

    /**
     * A phone can be far from its saved place (a New Zealander in Los Angeles). Whatever its clock, no day is skipped or given
     * twice, its summer time changes included, and there is always a next prayer: a saved Tokyo in Honolulu used to throw.
     */
    @Test
    fun `no clock anywhere skips a day or loses the next prayer`() {
        val saved = mapOf(
            "Auckland" to Coordinates(-36.85, 174.76), "Brisbane" to Coordinates(-27.47, 153.03), "Suva" to Coordinates(-18.12, 178.45),
            "Tokyo" to Coordinates(35.68, 139.69), "Chicago" to Coordinates(41.88, -87.63), "Vancouver" to Coordinates(49.28, -123.12),
            "Kenai" to Coordinates(60.55, -151.26), "Makkah" to QiblaEngine.KAABA, "London" to Coordinates(51.51, -0.13),
        )
        val clocks = listOf(
            "America/Los_Angeles", "America/Anchorage", "America/Adak", "Pacific/Honolulu", "Pacific/Pago_Pago", "Pacific/Auckland",
            "Pacific/Apia", "Pacific/Kiritimati", "Australia/Sydney", "Asia/Tokyo", "Europe/London",
        )
        for ((name, place) in saved) for (clock in clocks) {
            val zone = ZoneId.of(clock)
            val days = PrayerEngine.computeRange(place, LocalDate.of(2027, 1, 1), 367, CalculationPrefs(), zone)
            days.zipWithNext { a, b ->
                val gap = Duration.between(a[PrayerSlot.DHUHR], b[PrayerSlot.DHUHR]).toMinutes()
                assertTrue("$name on $clock ${b.date}: $gap minutes after the day before", gap in 1437..1443)
            }
            val all = days.flatMap { it.prayersOnly }.map { it.second }.sorted()
            for (day in 1L..365L step 7) for (hour in listOf(0, 7, 13, 23)) {
                val now = LocalDate.of(2027, 1, 1).plusDays(day).atTime(hour, 30).atZone(zone).toInstant()
                assertEquals("$name on $clock at $now", all.first { it > now }, PrayerEngine.nextPrayer(place, CalculationPrefs(), now, zone).at)
            }
        }
    }

    /** The 10 degree step is not a different calculation: just inside it and just outside give the same times, to the rounding. */
    @Test
    fun `the step near the line gives the same times as the direct calculation`() {
        val start = LocalDate.of(2027, 1, 1)
        for (latitude in listOf(-46.0, -37.8, 0.0, 45.0, 60.0, 64.7)) for (side in listOf(1, -1)) for (method in CalcMethod.entries) {
            val prefs = CalculationPrefs(method = method)
            val zone = ZoneId.of(if (side == 1) "Pacific/Fiji" else "Pacific/Pago_Pago")
            val direct = PrayerEngine.computeRange(Coordinates(latitude, 175.0 * side), start, 366, prefs, zone)
            val stepped = PrayerEngine.computeRange(Coordinates(latitude, 175.01 * side), start, 366, prefs, zone)
            direct.zip(stepped).forEach { (a, b) ->
                val pairs = a.ordered.zip(b.ordered).map { (x, y) -> x.second to y.second } + listOfNotNull(a.sunset?.let { it to b.sunset!! })
                for ((x, y) in pairs) {
                    assertTrue("$latitude $side $method ${a.date}: $x and $y", Duration.between(x, y).abs() <= Duration.ofMinutes(1))
                }
            }
        }
    }

    @Test
    fun `180 east and 180 west are the same place`() {
        val zone = ZoneId.of("Pacific/Fiji")
        for (day in 0L..365L) {
            val date = LocalDate.of(2027, 1, 1).plusDays(day)
            val (east, west) = listOf(180.0, -180.0).map { PrayerEngine.compute(Coordinates(-16.8, it), date, CalculationPrefs(), zone).ordered }
            // A minute at most: adhan rounds each to the minute.
            east.zip(west).forEach { (e, w) -> assertTrue("$date $e $w", Duration.between(e.second, w.second).abs() <= Duration.ofMinutes(1)) }
        }
    }

    /**
     * A saved Makkah on a phone in New York: by 22:00 there Makkah's next Fajr has begun (1 Jan 2027, Fable). The screen showed
     * Isha until midnight. Whatever the two clocks, the current prayer is the last one begun, and the night has not ended.
     */
    @Test
    fun `far from home the current prayer is the last one begun`() {
        val makkah = QiblaEngine.KAABA
        val newYork = ZoneId.of("America/New_York")
        val late = LocalDateTime.parse("2027-01-10T22:30").atZone(newYork).toInstant()
        assertEquals(PrayerSlot.FAJR, PrayerEngine.currentPrayer(makkah, CalculationPrefs(), late, newYork))
        assertEquals(WindowTarget.SUNRISE, CurrentWindow.at(makkah, CalculationPrefs(), late, newYork, true)!!.target)

        for (clock in listOf("America/New_York", "Pacific/Auckland", "Pacific/Honolulu", "Asia/Riyadh")) {
            val zone = ZoneId.of(clock)
            val days = PrayerEngine.computeRange(makkah, LocalDate.of(2027, 1, 1), 40, CalculationPrefs(), zone)
            val all = days.flatMap { it.ordered }
            for (step in 0 until 24 * 30) {
                val now = LocalDate.of(2027, 1, 5).atTime(0, 10).atZone(zone).toInstant().plus(Duration.ofHours(step.toLong()))
                val (slot, _) = all.last { it.second <= now }
                val expected = slot.takeIf { it.isPrayer }
                assertEquals("$clock $now", expected, PrayerEngine.currentPrayer(makkah, CalculationPrefs(), now, zone))
                assertEquals("$clock $now", expected, CurrentWindow.at(makkah, CalculationPrefs(), now, zone, true)?.current)
                CurrentWindow.at(makkah, CalculationPrefs(), now, zone, true)?.let { assertTrue("$clock $now: ${it.at}", it.at > now) }
                // The night on now, or the one coming: it ends at the first Fajr still ahead.
                val fajr = all.first { it.first == PrayerSlot.FAJR && it.second > now }.second
                val night = Night.at(makkah, CalculationPrefs(), now, zone)!!
                val third = Duration.between(night.lastThirdStart, fajr)
                assertEquals("$clock $now", Duration.between(night.midnight, fajr).toMinutes() * 2 / 3.0, third.toMinutes().toDouble(), 1.5)
            }
        }
    }

    /** Looking at tomorrow too changes nothing where the phone's clock belongs to the place: today and yesterday give the same answer. */
    @Test
    fun `at home the current prayer and the night are as they were`() {
        val home = places + listOf(
            Place("London", Coordinates(51.5074, -0.1278), ZoneId.of("Europe/London")),
            Place("Makkah", QiblaEngine.KAABA, ZoneId.of("Asia/Riyadh")),
            Place("Tromso", Coordinates(69.6492, 18.9553), ZoneId.of("Europe/Oslo")),
            Place("Kashgar", Coordinates(39.47, 75.99), ZoneId.of("Asia/Shanghai")),
        )
        for (place in home) for (day in 0L..365L step 5) for (hour in 0..23) {
            val date = LocalDate.of(2027, 1, 1).plusDays(day)
            val now = date.atTime(hour, 20).atZone(place.zone).toInstant()
            val (yesterday, today, tomorrow) = PrayerEngine.computeRange(place.at, date.minusDays(1), 3, CalculationPrefs(), place.zone)
            val before = (yesterday.ordered + today.ordered).last { it.second <= now }.first.takeIf { it.isPrayer }
            assertEquals("${place.name} $now", before, PrayerEngine.currentPrayer(place.at, CalculationPrefs(), now, place.zone))
            val (start, end) = if (now < today[PrayerSlot.FAJR]) yesterday to today else today to tomorrow
            val night = start.sunset?.let { Night.between(it, end[PrayerSlot.FAJR], start.approximated || end.approximated) }
            assertEquals("${place.name} $now", night, Night.at(place.at, CalculationPrefs(), now, place.zone))
        }
    }

    /** Umm al-Qura's longer Ramadan Isha follows the date asked for, not the neighbouring sun day used near the line. */
    @Test
    fun `Ramadan begins and ends on its own dates in Samoa`() {
        val apia = places.first()
        val prefs = CalculationPrefs(method = CalcMethod.UMM_AL_QURA)
        val days = PrayerEngine.computeRange(apia.at, LocalDate.of(2027, 1, 20), 70, prefs, apia.zone)
        assertTrue(days.any { HijriCalendar.isRamadan(it.date, 0) } && !HijriCalendar.isRamadan(days.last().date, 0))
        for (day in days) {
            val after = Duration.between(day[PrayerSlot.MAGHRIB], day[PrayerSlot.ISHA]).toMinutes()
            assertEquals("${day.date}", if (HijriCalendar.isRamadan(day.date, 0)) 120L else 90L, after)
        }
    }

    /** The window and the night use the zone they are given, whatever the system's is. */
    @Test
    fun `window and night in Samoa do not depend on the computer's clock`() {
        val apia = places.first()
        val now = LocalDateTime.parse("2027-01-10T01:00").atZone(apia.zone).toInstant()
        val before = java.util.TimeZone.getDefault()
        try {
            java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("Europe/London"))
            val window = CurrentWindow.at(apia.at, CalculationPrefs(), now, apia.zone, false)!!
            assertEquals(PrayerSlot.ISHA, window.current)
            val next = PrayerEngine.nextPrayer(apia.at, CalculationPrefs(), now, apia.zone)
            assertEquals("the window ends at the next Fajr", next.at, window.at)
            assertEquals(PrayerSlot.FAJR, next.slot)
            assertTrue("${next.at}", Duration.between(now, next.at) < Duration.ofHours(5))
            val midnight = Night.at(apia.at, CalculationPrefs(), now, apia.zone)!!.midnight
            assertTrue("$midnight", Duration.between(midnight, now).abs() < Duration.ofHours(2))
        } finally {
            java.util.TimeZone.setDefault(before)
        }
    }

    private companion object {
        /** Fajr, sunrise, Dhuhr, Asr, Maghrib, Isha. */
        val ALADHAN = listOf(
            Triple("Apia", "2027-01-01", "04:44 06:03 12:31 15:56 18:59 20:13"),
            Triple("Suva", "2027-01-31", "04:34 05:52 12:20 15:31 18:47 20:00"),
            Triple("Nukualofa", "2027-01-31", "05:03 06:23 12:54 16:13 19:26 20:41"),
        )
    }
}
