package com.app.scamsenseai.domain.usecase.trending

import com.app.scamsenseai.domain.model.RelatedScanner
import com.app.scamsenseai.domain.model.ScamSeverity
import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.model.TrendingBriefing
import com.app.scamsenseai.domain.model.TrendingScam

object TrendingScamCatalog {

    val scams: List<TrendingScam> = listOf(
        TrendingScam(
            id = "digital_arrest_wave",
            title = "Digital Arrest Video Call Extortion",
            category = ScamTrendCategory.IMPERSONATION,
            severity = ScamSeverity.CRITICAL,
            targetChannel = "Phone / WhatsApp Video",
            surgeBadge = "Active Surge",
            summary = "Callers posing as CBI, TRAI, or Customs officers claim an illegal parcel or Aadhaar misuse and keep victims on video call demanding 'verification transfers'.",
            redFlags = listOf(
                "Threatening immediate arrest over WhatsApp or Skype video call",
                "Showing fake court warrants or police station backdrops on camera",
                "Demanding funds transferred to an 'RBI safe custody' account"
            ),
            howToVerify = listOf(
                "Law enforcement never conducts arrests or demands money over video calls.",
                "Disconnect immediately and contact your local police station or 1930."
            ),
            sampleExample = "TRAI ALERT: Your mobile number will be disconnected in 2 hours due to illegal activities. Press 9 to speak with Mumbai Cyber Crime officer immediately.",
            relatedScanner = RelatedScanner.MESSAGE
        ),
        TrendingScam(
            id = "apk_wedding_challan",
            title = "Malicious APK: Fake Wedding Card & Traffic Challan",
            category = ScamTrendCategory.MALWARE,
            severity = ScamSeverity.CRITICAL,
            targetChannel = "WhatsApp / SMS",
            surgeBadge = "High Alert",
            summary = "Fraudsters send .apk files disguised as 'Wedding Invitation.apk', 'eChallan.apk', or 'SBI_KYC.apk' that steal SMS OTPs and banking credentials.",
            redFlags = listOf(
                "Receiving an Android .apk file instead of a PDF or image in chat",
                "Prompts asking to 'Allow install from unknown sources'",
                "Urgent traffic fine or bank KYC warning attached to a direct download link"
            ),
            howToVerify = listOf(
                "Never install .apk files shared over WhatsApp, Telegram, or SMS.",
                "Check traffic challans only on official parivahan.gov.in portals."
            ),
            sampleExample = "https://parivahan-echallan-pay.top/eChallan_Receipt.apk",
            relatedScanner = RelatedScanner.URL
        ),
        TrendingScam(
            id = "telegram_prepaid_task",
            title = "Telegram Prepaid Task & Review Job Scam",
            category = ScamTrendCategory.JOB_SCAMS,
            severity = ScamSeverity.HIGH,
            targetChannel = "Telegram / WhatsApp",
            surgeBadge = "+140% Reports",
            summary = "Scammers offer Rs 3,000–8,000/day for liking YouTube videos or rating hotels, pay tiny initial rewards, then trap victims in escalating 'prepaid VIP tasks'.",
            redFlags = listOf(
                "Unsolicited part-time job messages offering high daily income with no interview",
                "Moving conversation to Telegram groups with fake payout screenshots",
                "Requiring 'merchant recharge' or deposits to unlock higher commission"
            ),
            howToVerify = listOf(
                "Legitimate employers never require prepaid deposits to unlock salary.",
                "Check any recruitment message in the Fake Job Detector before replying."
            ),
            sampleExample = "Part-time WFH! Earn Rs 5000 per day by completing simple YouTube like & subscribe tasks. Daily payout, no experience needed. Message on Telegram t.me/hr_task_desk.",
            relatedScanner = RelatedScanner.JOB
        ),
        TrendingScam(
            id = "parcel_customs_phishing",
            title = "Fake Parcel Delivery & Customs Fee Link",
            category = ScamTrendCategory.PHISHING_LINKS,
            severity = ScamSeverity.HIGH,
            targetChannel = "SMS / Email",
            surgeBadge = "Widespread",
            summary = "Phishing texts claim a courier package is held for incomplete address or unpaid Rs 25 customs duty, leading to card-harvesting pages.",
            redFlags = listOf(
                "Shortened URLs (bit.ly) or .xyz/.top domains impersonating India Post or DHL",
                "Small Rs 10–50 fee designed to capture full debit/credit card + OTP",
                "Generic greeting with no verifiable tracking ID on the official courier app"
            ),
            howToVerify = listOf(
                "Verify tracking numbers directly on the official courier app or website.",
                "Scan unknown delivery links in the Website & URL Scanner first."
            ),
            sampleExample = "http://indiapost-track-update.xyz/pay-customs-fee?id=9981",
            relatedScanner = RelatedScanner.URL
        ),
        TrendingScam(
            id = "upi_collect_refund",
            title = "UPI Collect Request & Fake Cashback QR",
            category = ScamTrendCategory.PAYMENT_UPI,
            severity = ScamSeverity.HIGH,
            targetChannel = "OLX / Marketplace / Phone",
            surgeBadge = "Persistent",
            summary = "Fake marketplace buyers or customer support agents send a UPI Collect request or QR code claiming you must enter your PIN to receive money.",
            redFlags = listOf(
                "Claiming you need to enter your UPI PIN to receive a payment or refund",
                "Scanning a QR code sent over WhatsApp to 'accept' money",
                "Pressure to approve the UPI notification before it expires"
            ),
            howToVerify = listOf(
                "Receiving money on UPI NEVER requires entering your UPI PIN or scanning a QR.",
                "Decline unexpected collect requests immediately."
            ),
            sampleExample = "Your Rs 4,999 cashback refund is approved! Approve the UPI collect request and enter your UPI PIN within 3 minutes to credit your account.",
            relatedScanner = RelatedScanner.MESSAGE
        ),
        TrendingScam(
            id = "electricity_kyc_cut",
            title = "Electricity Disconnection & Bank KYC Expiry",
            category = ScamTrendCategory.PHISHING_LINKS,
            severity = ScamSeverity.HIGH,
            targetChannel = "SMS / WhatsApp",
            surgeBadge = "Frequent",
            summary = "Messages warn power will be cut tonight or bank netbanking is blocked, directing victims to call a fake helpline or install screen-sharing apps.",
            redFlags = listOf(
                "Same-night disconnection threat from a personal 10-digit mobile number",
                "Asking to download AnyDesk, TeamViewer, or QuickSupport for 'KYC'",
                "Unofficial links asking for PAN, Aadhaar, and netbanking OTP"
            ),
            howToVerify = listOf(
                "Check utility bills and bank KYC status only in official provider apps.",
                "Never share your phone screen during financial or KYC troubleshooting."
            ),
            sampleExample = "Dear customer, your electricity power will be disconnected tonight at 9:30 PM because previous month bill was not updated. Call officer immediately at +91-98XXXXXX10.",
            relatedScanner = RelatedScanner.MESSAGE
        ),
        TrendingScam(
            id = "fake_crypto_investment",
            title = "Fake High-Return Crypto & IPO Trading Apps",
            category = ScamTrendCategory.MALWARE,
            severity = ScamSeverity.ELEVATED,
            targetChannel = "WhatsApp Groups / Ads",
            surgeBadge = "Rising",
            summary = "Social media ads and WhatsApp 'VIP stock/crypto mentor' groups push sideloaded trading apps showing fabricated profits until victims try to withdraw.",
            redFlags = listOf(
                "Guaranteed 20–50% weekly returns or 'institutional IPO allotment' promises",
                "App downloaded from a private link instead of Google Play Store",
                "Demanding 'withdrawal tax' or 'verification fee' to release your balance"
            ),
            howToVerify = listOf(
                "Verify SEBI registration before investing via any platform or advisor.",
                "Never transfer investment funds into personal or unrelated mule bank accounts."
            ),
            sampleExample = "https://vip-institutional-trade.icu/download-app.apk",
            relatedScanner = RelatedScanner.URL
        ),
        TrendingScam(
            id = "corporate_job_deposit",
            title = "Corporate WFH Offer Asking Laptop / Security Deposit",
            category = ScamTrendCategory.JOB_SCAMS,
            severity = ScamSeverity.HIGH,
            targetChannel = "Email / WhatsApp",
            surgeBadge = "Common",
            summary = "Fraudulent offer letters impersonating top IT firms promise immediate joining without interviews, then ask for refundable laptop or training deposits.",
            redFlags = listOf(
                "Offer letter sent from @gmail.com instead of an official corporate domain",
                "Instant selection without technical or HR interviews",
                "Requesting Rs 1,500–5,000 refundable deposit for ID card, training, or laptop"
            ),
            howToVerify = listOf(
                "Confirm the opening and offer ID on the company's official careers website.",
                "Run the offer text and recruiter email through the Fake Job Detector."
            ),
            sampleExample = "Congratulations! You are selected for Infosys WFH role without interview. Pay refundable laptop security deposit Rs 2,500 via UPI before 5 PM today.",
            relatedScanner = RelatedScanner.JOB
        )
    )

