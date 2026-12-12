package com.app.scamsenseai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val scanType: String,
    val scannedContent: String,
    val riskScore: Int,
    val riskLevel: String,
    val analysisSummary: String,
    val scannedAt: Long = System.currentTimeMillis()
) {
}