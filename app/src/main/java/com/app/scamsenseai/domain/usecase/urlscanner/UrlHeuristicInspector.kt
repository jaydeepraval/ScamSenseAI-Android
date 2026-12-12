package com.app.scamsenseai.domain.usecase.urlscanner

import com.app.scamsenseai.domain.model.UrlCheckStatus
import com.app.scamsenseai.domain.model.UrlSecurityCheck
import java.net.URI
import java.util.Locale

data class ParsedUrlInspection(
    val originalUrl: String,
    val normalizedUrl: String,
    val domain: String,
    val isHttps: Boolean,
    val hasExplicitScheme: Boolean,
    val technicalChecks: List<UrlSecurityCheck>,
    val technicalSignals: List<String>,
    val heuristicScore: Int,
    val criticalFloorScore: Int,
    val heuristicCategory: String,
    val heuristicSummary: String,
    val heuristicIndicators: List<String>,
    val heuristicRecommendation: String
)

object UrlHeuristicInspector {

    private const val MAX_URL_LENGTH = 2048

    private val DANGEROUS_SCHEMES = setOf(
        "javascript",
        "data",
        "vbscript",
        "file",
        "intent"
    )

    private val URL_SHORTENERS = setOf(
        "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly", "is.gd",
        "buff.ly", "rb.gy", "cutt.ly", "tiny.cc", "shorturl.at",
        "rebrand.ly", "bl.ink", "s.id", "v.gd", "clck.ru"
    )

    private val HIGH_ABUSE_TLDS = setOf(
        "tk", "ml", "ga", "cf", "gq", "xyz", "top", "buzz",
        "click", "loan", "vip", "icu", "work", "support", "cam", "cfd"
    )

    private val PHISHING_KEYWORDS = setOf(
        "kyc", "verify", "verification", "login", "signin", "sign-in",
        "otp", "upi", "paytm", "phonepe", "gpay", "sbi", "hdfc",
        "icici", "axis", "aadhaar", "aadhar", "pan-card", "refund",
        "claim", "reward", "prize", "lottery", "winner", "urgent",
        "suspend", "suspended", "blocked", "update-bank", "netbanking",
        "wallet", "airdrop", "bonus"
    )

    private val TRUSTED_INDIAN_FINANCE_DOMAINS = setOf(
        "sbi.co.in", "onlinesbi.sbi", "hdfcbank.com", "icicibank.com",
        "axisbank.com", "paytm.com", "phonepe.com", "npci.org.in",
        "incometax.gov.in", "uidai.gov.in", "rbi.org.in"
    )

    private val EXECUTABLE_EXTENSIONS = listOf(
        ".apk", ".exe", ".msi", ".bat", ".cmd", ".scr", ".vbs", ".ps1"
    )

    private val IPV4_REGEX = Regex(
        "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
    )

    private val DOMAIN_LABEL_REGEX = Regex("^[a-z0-9-]+$")

    fun validateInput(rawInput: String): String {
        val trimmed = rawInput.trim()

        require(trimmed.isNotEmpty()) {
            "Please enter a website URL to scan"
        }

        require(trimmed.length <= MAX_URL_LENGTH) {
            "URL cannot exceed $MAX_URL_LENGTH characters"
        }

        require(!trimmed.any { it.isWhitespace() }) {
            "URL cannot contain spaces. Enter a single website link."
        }

        return trimmed
    }

