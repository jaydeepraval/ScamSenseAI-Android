package com.app.scamsenseai.domain.usecase.riskreport

import com.app.scamsenseai.domain.model.FraudPlaybook
import com.app.scamsenseai.domain.model.RiskIntelligenceReport
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.model.ScanPortfolioSummary
import com.app.scamsenseai.domain.model.ThreatPosture
import java.util.Locale

object RiskPortfolioCalculator {

    fun summarize(scans: List<ScanHistory>): ScanPortfolioSummary {
        if (scans.isEmpty()) {
            return ScanPortfolioSummary(
                totalScans = 0,
                safeCount = 0,
                suspiciousCount = 0,
                highRiskCount = 0,
                averageRiskScore = 0,
                messageScans = 0,
                urlScans = 0,
                jobScans = 0,
                posture = ThreatPosture.NO_DATA,
                recentHighRiskSummaries = emptyList()
            )
        }

        val safeCount = scans.count { it.riskLevel.equals("SAFE", ignoreCase = true) }
        val suspiciousCount = scans.count { it.riskLevel.equals("SUSPICIOUS", ignoreCase = true) }
        val highRiskCount = scans.count {
            it.riskLevel.equals("HIGH_RISK", ignoreCase = true) ||
                it.riskLevel.equals("HIGH RISK", ignoreCase = true)
        }

        val averageScore = (scans.sumOf { it.riskScore } / scans.size.toDouble()).toInt()
            .coerceIn(0, 100)

        val messageScans = scans.count { it.scanType.equals("MESSAGE", ignoreCase = true) }
        val urlScans = scans.count {
            it.scanType.equals("URL", ignoreCase = true) ||
                it.scanType.equals("LINK CHECK", ignoreCase = true)
        }
        val jobScans = scans.count { it.scanType.equals("JOB", ignoreCase = true) }

        val posture = when {
            highRiskCount > 0 && (highRiskCount.toFloat() / scans.size >= 0.35f || averageScore >= 60) ->
                ThreatPosture.HIGH_EXPOSURE
            highRiskCount > 0 || suspiciousCount > 0 || averageScore >= 30 ->
                ThreatPosture.MODERATE_EXPOSURE
            else ->
                ThreatPosture.LOW_EXPOSURE
        }

        val recentHighRiskSummaries = scans
            .filter {
                it.riskLevel.equals("HIGH_RISK", ignoreCase = true) ||
                    it.riskLevel.equals("SUSPICIOUS", ignoreCase = true)
            }
            .take(3)
            .map { "[${it.scanType}] ${it.analysisSummary.take(120)}" }

        return ScanPortfolioSummary(
            totalScans = scans.size,
            safeCount = safeCount,
            suspiciousCount = suspiciousCount,
            highRiskCount = highRiskCount,
            averageRiskScore = averageScore,
            messageScans = messageScans,
            urlScans = urlScans,
            jobScans = jobScans,
            posture = posture,
            recentHighRiskSummaries = recentHighRiskSummaries
        )
    }

    fun formatPortfolioContext(portfolio: ScanPortfolioSummary): String {
        if (portfolio.totalScans == 0) {
            return "User has no recorded scans yet."
        }
        return buildString {
            append("Total scans=${portfolio.totalScans}, ")
            append("Safe=${portfolio.safeCount}, Suspicious=${portfolio.suspiciousCount}, HighRisk=${portfolio.highRiskCount}, ")
            append("AvgRiskScore=${portfolio.averageRiskScore}/100, ")
            append("ByType(Message=${portfolio.messageScans}, URL=${portfolio.urlScans}, Job=${portfolio.jobScans}), ")
            append("Posture=${portfolio.posture.name}")
            if (portfolio.recentHighRiskSummaries.isNotEmpty()) {
                append(". Recent risky findings: ")
                append(portfolio.recentHighRiskSummaries.joinToString(" | "))
            }
        }
    }
}

object FraudPlaybookCatalog {

