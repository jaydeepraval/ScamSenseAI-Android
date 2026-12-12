package com.app.scamsenseai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.scamsenseai.core.navigation.ScamSenseNavigation
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                // ScamShieldDashboardScreen()
                ScamSenseNavigation()
            }
        }
    }
}

@Composable
fun ScamShieldDashboardScreen(
    onHistoryClick: () -> Unit = {},
    onMessageDetectorClick: () -> Unit = {},
    onUrlScannerClick: () -> Unit = {},
    onJobDetectorClick: () -> Unit = {},
    onRiskIntelligenceClick: () -> Unit = {},
    onAIHealthClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = Color(0xFFF5F7FB)
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            item {
                DashboardHeader()
            }

            item {
                SecurityStatusCard()
            }

            item {
                Text(
                    text = "Security Center",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                FeatureCard(
                    icon = "💬",
                    title = "Message Scam Detector",
                    description = "Analyze suspicious SMS and WhatsApp messages",
                    onClick = onMessageDetectorClick
                )
            }

            item {
                FeatureCard(
                    icon = "🌐",
                    title = "Website & URL Scanner",
                    description = "Check suspicious links and website indicators",
                    onClick = onUrlScannerClick
                )
            }

            item {
                FeatureCard(
                    icon = "💼",
                    title = "Fake Job Detector",
                    description = "Identify suspicious recruitment offers",
                    onClick = onJobDetectorClick
                )
            }

            item {
                FeatureCard(
                    icon = "🤖",
                    title = "AI Risk Intelligence",
                    description = "Understand fraud indicators with AI assistance",
                    onClick = onRiskIntelligenceClick
                )
            }

            item {
                FeatureCard(
                    icon = "🛡️",
                    title = "AI Health Dashboard",
                    description = "Monitor AI detection health, API status and system performance",
                    onClick = onAIHealthClick
                )
            }

            item {
                TextButton(
                    onClick = onHistoryClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("View Scan History →")
                }
            }
            item {
                Text(
                    text = "Recent Activity",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                RecentActivityCard()
            }
        }
    }
}


@Composable
private fun DashboardHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "SCAMSHIELD",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
            )

            Text(
                text = "Stay Safe Online",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF14213D)
            )

            Text(
                text = "Your digital safety companion",
                color = Color(0xFF64748B),
                fontSize = 13.sp
            )
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFE0EAFE)
        ) {
            Text(
                text = "🛡️",
                fontSize = 30.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun SecurityStatusCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF14213D)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = "YOUR SECURITY",
                color = Color(0xFFB8C7E0),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🛡️",
                    fontSize = 35.sp
                )

                Spacer(modifier = Modifier.size(12.dp))

                Column {
                    Text(
                        text = "Ready to Protect",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Start your first security scan",
                        color = Color(0xFFB8C7E0),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFEAF0FF)
            ) {
                Text(
                    text = icon,
                    fontSize = 25.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.size(14.dp))

            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF14213D)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
private fun RecentActivityCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📋",
                fontSize = 35.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "No scans yet",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )

            Text(
                text = "Your scan history will appear here.",
                color = Color(0xFF64748B),
                fontSize = 13.sp
            )
        }
    }
}
