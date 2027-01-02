package com.sajdatime.wear

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CompassWaitingTest {

    /** However long it takes: a dial without a heading shows the bearing from north as if it were a direction. */
    @Test
    fun without_a_heading_the_page_always_waits() {
        for (elapsed in listOf(0L, 999L, 1_000L, 60_000L)) {
            for (field in listOf(true, false)) assertTrue(compassStillWaiting(false, true, field, elapsed))
            assertTrue(compassStillWaiting(false, false, false, elapsed))
        }
    }

    @Test
    fun with_a_heading_it_waits_for_the_magnet_one_second_at_most() {
        assertTrue(compassStillWaiting(true, true, false, 999L))
        assertFalse(compassStillWaiting(true, true, false, 1_000L))
        assertFalse(compassStillWaiting(true, true, true, 0L))
        assertFalse("no magnet sensor to wait for", compassStillWaiting(true, false, false, 0L))
    }
}
