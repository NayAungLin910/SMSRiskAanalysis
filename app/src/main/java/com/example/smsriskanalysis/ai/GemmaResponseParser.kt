
package com.example.smsriskanalysis.ai

import org.json.JSONArray
import org.json.JSONObject

object GemmaResponseParser {

    fun parse(
        jsonResponse: String,
        messageId: Long,
        originalMessage: String,
    ): ScamAnalysisResult {

        val json = JSONObject(jsonResponse)

        // 1. Extract and validate risk score
        val scoreValue = json.get("riskScore")

        require(scoreValue is Number) {
            "riskScore must be a number"
        }

        val scoreDouble = scoreValue.toDouble()

        require(
            !scoreDouble.isNaN() &&
                    !scoreDouble.isInfinite() &&
                    scoreDouble % 1.0 == 0.0 &&
                    scoreDouble in 0.0..100.0
        ) {
            "riskScore must be a whole number between 0 and 100"
        }

        val riskScore = scoreDouble.toInt()

        // 2. Derive risk level from the score
        val riskLevel = when (riskScore) {
            in 0..29 -> RiskLevel.SAFE
            in 30..69 -> RiskLevel.SUSPICIOUS
            else -> RiskLevel.DANGEROUS
        }

        // 3. Extract summary and recommendation
        val summary = requireString(json, "summary")
        val recommendation = requireString(json, "recommendation")

        // 4. Extract suspicious segments
        val segmentsArray = json.getJSONArray("suspiciousSegments")

        val segments = parseSuspiciousSegments(segmentsArray)

        // 5. Verify suspicious phrases against original SMS
        val validatedSegments = SuspiciousSegmentValidator.validate(
            originalMessage,
            segments,
        )

        // 6. Create the final result
        return ScamAnalysisResult(
            messageId = messageId,
            riskScore = riskScore,
            riskLevel = riskLevel,
            summary = summary,
            suspiciousSegments = validatedSegments,
            recommendation = recommendation
        )
    }

    private fun parseSuspiciousSegments(
        array: JSONArray
    ): List<SuspiciousSegment> {

        val segments = mutableListOf<SuspiciousSegment>()

        for (i in 0 until array.length()) {
            val segmentJson = array.getJSONObject(i)

            segments.add(
                SuspiciousSegment(
                    text = requireString(segmentJson, "text"),
                    reason = requireString(segmentJson, "reason")
                )
            )
        }

        return segments
    }

    private fun requireString(
        json: JSONObject,
        key: String
    ): String {
        val value = json.get(key)

        require(value is String && value.isNotBlank()) {
            "$key must be a non-empty string"
        }

        return value
    }
}
