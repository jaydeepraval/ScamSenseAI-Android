package com.app.scamsenseai.feature.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.BuildConfig

private val Navy = Color(0xFF14213D)
private val Background = Color(0xFFF5F7FB)
private val Muted = Color(0xFF64748B)
private val AccentBlue = Color(0xFF0066FF)
private val SafeGreen = Color(0xFF168653)
private val DangerRed = Color(0xFFDC2626)

@Composable
fun SettingsScreen(
    onOpenAiHealth: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "Settings",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Manage scam protection preferences, scan storage, and AI diagnostics.",
                        fontSize = 14.sp,
                        color = Muted
                    )
                }
            }

            // Status Banner
            uiState.statusMessage?.let { message ->
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFEAF0FF),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = message,
                                color = Navy,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = viewModel::dismissStatusMessage) {
                                Text("Dismiss", color = AccentBlue, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Section 1: Protection & AI Engine
            item {
                SectionTitle("Protection & AI Engine")
            }

            item {
                SettingsCard {
                    SettingSwitchRow(
                        title = "Real-Time Protection",
                        subtitle = "Highlight urgent scam indicators and safety tips across scanners",
                        checked = uiState.settings.realTimeProtectionEnabled,
                        onCheckedChange = viewModel::onRealTimeProtectionChange
                    )

                    SettingsDivider()

                    SettingSwitchRow(
                        title = "Cloud Gemini AI Engine",
                        subtitle = "Use Gemini AI for contextual SMS, URL, and job scam analysis",
                        checked = uiState.settings.cloudAiEngineEnabled,
                        onCheckedChange = viewModel::onCloudAiEngineChange
                    )

                    SettingsDivider()

                    SettingSwitchRow(
                        title = "Offline Heuristic Fallback",
                        subtitle = "Allow rule-based local checks when internet or AI is unavailable",
                        checked = uiState.settings.offlineFallbackEnabled,
                        onCheckedChange = viewModel::onOfflineFallbackChange
                    )

                    SettingsDivider()

                    SettingSwitchRow(
                        title = "Strict Link & APK Warnings",
                        subtitle = "Flag HTTP links, URL shorteners, and .apk files aggressively",
                        checked = uiState.settings.strictLinkWarningsEnabled,
                        onCheckedChange = viewModel::onStrictLinkWarningsChange
                    )
                }
            }

            // Section 2: Data & Privacy
            item {
                SectionTitle("Data & Privacy")
            }

            item {
                SettingsCard {
                    SettingSwitchRow(
                        title = "Auto-Save Scan History",
                        subtitle = "Store completed scan reports locally on this device",
                        checked = uiState.settings.autoSaveHistoryEnabled,
                        onCheckedChange = viewModel::onAutoSaveHistoryChange
                    )

                    SettingsDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Saved Scan Records",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Navy
                            )
                            Text(
                                text = "${uiState.savedScanCount} scan(s) stored in Room database",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }

                        TextButton(
                            onClick = viewModel::onShowClearHistoryDialog,
                            enabled = uiState.savedScanCount > 0
                        ) {
                            Text(
                                text = "Clear",
                                color = if (uiState.savedScanCount > 0) DangerRed else Muted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    SettingsDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Error Diagnostics",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Navy
                            )
                            Text(
                                text = "${uiState.aiErrorCount} recorded API error log(s)",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }

                        TextButton(
                            onClick = viewModel::onShowClearAiLogsDialog,
                            enabled = uiState.aiErrorCount > 0
                        ) {
                            Text(
                                text = "Clear Logs",
                                color = if (uiState.aiErrorCount > 0) DangerRed else Muted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    SettingsDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = viewModel::onShowResetSettingsDialog)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Reset Preferences to Defaults",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Navy
                            )
                            Text(
                                text = "Restore all toggle preferences to default protection settings",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }

                        Text(
                            text = "Reset",
                            color = AccentBlue,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Section 3: Diagnostics & Support
            item {
                SectionTitle("Diagnostics & Support")
            }

            item {
                val statusColor = when (uiState.aiStatusAvailable) {
                    true -> SafeGreen
                    false -> DangerRed
                    null -> Muted
                }

                SettingsCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenAiHealth)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "AI Health Dashboard",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Navy
                            )
                            Text(
                                text = "Inspect Gemini API latency, availability, and fallback health",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusColor.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = uiState.aiStatusLabel,
                                color = statusColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    SettingsDivider()

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Emergency Cyber Crime Helpline",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Navy
                        )
                        Text(
                            text = "India: Call 1930 or report online at cybercrime.gov.in immediately if you lose money or share OTP/UPI credentials.",
                            fontSize = 12.sp,
                            color = Muted
                        )
                    }
                }
            }

            // Section 4: About
            item {
                SectionTitle("About")
            }

            item {
                SettingsCard {
                    InfoRow(label = "Application", value = "ScamSense AI")
                    SettingsDivider()
                    InfoRow(
                        label = "App Version",
                        value = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                    )
                    SettingsDivider()
                    InfoRow(label = "Preferences Storage", value = "Jetpack DataStore")
                    SettingsDivider()
                    Text(
                        text = "Privacy Notice: Scan history is stored locally on your device. Submitted messages, URLs, and job descriptions are sent to Gemini AI only when running cloud analysis.",
                        fontSize = 12.sp,
                        color = Muted
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (uiState.showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissClearHistoryDialog,
            title = { Text("Clear Scan History?") },
            text = {
                Text("This will permanently delete all ${uiState.savedScanCount} saved scan record(s) from your device.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmClearHistory) {
                    Text("Delete All", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissClearHistoryDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    if (uiState.showClearAiLogsDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissClearAiLogsDialog,
            title = { Text("Clear AI Error Logs?") },
            text = {
                Text("This will permanently delete all ${uiState.aiErrorCount} recorded AI API error log(s).")
            },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmClearAiLogs) {
                    Text("Clear Logs", color = DangerRed)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissClearAiLogsDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    if (uiState.showResetSettingsDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissResetSettingsDialog,
            title = { Text("Reset Preferences?") },
            text = {
                Text("All protection and storage switches will be restored to their default values.")
            },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmResetSettings) {
                    Text("Reset", color = AccentBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissResetSettingsDialog) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Muted
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = Color(0xFFF1F3F6))
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Navy
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Muted
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Navy
            )
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Navy,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = Muted,
            fontSize = 14.sp
        )
    }
}
