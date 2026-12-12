package com.app.scamsenseai.domain.usecase.jobscam

import com.app.scamsenseai.domain.model.JobCheckStatus
import com.app.scamsenseai.domain.model.JobOfferInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JobScamHeuristicInspectorTest {

    @Test
    fun `inspect upfront fee offer flags high risk and advance fee scam type`() {
        val result = JobScamHeuristicInspector.inspect(
            JobOfferInput(
                jobDescription = "Selected without interview. Pay refundable security deposit Rs 1999 via UPI for laptop kit.",
                companyName = "TCS",
                recruiterContact = "tcs.hiring@gmail.com"
            )
        )

        assertTrue(result.heuristicScore >= 80)
        assertEquals("Advance-Fee Job Scam", result.heuristicScamType)
        assertTrue(result.redFlagChecks.any { it.title.contains("Payment") && it.status == JobCheckStatus.DANGER })
    }

    @Test
    fun `inspect telegram task scam scores high risk`() {
        val result = JobScamHeuristicInspector.inspect(
            JobOfferInput(
                jobDescription = "Earn 5000 per day with daily payout doing YouTube like and subscribe tasks. Join Telegram t.me/task_desk now!",
                recruiterContact = "Telegram @task_hr"
            )
        )

        assertTrue(result.heuristicScore >= 75)
        assertEquals("Telegram / Task Scam", result.heuristicScamType)
        assertTrue(result.heuristicIndicators.isNotEmpty())
    }

    @Test
    fun `inspect otp and banking secret request sets high critical floor`() {
        val result = JobScamHeuristicInspector.inspect(
            JobOfferInput(
                jobDescription = "Confirm your job onboarding by sharing your OTP and UPI PIN for salary verification."
            )
        )

        assertTrue(result.criticalFloorScore >= 80)
        assertTrue(result.heuristicScore >= 80)
        assertEquals("Financial / Credential Theft", result.heuristicScamType)
    }

    @Test
    fun `inspect legitimate corporate job post returns low risk score`() {
        val result = JobScamHeuristicInspector.inspect(
            JobOfferInput(
                jobDescription = "Hiring Android Engineer with 3+ years Kotlin experience. Standard technical interviews and HR round.",
                companyName = "Infosys",
                recruiterContact = "careers@infosys.com",
                jobUrl = "https://www.infosys.com/careers"
            )
        )

        assertTrue(result.heuristicScore < 30)
        assertEquals("Low-Risk Job Posting", result.heuristicScamType)
        assertTrue(result.redFlagChecks.all { it.status == JobCheckStatus.PASS })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `inspect blank job description throws IllegalArgumentException`() {
        JobScamHeuristicInspector.inspect(JobOfferInput(jobDescription = "   "))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `inspect invalid optional jobUrl throws IllegalArgumentException`() {
        JobScamHeuristicInspector.inspect(
            JobOfferInput(
                jobDescription = "Valid job description text",
                jobUrl = "javascript:alert(1)"
            )
        )
    }
}
