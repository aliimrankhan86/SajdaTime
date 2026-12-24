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
        QiblaGuidance.verdict(at, accuracy, precise, allowed)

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
    }

    @Test
    fun `inside the Haram radius the hand is never shown, however good the fix claims to be`() {
        assertEquals(AT_HARAM, verdict(ali20Dec, 15.0, precise = true))
        assertEquals(AT_HARAM, verdict(ali20Dec, 3.0, precise = true))
        assertEquals(AT_HARAM, verdict(mataf, 3.0, precise = true))
        assertEquals(NEED_PRECISE, verdict(mataf, 3.0, precise = false, allowed = false))        // Planted-bug check M04 (20 Dec 2026) found the cases above all stop at the precise AT_HARAM branch. These do not:
        // an approximate-only fix that claims 10 m, 400 m out (its own worst case is only 2.9 degrees), and a precise but
        // rough fix whose circle crosses the Haram edge. Neither may show a hand.
        val fourHundredSouth = Coordinates(21.4225 - 0.4 / 111.32, 39.826167)
        assertEquals(NEED_PRECISE, verdict(fourHundredSouth, 10.0, precise = false, allowed = false))
        assertEquals(IMPROVE_FIX, verdict(fourHundredSouth, 10.0, precise = false, allowed = true))
        val sevenHundredSouth = Coordinates(21.4225 - 0.7 / 111.32, 39.826167)
        assertEquals(IMPROVE_FIX, verdict(sevenHundredSouth, 60.0, precise = true))
    }

    @Test
    fun `a rough fix that only might be at the Haram claims nothing about where you are`() {
        // 1700 m accuracy at 4 km (review round 2): not "you are at Masjid al-Haram", just not good enough yet.
        val fourKm = Coordinates(21.4225 - 4.0 / 111.32, 39.826167)
        assertEquals(IMPROVE_FIX, verdict(fourKm, 1700.0, precise = true))
    }

    @Test
    fun `by the Kaaba, or with GPS bouncing off the towers, it says face the Kaaba or follow the rows`() {
        assertEquals(AT_HARAM, verdict(mataf, 10.0, precise = true))
        assertEquals(AT_HARAM, verdict(ali20Dec, 40.0, precise = true))
    }

    @Test
    fun `precise allowed but the fix is poor away from the Haram keeps trying with no hand`() {
        assertEquals(IMPROVE_FIX, verdict(aziziyah, 400.0, precise = true)) // indoors, 2 x 400 m at 6 km is 7.6 degrees
        assertEquals(IMPROVE_FIX, verdict(ajyadHotel, 2000.0, precise = false, allowed = true)) // still the approximate fix
    }

    @Test
    fun `near the Kaaba's antipode the same rule applies, because every direction converges there too`() {
        assertTrue("about 60 km from the antipode", QiblaGuidance.worstCaseErrorDegrees(nearAntipode, 2000.0) > 3.5)
        assertEquals(SHOW, verdict(nearAntipode, 15.0, precise = true))
    }

    @Test
    fun `the worked numbers in HANDOVER 5_47`() {
        assertEquals(45_895.0, QiblaGuidance.trustedFromM(2000.0), 10.0)
        assertEquals(1_147.0, QiblaGuidance.trustedFromM(50.0), 1.0)
        assertEquals(180.0, QiblaGuidance.worstCaseErrorDegrees(mataf, 2000.0), 0.0)
        assertTrue(QiblaGuidance.worstCaseErrorDegrees(london, 2000.0) < 0.2)
    }

    /**
     * The claim behind the rule, checked by brute force on the same sphere as the engine: from 7200 points on the error
     * circle and 7200 more at half its radius, the bearing never moves more than the rule returns. Includes the cases the
     * independent review found the old textbook bound too small for (343 m, 230 km, London).
     */
    @Test
    fun `the worst case is never exceeded, checked point by point`() {
        val cases = listOf(
            ali20Dec to 15.0, Coordinates(21.4194 - 0.0, 39.8265) to 15.0, aziziyah to 50.0, jeddah to 2000.0,
            london to 2000.0, madinah to null, jakarta to 2000.0, nearAntipode to 15.0,
            Coordinates(19.36, 39.83) to null, // about 230 km south, unknown accuracy
        )
        for ((place, accuracy) in cases) {
            val bearing = QiblaEngine.bearingToKaaba(place)
            val limit = QiblaGuidance.worstCaseErrorDegrees(place, accuracy)
            if (limit >= 180.0) continue
            val r = QiblaGuidance.CONFIDENCE_FACTOR * (accuracy ?: QiblaGuidance.UNKNOWN_ACCURACY_M)
            var worst = 0.0
            for (radius in listOf(r, r / 2)) for (i in 0 until 7200) {
                val b = QiblaEngine.bearingToKaaba(destination(place, i / 20.0, radius))
                worst = maxOf(worst, kotlin.math.abs(QiblaEngine.relativeTurn(bearing, b)))
            }
            assertTrue("$place: worst $worst, limit $limit", worst <= limit)
        }
    }

    private fun destination(from: Coordinates, bearingDegrees: Double, metres: Double): Coordinates {
        val a = metres / 6_371_008.8
        val b = Math.toRadians(bearingDegrees)
        val p1 = Math.toRadians(from.latitude)
        val l1 = Math.toRadians(from.longitude)
        val p2 = kotlin.math.asin(sin(p1) * cos(a) + cos(p1) * sin(a) * cos(b))
        val l2 = l1 + atan2(sin(b) * sin(a) * cos(p1), cos(a) - sin(p1) * sin(p2))
        return Coordinates(Math.toDegrees(p2), Math.toDegrees(l2))
    }

    /** Ali, 20 Dec 2026: the corrected Kaaba point gives about 355 degrees from where he stood (HANDOVER 5.47). */
    @Test
    fun `the 20 Dec field case`() {
        assertEquals(355.0, QiblaEngine.bearingToKaaba(ali20Dec), 2.0)
        assertEquals(350.0, m(ali20Dec), 30.0)
    }
}
