package com.sajdatime.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NearKaabaTest {
    @Test
    fun `standing at the Kaaba, in the Haram and in central Makkah the hand is withheld`() {
        assertTrue(NearKaaba.isTooClose(QiblaEngine.distanceToKaabaKm(QiblaEngine.KAABA)))
        assertTrue(NearKaaba.isTooClose(0.3))
        assertTrue(NearKaaba.isTooClose(4.9))
    }

    @Test
    fun `from five kilometres out, and in Madinah or London, the direction is shown`() {
        assertFalse(NearKaaba.isTooClose(5.0))
        assertFalse(NearKaaba.isTooClose(QiblaEngine.distanceToKaabaKm(Coordinates(24.4672, 39.6111)))) // Madinah
        assertFalse(NearKaaba.isTooClose(QiblaEngine.distanceToKaabaKm(Coordinates(51.5072, -0.1276)))) // London
    }

    @Test
    fun `no position means no verdict here`() {
        assertFalse(NearKaaba.isTooClose(null))
    }

    @Test
    fun `a coarse fix can turn the bearing the whole way round inside its own error, and about 22 degrees at 5 km`() {
        assertEquals(180.0, NearKaaba.worstCaseErrorDegrees(1.5), 0.0)
        assertEquals(21.8, NearKaaba.worstCaseErrorDegrees(5.0), 0.1)
        assertEquals(0.34, NearKaaba.worstCaseErrorDegrees(340.0), 0.01) // Madinah: negligible
    }

    @Test
    fun `facing is only claimed where a coarse fix cannot turn the bearing past the dial's tolerance`() {
        assertFalse(NearKaaba.canConfirmFacing(0.3))
        assertFalse(NearKaaba.canConfirmFacing(6.0)) // a hotel in Aziziyah
        assertFalse(NearKaaba.canConfirmFacing(28.0))
        assertTrue(NearKaaba.canConfirmFacing(30.0))
        assertTrue(NearKaaba.canConfirmFacing(QiblaEngine.distanceToKaabaKm(Coordinates(21.5433, 39.1728)))) // Jeddah
        assertTrue(NearKaaba.canConfirmFacing(QiblaEngine.distanceToKaabaKm(Coordinates(51.5072, -0.1276)))) // London
        assertTrue(NearKaaba.canConfirmFacing(null))
    }
}