    fun filter(
        category: ScamTrendCategory,
        query: String
    ): List<TrendingScam> {
        val cleanedQuery = query.trim()
        return scams.filter { scam ->
            val matchesCategory = category == ScamTrendCategory.ALL || scam.category == category
            val matchesQuery = cleanedQuery.isEmpty() ||
                scam.title.contains(cleanedQuery, ignoreCase = true) ||
                scam.summary.contains(cleanedQuery, ignoreCase = true) ||
                scam.targetChannel.contains(cleanedQuery, ignoreCase = true) ||
                scam.redFlags.any { it.contains(cleanedQuery, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    fun buildOfflineBriefing(category: ScamTrendCategory): TrendingBriefing {
        return when (category) {
            ScamTrendCategory.ALL -> TrendingBriefing(
                headline = "Active Multi-Channel Fraud Wave",
                keyTakeaway = "Scammers are combining WhatsApp APK droppers, fake police/TRAI 'digital arrest' calls, and Telegram prepaid task jobs.",
                emergingPatterns = listOf(
                    "Malicious .apk files disguised as wedding invites or traffic e-challans",
                    "Video-call extortion impersonating CBI, Customs, or telecom regulators",
                    "High-abuse .xyz/.top phishing links mimicking courier and banking KYC portals"
                ),
                isAiGenerated = false
            )
            ScamTrendCategory.PAYMENT_UPI -> TrendingBriefing(
                headline = "UPI Collect & Cashback QR Traps",
                keyTakeaway = "Never enter a UPI PIN or scan a QR code to receive money—both actions only authorize outgoing payments.",
                emergingPatterns = listOf(
                    "Fake marketplace buyers sending collect requests disguised as payouts",
                    "Customer support impersonators pushing cashback QR codes"
                ),
                isAiGenerated = false
            )
            ScamTrendCategory.PHISHING_LINKS -> TrendingBriefing(
                headline = "Courier, KYC & Utility Phishing Links",
                keyTakeaway = "Shortened links and newly registered .xyz/.top domains are driving credential and card theft.",
                emergingPatterns = listOf(
                    "Small Rs 10–50 customs fee traps to harvest card numbers and OTPs",
                    "Same-night electricity disconnection warnings with fake helpline numbers"
                ),
                isAiGenerated = false
            )
            ScamTrendCategory.JOB_SCAMS -> TrendingBriefing(
                headline = "Prepaid Task & Advance-Fee Job Traps",
                keyTakeaway = "Legitimate employers never ask candidates to pay deposits or recharge prepaid tasks to earn salary.",
                emergingPatterns = listOf(
                    "YouTube/review rating tasks moving victims onto Telegram groups",
                    "Forged IT offer letters from @gmail.com requesting laptop deposits"
                ),
                isAiGenerated = false
            )
            ScamTrendCategory.IMPERSONATION -> TrendingBriefing(
                headline = "Authority & Digital Arrest Impersonation",
                keyTakeaway = "Real police, CBI, or TRAI officials never hold victims on video calls or demand 'verification' bank transfers.",
                emergingPatterns = listOf(
                    "Automated IVR calls threatening mobile disconnection within 2 hours",
                    "Fake video-call police rooms demanding instant escrow transfers"
                ),
                isAiGenerated = false
            )
            ScamTrendCategory.MALWARE -> TrendingBriefing(
                headline = "WhatsApp APK Droppers & Rogue Apps",
                keyTakeaway = "Sideloaded .apk files bypass Google Play Protect to intercept SMS OTPs and banking sessions.",
                emergingPatterns = listOf(
                    "Files named Wedding_Card.apk, eChallan.apk, or Bank_KYC.apk",
                    "Fake VIP trading apps distributed through WhatsApp investment groups"
                ),
                isAiGenerated = false
            )
        }
    }
}
