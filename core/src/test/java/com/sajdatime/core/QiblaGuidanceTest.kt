package com.sajdatime.core

import com.sajdatime.core.QiblaGuidance.Verdict.AT_HARAM
import com.sajdatime.core.QiblaGuidance.Verdict.IMPROVE_FIX
import com.sajdatime.core.QiblaGuidance.Verdict.NEED_PRECISE
import com.sajdatime.core.QiblaGuidance.Verdict.SHOW
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Every scenario Ali asked for (20 Dec 2026): near the Kaaba and far from it, with precise location, with approximate
 * location, and with none. Accuracies are typical Android figures: precise GPS 5 to 50 m, approximate 2000 m (the framework's
 * default coarse accuracy), a searched city unknown.
 */
class QiblaGuidanceTest {
    private fun m(at: Coordinates) = QiblaEngine.distanceToKaabaKm(at) * 1000

    private fun verdict(at: Coordinates, accuracy: Double?, precise: Boolean, allowed: Boolean = precise) =
        QiblaGuidance.verdict(m(at), accuracy, precise, allowed)

    // Places, decimal degrees.
    private val ali20Dec = Coordinates(21.4194, 39.8265) // by the Clock Towers, about 350 m south (Google Maps)
    private val mataf = Coordinates(21.4230, 39.8262) // about 60 m from the Kaaba
    private val ajyadHotel = Coordinates(21.4150, 39.8270) // about 850 m south
    private val aziziyah = Coordinates(21.4100, 39.8840) // about 6 km east
    private val mina = Coordinates(21.4131, 39.8730) // about 5 km east
    private val arafat = Coordinates(21.3549, 39.9841) // about 18 km south east
    private val jeddah = Coordinates(21.5433, 39.1728) // about 69 km west
    private val taif = Coordinates(21.2703, 40.4158) // about 64 km east
    private val madinah = Coordinates(24.4672, 39.6111)
    private val london = Coordinates(51.5072, -0.1276)
    private val jakarta = Coordinates(-6.2088, 106.8456)
    private val nearAntipode = Coordinates(-21.0, -140.5) // Pacific, about 60 km from the Kaaba's antipode

    @Test
    fun `far away, approximate location is plenty, and nothing new is asked`() {
        for (place in listOf(madinah, london, jakarta, jeddah, taif)) {
            assertEquals("$place", SHOW, verdict(place, 2000.0, precise = false))
        }
        // A searched city with no accuracy at all is still fine from Madinah, London or Jakarta.
        for (place in listOf(madinah, london, jakarta)) assertEquals("$place", SHOW, verdict(place, null, precise = false))
    }

    @Test
    fun `in Makkah, approximate location never shows a hand, and asks for precise`() {
        for (place in listOf(ali20Dec, mataf, ajyadHotel, aziziyah, mina, arafat)) {
            assertEquals("$place", NEED_PRECISE, verdict(place, 2000.0, precise = false, allowed = false))
        }
    }

    @Test
    fun `in Makkah with a good precise fix the hand comes back, from a few hundred metres out`() {
        for (place in listOf(ajyadHotel, aziziyah, mina, arafat)) {
            assertEquals("$place", SHOW, verdict(place, 15.0, precise = true))
        }
        assertEquals(SHOW, verdict(ali20Dec, 15.0, precise = true)) // 2 x 15 m at 350 m is 4.9 degrees
    }

    @Test
    fun `by the Kaaba, or with GPS bouncing off the towers, it says face the Kaaba or follow the rows`() {
        assertEquals(AT_HARAM, verdict(mataf, 10.0, precise = true))
        assertEquals(AT_HARAM, verdict(ali20Dec, 40.0, precise = true)) // 2 x 40 m at 350 m is 12.9 degrees
    }

    @Test
    fun `precise allowed but the fix is poor away from the Haram keeps trying with no hand`() {
        assertEquals(IMPROVE_FIX, verdict(aziziyah, 400.0, precise = true)) // indoors, 2 x 400 m at 6 km is 7.6 degrees
        assertEquals(IMPROVE_FIX, verdict(ajyadHotel, 2000.0, precise = false, allowed = true)) // still the approximate fix
    }

    @Test
    fun `near the Kaaba's antipode the same rule applies, because every direction converges there too`() {
        val d = m(nearAntipode)
        assertTrue("about 60 km from the antipode", QiblaGuidance.worstCaseErrorDegrees(d, 2000.0) > 3.5)
        assertEquals(SHOW, verdict(nearAntipode, 15.0, precise = true))
    }

    @Test
    fun `the worked numbers in HANDOVER 5_47`() {
        assertEquals(45_720.0, QiblaGuidance.trustedFromM(2000.0), 10.0)
        assertEquals(1_143.0, QiblaGuidance.trustedFromM(50.0), 1.0)
        assertEquals(343.0, QiblaGuidance.trustedFromM(15.0), 1.0)
        assertEquals(229.0, QiblaGuidance.trustedFromM(10.0), 1.0)
        assertEquals(180.0, QiblaGuidance.worstCaseErrorDegrees(100.0, 2000.0), 0.0)
        assertEquals(0.05, QiblaGuidance.worstCaseErrorDegrees(m(london), 2000.0), 0.01)
    }

    /**
     * The claim behind the rule, checked by brute force: from every point a 2 x accuracy error away, the bearing differs by
     * no more than the worst case says. 3600 points around each test position.
     */
    @Test
    fun `the worst case is never exceeded, checked point by point`() {
        for ((place, accuracy) in listOf(ali20Dec to 15.0, aziziyah to 50.0, jeddah to 2000.0, london to 2000.0)) {
            val bearing = QiblaEngine.bearingToKaaba(place)
            val limit = QiblaGuidance.worstCaseErrorDegrees(m(place), accuracy)
            val r = QiblaGuidance.CONFIDENCE_FACTOR * accuracy
            var worst = 0.0
            for (i in 0 until 3600) {
                val a = Math.toRadians(i / 10.0)
                val lat = place.latitude + r * cos(a) / 111_320.0
                val lon = place.longitude + r * sin(a) / (111_320.0 * cos(Math.toRadians(place.latitude)))
                val b = QiblaEngine.bearingToKaaba(Coordinates(lat, lon))
                val diff = Math.toDegrees(atan2(sin(Math.toRadians(b - bearing)), cos(Math.toRadians(b - bearing))))
                worst = maxOf(worst, kotlin.math.abs(diff))
            }
            assertTrue("$place: worst $worst, limit $limit", worst <= limit + 0.05)
        }
    }

    /** Ali, 20 Dec 2026: the corrected Kaaba point gives about 355 degrees from where he stood (HANDOVER 5.47). */
    @Test
    fun `the 20 Dec field case`() {
        assertEquals(355.0, QiblaEngine.bearingToKaaba(ali20Dec), 2.0)
        assertEquals(350.0, m(ali20Dec), 30.0)
    }
}
