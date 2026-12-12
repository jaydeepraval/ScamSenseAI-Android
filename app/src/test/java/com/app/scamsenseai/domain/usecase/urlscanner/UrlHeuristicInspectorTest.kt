package com.app.scamsenseai.domain.usecase.urlscanner

import com.app.scamsenseai.domain.model.UrlCheckStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlHeuristicInspectorTest {

    @Test
    fun `inspect official HTTPS finance site returns low score`() {
        val result = UrlHeuristicInspector.inspect("https://www.sbi.co.in")

        assertEquals("www.sbi.co.in", result.domain)
        assertTrue(result.isHttps)
        assertTrue(result.heuristicScore < 30)
        assertTrue(result.heuristicIndicators.isEmpty())
    }

    @Test
    fun `inspect URL without scheme defaults to https and flags unspecified protocol`() {
        val result = UrlHeuristicInspector.inspect("example.com/about")

        assertEquals("https://example.com/about", result.normalizedUrl)
        assertEquals("example.com", result.domain)
        assertTrue(result.isHttps)
        assertFalse(result.hasExplicitScheme)
        assertTrue(result.technicalChecks.any { it.status == UrlCheckStatus.WARNING })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `inspect blank URL throws IllegalArgumentException`() {
        UrlHeuristicInspector.inspect("   ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `inspect text with spaces throws IllegalArgumentException`() {
        UrlHeuristicInspector.inspect("not a url")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `inspect javascript scheme throws IllegalArgumentException`() {
        UrlHeuristicInspector.inspect("javascript:alert(1)")
    }

    @Test
    fun `inspect http phishing link with suspicious TLD and keywords scores high`() {
        val result = UrlHeuristicInspector.inspect("http://sbi-kyc-update.xyz/verify-otp")

        assertFalse(result.isHttps)
        assertEquals("sbi-kyc-update.xyz", result.domain)
        assertTrue(result.heuristicScore >= 70)
        assertTrue(result.technicalChecks.any { it.status == UrlCheckStatus.DANGER })
        assertTrue(result.heuristicIndicators.isNotEmpty())
    }

    @Test
    fun `inspect raw IP URL sets critical floor and danger check`() {
        val result = UrlHeuristicInspector.inspect("http://192.168.1.50/login")

        assertEquals("192.168.1.50", result.domain)
        assertTrue(result.criticalFloorScore >= 60)
        assertTrue(result.heuristicScore >= 60)
        assertTrue(result.technicalChecks.any { it.title.contains("Raw IP") && it.status == UrlCheckStatus.DANGER })
    }

    @Test
    fun `inspect userinfo at-symbol spoofing sets critical high risk floor`() {
        val result = UrlHeuristicInspector.inspect("https://google.com@evil-phish.tk/signin")

        assertEquals("evil-phish.tk", result.domain)
        assertTrue(result.criticalFloorScore >= 75)
        assertTrue(result.heuristicScore >= 75)
    }

    @Test
    fun `inspect punycode domain flags homograph danger`() {
        val result = UrlHeuristicInspector.inspect("https://xn--pypal-4ve.com/login")

        assertTrue(result.criticalFloorScore >= 65)
        assertTrue(result.technicalChecks.any { it.title.contains("Punycode") && it.status == UrlCheckStatus.DANGER })
    }

    @Test
    fun `inspect URL shortener flags destination transparency warning`() {
        val result = UrlHeuristicInspector.inspect("https://bit.ly/3xYzAbC")

        assertTrue(result.technicalChecks.any { it.title.contains("Shortener") && it.status == UrlCheckStatus.WARNING })
        assertTrue(result.heuristicScore >= 30)
    }

    @Test
    fun `inspect direct apk download sets critical floor`() {
        val result = UrlHeuristicInspector.inspect("https://free-rewards.top/app-update.apk")

        assertTrue(result.criticalFloorScore >= 75)
        assertTrue(result.heuristicScore >= 75)
        assertTrue(result.technicalChecks.any { it.title.contains("Executable") && it.status == UrlCheckStatus.DANGER })
    }
}
