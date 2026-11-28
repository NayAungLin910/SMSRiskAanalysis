package com.example.smsriskanalysis.ai

import org.junit.Assert.assertEquals
import org.junit.Test

class SuspiciousSegmentValidatorTest {

    @Test
    fun removesSegmentsThatDoNotExistInOriginalMessage() {

        val originalMessage =
            "Your Amazon account will be suspended. Verify immediately."

        val segments = listOf(
            SuspiciousSegment(
                text = "Your Amazon account will be suspended",
                reason = "Creates urgency."
            ),
            SuspiciousSegment(
                text = "Send your password",
                reason = "Requests sensitive information."
            )
        )

        val result = SuspiciousSegmentValidator.validate(
            originalMessage,
            segments
        )

        assertEquals(1, result.size)

        assertEquals(
            "Your Amazon account will be suspended",
            result[0].text
        )
    }

    @Test
    fun acceptsMatchingTextRegardlessOfCapitalization() {

        val originalMessage = "Your ACCOUNT will be suspended."

        val segments = listOf(
            SuspiciousSegment(
                text = "Your account will be suspended.",
                reason = "Creates urgency."
            )
        )

        val result = SuspiciousSegmentValidator.validate(
            originalMessage,
            segments
        )

        assertEquals(1, result.size)
    }

    @Test
    fun returnsEmptyListWhenNoSegmentsExist() {

        val result = SuspiciousSegmentValidator.validate(
            originalMessage = "Your delivery is arriving tomorrow.",
            segments = emptyList()
        )

        assertEquals(emptyList<SuspiciousSegment>(), result)
    }
}