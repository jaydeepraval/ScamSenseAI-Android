package com.app.scamsenseai.data.mapper

import com.app.scamsenseai.data.local.entity.ScanHistoryEntity
import com.app.scamsenseai.domain.model.ScanHistory

fun ScanHistoryEntity.toDomain(): ScanHistory {
    return ScanHistory(
        id = id,
        scanType = scanType,
        scannedContent = scannedContent,
        riskScore = riskScore,
        riskLevel = riskLevel,
        analysisSummary = analysisSummary,
        scannedAt = scannedAt
    )
}

fun ScanHistory.toEntity(): ScanHistoryEntity {
    return ScanHistoryEntity(
        id = id,
        scanType = scanType,
        scannedContent = scannedContent,
        riskScore = riskScore,
        riskLevel = riskLevel,
        analysisSummary = analysisSummary,
        scannedAt = scannedAt
    )
}
