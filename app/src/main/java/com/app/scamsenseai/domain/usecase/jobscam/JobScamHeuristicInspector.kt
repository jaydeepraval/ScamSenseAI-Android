package com.app.scamsenseai.domain.usecase.jobscam

import com.app.scamsenseai.domain.model.JobCheckStatus
import com.app.scamsenseai.domain.model.JobOfferInput
import com.app.scamsenseai.domain.model.JobRedFlagCheck
import com.app.scamsenseai.domain.usecase.urlscanner.UrlHeuristicInspector
import java.util.Locale

data class ParsedJobInspection(
    val cleanedInput: JobOfferInput,
    val redFlagChecks: List<JobRedFlagCheck>,
    val technicalSignals: List<String>,
    val heuristicScore: Int,
    val criticalFloorScore: Int,
    val heuristicScamType: String,
    val heuristicSummary: String,
    val heuristicIndicators: List<String>,
    val heuristicVerificationSteps: List<String>,
    val heuristicRecommendation: String
)

object JobScamHeuristicInspector {

    private const val MAX_DESCRIPTION_LENGTH = 10000

    private val UPFRONT_FEE_KEYWORDS = listOf(
        "registration fee", "security deposit", "training fee", "processing fee",
        "refundable deposit", "joining fee", "laptop fee", "kit charge",
        "id card fee", "documentation fee", "verification fee", "pay rs",
        "pay ₹", "pay inr", "deposit rs", "deposit ₹", "pay via upi",
        "prepaid task", "recharge amount", "invest to earn"
    )

    private val TASK_AND_UNREALISTIC_LURES = listOf(
        "daily payout", "daily income", "per day", "weekly payout",
        "no interview", "without interview", "instant joining", "direct joining",
        "no experience needed", "100% guaranteed", "guaranteed job",
        "typing job", "captcha", "like and subscribe", "youtube task",
        "review task", "rating task", "telegram task", "part time job",
        "earn from home", "simple copy paste", "data entry work from home"
    )

    private val MESSAGING_APP_SIGNALS = listOf(
        "t.me/", "telegram", "whatsapp only", "contact on whatsapp",
        "message on whatsapp", "dm on telegram", "join telegram"
    )

    private val FREE_EMAIL_DOMAINS = setOf(
        "gmail.com", "yahoo.com", "yahoo.co.in", "outlook.com",
        "hotmail.com", "rediffmail.com", "proton.me", "protonmail.com", "yandex.com"
    )

    private val SENSITIVE_DOC_KEYWORDS = listOf(
        "aadhaar", "aadhar", "pan card", "otp", "upi pin",
        "cvv", "debit card", "credit card", "bank password", "netbanking"
    )

    private val URGENCY_KEYWORDS = listOf(
        "limited slots", "only few seats", "apply within", "today only",
        "hurry up", "last chance", "offer expires", "urgent hiring"
    )

    private val EMAIL_REGEX = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
    private val URL_REGEX = Regex("https?://[^\\s]+", RegexOption.IGNORE_CASE)

    fun validateInput(input: JobOfferInput): JobOfferInput {
        val cleanedDescription = input.jobDescription.trim()
        require(cleanedDescription.isNotEmpty()) {
            "Please paste or enter the job offer details to analyze"
        }
        require(cleanedDescription.length <= MAX_DESCRIPTION_LENGTH) {
            "Job description cannot exceed $MAX_DESCRIPTION_LENGTH characters"
        }

        val cleanedUrl = input.jobUrl.trim()
        if (cleanedUrl.isNotEmpty()) {
            UrlHeuristicInspector.inspect(cleanedUrl)
        }

        return JobOfferInput(
            jobDescription = cleanedDescription,
            companyName = input.companyName.trim(),
            recruiterContact = input.recruiterContact.trim(),
            jobUrl = cleanedUrl
        )
    }

