package com.app.scamsenseai.feature.urlscanner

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.domain.model.UrlAnalysis
import com.app.scamsenseai.domain.model.UrlCheckStatus
import com.app.scamsenseai.domain.model.UrlRiskLevel
import com.app.scamsenseai.domain.model.UrlSecurityCheck

private val Navy = Color(0xFF14213D)
private val Background = Color(0xFFF5F7FB)
private val Muted = Color(0xFF64748B)
private val AccentBlue = Color(0xFF0066FF)
private val SafeGreen = Color(0xFF168653)
private val WarnAmber = Color(0xFFD97706)
private val DangerRed = Color(0xFFDC2626)

private data class SampleUrlPreset(
    val label: String,
    val url: String
)

private val SAMPLE_URLS = listOf(
    SampleUrlPreset("Official Bank", "https://www.sbi.co.in"),
    SampleUrlPreset("Fake KYC Link", "http://sbi-kyc-update.xyz/verify-otp"),
    SampleUrlPreset("Shortened URL", "https://bit.ly/claim-upi-reward")
)

@Composable
fun UrlScannerScreen(
    onBackClick: () -> Unit,
    viewModel: UrlScannerViewModel = hiltViewModel()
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
                text = "Website & URL Scanner",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Inspect suspicious links for phishing, fake banking portals, URL shorteners, and malware downloads.",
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
                            text = "Enter Website Link",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Navy,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                val clipText = clipboardManager.getText()?.text
                                if (!clipText.isNullOrBlank()) {
                                    viewModel.onPasteUrl(clipText)
                                }
                            },
                            enabled = !uiState.isScanning
                        ) {
                            Text("Paste URL", color = AccentBlue, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = uiState.urlInput,
                        onValueChange = viewModel::onUrlChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("https://example.com or suspicious link")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = Muted
                            )
                        },
                        trailingIcon = {
                            if (uiState.urlInput.isNotEmpty() && !uiState.isScanning) {
                                IconButton(onClick = viewModel::clearResult) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = "Clear URL",
                                        tint = Muted
                                    )
                                }
                            }
                        },
                        isError = uiState.validationError != null,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        enabled = !uiState.isScanning,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                viewModel.scanUrl()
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
                        SAMPLE_URLS.forEach { preset ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFEAF0FF),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !uiState.isScanning) {
                                        viewModel.onSelectSampleUrl(preset.url)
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
                            viewModel.scanUrl()
                        },
                        enabled = !uiState.isScanning && uiState.urlInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy)
                    ) {
                        if (uiState.isScanning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Scanning Link...")
                        } else {
                            Text(
                                text = "🌐  Scan Website & URL",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // AI Analysis Unavailable Fallback Card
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
                            text = uiState.scanError
                                ?: "Unable to reach the AI engine. You can retry or run an offline URL heuristic inspection.",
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
                                    viewModel.scanUrl()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy)
                            ) {
                                Text("Retry AI")
                            }

                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.scanUrlLocally()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Offline Check", color = Navy)
                            }
                        }
                    }
                }
            }

            // Scan Result
            uiState.analysis?.let { analysis ->
                Spacer(modifier = Modifier.height(22.dp))
                UrlAnalysisResultCard(
                    analysis = analysis,
                    historySaved = uiState.historySaved,
                    saveError = uiState.saveError,
                    onNewScan = viewModel::clearResult
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Security Tip: Always verify the root domain before entering banking credentials, OTPs, or UPI PINs.",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun UrlAnalysisResultCard(
    analysis: UrlAnalysis,
    historySaved: Boolean,
    saveError: String?,
    onNewScan: () -> Unit
) {
    val riskColor = when (analysis.riskLevel) {
        UrlRiskLevel.SAFE -> SafeGreen
        UrlRiskLevel.SUSPICIOUS -> WarnAmber
        UrlRiskLevel.HIGH_RISK -> DangerRed
    }

    val riskLabel = when (analysis.riskLevel) {
        UrlRiskLevel.SAFE -> "LOW RISK"
        UrlRiskLevel.SUSPICIOUS -> "SUSPICIOUS"
        UrlRiskLevel.HIGH_RISK -> "HIGH RISK"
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
                    text = "Scan Report",
                    fontSize = 21.sp,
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

            Spacer(modifier = Modifier.height(14.dp))

            // Risk Badge + Category Badge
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
                        text = analysis.category,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        color = Navy,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Risk Score",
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

            // Parsed URL Info Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (analysis.isHttps) Icons.Filled.Lock else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (analysis.isHttps) SafeGreen else DangerRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (analysis.isHttps) "HTTPS Protocol" else "Unencrypted HTTP",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (analysis.isHttps) SafeGreen else DangerRed
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = analysis.domain,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Navy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = analysis.normalizedUrl,
                        fontSize = 12.sp,
                        color = Muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (analysis.isOfflineHeuristicOnly) "Heuristic Assessment" else "AI Website Analysis",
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
                text = "Technical Website Checks",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                analysis.technicalChecks.forEach { check ->
                    TechnicalCheckRow(check = check)
                }
            }

            if (analysis.detectedIndicators.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Detected Risk Indicators",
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
                text = "Automated URL and AI assessment. Never trust unknown links with passwords, OTPs, or payments.",
                fontSize = 12.sp,
                color = Muted
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = onNewScan,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Scan Another URL", color = Navy, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TechnicalCheckRow(check: UrlSecurityCheck) {
    val (tint, icon) = when (check.status) {
        UrlCheckStatus.PASS -> SafeGreen to Icons.Filled.CheckCircle
        UrlCheckStatus.WARNING -> WarnAmber to Icons.Filled.Info
        UrlCheckStatus.DANGER -> DangerRed to Icons.Filled.Warning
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