    val playbooks: List<FraudPlaybook> = listOf(
        FraudPlaybook(
            id = "upi_collect",
            title = "UPI Collect & QR Payment Scam",
            category = "Payment Fraud",
            severityLabel = "HIGH RISK",
            shortDescription = "Fraudsters send a UPI 'Collect Request' or QR code claiming you will receive money.",
            tacticBreakdown = "Scammers impersonate buyers, customer support, or cashback agents and send a UPI payment request or QR code. Entering your UPI PIN always debits money from your account—it is never required to receive funds.",
            redFlagIndicators = listOf(
                "Asking you to enter your UPI PIN to 'receive' a refund, prize, or payment",
                "Sending a QR code over WhatsApp to credit money into your bank account",
                "Creating urgency such as 'approve within 2 minutes or refund expires'"
            ),
            protectionSteps = listOf(
                "Never enter your UPI PIN or scan a QR code to receive money.",
                "Decline and block unknown UPI collect requests immediately.",
                "Use official merchant or bank apps directly for refunds."
            ),
            emergencyAction = "If money is debited, immediately freeze your bank account/UPI ID via your bank's helpline, call 1930 (India National Cyber Crime Helpline), and report at cybercrime.gov.in."
        ),
        FraudPlaybook(
            id = "digital_arrest",
            title = "Digital Arrest & Authority Impersonation",
            category = "Extortion / Impersonation",
            severityLabel = "CRITICAL",
            shortDescription = "Fake police, CBI, customs, or TRAI callers threaten legal action over video call.",
            tacticBreakdown = "Scammers claim a parcel with illegal goods or an Aadhaar-linked bank account is under investigation, then keep victims on a live video call ('digital arrest') and demand money transfers to 'verify' or clear charges.",
            redFlagIndicators = listOf(
                "Threats of immediate arrest over phone/WhatsApp/Skype video calls",
                "Fake police station backdrops, forged arrest warrants, or CBI/TRAI caller IDs",
                "Demanding money transfer to a 'RBI verification' or 'escrow' account"
            ),
            protectionSteps = listOf(
                "Real law enforcement never conducts arrests or demands bail/fines over video calls.",
                "Hang up immediately and verify independently at your local police station.",
                "Never transfer funds or share screen/bank details under intimidation."
            ),
            emergencyAction = "Disconnect the call, preserve call logs/screenshots, call 1930 immediately if money was transferred, and file a report at cybercrime.gov.in."
        ),
        FraudPlaybook(
            id = "phishing_links",
            title = "Phishing & Lookalike Website Links",
            category = "Credential & Bank Theft",
            severityLabel = "HIGH RISK",
            shortDescription = "Spoofed bank, courier, or utility links designed to steal logins, OTPs, and card PINs.",
            tacticBreakdown = "Attackers send urgent SMS or WhatsApp alerts about KYC suspension, unpaid electricity bills, or customs fees using lookalike domains (.xyz, .top, bit.ly) that mimic official portals.",
            redFlagIndicators = listOf(
                "Urgent account-suspension threats paired with shortened or misspelled domains",
                "Unencrypted HTTP pages or high-abuse TLDs (.xyz, .top, .tk) asking for KYC/OTP",
                "Forms asking for debit card CVV, ATM PIN, and netbanking passwords together"
            ),
            protectionSteps = listOf(
                "Never click banking or KYC links from SMS/WhatsApp; open the official app directly.",
                "Inspect the root domain carefully before entering any credentials.",
                "Scan suspicious links in ScamSense AI's Website & URL Scanner first."
            ),
            emergencyAction = "If you entered credentials on a spoofed page, immediately change your banking password, block cards, enable transaction alerts, and notify your bank."
        ),
        FraudPlaybook(
            id = "job_task_scam",
            title = "Fake Job & Telegram Prepaid Task Scam",
            category = "Employment Fraud",
            severityLabel = "HIGH RISK",
            shortDescription = "Offers high daily pay for liking videos or reviewing products, then demands deposits.",
            tacticBreakdown = "Victims receive unsolicited WhatsApp/Telegram messages promising easy work-from-home payouts. After paying small initial rewards to build trust, scammers require larger 'prepaid task' recharges and block withdrawals.",
            redFlagIndicators = listOf(
                "Unsolicited WhatsApp/Telegram offers promising Rs 3,000–10,000/day with no interview",
                "Asking for registration fees, security deposits, or 'prepaid task' recharges",
                "Recruiters using @gmail.com instead of an official corporate email domain"
            ),
            protectionSteps = listOf(
                "Never pay money to get a job or unlock earned payouts.",
                "Verify job openings directly on the company's official careers portal.",
                "Check suspicious recruitment messages using the Fake Job Detector."
            ),
            emergencyAction = "Stop sending money immediately—do not pay 'withdrawal tax' or 'unlock fees'. Report the chat, preserve UPI transaction IDs, and call 1930."
        ),
        FraudPlaybook(
            id = "apk_screenshare",
            title = "APK Malware & Screen-Sharing Fraud",
            category = "Device Compromise",
            severityLabel = "CRITICAL",
            shortDescription = "Fake support agents trick victims into installing .apk files or screen-sharing apps.",
            tacticBreakdown = "Scammers impersonating bank/courier support send direct .apk links on WhatsApp (e.g., 'KYC_Update.apk') or ask you to install remote-control apps so they can read incoming SMS OTPs and drain accounts.",
            redFlagIndicators = listOf(
                "Receiving an .apk installer file directly via WhatsApp or SMS",
                "Customer support asking you to install remote-access or screen-sharing apps",
                "Requests to disable Google Play Protect during installation"
            ),
            protectionSteps = listOf(
                "Only install apps from Google Play Store; never install .apk files sent in chats.",
                "Never share your screen while opening banking, UPI, or SMS apps.",
                "Keep Google Play Protect enabled on your device."
            ),
            emergencyAction = "Disconnect mobile data/Wi-Fi immediately, uninstall the suspicious app, call your bank from another phone to freeze accounts, and report to 1930."
        )
    )

