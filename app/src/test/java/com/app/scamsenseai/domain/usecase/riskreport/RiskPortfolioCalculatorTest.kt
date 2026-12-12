package com.app.scamsenseai.domain.usecase.riskreport

import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.model.ThreatPosture
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskPortfolioCalculatorTest {

    @Test
    fun `summarize empty scans returns NO_DATA posture and zero counts`() {
        val summary = RiskPortfolioCalculator.summarize(emptyList())

        assertEquals(0, summary.totalScans)
        assertEquals(0, summary.averageRiskScore)
        assertEquals(ThreatPosture.NO_DATA, summary.posture)
        assertTrue(summary.recentHighRiskSummaries.isEmpty())
    }

    @Test
    fun `summarize mixed scans calculates counts averages and HIGH_EXPOSURE posture`() {
        val scans = listOf(
            ScanHistory(1, "MESSAGE", "UPI refund", 85, "HIGH_RISK", "Fake UPI collect request", 1000L),
            ScanHistory(2, "URL", "http://sbi-kyc.xyz", 90, "HIGH_RISK", "Phishing bank domain", 2000L),
            ScanHistory(3, "JOB", "Infosys careers", 15, "SAFE", "Legitimate job posting", 3000L)
        )

        val summary = RiskPortfolioCalculator.summarize(scans)

        assertEquals(3, summary.totalScans)
        assertEquals(1, summary.safeCount)
        assertEquals(0, summary.suspiciousCount)
        assertEquals(2, summary.highRiskCount)
        assertEquals(63, summary.averageRiskScore)
        assertEquals(1, summary.messageScans)
        assertEquals(1, summary.urlScans)
        assertEquals(1, summary.jobScans)
        assertEquals(ThreatPosture.HIGH_EXPOSURE, summary.posture)
        assertEquals(2, summary.recentHighRiskSummaries.size)
    }

    @Test
    fun `summarize safe scans returns LOW_EXPOSURE posture`() {
        val scans = listOf(
            ScanHistory(1, "URL", "https://www.sbi.co.in", 5, "SAFE", "Official bank domain", 1000L),
            ScanHistory(2, "MESSAGE", "Meeting at 3pm", 10, "SAFE", "Normal conversation", 2000L)
        )

        val summary = RiskPortfolioCalculator.summarize(scans)

        assertEquals(ThreatPosture.LOW_EXPOSURE, summary.posture)
        assertEquals(2, summary.safeCount)
    }

    @Test
    fun `offline playbook report matches UPI query and portfolio trends query`() {
        val portfolio = RiskPortfolioCalculator.summarize(
            listOf(
                ScanHistory(1, "MESSAGE", "Claim prize", 80, "HIGH_RISK", "UPI fraud alert", 1000L)
            )
        )

        val upiReport = FraudPlaybookCatalog.buildOfflineReport("Explain UPI collect request scam", portfolio)
        assertEquals("UPI Collect & QR Payment Scam", upiReport.topic)
        assertTrue(upiReport.isOfflineFallback)

        val trendReport = FraudPlaybookCatalog.buildOfflineReport("Analyze my scan history trends", portfolio)
        assertEquals("Personal Scan Portfolio Briefing", trendReport.topic)
        assertTrue(trendReport.summary.contains("1 total scans"))
    }
}
