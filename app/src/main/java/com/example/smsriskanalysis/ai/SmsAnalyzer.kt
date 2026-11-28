package com.example.smsriskanalysis.ai

interface SmsAnalyzer {
    suspend fun analyze(
        messageId: Long,
        message: String
    ): ScamAnalysisResult
}