    fun buildOfflineReport(
        query: String,
        portfolio: ScanPortfolioSummary
    ): RiskIntelligenceReport {
        val lower = query.lowercase(Locale.ROOT)

        // Check if the user asked for a personal scan-history briefing
        if (lower.contains("history") || lower.contains("trend") || lower.contains("portfolio") || lower.contains("my scan")) {
            return buildPortfolioOfflineBriefing(portfolio)
        }

        val matchedPlaybook = playbooks.firstOrNull { pb ->
            when (pb.id) {
                "upi_collect" -> lower.contains("upi") || lower.contains("qr") || lower.contains("collect") || lower.contains("paytm") || lower.contains("gpay")
                "digital_arrest" -> lower.contains("arrest") || lower.contains("police") || lower.contains("cbi") || lower.contains("trai") || lower.contains("customs")
                "phishing_links" -> lower.contains("link") || lower.contains("url") || lower.contains("phish") || lower.contains("kyc") || lower.contains("domain") || lower.contains("punycode")
                "job_task_scam" -> lower.contains("job") || lower.contains("task") || lower.contains("telegram") || lower.contains("salary") || lower.contains("deposit")
                "apk_screenshare" -> lower.contains("apk") || lower.contains("screen") || lower.contains("anydesk") || lower.contains("remote") || lower.contains("malware")
                else -> false
            }
        }

        if (matchedPlaybook != null) {
            return RiskIntelligenceReport(
                topic = matchedPlaybook.title,
                threatCategory = matchedPlaybook.category,
                riskImpactLevel = matchedPlaybook.severityLabel,
                summary = matchedPlaybook.shortDescription,
                tacticBreakdown = matchedPlaybook.tacticBreakdown,
                keyIndicators = matchedPlaybook.redFlagIndicators,
                protectionSteps = matchedPlaybook.protectionSteps,
                emergencyAction = matchedPlaybook.emergencyAction,
                isOfflineFallback = true
            )
        }

        return RiskIntelligenceReport(
            topic = query.take(80),
            threatCategory = "General Scam Indicator Guidance",
            riskImpactLevel = "ADVISORY",
            summary = "Offline intelligence summary for '$query'. Common digital scams rely on urgency, impersonation, unverified links, or requests for OTPs, PINs, or upfront payments.",
            tacticBreakdown = "Attackers combine social engineering (fear, greed, or authority) with technical deception (spoofed domains, free email IDs, or remote-access apps) to bypass caution.",
            keyIndicators = listOf(
                "Urgent pressure to act immediately without verifying independently",
                "Requests for OTP, UPI PIN, CVV, Aadhaar/PAN, or upfront deposits",
                "Links using shortened URLs, unencrypted HTTP, or unfamiliar domains",
                "Official-sounding claims sent from personal phone numbers or @gmail.com addresses"
            ),
            protectionSteps = listOf(
                "Pause and verify the claim through an official app, website, or known helpline.",
                "Run suspicious texts, links, or job offers through ScamSense AI scanners before acting.",
                "Never share OTPs, banking PINs, or install APK files from chat messages."
            ),
            emergencyAction = "If financial fraud or credential compromise occurs, immediately contact your bank, call 1930, and file a complaint at cybercrime.gov.in.",
            isOfflineFallback = true
        )
    }

