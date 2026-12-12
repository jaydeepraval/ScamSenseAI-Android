package com.app.scamsenseai.domain.usecase.trending

import com.app.scamsenseai.domain.model.ScamTrendCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrendingScamCatalogTest {

    @Test
    fun `catalog contains rich entries across categories`() {
        assertTrue(TrendingScamCatalog.scams.size >= 6)
        assertTrue(TrendingScamCatalog.scams.all { it.redFlags.isNotEmpty() && it.howToVerify.isNotEmpty() })
    }

    @Test
    fun `filter by category returns matching items only`() {
        val jobScams = TrendingScamCatalog.filter(ScamTrendCategory.JOB_SCAMS, "")

        assertTrue(jobScams.isNotEmpty())
        assertTrue(jobScams.all { it.category == ScamTrendCategory.JOB_SCAMS })
    }

    @Test
    fun `filter by query matches title channel and red flags`() {
        val upiResults = TrendingScamCatalog.filter(ScamTrendCategory.ALL, "UPI")

        assertTrue(upiResults.isNotEmpty())
        assertTrue(
            upiResults.any {
                it.title.contains("UPI", ignoreCase = true) ||
                    it.summary.contains("UPI", ignoreCase = true) ||
                    it.redFlags.any { flag -> flag.contains("UPI", ignoreCase = true) }
            }
        )
    }

    @Test
    fun `filter with unmatched query returns empty list`() {
        val results = TrendingScamCatalog.filter(ScamTrendCategory.ALL, "zzzz_nonexistent_scam")

        assertEquals(0, results.size)
    }

    @Test
    fun `offline briefing returns curated briefing per category`() {
        ScamTrendCategory.entries.forEach { category ->
            val briefing = TrendingScamCatalog.buildOfflineBriefing(category)
            assertTrue(briefing.headline.isNotBlank())
            assertTrue(briefing.keyTakeaway.isNotBlank())
            assertTrue(briefing.emergingPatterns.isNotEmpty())
            assertFalse(briefing.isAiGenerated)
        }
    }
}
