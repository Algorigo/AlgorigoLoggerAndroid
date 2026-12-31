package com.algorigo.logger.util

import com.amazonaws.services.logs.model.InputLogEvent


internal class InputLogEventExt(message: String, timestamp: Long, maxSize: Int = Int.MAX_VALUE) :
    InputLogEvent() {

    internal val size: Int

    init {
        val bytes = message.toByteArray(Charsets.UTF_8)
        require(maxSize >= EXTRA_MSG_PAYLOAD_SIZE) { "Event size must cover the envelope" }
        var length = minOf(bytes.size, maxSize - EXTRA_MSG_PAYLOAD_SIZE)
        // If the first excluded byte is a continuation, omit that entire scalar.
        while (length in 1 until bytes.size && (bytes[length].toInt() and 0xc0) == 0x80) {
            length--
        }
        size = length + EXTRA_MSG_PAYLOAD_SIZE
        val msg = if (length == bytes.size) message else String(bytes, 0, length, Charsets.UTF_8)
        withMessage(msg)
        withTimestamp(timestamp)
    }

    companion object {
        private const val EXTRA_MSG_PAYLOAD_SIZE = 26
    }
}
