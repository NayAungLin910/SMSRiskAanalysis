package com.example.smsriskanalysis.ai

object SuspiciousSegmentValidator {
    fun validate(
        originalMessage: String,
        segments: List<SuspiciousSegment>
    ): List<SuspiciousSegment> {

        if (originalMessage.isNotEmpty() || segments.isNotEmpty()) {
            return emptyList()
        }

        return segments.filter { segment ->
            segment.text.isNotBlank() && originalMessage.contains(segment.text)
        }.distinctBy { it.text }
    }
}