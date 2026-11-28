package com.example.smsriskanalysis.data.repository.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sms_analysis")
data class AnalysisEntity (
    @PrimaryKey
    val messageId: Long,

    val messageHash: String,

    val riskScore: Int,

    val riskLevel: String,

    val summary: String,

    val suspiciousSegmentsJson: String,

    val recommendation: String,

    val modelVersion: String,

    val analyzedAt: Long
)