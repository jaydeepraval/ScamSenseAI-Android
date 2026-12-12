package com.app.scamsenseai.feature.riskreport

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.domain.model.FraudPlaybook
import com.app.scamsenseai.domain.model.RiskIntelligenceReport
import com.app.scamsenseai.domain.model.ScanPortfolioSummary
import com.app.scamsenseai.domain.model.ThreatPosture

private val Navy = Color(0xFF14213D)
private val Background = Color(0xFFF5F7FB)
private val Muted = Color(0xFF64748B)
private val AccentBlue = Color(0xFF0066FF)
private val SafeGreen = Color(0xFF168653)
private val WarnAmber = Color(0xFFD97706)
private val DangerRed = Color(0xFFDC2626)

private data class QuickTopicChip(
    val label: String,
    val prompt: String
)

private val QUICK_TOPICS = listOf(
    QuickTopicChip("UPI Collect Scam", "How do UPI collect request and QR payment scams work, and what indicators should I watch for?"),
    QuickTopicChip("Digital Arrest", "Explain digital arrest scams by fake police or CBI callers and how to verify them."),
    QuickTopicChip("Lookalike URLs", "What are Punycode domains, '@' URL tricks, and phishing link indicators?"),
    QuickTopicChip("Prepaid Job Tasks", "Why are Telegram prepaid task jobs and upfront registration fees scams?"),
    QuickTopicChip("APK & Screen Share", "Why is installing an APK from WhatsApp or using screen sharing during KYC dangerous?")
)

