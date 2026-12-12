package com.app.scamsenseai.feature.jobscam

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.domain.model.JobAnalysis
import com.app.scamsenseai.domain.model.JobCheckStatus
import com.app.scamsenseai.domain.model.JobRedFlagCheck
import com.app.scamsenseai.domain.model.JobRiskLevel

private val Navy = Color(0xFF14213D)
private val Background = Color(0xFFF5F7FB)
private val Muted = Color(0xFF64748B)
private val AccentBlue = Color(0xFF0066FF)
private val SafeGreen = Color(0xFF168653)
private val WarnAmber = Color(0xFFD97706)
private val DangerRed = Color(0xFFDC2626)

private data class SampleJobPreset(
    val label: String,
    val description: String,
    val companyName: String,
    val recruiterContact: String,
    val jobUrl: String
)

private val SAMPLE_JOBS = listOf(
    SampleJobPreset(
        label = "Fake Fee Offer",
        description = "Congratulations! You are selected for Tata Consultancy WFH Data Entry role without interview. Salary Rs 45,000/month. Pay refundable security deposit Rs 1,999 via UPI for laptop kit.",
        companyName = "TCS",
        recruiterContact = "tcs.hr.recruitment24@gmail.com",
        jobUrl = "http://tcs-hiring-portal.xyz/apply"
    ),
    SampleJobPreset(
        label = "Telegram Task Scam",
        description = "Part time job! Earn 5000 per day with daily payout by completing YouTube like and subscribe review tasks. No experience needed. Message on WhatsApp or join Telegram t.me/fastearn_tasks.",
        companyName = "",
        recruiterContact = "Telegram @hr_task_desk",
        jobUrl = ""
    ),
    SampleJobPreset(
        label = "Standard Job Post",
        description = "We are hiring an Android Developer (2+ years Kotlin, Jetpack Compose). Standard 3-round technical and HR interview process. Apply directly via our careers portal.",
        companyName = "Infosys",
        recruiterContact = "talent@infosys.com",
        jobUrl = "https://www.infosys.com/careers"
    )
)

