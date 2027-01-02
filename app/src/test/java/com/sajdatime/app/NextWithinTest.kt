package com.sajdatime.app

import com.sajdatime.app.ui.nextWithin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The Qibla's wait for the next GPS reading near Makkah (SajdaViewModel, 2 Jan 2027). */
class NextWithinTest {

    @Test
    fun it_gives_the_value_or_null_after_the_time() = runBlocking {
        val channel = Channel<Int>(Channel.CONFLATED)
        assertNull(nextWithin(channel, 20))
        channel.trySend(7)
        assertEquals(7, nextWithin(channel, 20))
        assertNull(nextWithin(channel, 20))
    }

    /** With withTimeoutOrNull around receive, a value that came in the instant the time ran out was gone. */
    @Test
    fun a_value_that_comes_as_the_time_runs_out_is_never_lost() = runBlocking(Dispatchers.Default) {
        val channel = Channel<Int>(Channel.UNLIMITED)
        val sent = 3_000
        launch { repeat(sent) { delay(1); channel.trySend(it) }; channel.trySend(-1) }
        val got = mutableListOf<Int>()
        while (true) {
            val next = nextWithin(channel, 1) ?: continue
            if (next == -1) break
            got += next
        }
        assertEquals((0 until sent).toList(), got)
    }
}
