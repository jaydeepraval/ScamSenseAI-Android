
package com.app.scamsenseai.feature.ai_health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import com.app.scamsenseai.data.remote.ai.GeminiModelConfig
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.data.remote.ai.AIServiceHealth
import com.app.scamsenseai.data.remote.ai.ModelHealth
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Composable
fun AIHealthDashboardScreen(
    viewModel: AIHealthViewModel = hiltViewModel()
) {
    val modelHealth by viewModel.modelHealth.collectAsStateWithLifecycle()
    val serviceHealth by viewModel.serviceHealth.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshHealth()

        while (true) {
            delay(5 * 60 * 1000L)
            viewModel.refreshHealth()
        }
    }

    val models = modelHealth.values.toList()

    val totalRequests = models.sumOf { it.totalRequests }
    val totalSuccess = models.sumOf { it.successfulRequests }
    val totalFailures = models.sumOf { it.failedRequests }

    val successRate = if (totalRequests > 0) {
        totalSuccess * 100f / totalRequests
    } else {
        0f
    }

    val availableModels = models.count {
        it.isAvailable == true
    }

    val totalConfiguredModels = GeminiModelConfig.getModels().size

    val averageLatency = if (totalSuccess > 0) {
        models.sumOf {
            it.averageLatencyMs * it.successfulRequests
        } / totalSuccess
    } else {
        null
    }

    val totalErrors = serviceHealth.errorHistory.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Dashboard Header
        item {
            DashboardHeader()
        }

        // Gemini API Health
        item {
            ServiceHealthCard(
                health = serviceHealth,
                onRefresh = {
                    viewModel.refreshHealth()
                }
            )
        }

        // Row 1: Request Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "Total Attempts",
                    value = totalRequests.toString(),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Success Rate",
                    value = String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        successRate
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

// Row 2: Model Availability
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "Available Models",
                    value = "$availableModels / $totalConfiguredModels",
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Average Latency",
                    value = averageLatency?.let {
                        "$it ms"
                    } ?: "N/A",
                    modifier = Modifier.weight(1f)
                )
            }
        }

// Row 3: Success and Failure
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    title = "Successful",
                    value = totalSuccess.toString(),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Failed",
                    value = totalFailures.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Error History
        item {
            ErrorHistorySection(
                health = serviceHealth,
                onClearHistory = {
                    viewModel.clearErrorHistory()
                }
            )
        }

        // Model Performance Title
        // Model Performance Header
        item {
            Text(
                text = "Gemini Model Performance",
                style = MaterialTheme.typography.titleLarge
            )
        }

// Primary Model Card
        item {
            ModelHealthCard(
                title = "Primary Model",
                modelName = GeminiModelConfig.PRIMARY_MODEL,
                model = modelHealth[GeminiModelConfig.PRIMARY_MODEL]
            )
        }

// Fallback Model Card
        item {
            ModelHealthCard(
                title = "Fallback Model",
                modelName = GeminiModelConfig.FALLBACK_MODEL,
                model = modelHealth[GeminiModelConfig.FALLBACK_MODEL]
            )
        }

        // Footer
        item {
            Text(
                text = "Metrics count HTTP attempts, including retries. ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DashboardHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "AI Health Dashboard",
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = "Live AI model performance monitoring",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyModelState() {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "No AI requests recorded yet",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Run a message analysis to see model health metrics.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ServiceHealthCard(
    health: AIServiceHealth,
    onRefresh: () -> Unit
) {
    val status = when (health.isAvailable) {
        true -> "ONLINE"
        false -> "UNAVAILABLE"
        null -> "NOT CHECKED"
    }

    val statusColor = when (health.isAvailable) {
        true -> MaterialTheme.colorScheme.primary
        false -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gemini API Health",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = if (health.isChecking) "CHECKING" else status,
                    color = if (health.isChecking) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        statusColor
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }

            MetricRow(
                label = "Service availability",
                value = status
            )

            MetricRow(
                label = "Response time",
                value = health.responseTimeMs?.let { "$it ms" } ?: "N/A"
            )

            MetricRow(
                label = "Last checked",
                value = formatTimestamp(health.lastCheckedAt)
            )

            MetricRow(
                label = "Last successful check",
                value = formatTimestamp(health.lastSuccessAt)
            )

            if (health.lastErrorCode != null) {
                Text(
                    text = "Last Error: ${health.lastErrorCode}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    text = health.lastErrorMessage ?: "Unknown error",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = onRefresh,
                enabled = !health.isChecking,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (health.isChecking) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        strokeWidth = 2.dp
                    )
                    Text("Checking API...")
                } else {
                    Text("Refresh API Status")
                }
            }
        }
    }
}

