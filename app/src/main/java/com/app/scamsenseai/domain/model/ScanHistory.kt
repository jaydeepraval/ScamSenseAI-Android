package com.app.scamsenseai.domain.model

data class ScanHistory(
    val id: Long = 0,
    val scanType: String,
    val scannedContent: String,
    val riskScore: Int,
    val riskLevel: String,
    val analysisSummary: String,
    val scannedAt: Long
)
