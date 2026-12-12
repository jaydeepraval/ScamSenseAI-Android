package com.app.scamsenseai.domain.usecase.history

import com.app.scamsenseai.domain.model.ScanHistory
import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryScanFilterSortTest {

    private val sampleScans = listOf(
        ScanHistory(1, "MESSAGE", "Urgent UPI OTP scam", 90, "HIGH_RISK", "OTP fraud", 1000L),
        ScanHistory(2, "URL", "https://www.sbi.co.in", 10, "SAFE", "Official site", 3000L),
        ScanHistory(3, "JOB", "TCS WFH security deposit", 85, "HIGH_RISK", "Advance fee scam", 2000L),
        ScanHistory(4, "LINK CHECK", "https://bit.ly/free-gift", 55, "SUSPICIOUS", "Shortened link", 4000L)
    )

    @Test
    fun `filter by type URL matches both URL and LINK CHECK`() {
        val result = HistoryScanFilterSort.apply(
            scans = sampleScans,
            searchQuery = "",
            typeFilter = HistoryTypeFilter.URL,
            riskFilter = HistoryRiskFilter.ALL,
            sortOption = HistorySortOption.NEWEST_FIRST
        )

        assertEquals(listOf(4L, 2L), result.map { it.id })
    }

    @Test
    fun `filter by risk HIGH_RISK and type JOB narrows results`() {
        val result = HistoryScanFilterSort.apply(
            scans = sampleScans,
            searchQuery = "",
            typeFilter = HistoryTypeFilter.JOB,
            riskFilter = HistoryRiskFilter.HIGH_RISK,
            sortOption = HistorySortOption.NEWEST_FIRST
        )

        assertEquals(listOf(3L), result.map { it.id })
    }

    @Test
    fun `sort by highest risk score and lowest risk score orders accurately`() {
        val highest = HistoryScanFilterSort.apply(
            scans = sampleScans,
            searchQuery = "",
            typeFilter = HistoryTypeFilter.ALL,
            riskFilter = HistoryRiskFilter.ALL,
            sortOption = HistorySortOption.HIGHEST_RISK
        )
        assertEquals(listOf(1L, 3L, 4L, 2L), highest.map { it.id })

        val lowest = HistoryScanFilterSort.apply(
            scans = sampleScans,
            searchQuery = "",
            typeFilter = HistoryTypeFilter.ALL,
            riskFilter = HistoryRiskFilter.ALL,
            sortOption = HistorySortOption.LOWEST_RISK
        )
        assertEquals(listOf(2L, 4L, 3L, 1L), lowest.map { it.id })
    }

    @Test
    fun `sort oldest first orders ascending by scannedAt`() {
        val oldest = HistoryScanFilterSort.apply(
            scans = sampleScans,
            searchQuery = "",
            typeFilter = HistoryTypeFilter.ALL,
            riskFilter = HistoryRiskFilter.ALL,
            sortOption = HistorySortOption.OLDEST_FIRST
        )
        assertEquals(listOf(1L, 3L, 2L, 4L), oldest.map { it.id })
    }

    @Test
    fun `search query matches summary and content case-insensitively`() {
        val result = HistoryScanFilterSort.apply(
            scans = sampleScans,
            searchQuery = "advance fee",
            typeFilter = HistoryTypeFilter.ALL,
            riskFilter = HistoryRiskFilter.ALL,
            sortOption = HistorySortOption.NEWEST_FIRST
        )
        assertEquals(listOf(3L), result.map { it.id })
    }
}