@Composable
fun RiskIntelligenceScreen(
    onBackClick: () -> Unit,
    viewModel: RiskIntelligenceViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBackClick) {
                    Text("← Back", color = AccentBlue, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "SCAMSENSE AI",
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "AI Risk Intelligence",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Understand fraud tactics, decode scam indicators, and review your live scan threat posture.",
                fontSize = 14.sp,
                color = Muted
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Live Portfolio Risk Posture Card
            RiskPostureCard(
                portfolio = uiState.portfolio,
                isGenerating = uiState.isGenerating,
                onGenerateBriefing = {
                    focusManager.clearFocus()
                    viewModel.analyzePortfolioTrends()
                }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Ask AI About Any Fraud Indicator
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Ask AI Fraud Analyst",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Navy
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Ask about any suspicious pattern, scam call tactic, or security warning.",
                        fontSize = 13.sp,
                        color = Muted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.query,
                        onValueChange = viewModel::onQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("e.g. Why do scammers ask for AnyDesk or UPI PIN?")
                        },
                        shape = RoundedCornerShape(14.dp),
                        enabled = !uiState.isGenerating,
                        isError = uiState.validationError != null,
                        minLines = 2,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                viewModel.analyzeQuery()
                            }
                        )
                    )

                    if (uiState.validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.validationError.orEmpty(),
                            color = DangerRed,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Common fraud topics:",
                        fontSize = 12.sp,
                        color = Muted,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QUICK_TOPICS.forEach { topic ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFEAF0FF),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !uiState.isGenerating) {
                                        focusManager.clearFocus()
                                        viewModel.onSelectTopic(topic.prompt)
                                    }
                            ) {
                                Text(
                                    text = topic.label,
                                    color = Navy,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.analyzeQuery()
                        },
                        enabled = !uiState.isGenerating && uiState.query.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy)
                    ) {
                        if (uiState.isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Generating Intelligence...")
                        } else {
                            Text(
                                text = "🤖  Explain Fraud Indicators",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // AI Unavailable Fallback
            if (uiState.aiUnavailable) {
                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "⚠️ AI Intelligence Unavailable",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFFB91C1C)
                        )

                        Text(
                            text = uiState.aiError
                                ?: "Unable to connect to Gemini AI. You can retry or view the offline fraud intelligence guide.",
                            color = Color(0xFF7F1D1D),
                            fontSize = 13.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.analyzeQuery()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy)
                            ) {
                                Text("Retry AI")
                            }

                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.generateOfflineReport()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Offline Guide", color = Navy)
                            }
                        }
                    }
                }
            }

            // Generated Report
            uiState.report?.let { report ->
                Spacer(modifier = Modifier.height(22.dp))
                IntelligenceReportCard(
                    report = report,
                    onDismiss = viewModel::clearReport
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Fraud Indicator Playbooks",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Tap any threat pattern to inspect tactics, red flags, and defense steps offline.",
                fontSize = 13.sp,
                color = Muted
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                uiState.playbooks.forEach { playbook ->
                    PlaybookCard(
                        playbook = playbook,
                        expanded = uiState.expandedPlaybookId == playbook.id,
                        onToggle = { viewModel.togglePlaybookExpanded(playbook.id) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Emergency Helpline (India): Call 1930 or report at cybercrime.gov.in immediately if financial fraud occurs.",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun RiskPostureCard(
    portfolio: ScanPortfolioSummary,
    isGenerating: Boolean,
    onGenerateBriefing: () -> Unit
) {
    val (postureTitle, postureAccent) = when (portfolio.posture) {
        ThreatPosture.NO_DATA -> "Ready for Baseline" to Color(0xFFB8C7E0)
        ThreatPosture.LOW_EXPOSURE -> "Low Threat Exposure" to Color(0xFF4ADE80)
        ThreatPosture.MODERATE_EXPOSURE -> "Moderate Risk Exposure" to Color(0xFFFBBF24)
        ThreatPosture.HIGH_EXPOSURE -> "High Scam Exposure" to Color(0xFFF87171)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Navy)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "YOUR THREAT POSTURE",
                    color = Color(0xFFB8C7E0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = postureAccent.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = postureTitle,
                        color = postureAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PostureMetric("Total Scans", portfolio.totalScans.toString())
                PostureMetric("Avg Risk", "${portfolio.averageRiskScore}/100")
                PostureMetric("Suspicious", portfolio.suspiciousCount.toString())
                PostureMetric("High Risk", portfolio.highRiskCount.toString())
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "By Scanner: Messages (${portfolio.messageScans}) • URLs (${portfolio.urlScans}) • Jobs (${portfolio.jobScans})",
                color = Color(0xFFB8C7E0),
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onGenerateBriefing,
                enabled = !isGenerating,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (portfolio.totalScans > 0) {
                        "Analyze My Scan Trends with AI"
                    } else {
                        "Get Baseline Fraud Briefing"
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun PostureMetric(label: String, value: String) {
    Column {
        Text(
            text = value,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color(0xFFB8C7E0),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun IntelligenceReportCard(
    report: RiskIntelligenceReport,
    onDismiss: () -> Unit
) {
    val impactColor = when {
        report.riskImpactLevel.contains("HIGH", ignoreCase = true) ||
            report.riskImpactLevel.contains("CRITICAL", ignoreCase = true) -> DangerRed
        report.riskImpactLevel.contains("MODERATE", ignoreCase = true) ||
            report.riskImpactLevel.contains("SUSPICIOUS", ignoreCase = true) -> WarnAmber
        report.riskImpactLevel.contains("LOW", ignoreCase = true) -> SafeGreen
        else -> AccentBlue
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Intelligence Briefing",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                if (report.isOfflineFallback) {
                    Surface(
                        color = Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "OFFLINE GUIDE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = report.topic,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = impactColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = report.riskImpactLevel,
                        color = impactColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    color = Color(0xFFEAF0FF),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = report.threatCategory,
                        color = Navy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = report.summary,
                fontSize = 14.sp,
                color = Color(0xFF475569)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "How This Scam Works",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = report.tacticBreakdown,
                fontSize = 14.sp,
                color = Color(0xFF475569)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Key Fraud Indicators",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            report.keyIndicators.forEach { indicator ->
                Text(
                    text = "• $indicator",
                    fontSize = 14.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "How to Protect Yourself",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            report.protectionSteps.forEachIndexed { index, step ->
                Text(
                    text = "${index + 1}. $step",
                    fontSize = 14.sp,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFFF7ED),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "If You Were Already Targeted",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF9A3412)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = report.emergencyAction,
                        fontSize = 13.sp,
                        color = Color(0xFF7C2D12)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Ask Another Question", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun PlaybookCard(
    playbook: FraudPlaybook,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val badgeColor = if (playbook.severityLabel == "CRITICAL") DangerRed else WarnAmber

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = playbook.severityLabel,
                                color = badgeColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = playbook.category,
                            color = Muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = playbook.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Navy
                    )
                }

                Text(
                    text = if (expanded) "▲" else "▼",
                    color = Muted,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = playbook.shortDescription,
                fontSize = 13.sp,
                color = Muted
            )

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = Color(0xFFF1F3F6))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "How It Works",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = playbook.tacticBreakdown,
                        fontSize = 13.sp,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Red Flags",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    playbook.redFlagIndicators.forEach { flag ->
                        Text(
                            text = "• $flag",
                            fontSize = 13.sp,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Protection Steps",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    playbook.protectionSteps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            fontSize = 13.sp,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Emergency Action: ${playbook.emergencyAction}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF9A3412)
                    )
                }
            }
        }
    }
}
