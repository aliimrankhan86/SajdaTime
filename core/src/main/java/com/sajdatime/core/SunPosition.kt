package com.sajdatime.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * Where the sun is in the sky, worked out on the phone from the time and place alone: no compass, no network.
 *
 * Why (Ali, 20 Dec 2026: "as accurate and reliable as possible"): the sun is the one reference that a magnet, a steel
 * building or an uncalibrated chip cannot move. Showing it on the Qibla dial lets anyone check the compass against the real
 * sky, and gives a direction when the compass cannot be trusted.
 *
 * NOAA's solar position algorithm (Meeus, Astronomical Algorithms, chapter 25): about 0.01° for years 1950 to 2050.
 * Elevation is geometric (no refraction), the same convention prayer time engines use with their 0.833° sunrise depression.
 *
 * Plain Kotlin, no Android types, for an iPhone version.
 */
object SunPosition {

    data class Sky(
        /** Degrees clockwise from TRUE north, 0..360. */
        val azimuth: Double,
        /** Degrees above the horizon; negative below it. */
        val elevation: Double,
        /** Degrees, for the tests and the Rasd al-Qibla search. */
        val declination: Double,
    )

    fun at(instant: Instant, where: Coordinates): Sky {
        val jd = instant.toEpochMilli() / 86_400_000.0 + 2_440_587.5
        val t = (jd - 2_451_545.0) / 36_525.0
        val l0 = norm(280.46646 + t * (36_000.76983 + t * 0.0003032))
        val m = 357.52911 + t * (35_999.05029 - 0.0001537 * t)
        val e = 0.016708634 - t * (0.000042037 + 0.0000001267 * t)
        val c = sinD(m) * (1.914602 - t * (0.004817 + 0.000014 * t)) +
            sinD(2 * m) * (0.019993 - 0.000101 * t) + sinD(3 * m) * 0.000289
        val omega = 125.04 - 1_934.136 * t
        val lambda = l0 + c - 0.00569 - 0.00478 * sinD(omega)
        val eps0 = 23.0 + (26.0 + (21.448 - t * (46.815 + t * (0.00059 - t * 0.001813))) / 60.0) / 60.0
        val eps = eps0 + 0.00256 * cosD(omega)
        val decl = Math.toDegrees(asin(sinD(eps) * sinD(lambda)))
        val y = tan(Math.toRadians(eps / 2)).let { it * it }
        val eotMinutes = 4 * Math.toDegrees(
            y * sinD(2 * l0) - 2 * e * sinD(m) + 4 * e * y * sinD(m) * cosD(2 * l0) -
                0.5 * y * y * sinD(4 * l0) - 1.25 * e * e * sinD(2 * m),
        )
        val utcMinutes = (instant.toEpochMilli() % 86_400_000L + 86_400_000L) % 86_400_000L / 60_000.0
        val trueSolarMinutes = utcMinutes + eotMinutes + 4 * where.longitude
        val hourAngle = trueSolarMinutes / 4.0 - 180.0
        val lat = where.latitude
        val cosZenith = (sinD(lat) * sinD(decl) + cosD(lat) * cosD(decl) * cosD(hourAngle)).coerceIn(-1.0, 1.0)
        val elevation = 90.0 - Math.toDegrees(kotlin.math.acos(cosZenith))
        val azimuth = norm(
            Math.toDegrees(atan2(sinD(hourAngle), cosD(hourAngle) * sinD(lat) - tan(Math.toRadians(decl)) * cosD(lat))) + 180.0,
        )
        return Sky(azimuth, elevation, decl)
    }

    /**
     * Rasd al-Qibla: the two moments each year when the sun stands (almost) straight above the Kaaba. Everywhere the sun is
     * up at that moment, a shadow points directly away from the Qibla, so anyone can check their direction with a stick.
     * Found by searching late May and mid July for the day the sun passes highest over the Kaaba, then that day's transit.
     */
    fun rasdAlQibla(year: Int): List<Instant> = listOf(
        highestTransit(LocalDate.of(year, 5, 15), LocalDate.of(year, 6, 10)),
        highestTransit(LocalDate.of(year, 7, 1), LocalDate.of(year, 7, 31)),
    )

