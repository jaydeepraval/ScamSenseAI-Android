package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.model.ScanHistory

enum class HistoryTypeFilter(val label: String) {
    ALL("All Types"),
    MESSAGE("Messages"),
    URL("URLs"),
    JOB("Fake Jobs")
}

enum class HistoryRiskFilter(val label: String) {
    ALL("All Risks"),
    HIGH_RISK("High Risk"),
    SUSPICIOUS("Suspicious"),
    SAFE("Safe")
}

enum class HistorySortOption(val label: String) {
    NEWEST_FIRST("Newest First"),
    OLDEST_FIRST("Oldest First"),
    HIGHEST_RISK("Highest Risk Score"),
    LOWEST_RISK("Lowest Risk Score")
}

object HistoryScanFilterSort {

    fun apply(
        scans: List<ScanHistory>,
        searchQuery: String,
        typeFilter: HistoryTypeFilter,
        riskFilter: HistoryRiskFilter,
        sortOption: HistorySortOption
    ): List<ScanHistory> {
        val cleanedQuery = searchQuery.trim()

        val filtered = scans.filter { scan ->
            val matchesType = when (typeFilter) {
                HistoryTypeFilter.ALL -> true
                HistoryTypeFilter.MESSAGE -> scan.scanType.equals("MESSAGE", ignoreCase = true)
                HistoryTypeFilter.URL ->
                    scan.scanType.equals("URL", ignoreCase = true) ||
                        scan.scanType.equals("LINK CHECK", ignoreCase = true)
                HistoryTypeFilter.JOB -> scan.scanType.equals("JOB", ignoreCase = true)
            }

            val matchesRisk = when (riskFilter) {
                HistoryRiskFilter.ALL -> true
                HistoryRiskFilter.HIGH_RISK ->
                    scan.riskLevel.equals("HIGH_RISK", ignoreCase = true) ||
                        scan.riskLevel.equals("HIGH RISK", ignoreCase = true)
                HistoryRiskFilter.SUSPICIOUS ->
                    scan.riskLevel.equals("SUSPICIOUS", ignoreCase = true)
                HistoryRiskFilter.SAFE ->
                    scan.riskLevel.equals("SAFE", ignoreCase = true)
            }

            val matchesQuery = cleanedQuery.isEmpty() ||
                scan.scannedContent.contains(cleanedQuery, ignoreCase = true) ||
                scan.scanType.contains(cleanedQuery, ignoreCase = true) ||
                scan.riskLevel.contains(cleanedQuery, ignoreCase = true) ||
                scan.analysisSummary.contains(cleanedQuery, ignoreCase = true)

            matchesType && matchesRisk && matchesQuery
        }

        return when (sortOption) {
            HistorySortOption.NEWEST_FIRST ->
                filtered.sortedByDescending { it.scannedAt }
            HistorySortOption.OLDEST_FIRST ->
                filtered.sortedBy { it.scannedAt }
            HistorySortOption.HIGHEST_RISK ->
                filtered.sortedWith(
                    compareByDescending<ScanHistory> { it.riskScore }
                        .thenByDescending { it.scannedAt }
                )
            HistorySortOption.LOWEST_RISK ->
                filtered.sortedWith(
                    compareBy<ScanHistory> { it.riskScore }
                        .thenByDescending { it.scannedAt }
                )
        }
    }
}
