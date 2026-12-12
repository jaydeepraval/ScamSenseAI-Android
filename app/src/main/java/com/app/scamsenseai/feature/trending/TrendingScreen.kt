package com.app.scamsenseai.feature.trending

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.domain.model.RelatedScanner
import com.app.scamsenseai.domain.model.ScamSeverity
import com.app.scamsenseai.domain.model.ScamTrendCategory
import com.app.scamsenseai.domain.model.TrendingBriefing
import com.app.scamsenseai.domain.model.TrendingScam

private val Navy = Color(0xFF14213D)
private val Background = Color(0xFFF5F7FB)
private val Muted = Color(0xFF64748B)
private val AccentBlue = Color(0xFF0066FF)
private val DangerRed = Color(0xFFDC2626)
private val WarnAmber = Color(0xFFD97706)
private val SafeGreen = Color(0xFF168653)

@Composable
fun TrendingScreen(
    onOpenMessageScanner: () -> Unit = {},
    onOpenUrlScanner: () -> Unit = {},
    onOpenJobDetector: () -> Unit = {},
    viewModel: TrendingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Trending Scams",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Active fraud waves, red flags, and verified prevention tactics.",
                            fontSize = 14.sp,
                            color = Muted
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFFEEEE)
                    ) {
                        Text(
                            text = "${uiState.scams.size} Alerts",
                            color = DangerRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = {
                        Text("Search scams, UPI, APK, Telegram...", color = Color(0xFF94A3B8))
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF94A3B8)
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "Clear search",
                                    tint = Muted
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }

            // Category Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScamTrendCategory.entries.forEach { category ->
                        val selected = uiState.selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Navy else Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.onCategorySelected(category) }
                        ) {
                            Text(
                                text = category.label,
                                color = if (selected) Color.White else Navy,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // AI Threat Watch Briefing Card
            item {
                TrendingBriefingCard(
                    briefing = uiState.briefing,
                    category = uiState.selectedCategory,
                    isRefreshing = uiState.isRefreshingAi,
                    errorText = uiState.aiBriefingError,
                    onRefreshAi = viewModel::refreshAiBriefing
                )
            }

            // Empty State or Scam Alert List
            if (uiState.scams.isEmpty()) {
                item {
                    EmptyTrendingSearchState(
                        onReset = {
                            viewModel.onSearchQueryChange("")
                            viewModel.onCategorySelected(ScamTrendCategory.ALL)
                        }
                    )
                }
            } else {
                items(
                    items = uiState.scams,
                    key = { it.id }
                ) { scam ->
                    TrendingScamCard(
                        scam = scam,
                        expanded = uiState.expandedScamId == scam.id,
                        isCopied = uiState.copiedScamId == scam.id,
                        onToggleExpand = { viewModel.onToggleExpand(scam.id) },
                        onCopySample = {
                            clipboardManager.setText(AnnotatedString(scam.sampleExample))
                            viewModel.onSampleCopied(scam.id)
                        },
                        onOpenScanner = {
                            when (scam.relatedScanner) {
                                RelatedScanner.MESSAGE -> onOpenMessageScanner()
                                RelatedScanner.URL -> onOpenUrlScanner()
                                RelatedScanner.JOB -> onOpenJobDetector()
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun TrendingBriefingCard(
    briefing: TrendingBriefing,
    category: ScamTrendCategory,
    isRefreshing: Boolean,
    errorText: String?,
    onRefreshAi: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Navy)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (briefing.isAiGenerated) {
                        "AI THREAT WATCH • ${category.label.uppercase()}"
                    } else {
                        "THREAT RADAR • ${category.label.uppercase()}"
                    },
                    color = Color(0xFFB8C7E0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (briefing.isAiGenerated) {
                        Color(0xFF168653).copy(alpha = 0.25f)
                    } else {
                        Color.White.copy(alpha = 0.12f)
                    }
                ) {
                    Text(
                        text = if (briefing.isAiGenerated) "LIVE AI" else "CURATED",
                        color = if (briefing.isAiGenerated) Color(0xFF4ADE80) else Color(0xFFE2E8F0),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = briefing.headline,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = briefing.keyTakeaway,
                color = Color(0xFFDCE6F5),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            briefing.emergingPatterns.forEach { pattern ->
                Text(
                    text = "• $pattern",
                    color = Color(0xFFB8C7E0),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            if (errorText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorText,
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onRefreshAi,
                enabled = !isRefreshing,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue,
                    contentColor = Color.White
                )
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Updating AI Threat Watch...")
                } else {
                    Text(
                        text = "✨  Refresh Live AI Trend Briefing",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TrendingScamCard(
    scam: TrendingScam,
    expanded: Boolean,
    isCopied: Boolean,
    onToggleExpand: () -> Unit,
    onCopySample: () -> Unit,
    onOpenScanner: () -> Unit
) {
    val severityColor = when (scam.severity) {
        ScamSeverity.CRITICAL -> DangerRed
        ScamSeverity.HIGH -> WarnAmber
        ScamSeverity.ELEVATED -> AccentBlue
    }

    val scannerButtonLabel = when (scam.relatedScanner) {
        RelatedScanner.MESSAGE -> "Open Message Detector →"
        RelatedScanner.URL -> "Open URL Scanner →"
        RelatedScanner.JOB -> "Open Fake Job Detector →"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = severityColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = scam.severity.label,
                        color = severityColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = Color(0xFFEAF0FF),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = scam.surgeBadge,
                        color = Navy,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = if (expanded) "▲" else "▼",
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = scam.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Navy
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Channel: ${scam.targetChannel} • ${scam.category.label}",
                fontSize = 12.sp,
                color = AccentBlue,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = scam.summary,
                fontSize = 13.sp,
                color = Color(0xFF475569)
            )

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = Color(0xFFF1F3F6))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Warning Signs",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    scam.redFlags.forEach { flag ->
                        Text(
                            text = "• $flag",
                            fontSize = 13.sp,
                            color = Color(0xFF475569),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "How to Stay Safe",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Navy
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    scam.howToVerify.forEach { step ->
                        Text(
                            text = "✓ $step",
                            fontSize = 13.sp,
                            color = SafeGreen,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = Background,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Example Bait Pattern",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Muted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = scam.sampleExample,
                                fontSize = 12.sp,
                                color = Navy
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCopySample,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isCopied) "✓ Copied" else "Copy Sample",
                                color = if (isCopied) SafeGreen else Navy,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onOpenScanner,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy)
                        ) {
                            Text(
                                text = scannerButtonLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTrendingSearchState(onReset: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🔍", fontSize = 36.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No matching scam alerts",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Navy
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Try a different keyword or reset the category filter.",
                color = Muted,
                fontSize = 13.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(onClick = onReset) {
                Text("Reset Filters", color = Navy)
            }
        }
    }
}