@Composable
fun JobScamScreen(
    onBackClick: () -> Unit,
    viewModel: JobScamViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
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
                text = "Fake Job Detector",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Detect advance-fee offers, Telegram task scams, and fake corporate recruiters before applying.",
                fontSize = 14.sp,
                color = Muted
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Input Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Job Offer or Message",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Navy,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                val clipText = clipboardManager.getText()?.text
                                if (!clipText.isNullOrBlank()) {
                                    viewModel.onPasteDescription(clipText)
                                }
                            },
                            enabled = !uiState.isAnalyzing
                        ) {
                            Text("Paste", color = AccentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.jobDescription,
                        onValueChange = viewModel::onJobDescriptionChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        placeholder = {
                            Text("Paste job offer email, WhatsApp/Telegram message, or job description...")
                        },
                        shape = RoundedCornerShape(14.dp),
                        enabled = !uiState.isAnalyzing,
                        isError = uiState.validationError != null,
                        maxLines = 7
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = viewModel::toggleOptionalFields,
                            enabled = !uiState.isAnalyzing
                        ) {
                            Text(
                                text = if (uiState.showOptionalFields) {
                                    "− Hide Company / Recruiter Details"
                                } else {
                                    "+ Add Company / Email / Link (Optional)"
                                },
                                color = AccentBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = "${uiState.jobDescription.length}/10000",
                            fontSize = 12.sp,
                            color = Muted
                        )
                    }

                    AnimatedVisibility(visible = uiState.showOptionalFields) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.companyName,
                                onValueChange = viewModel::onCompanyNameChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Claimed Company Name") },
                                placeholder = { Text("e.g. TCS, Amazon, HDFC") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                enabled = !uiState.isAnalyzing
                            )

                            OutlinedTextField(
                                value = uiState.recruiterContact,
                                onValueChange = viewModel::onRecruiterContactChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Recruiter Email or Handle") },
                                placeholder = { Text("e.g. hr.team@gmail.com or @telegram") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                enabled = !uiState.isAnalyzing,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )

                            OutlinedTextField(
                                value = uiState.jobUrl,
                                onValueChange = viewModel::onJobUrlChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Application / Registration Link") },
                                placeholder = { Text("e.g. https://careers.company.com") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                enabled = !uiState.isAnalyzing,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                            )
                        }
                    }

                    if (uiState.validationError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.validationError.orEmpty(),
                            color = DangerRed,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Quick test examples:",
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
                        SAMPLE_JOBS.forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFEAF0FF),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !uiState.isAnalyzing) {
                                        viewModel.onSelectSample(
                                            description = preset.description,
                                            companyName = preset.companyName,
                                            recruiterContact = preset.recruiterContact,
                                            jobUrl = preset.jobUrl
                                        )
                                    }
                            ) {
                                Text(
                                    text = preset.label,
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
                            viewModel.analyzeJobOffer()
                        },
                        enabled = !uiState.isAnalyzing &&
                            uiState.jobDescription.isNotBlank() &&
                            uiState.jobDescription.length <= 10000,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy)
                    ) {
                        if (uiState.isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Analyzing Job Offer...")
                        } else {
                            Text(
                                text = "💼  Analyze Job Offer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // AI Unavailable Fallback Card
            if (uiState.analysisUnavailable) {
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
                            text = "⚠️ AI Analysis Unavailable",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFFB91C1C)
                        )

                        Text(
                            text = uiState.analysisError
                                ?: "Unable to reach the AI engine. You can retry or run an offline job scam heuristic check.",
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
                                    viewModel.analyzeJobOffer()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy)
                            ) {
                                Text("Retry AI")
                            }

                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.analyzeJobOfferLocally()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Offline Check", color = Navy)
                            }
                        }
                    }
                }
            }

            // Analysis Report
            uiState.analysis?.let { analysis ->
                Spacer(modifier = Modifier.height(22.dp))
                JobAnalysisResultCard(
                    analysis = analysis,
                    historySaved = uiState.historySaved,
                    saveError = uiState.saveError,
                    onNewScan = viewModel::clearResult
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Safety Rule: Genuine employers never ask candidates for registration fees, security deposits, or prepaid tasks.",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun JobAnalysisResultCard(
    analysis: JobAnalysis,
    historySaved: Boolean,
    saveError: String?,
    onNewScan: () -> Unit
) {
    val riskColor = when (analysis.riskLevel) {
        JobRiskLevel.SAFE -> SafeGreen
        JobRiskLevel.SUSPICIOUS -> WarnAmber
        JobRiskLevel.HIGH_RISK -> DangerRed
    }

    val riskLabel = when (analysis.riskLevel) {
        JobRiskLevel.SAFE -> "LOW RISK"
        JobRiskLevel.SUSPICIOUS -> "SUSPICIOUS"
        JobRiskLevel.HIGH_RISK -> "HIGH RISK"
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
                    text = "Recruitment Risk Report",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                if (analysis.isOfflineHeuristicOnly) {
                    Surface(
                        color = Color(0xFFE2E8F0),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "OFFLINE HEURISTIC",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (analysis.companyName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Claimed Employer: ${analysis.companyName}",
                    fontSize = 13.sp,
                    color = Muted,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = riskColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "🛡️  $riskLabel",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = riskColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Surface(
                    color = Color(0xFFEAF0FF),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = analysis.scamType,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = Navy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Scam Risk Score",
                fontWeight = FontWeight.SemiBold,
                color = Muted,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${analysis.riskScore}/100",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = riskColor
                )

                Spacer(modifier = Modifier.width(12.dp))

                LinearProgressIndicator(
                    progress = { analysis.riskScore / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = riskColor,
                    trackColor = Color(0xFFE2E8F0)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (analysis.isOfflineHeuristicOnly) "Heuristic Summary" else "AI Assessment",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = analysis.summary,
                color = Color(0xFF475569),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Recruitment Red-Flag Checks",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                analysis.redFlagChecks.forEach { check ->
                    JobCheckRow(check = check)
                }
            }

            if (analysis.detectedIndicators.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Detected Scam Indicators",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Navy
                )

                Spacer(modifier = Modifier.height(8.dp))

                analysis.detectedIndicators.forEach { indicator ->
                    Text(
                        text = "• $indicator",
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(vertical = 3.dp),
                        fontSize = 14.sp
                    )
                }
            }

            if (analysis.verificationSteps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "How to Verify Independently",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Navy
                )

                Spacer(modifier = Modifier.height(8.dp))

                analysis.verificationSteps.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(vertical = 3.dp),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Recommended Action",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = analysis.recommendedAction,
                color = Color(0xFF475569),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color(0xFFF1F3F6))

            Spacer(modifier = Modifier.height(12.dp))

            when {
                historySaved -> {
                    Text(
                        text = "✓ Saved to Scan History",
                        color = SafeGreen,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
                saveError != null -> {
                    Text(
                        text = saveError,
                        color = DangerRed,
                        fontSize = 13.sp
                    )
                }
                else -> {
                    Text(
                        text = "Saving scan history...",
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Automated assessment. Always verify job offers on the employer's official careers page.",
                fontSize = 12.sp,
                color = Muted
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onNewScan,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Check Another Job Offer", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun JobCheckRow(check: JobRedFlagCheck) {
    val (tint, icon) = when (check.status) {
        JobCheckStatus.PASS -> SafeGreen to Icons.Filled.CheckCircle
        JobCheckStatus.WARNING -> WarnAmber to Icons.Filled.Info
        JobCheckStatus.DANGER -> DangerRed to Icons.Filled.Warning
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(tint.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = check.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = Navy
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = check.detail,
                fontSize = 12.sp,
                color = Muted
            )
        }
    }
}
