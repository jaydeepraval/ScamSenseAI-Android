
package com.app.scamsenseai.feature.message

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val Navy = Color(0xFF14213D)
private val Background = Color(0xFFF5F7FB)
private val Muted = Color(0xFF64748B)

@Composable
fun MessageInputScreen(
    onBackClick: () -> Unit,
    viewModel: MessageViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Background
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onBackClick
                ) {
                    Text("← Back")
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "SCAMSENSEAI",
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Message Scam Detector",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Analyze suspicious SMS and WhatsApp messages using AI.",
                fontSize = 14.sp,
                color = Muted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Input Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "Enter Suspicious Message",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Navy
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = uiState.message,
                        onValueChange = viewModel::onMessageChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                        placeholder = {
                            Text(
                                "Paste SMS or WhatsApp message here..."
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        enabled = !uiState.isAnalyzing,
                        maxLines = 8
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${uiState.message.length}/10000",
                        modifier = Modifier.align(
                            Alignment.End
                        ),
                        fontSize = 12.sp,
                        color = Muted
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = viewModel::analyzeMessage,
                        enabled = !uiState.isAnalyzing &&
                                uiState.message.isNotBlank() &&
                                uiState.message.length <= 10000,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Navy
                        )
                    ) {

                        if (uiState.isAnalyzing) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text("Analyzing Message...")

                        } else {

                            Text(
                                text = "🛡️  Analyze Message",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // Analysis Unavailable
            if (uiState.analysisUnavailable) {

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF1F2)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "⚠️ Analysis Unavailable",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFFB91C1C)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = uiState.error
                                ?: "Unable to analyze this message. Please try again.",
                            color = Color(0xFF7F1D1D),
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = viewModel::analyzeMessage,
                            enabled = !uiState.isAnalyzing &&
                                    uiState.message.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Navy
                            )
                        ) {
                            Text("Retry Analysis")
                        }
                    }
                }

            } else if (uiState.error != null) {

                // Validation errors
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = uiState.error.orEmpty(),
                    color = Color(0xFFB91C1C),
                    fontSize = 14.sp
                )
            }

            // Analysis Result
            if (!uiState.analysisUnavailable) {

                uiState.analysis?.let { analysis ->

                    Spacer(modifier = Modifier.height(24.dp))

                    MessageResultScreen(
                        analysis = analysis,
                        historySaved = uiState.historySaved,
                        saveError = uiState.saveError,
                        onNewScan = viewModel::clearResult
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Security Tip: Never share OTP, UPI PIN or banking passwords with anyone.",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}