    fun buildPortfolioOfflineBriefing(portfolio: ScanPortfolioSummary): RiskIntelligenceReport {
        if (portfolio.totalScans == 0) {
            return RiskIntelligenceReport(
                topic = "Your Security Posture Briefing",
                threatCategory = "Baseline Readiness",
                riskImpactLevel = "NO SCANS YET",
                summary = "You haven't recorded any scans yet. Use the Message, URL, or Fake Job scanners to build your personal threat intelligence profile.",
                tacticBreakdown = "ScamSense AI tracks risk scores across SMS/WhatsApp messages, suspicious links, and recruitment offers to highlight which fraud vectors target you most.",
                keyIndicators = listOf(
                    "Phishing links in SMS/WhatsApp delivery and KYC alerts",
                    "UPI collect requests and fake refund QR codes",
                    "Telegram task scams and advance-fee job offers"
                ),
                protectionSteps = listOf(
                    "Scan any unexpected payment, bank, or delivery message before clicking links.",
                    "Check unfamiliar URLs in Website & URL Scanner before entering credentials.",
                    "Verify all remote job offers in Fake Job Detector before sharing IDs."
                ),
                emergencyAction = "Keep 1930 (Cyber Crime Helpline) and your bank's fraud desk saved for rapid response if ever targeted.",
                isOfflineFallback = true
            )
        }

        val impact = when (portfolio.posture) {
            ThreatPosture.HIGH_EXPOSURE -> "HIGH EXPOSURE"
            ThreatPosture.MODERATE_EXPOSURE -> "MODERATE EXPOSURE"
            ThreatPosture.LOW_EXPOSURE -> "LOW EXPOSURE"
            ThreatPosture.NO_DATA -> "NO DATA"
        }

        val dominantChannel = listOf(
            "Messages" to portfolio.messageScans,
            "URLs" to portfolio.urlScans,
            "Job Offers" to portfolio.jobScans
        ).maxByOrNull { it.second }?.first ?: "Scans"

        return RiskIntelligenceReport(
            topic = "Personal Scan Portfolio Briefing",
            threatCategory = "Scan History Intelligence",
            riskImpactLevel = impact,
            summary = "Across ${portfolio.totalScans} total scans, your average risk score is ${portfolio.averageRiskScore}/100 with ${portfolio.highRiskCount} high-risk and ${portfolio.suspiciousCount} suspicious detections.",
            tacticBreakdown = "Most of your recent checks focus on $dominantChannel (Messages: ${portfolio.messageScans}, URLs: ${portfolio.urlScans}, Jobs: ${portfolio.jobScans}). High-risk detections indicate active exposure to social engineering or phishing attempts.",
            keyIndicators = if (portfolio.recentHighRiskSummaries.isNotEmpty()) {
                portfolio.recentHighRiskSummaries
            } else {
                listOf("No high-risk or suspicious scans recorded so far.")
            },
            protectionSteps = listOf(
                "Block and report senders behind any HIGH RISK detections.",
                "Never click links or transfer money from flagged messages or job posts.",
                "Enable 2-factor authentication and bank SMS/app alerts on all financial accounts."
            ),
            emergencyAction = "If you interacted with any flagged item (shared OTP, installed an APK, or paid via UPI), contact your bank immediately and report to 1930 / cybercrime.gov.in.",
            isOfflineFallback = true
        )
    }
}