    private fun highestTransit(from: LocalDate, to: LocalDate): Instant {
        var best: Instant = from.atStartOfDay().toInstant(ZoneOffset.UTC)
        var bestElevation = -90.0
        var day = from
        while (!day.isAfter(to)) {
            val noon = transitAtKaaba(day)
            val elevation = at(noon, QiblaEngine.KAABA).elevation
            if (elevation > bestElevation) {
                bestElevation = elevation
                best = noon
            }
            day = day.plusDays(1)
        }
        return best
    }

    /** Solar noon over the Kaaba on [day]: the moment of highest elevation, searched over 07:20 to 11:20 UTC. */
    private fun transitAtKaaba(day: LocalDate): Instant {
        val t = day.atTime(9, 20).toInstant(ZoneOffset.UTC)
        return bisectTransit(t.minusSeconds(7_200), t.plusSeconds(7_200))
    }

    private fun bisectTransit(start: Instant, end: Instant): Instant {
        // Maximise elevation (unimodal around noon) by golden section search, to under a second.
        var a = start.toEpochMilli().toDouble()
        var b = end.toEpochMilli().toDouble()
        val g = 0.6180339887
        while (b - a > 500.0) {
            val c = b - g * (b - a)
            val d = a + g * (b - a)
            val ec = at(Instant.ofEpochMilli(c.toLong()), QiblaEngine.KAABA).elevation
            val ed = at(Instant.ofEpochMilli(d.toLong()), QiblaEngine.KAABA).elevation
            if (ec > ed) b = d else a = c
        }
        return Instant.ofEpochMilli(((a + b) / 2).toLong())
    }

    /**
     * Without a compass: how far to turn from facing the sun to face the Qibla, in degrees, negative for left. Null when the
     * sun is too low to see reliably or so high that its direction is hard to judge ([MIN_ELEVATION], [MAX_ELEVATION]).
     */
    fun turnFromSun(sky: Sky, qiblaTrueBearing: Double): Double? =
        if (sky.elevation < MIN_ELEVATION || sky.elevation > MAX_ELEVATION) null
        else QiblaEngine.relativeTurn(sky.azimuth, qiblaTrueBearing)

    /** Days either side of a Rasd al-Qibla moment on which the Qibla screen mentions it. */
    fun upcomingRasd(now: Instant, daysAhead: Long = 3): Instant? =
        (rasdAlQibla(now.atZone(ZoneOffset.UTC).year)).firstOrNull {
            !it.isBefore(now.minusSeconds(3_600)) && abs(it.epochSecond - now.epochSecond) <= daysAhead * 86_400
        }

    /**
     * Whether the Rasd al-Qibla shadow check is true and usable from [where] at [moment] (independent review, 20 Dec 2026):
     * the sun is only within about 0.09° of the Kaaba's zenith, so near Makkah the shadow can point tens of degrees off,
     * and with a high sun the shadow is too short to read, or with the sun down there is none. Mentioned only where the
     * shadow is within [RASD_MAX_ERROR_DEGREES] of the true direction and the sun is between 3° and 80° up.
     */
    fun rasdUsableFrom(where: Coordinates, moment: Instant): Boolean {
        val sky = at(moment, where)
        if (sky.elevation < 3.0 || sky.elevation > 80.0) return false
        return kotlin.math.abs(QiblaEngine.relativeTurn(sky.azimuth, QiblaEngine.bearingToKaaba(where))) <= RASD_MAX_ERROR_DEGREES
    }

    const val RASD_MAX_ERROR_DEGREES = 1.0
    const val MIN_ELEVATION = 5.0
    const val MAX_ELEVATION = 65.0

    private fun norm(d: Double) = ((d % 360.0) + 360.0) % 360.0
    private fun sinD(d: Double) = sin(Math.toRadians(d))
    private fun cosD(d: Double) = cos(Math.toRadians(d))
}