    fun inspect(rawInput: JobOfferInput): ParsedJobInspection {
        val cleaned = validateInput(rawInput)
        val combinedText = buildString {
            append(cleaned.jobDescription)
            if (cleaned.companyName.isNotEmpty()) {
                append(" ")
                append(cleaned.companyName)
            }
            if (cleaned.recruiterContact.isNotEmpty()) {
                append(" ")
                append(cleaned.recruiterContact)
            }
        }.lowercase(Locale.ROOT)

        val checks = mutableListOf<JobRedFlagCheck>()
        val indicators = mutableListOf<String>()
        val signals = mutableListOf<String>()

        var score = 5
        var criticalFloor = 0

        // 1. Upfront Fee / Payment Request Check
        val matchedFees = UPFRONT_FEE_KEYWORDS.filter { combinedText.contains(it) }
        if (matchedFees.isNotEmpty()) {
            val feeTerms = matchedFees.take(4).joinToString(", ")
            checks.add(
                JobRedFlagCheck(
                    title = "Payment / Fee Demand",
                    detail = "Mentions candidate payment or deposit ($feeTerms). Legitimate employers never charge fees to hire.",
                    status = JobCheckStatus.DANGER
                )
            )
            indicators.add("Requests upfront payment/deposit ($feeTerms)")
            signals.add("upfront_fee_terms=[$feeTerms]")
            score += 55
            criticalFloor = maxOf(criticalFloor, 82)
        } else {
            checks.add(
                JobRedFlagCheck(
                    title = "Payment / Fee Demand",
                    detail = "No explicit registration fee, deposit, or prepaid task demand detected.",
                    status = JobCheckStatus.PASS
                )
            )
        }

        // 2. Recruiter Email & Messaging Channel Check
        val extractedEmails = EMAIL_REGEX.findAll(
            "${cleaned.recruiterContact} ${cleaned.jobDescription}"
        ).map { it.value.lowercase(Locale.ROOT) }.distinct().toList()

        val freeEmailMatches = extractedEmails.filter { email ->
            val domain = email.substringAfter("@")
            domain in FREE_EMAIL_DOMAINS
        }

        val matchedMessaging = MESSAGING_APP_SIGNALS.filter { combinedText.contains(it) }

        when {
            freeEmailMatches.isNotEmpty() && matchedMessaging.isNotEmpty() -> {
                checks.add(
                    JobRedFlagCheck(
                        title = "Recruiter Identity & Channel",
                        detail = "Uses free email (${freeEmailMatches.first()}) and informal chat apps (${matchedMessaging.take(2).joinToString(", ")}).",
                        status = JobCheckStatus.DANGER
                    )
                )
                indicators.add("Recruiter uses personal free email (${freeEmailMatches.first()}) with Telegram/WhatsApp outreach")
                signals.add("free_email=${freeEmailMatches.first()}, chat_channel=${matchedMessaging.take(2).joinToString(",")}")
                score += 32
                criticalFloor = maxOf(criticalFloor, 65)
            }
            freeEmailMatches.isNotEmpty() -> {
                checks.add(
                    JobRedFlagCheck(
                        title = "Recruiter Email Domain",
                        detail = "Uses free webmail (${freeEmailMatches.first()}) instead of an official corporate domain.",
                        status = JobCheckStatus.WARNING
                    )
                )
                indicators.add("Uses personal/free email address (${freeEmailMatches.first()}) instead of company domain")
                signals.add("free_email=${freeEmailMatches.first()}")
                score += 20
            }
            matchedMessaging.isNotEmpty() -> {
                checks.add(
                    JobRedFlagCheck(
                        title = "Recruitment Channel",
                        detail = "Directs candidates to Telegram/WhatsApp (${matchedMessaging.take(2).joinToString(", ")}).",
                        status = JobCheckStatus.WARNING
                    )
                )
                indicators.add("Recruiting exclusively or primarily via Telegram/WhatsApp")
                signals.add("messaging_app_channel=${matchedMessaging.take(2).joinToString(",")}")
                score += 22
            }
            else -> {
                checks.add(
                    JobRedFlagCheck(
                        title = "Recruiter Channel",
                        detail = "No free-email corporate spoofing or Telegram-only hiring signals detected.",
                        status = JobCheckStatus.PASS
                    )
                )
            }
        }

        // 3. Task Scam / Unrealistic Pay & Hiring Process Check
        val matchedLures = TASK_AND_UNREALISTIC_LURES.filter { combinedText.contains(it) }
        if (matchedLures.isNotEmpty()) {
            val lureTerms = matchedLures.take(4).joinToString(", ")
            val isStrongLure = matchedLures.size >= 2 ||
                matchedLures.any { it in setOf("no interview", "without interview", "telegram task", "like and subscribe", "captcha") }

            checks.add(
                JobRedFlagCheck(
                    title = "Hiring Process & Pay Realism",
                    detail = "Contains high-risk job scam patterns ($lureTerms).",
                    status = if (isStrongLure) JobCheckStatus.DANGER else JobCheckStatus.WARNING
                )
            )
            indicators.add("Unrealistic hiring/payout claims ($lureTerms)")
            signals.add("unrealistic_lures=[$lureTerms]")
            score += if (isStrongLure) 35 else 18
            if (isStrongLure && matchedMessaging.isNotEmpty()) {
                criticalFloor = maxOf(criticalFloor, 75)
            }
        } else {
            checks.add(
                JobRedFlagCheck(
                    title = "Hiring Process & Pay Realism",
                    detail = "No classic task-scam or 'no-interview instant payout' lures found.",
                    status = JobCheckStatus.PASS
                )
            )
        }

        // 4. Sensitive Document / Banking Info Check
        val matchedDocs = SENSITIVE_DOC_KEYWORDS.filter { combinedText.contains(it) }
        if (matchedDocs.isNotEmpty()) {
            val docTerms = matchedDocs.take(4).joinToString(", ")
            val hasFinancialSecret = matchedDocs.any { it in setOf("otp", "upi pin", "cvv", "bank password", "netbanking", "debit card", "credit card") }
            checks.add(
                JobRedFlagCheck(
                    title = "Sensitive Data Request",
                    detail = "Asks for sensitive personal/financial info ($docTerms) early in hiring.",
                    status = if (hasFinancialSecret) JobCheckStatus.DANGER else JobCheckStatus.WARNING
                )
            )
            indicators.add("Requests sensitive documents or banking credentials ($docTerms)")
            signals.add("sensitive_requests=[$docTerms]")
            score += if (hasFinancialSecret) 40 else 18
            if (hasFinancialSecret) {
                criticalFloor = maxOf(criticalFloor, 80)
            }
        } else {
            checks.add(
                JobRedFlagCheck(
                    title = "Sensitive Data Request",
                    detail = "No premature OTP, banking PIN, or ID harvesting terms detected.",
                    status = JobCheckStatus.PASS
                )
            )
        }

        // 5. Application Link / Embedded URL Check
        val urlsToCheck = buildList {
            if (cleaned.jobUrl.isNotEmpty()) add(cleaned.jobUrl)
            URL_REGEX.findAll(cleaned.jobDescription).forEach { add(it.value) }
        }.distinct()

        if (urlsToCheck.isNotEmpty()) {
            val highestUrlInspection = urlsToCheck.mapNotNull { candidateUrl ->
                runCatching { UrlHeuristicInspector.inspect(candidateUrl) }.getOrNull()
            }.maxByOrNull { it.heuristicScore }

            if (highestUrlInspection != null) {
                when {
                    highestUrlInspection.heuristicScore >= 60 -> {
                        checks.add(
                            JobRedFlagCheck(
                                title = "Application Link Safety",
                                detail = "Link '${highestUrlInspection.domain}' shows high-risk phishing/malware indicators (${highestUrlInspection.heuristicScore}/100).",
                                status = JobCheckStatus.DANGER
                            )
                        )
                        indicators.add("Suspicious application link '${highestUrlInspection.domain}'")
                        signals.add("job_url_risk=${highestUrlInspection.heuristicScore}, domain=${highestUrlInspection.domain}")
                        score += 30
                        criticalFloor = maxOf(criticalFloor, 70)
                    }
                    highestUrlInspection.heuristicScore >= 30 -> {
                        checks.add(
                            JobRedFlagCheck(
                                title = "Application Link Safety",
                                detail = "Link '${highestUrlInspection.domain}' has moderate risk flags (e.g., shortener or unverified domain).",
                                status = JobCheckStatus.WARNING
                            )
                        )
                        indicators.add("Unverified or shortened application link '${highestUrlInspection.domain}'")
                        signals.add("job_url_risk=${highestUrlInspection.heuristicScore}, domain=${highestUrlInspection.domain}")
                        score += 15
                    }
                    else -> {
                        checks.add(
                            JobRedFlagCheck(
                                title = "Application Link Safety",
                                detail = "Link '${highestUrlInspection.domain}' passed basic URL structure checks.",
                                status = JobCheckStatus.PASS
                            )
                        )
                        signals.add("job_url_domain=${highestUrlInspection.domain}")
                    }
                }
            }
        }

        // 6. Urgency / Pressure Check
        val matchedUrgency = URGENCY_KEYWORDS.filter { combinedText.contains(it) }
        if (matchedUrgency.isNotEmpty()) {
            indicators.add("Uses artificial urgency (${matchedUrgency.first()})")
            signals.add("urgency=${matchedUrgency.first()}")
            score += 10
        }

        val clampedScore = maxOf(score, criticalFloor).coerceIn(0, 100)

        val scamType = when {
            matchedFees.isNotEmpty() -> "Advance-Fee Job Scam"
            matchedDocs.any { it in setOf("otp", "upi pin", "cvv", "bank password", "netbanking") } ->
                "Financial / Credential Theft"
            matchedLures.isNotEmpty() && matchedMessaging.isNotEmpty() ->
                "Telegram / Task Scam"
            freeEmailMatches.isNotEmpty() && cleaned.companyName.isNotEmpty() ->
                "Recruiter Impersonation"
            clampedScore >= 70 -> "High-Risk Job Scam"
            clampedScore >= 30 -> "Suspicious Recruitment Offer"
            else -> "Low-Risk Job Posting"
        }

        val summary = when {
            clampedScore >= 70 ->
                "Strong fake job indicators detected ($scamType). Legitimate recruiters do not charge upfront fees, conduct unverified Telegram task hiring, or ask for financial secrets."
            clampedScore >= 30 ->
                "This recruitment message shows warning signs that warrant verification before sharing personal details or clicking links."
            else ->
                "No obvious fake-job red flags were detected in the provided text. Still verify the recruiter and role directly on the company's official careers page."
        }

        val verificationSteps = buildList {
            if (cleaned.companyName.isNotEmpty()) {
                add("Search '${cleaned.companyName}' official website and verify the job ID on their official Careers portal.")
            } else {
                add("Confirm the hiring company's official website and check their official Careers page for this opening.")
            }
            add("Verify the recruiter's email domain matches the company's official website (not @gmail.com or free webmail).")
            add("Never pay registration, training, laptop, or security deposits at any stage of hiring.")
            add("Confirm a structured interview process with verifiable HR personnel before sharing ID documents.")
        }

        val recommendation = when {
            clampedScore >= 70 ->
                "Do not pay any fees, complete prepaid tasks, or share Aadhaar/PAN/banking details. Block and report the sender."
            clampedScore >= 30 ->
                "Pause before replying. Independently verify the offer through the company's official careers site or LinkedIn page."
            else ->
                "Proceed cautiously: keep all communication on official company email domains and confirm the role on the official careers portal."
        }

        return ParsedJobInspection(
            cleanedInput = cleaned,
            redFlagChecks = checks,
            technicalSignals = signals,
            heuristicScore = clampedScore,
            criticalFloorScore = criticalFloor,
            heuristicScamType = scamType,
            heuristicSummary = summary,
            heuristicIndicators = indicators,
            heuristicVerificationSteps = verificationSteps,
            heuristicRecommendation = recommendation
        )
    }
}