@Composable
private fun ErrorHistorySection(
    health: AIServiceHealth,
    onClearHistory: () -> Unit
) {
    var showClearConfirmation by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Recent API Errors",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "${health.errorHistory.size} recorded errors",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (health.errorHistory.isNotEmpty()) {
                TextButton(
                    onClick = {
                        showClearConfirmation = true
                    }
                ) {
                    Text("Clear History")
                }
            }
        }

        // Empty State
        if (health.errorHistory.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No API Errors",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "All recorded API checks are error-free.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

        } else {

            // Recent Errors
            health.errorHistory
                .take(10)
                .forEach { error ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Error: ${error.code}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.titleSmall
                            )

                            Text(
                                text = error.message,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            HorizontalDivider()

                            Text(
                                text = "Model: ${error.model}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Text(
                                text = formatTimestamp(error.timestamp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

            if (health.errorHistory.size > 10) {
                Text(
                    text = "Showing 10 most recent errors out of " +
                            health.errorHistory.size,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Clear Confirmation Dialog
    if (showClearConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showClearConfirmation = false
            },

            title = {
                Text("Clear Error History?")
            },

            text = {
                Text(
                    "This will permanently delete all saved API error records."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearConfirmation = false
                    }
                ) {
                    Text(
                        "Clear",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showClearConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
private fun ModelHealthCard(
    title: String,
    modelName: String,
    model: ModelHealth?
) {
    val status = model?.status ?: "NOT CHECKED"

    val statusColor = when (status) {
        "HEALTHY" -> MaterialTheme.colorScheme.primary
        "DEGRADED" -> MaterialTheme.colorScheme.tertiary
        "UNAVAILABLE" -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val successRate = if (model != null && model.totalRequests > 0) {
        model.successfulRequests * 100f / model.totalRequests
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = modelName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = status,
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor
                )
            }

            HorizontalDivider()

            // Request Metrics
            MetricRow(
                label = "Total Requests",
                value = model?.totalRequests?.toString() ?: "N/A"
            )

            MetricRow(
                label = "Successful Requests",
                value = model?.successfulRequests?.toString() ?: "N/A"
            )

            MetricRow(
                label = "Failed Requests",
                value = model?.failedRequests?.toString() ?: "N/A"
            )

            MetricRow(
                label = "Success Rate",
                value = if (model != null && model.totalRequests > 0) {
                    String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        successRate
                    )
                } else {
                    "N/A"
                }
            )

            HorizontalDivider()

            // Performance Metrics
            MetricRow(
                label = "Consecutive Failures",
                value = model?.consecutiveFailures?.toString() ?: "N/A"
            )

            MetricRow(
                label = "Last Recorded Latency",
                value = model?.lastLatencyMs?.let {
                    "$it ms"
                } ?: "N/A"
            )

            MetricRow(
                label = "Average Response Time",
                value = if (model != null && model.successfulRequests > 0) {
                    "${model.averageLatencyMs} ms"
                } else {
                    "N/A"
                }
            )

            MetricRow(
                label = "Last Error Code",
                value = model?.lastErrorCode ?: "None"
            )

            MetricRow(
                label = "Last Successful Request",
                value = formatTimestamp(model?.lastSuccessAt)
            )

            if (model == null) {
                Text(
                    text = "No request metrics available for this model yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MetricRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun formatTimestamp(timestamp: Long?): String {
    if (timestamp == null) return "N/A"

    return SimpleDateFormat(
        "dd MMM yyyy, hh:mm:ss a",
        Locale.getDefault()
    ).format(Date(timestamp))
}
