package com.example.smsriskanalysis.ai;

data class ScamAnalysisResult (
        val messageId: Long,
        val riskScore: Int,
        val riskLevel: RiskLevel,
        val summary: String,
        val suspiciousSegments: List<SuspiciousSegment>,
        val recommendation: String,
)

data class SuspiciousSegment(
        val text: String,
        val reason: String,
)

enum class RiskLevel {
        SAFE,
        SUSPICIOUS,
        DANGEROUS,
}