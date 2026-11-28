package com.example.smsriskanalysis.ai

class GemmaSmsAnalyzer() : SmsAnalyzer {
    override suspend fun analyze(
        messageId: Long,
        message: String,
    ): ScamAnalysisResult {
        // Analyis
    }
}