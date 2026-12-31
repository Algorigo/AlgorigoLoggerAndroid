package com.algorigo.logger

import com.algorigo.logger.handler.cloudWatchNameExists
import com.algorigo.logger.util.InputLogEventExt
import org.junit.Assert.assertEquals
import org.junit.Test

class CloudWatchTest {
    @Test
    fun truncationPreservesUtf8AndIncludesEnvelopeSize() {
        val text = "A한🔔"
        val expected = mapOf(26 to "", 27 to "A", 29 to "A", 30 to "A한", 33 to "A한", 34 to text)
        expected.forEach { (limit, prefix) ->
            val event = InputLogEventExt(text, 42L, limit)
            assertEquals(prefix, event.message)
            assertEquals(26 + prefix.toByteArray(Charsets.UTF_8).size, event.size)
            assertEquals(42L, event.timestamp)
        }
    }

    @Test
    fun prefixIsNotAnExactMatchAndLaterPagesAreChecked() {
        assertEquals(false, cloudWatchNameExists("target") { listOf("target-extra") to null })
        val cursors = mutableListOf<String?>()
        val found = cloudWatchNameExists("target") { cursor ->
            cursors.add(cursor)
            if (cursor == null) emptyList<String>() to "second" else listOf("target") to null
        }
        assertEquals(true, found)
        assertEquals(listOf(null, "second"), cursors)
    }

    @Test(expected = IllegalStateException::class)
    fun repeatedCursorStopsTheLookup() {
        cloudWatchNameExists("target") { emptyList<String>() to "same" }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidSize() {
        InputLogEventExt("message", 1L, 25)
    }
}
