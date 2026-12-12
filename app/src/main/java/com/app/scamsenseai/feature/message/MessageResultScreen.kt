
package com.app.scamsenseai.feature.message

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.scamsenseai.domain.model.MessageAnalysis
import com.app.scamsenseai.domain.model.MessageRiskLevel

@Composable
fun MessageResultScreen(
    analysis: MessageAnalysis,
    historySaved: Boolean,
    saveError: String?,
    onNewScan: () -> Unit
) {

    val riskColor = when (analysis.riskLevel) {
        MessageRiskLevel.SAFE -> Color(0xFF168653)
        MessageRiskLevel.SUSPICIOUS -> Color(0xFFD97706)
        MessageRiskLevel.HIGH_RISK -> Color(0xFFDC2626)
    }

    val riskLabel = when (analysis.riskLevel) {
        MessageRiskLevel.SAFE -> "LOW RISK"
        MessageRiskLevel.SUSPICIOUS -> "SUSPICIOUS"
        MessageRiskLevel.HIGH_RISK -> "HIGH RISK"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Analysis Result",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF14213D)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = riskColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "🛡️  $riskLabel",
                    modifier = Modifier.padding(
                        horizontal = 14.dp,
                        vertical = 10.dp
                    ),
                    color = riskColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Risk Score",
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {

                Text(
                    text = "${analysis.riskScore}/100",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = riskColor
                )

                Spacer(modifier = Modifier.width(12.dp))

                LinearProgressIndicator(
                    progress = {
                        analysis.riskScore / 100f
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp),
                    color = riskColor,
                    trackColor = Color(0xFFE2E8F0)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "AI Analysis",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = analysis.summary,
                color = Color(0xFF475569),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Detected Indicators",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (analysis.detectedIndicators.isEmpty()) {

                Text(
                    text = "No specific indicators identified.",
                    color = Color(0xFF64748B),
                    fontSize = 14.sp
                )

            } else {

                analysis.detectedIndicators.forEach { indicator ->

                    Text(
                        text = "• $indicator",
                        color = Color(0xFF475569),
                        modifier = Modifier.padding(
                            vertical = 4.dp
                        ),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Recommended Action",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = analysis.recommendedAction,
                color = Color(0xFF475569),
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            if (historySaved) {

                Text(
                    text = "✓ Saved to Scan History",
                    color = Color(0xFF168653),
                    fontWeight = FontWeight.SemiBold
                )

            } else if (saveError != null) {

                Text(
                    text = saveError,
                    color = Color(0xFFB91C1C),
                    fontSize = 13.sp
                )

            } else {

                Text(
                    text = "Saving scan history...",
                    color = Color(0xFF64748B),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "AI-generated assessment. It may be incorrect. Verify suspicious requests independently.",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedButton(
                onClick = onNewScan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Analyze Another Message")
            }
        }
    }
}