    fun inspect(rawInput: String): ParsedUrlInspection {
        val cleaned = validateInput(rawInput)

        val schemeMatch = Regex("^([a-zA-Z][a-zA-Z0-9+.-]*):").find(cleaned)
        val explicitScheme = schemeMatch?.groupValues?.get(1)?.lowercase(Locale.ROOT)

        if (explicitScheme != null && explicitScheme in DANGEROUS_SCHEMES) {
            throw IllegalArgumentException(
                "Unsafe '$explicitScheme:' links are not supported web URLs and may execute malicious code."
            )
        }

        if (explicitScheme != null && explicitScheme != "http" && explicitScheme != "https") {
            throw IllegalArgumentException(
                "Unsupported protocol '$explicitScheme:'. Enter an http:// or https:// website link."
            )
        }

        val hasExplicitScheme = explicitScheme != null
        val normalizedUrl = if (hasExplicitScheme) cleaned else "https://$cleaned"

        val uri = try {
            URI(normalizedUrl)
        } catch (_: Exception) {
            throw IllegalArgumentException(
                "Invalid URL format. Example: https://example.com"
            )
        }

        val rawHost = uri.host?.lowercase(Locale.ROOT)
            ?: extractFallbackHost(normalizedUrl)

        if (rawHost.isNullOrBlank()) {
            throw IllegalArgumentException(
                "Could not find a valid website domain in this URL."
            )
        }

        val isIpAddress = IPV4_REGEX.matches(rawHost) || rawHost.contains(":")
        if (!isIpAddress) {
            validateDomainHost(rawHost)
        }

        val isHttps = (uri.scheme ?: "https").equals("https", ignoreCase = true)
        val hasUserInfo = !uri.userInfo.isNullOrBlank() || normalizedUrl.substringBefore("?").contains("@")
        val isPunycode = rawHost.split(".").any { it.startsWith("xn--") }
        val tld = if (!isIpAddress && rawHost.contains(".")) rawHost.substringAfterLast(".") else ""
        val isSuspiciousTld = tld in HIGH_ABUSE_TLDS

        val rootDomain = extractComparableDomain(rawHost)
        val isShortener = rawHost in URL_SHORTENERS || rootDomain in URL_SHORTENERS

        val hostWithoutWww = rawHost.removePrefix("www.")
        val labels = hostWithoutWww.split(".").filter { it.isNotBlank() }
        val hasExcessiveSubdomains = !isIpAddress && labels.size >= 4
        val hasExcessiveHyphens = hostWithoutWww.count { it == '-' } >= 3
        val isUnusuallyLongUrl = normalizedUrl.length > 90

        val pathAndQuery = ((uri.rawPath ?: "") + " " + (uri.rawQuery ?: "")).lowercase(Locale.ROOT)
        val fullInspectable = "$hostWithoutWww $pathAndQuery"

        val matchedDangerousExt = EXECUTABLE_EXTENSIONS.firstOrNull { ext ->
            (uri.rawPath ?: "").lowercase(Locale.ROOT).endsWith(ext)
        }

        val isTrustedOfficialDomain = rootDomain in TRUSTED_INDIAN_FINANCE_DOMAINS ||
            rawHost in TRUSTED_INDIAN_FINANCE_DOMAINS

        val matchedKeywords = if (isTrustedOfficialDomain) {
            emptyList()
        } else {
            PHISHING_KEYWORDS.filter { keyword ->
                fullInspectable.contains(keyword)
            }
        }

        val checks = mutableListOf<UrlSecurityCheck>()
        val indicators = mutableListOf<String>()
        val technicalSignals = mutableListOf<String>()

        var score = 5
        var criticalFloor = 0

        // 1. HTTPS / Encryption check
        when {
            !isHttps -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Connection Security (HTTP)",
                        detail = "Uses unencrypted HTTP. Passwords, OTPs, or payment details can be intercepted.",
                        status = UrlCheckStatus.DANGER
                    )
                )
                indicators.add("Unencrypted HTTP protocol instead of HTTPS")
                technicalSignals.add("protocol=HTTP (unencrypted)")
                score += 25
            }
            !hasExplicitScheme -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Connection Security",
                        detail = "No protocol was typed; defaulted to HTTPS for inspection. Verify the lock icon before entering data.",
                        status = UrlCheckStatus.WARNING
                    )
                )
                technicalSignals.add("protocol=unspecified (defaulted to https)")
                score += 5
            }
            else -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Connection Security (HTTPS)",
                        detail = "Uses encrypted HTTPS transport.",
                        status = UrlCheckStatus.PASS
                    )
                )
                technicalSignals.add("protocol=HTTPS")
            }
        }

        // 2. Host & Obfuscation check
        when {
            hasUserInfo -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "URL Obfuscation (@ Trick)",
                        detail = "Contains '@' before the real host ($rawHost), a classic phishing technique to hide the true site.",
                        status = UrlCheckStatus.DANGER
                    )
                )
                indicators.add("Contains '@' credential/userinfo obfuscation masking destination '$rawHost'")
                technicalSignals.add("obfuscation=userinfo_at_symbol, actual_host=$rawHost")
                score += 45
                criticalFloor = maxOf(criticalFloor, 75)
            }
            isIpAddress -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Host Type (Raw IP Address)",
                        detail = "Links to raw IP '$rawHost' instead of a legitimate domain name.",
                        status = UrlCheckStatus.DANGER
                    )
                )
                indicators.add("Uses raw IP address ($rawHost) rather than a registered domain")
                technicalSignals.add("host_type=raw_ip ($rawHost)")
                score += 35
                criticalFloor = maxOf(criticalFloor, 60)
            }
            isPunycode -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "IDN / Punycode Domain",
                        detail = "Domain contains 'xn--' Punycode encoding, often used in lookalike character spoofing.",
                        status = UrlCheckStatus.DANGER
                    )
                )
                indicators.add("Punycode/homograph domain detected ($rawHost)")
                technicalSignals.add("homograph=punycode ($rawHost)")
                score += 40
                criticalFloor = maxOf(criticalFloor, 65)
            }
            else -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Domain & Host Integrity",
                        detail = "Standard domain host ($rawHost) with no IP or Punycode obfuscation.",
                        status = UrlCheckStatus.PASS
                    )
                )
                technicalSignals.add("host=$rawHost")
            }
        }

        // 3. TLD & Domain Structure
        when {
            isSuspiciousTld && (hasExcessiveSubdomains || hasExcessiveHyphens) -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Domain & TLD Reputation",
                        detail = "High-abuse TLD (.$tld) combined with complex subdomains or multiple hyphens.",
                        status = UrlCheckStatus.DANGER
                    )
                )
                indicators.add("High-abuse TLD '.$tld' with suspicious subdomain/hyphen pattern")
                technicalSignals.add("tld=.$tld (high-abuse), complex_structure=true")
                score += 30
            }
            isSuspiciousTld -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Top-Level Domain (.$tld)",
                        detail = "Uses '.$tld', a low-cost TLD commonly abused in temporary phishing sites.",
                        status = UrlCheckStatus.WARNING
                    )
                )
                indicators.add("Uses high-abuse top-level domain '.$tld'")
                technicalSignals.add("tld=.$tld (high-abuse)")
                score += 20
            }
            hasExcessiveSubdomains || hasExcessiveHyphens -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Domain Structure",
                        detail = "Multiple subdomains or hyphens detected; verify the root domain '$rootDomain'.",
                        status = UrlCheckStatus.WARNING
                    )
                )
                indicators.add("Complex domain structure (${labels.size} labels / multiple hyphens)")
                technicalSignals.add("complex_structure=true, root_domain=$rootDomain")
                score += 18
            }
            else -> {
                checks.add(
                    UrlSecurityCheck(
                        title = "Domain Structure",
                        detail = "Clean domain structure on '$rootDomain'.",
                        status = UrlCheckStatus.PASS
                    )
                )
                technicalSignals.add("root_domain=$rootDomain")
            }
        }

        // 4. URL Shortener Check
        if (isShortener) {
            checks.add(
                UrlSecurityCheck(
                    title = "URL Shortener Detected",
                    detail = "'$rawHost' masks the final destination URL. Expand or verify before opening.",
                    status = UrlCheckStatus.WARNING
                )
            )
            indicators.add("Shortened URL ($rawHost) hides the real destination website")
            technicalSignals.add("url_shortener=true ($rawHost)")
            score += 25
        } else {
            checks.add(
                UrlSecurityCheck(
                    title = "Destination Transparency",
                    detail = "Not a known URL shortening service.",
                    status = UrlCheckStatus.PASS
                )
            )
        }

        // 5. Malware / Phishing Keywords
        if (matchedDangerousExt != null) {
            checks.add(
                UrlSecurityCheck(
                    title = "Executable Download ($matchedDangerousExt)",
                    detail = "Direct link to an installer/executable ($matchedDangerousExt). High malware/scam risk.",
                    status = UrlCheckStatus.DANGER
                )
            )
            indicators.add("Direct link to executable/package file ($matchedDangerousExt)")
            technicalSignals.add("executable_download=$matchedDangerousExt")
            score += 45
            criticalFloor = maxOf(criticalFloor, 75)
        }

        if (matchedKeywords.isNotEmpty()) {
            val keywordList = matchedKeywords.take(5).joinToString(", ")
            val isHighKeywordRisk = matchedKeywords.size >= 2 || isSuspiciousTld || !isHttps
            checks.add(
                UrlSecurityCheck(
                    title = "Phishing Keyword Signals",
                    detail = "Contains sensitive/lure terms ($keywordList) on an unverified domain.",
                    status = if (isHighKeywordRisk) UrlCheckStatus.DANGER else UrlCheckStatus.WARNING
                )
            )
            indicators.add("Suspicious phishing/financial keywords in URL: $keywordList")
            technicalSignals.add("suspicious_keywords=[$keywordList]")
            score += if (isHighKeywordRisk) 28 else 15
        } else if (isUnusuallyLongUrl) {
            checks.add(
                UrlSecurityCheck(
                    title = "URL Length & Parameters",
                    detail = "Unusually long URL (${normalizedUrl.length} chars) which can obscure redirect targets.",
                    status = UrlCheckStatus.WARNING
                )
            )
            technicalSignals.add("long_url=${normalizedUrl.length}")
            score += 10
        } else if (matchedDangerousExt == null) {
            checks.add(
                UrlSecurityCheck(
                    title = "Phishing & Payload Check",
                    detail = "No common phishing lure terms or dangerous executable file extensions found.",
                    status = UrlCheckStatus.PASS
                )
            )
        }

        val clampedScore = maxOf(score, criticalFloor).coerceIn(0, 100)

        val category = when {
            matchedDangerousExt != null -> "Malware / APK Risk"
            hasUserInfo || isPunycode -> "Phishing / Spoofed Link"
            isShortener -> "Shortened Link"
            matchedKeywords.isNotEmpty() && clampedScore >= 50 -> "Credential / Payment Phishing"
            clampedScore >= 70 -> "High-Risk Website"
            clampedScore >= 30 -> "Suspicious Link"
            else -> "Low-Risk Website"
        }

        val summary = when {
            clampedScore >= 70 ->
                "Offline URL inspection detected strong fraud or malware indicators on '$rawHost'. Avoid opening this link or entering sensitive information."
            clampedScore >= 30 ->
                "Offline URL inspection found suspicious characteristics on '$rawHost'. Verify the sender and official domain independently before proceeding."
            else ->
                "No obvious structural red flags were detected in the URL format for '$rawHost'. Still verify the site before sharing credentials or payments."
        }

        val recommendation = when {
            clampedScore >= 70 ->
                "Do not open this link, install files from it, or enter OTP/UPI/banking details. Block and report the sender if unsolicited."
            clampedScore >= 30 ->
                "Do not log in or make payments via this link directly. Navigate manually to the official website or app instead."
            else ->
                "Always double-check the exact domain spelling and HTTPS padlock before signing in or entering payment info."
        }

        return ParsedUrlInspection(
            originalUrl = cleaned,
            normalizedUrl = normalizedUrl,
            domain = rawHost,
            isHttps = isHttps,
            hasExplicitScheme = hasExplicitScheme,
            technicalChecks = checks,
            technicalSignals = technicalSignals,
            heuristicScore = clampedScore,
            criticalFloorScore = criticalFloor,
            heuristicCategory = category,
            heuristicSummary = summary,
            heuristicIndicators = indicators,
            heuristicRecommendation = recommendation
        )
    }

    private fun validateDomainHost(host: String) {
        if (!host.contains(".") || host.startsWith(".") || host.endsWith(".")) {
            throw IllegalArgumentException(
                "Please enter a valid website domain (e.g. https://example.com)"
            )
        }
        val labels = host.split(".")
        val validLabels = labels.all { label ->
            label.isNotEmpty() &&
                label.length <= 63 &&
                DOMAIN_LABEL_REGEX.matches(label) &&
                !label.startsWith("-") &&
                !label.endsWith("-")
        }
        if (!validLabels || labels.last().length < 2) {
            throw IllegalArgumentException(
                "The website domain '$host' is not valid."
            )
        }
    }

    private fun extractFallbackHost(url: String): String? {
        val afterScheme = url.substringAfter("://", url)
        val authority = afterScheme.substringBefore("/").substringBefore("?").substringBefore("#")
        val hostPart = authority.substringAfterLast("@").substringBefore(":")
        return hostPart.takeIf { it.isNotBlank() }?.lowercase(Locale.ROOT)
    }

    private fun extractComparableDomain(host: String): String {
        val cleaned = host.removePrefix("www.")
        val parts = cleaned.split(".")
        if (parts.size <= 2) return cleaned
        val lastTwo = "${parts[parts.size - 2]}.${parts.last()}"
        val twoPartPublicSuffixes = setOf("co.in", "co.uk", "org.in", "gov.in", "ac.in", "com.au")
        return if (lastTwo in twoPartPublicSuffixes && parts.size >= 3) {
            "${parts[parts.size - 3]}.$lastTwo"
        } else {
            lastTwo
        }
    }
}
