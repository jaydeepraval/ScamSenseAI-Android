package com.app.scamsenseai.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.scamsenseai.domain.model.ScanHistory
import com.app.scamsenseai.domain.usecase.history.HistoryRiskFilter
import com.app.scamsenseai.domain.usecase.history.HistoryScanFilterSort
import com.app.scamsenseai.domain.usecase.history.HistorySortOption
import com.app.scamsenseai.domain.usecase.history.HistoryTypeFilter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF14213D)
private val AccentBlue = Color(0xFF0066FF)
private val Muted = Color(0xFF64748B)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val sampleScans = remember {
        listOf(
            ScanHistory(
                id = 101,
                scanType = "LINK CHECK",
                scannedContent = "Who is the OLDEST Fortnite Pro?! 👴 @G FUEL Energy #fortnite #fortniteclips #fortnitenews #gfuelpartner #gaming",
                riskScore = 85,
                riskLevel = "SUSPICIOUS",
                analysisSummary = "Who is the OLDEST Fortnite Pro?! 👴 @G FUEL Energy @fortniteclips ...",
                scannedAt = System.currentTimeMillis() - 3600000 * 4
            ),
            ScanHistory(
                id = 102,
                scanType = "FILE CHECK",
                scannedContent = "The identified risk is benign for this content. It appears to be a movie trailer or promotional clip featuring recognizable actors.",
                riskScore = 10,
                riskLevel = "SAFE",
                analysisSummary = "The identified risk is benign for this content. It appears to be a movie trailer...",
                scannedAt = System.currentTimeMillis() - 3600000 * 24
            )
        )
    }

    val isUsingRealScans = uiState.scans.isNotEmpty()
    val filteredScans = remember(
        uiState.scans,
        uiState.filteredScans,
        uiState.searchQuery,
        uiState.typeFilter,
        uiState.riskFilter,
        uiState.sortOption
    ) {
        if (uiState.scans.isEmpty()) {
            HistoryScanFilterSort.apply(
                scans = sampleScans,
                searchQuery = uiState.searchQuery,
                typeFilter = uiState.typeFilter,
                riskFilter = uiState.riskFilter,
                sortOption = uiState.sortOption
            )
        } else {
            uiState.filteredScans
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F7FB),
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: "Check history"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Check history",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.scans.isNotEmpty()) {
                    TextButton(onClick = viewModel::onShowDeleteAllDialog) {
                        Text(text = "Clear All", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // Search Bar with Filter and Sort buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    placeholder = { Text("Search checks", color = Color(0xFF94A3B8)) },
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
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    singleLine = true
                )

                // Filter Button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (uiState.hasActiveFilters) Color(0xFFE0EAFE) else Color.White,
                    modifier = Modifier.size(56.dp)
                ) {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "Filter",
                            tint = if (uiState.hasActiveFilters) AccentBlue else Navy
                        )
                    }
                }

                // Sort Button + Dropdown Menu
                Box {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (uiState.hasCustomSort) Color(0xFFE0EAFE) else Color.White,
                        modifier = Modifier.size(56.dp)
                    ) {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Sort",
                                tint = if (uiState.hasCustomSort) AccentBlue else Navy
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        containerColor = Color.White
                    ) {
                        HistorySortOption.entries.forEach { option ->
                            val selected = uiState.sortOption == option
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        color = if (selected) AccentBlue else Navy,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                trailingIcon = {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = AccentBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.onSortOptionSelected(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Active Filter / Sort Pills
            if (uiState.hasActiveFilters || uiState.hasCustomSort) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState.typeFilter != HistoryTypeFilter.ALL) {
                        ActiveFilterChip(
                            label = "Type: ${uiState.typeFilter.label}",
                            onClear = { viewModel.onTypeFilterSelected(HistoryTypeFilter.ALL) }
                        )
                    }
                    if (uiState.riskFilter != HistoryRiskFilter.ALL) {
                        ActiveFilterChip(
                            label = "Risk: ${uiState.riskFilter.label}",
                            onClear = { viewModel.onRiskFilterSelected(HistoryRiskFilter.ALL) }
                        )
                    }
                    if (uiState.hasCustomSort) {
                        ActiveFilterChip(
                            label = "Sort: ${uiState.sortOption.label}",
                            onClear = { viewModel.onSortOptionSelected(HistorySortOption.NEWEST_FIRST) }
                        )
                    }

                    TextButton(
                        onClick = viewModel::onResetFiltersAndSort,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Reset All",
                            color = AccentBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Check Failed / Error Banner Card
            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .border(
                                    width = 1.5.dp,
                                    color = Color(0xFFFF4D4D),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(
                                    color = Color(0xFFFFEEEE),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = "Error",
                                tint = Color(0xFFFF4D4D)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Action failed",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Navy
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = uiState.errorMessage ?: "See what went wrong",
                                fontSize = 13.sp,
                                color = Muted
                            )
                        }

                        Button(
                            onClick = viewModel::dismissError,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AccentBlue
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Dismiss",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // List of Scans
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                filteredScans.isEmpty() -> {
                    EmptyHistoryState(
                        hasFiltersOrSearch = uiState.hasActiveFilters || uiState.searchQuery.isNotBlank(),
                        onResetFilters = viewModel::onResetFiltersAndSort
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(
                            items = filteredScans,
                            key = { it.id }
                        ) { scan ->
                            ScanHistoryCard(
                                scan = scan,
                                canDelete = isUsingRealScans,
                                onDelete = { viewModel.onDeleteScan(scan.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Filter Modal Bottom Sheet
    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Scan History",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            viewModel.onTypeFilterSelected(HistoryTypeFilter.ALL)
                            viewModel.onRiskFilterSelected(HistoryRiskFilter.ALL)
                        }
                    ) {
                        Text("Reset", color = AccentBlue, fontWeight = FontWeight.SemiBold)
                    }
                }

                Text(
                    text = "Scan Type",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryTypeFilter.entries.forEach { filter ->
                        FilterOptionChip(
                            label = filter.label,
                            selected = uiState.typeFilter == filter,
                            onClick = { viewModel.onTypeFilterSelected(filter) }
                        )
                    }
                }

                Text(
                    text = "Risk Level",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Muted
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryRiskFilter.entries.forEach { risk ->
                        FilterOptionChip(
                            label = risk.label,
                            selected = uiState.riskFilter == risk,
                            onClick = { viewModel.onRiskFilterSelected(risk) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) {
                    Text(
                        text = "Show ${filteredScans.size} Result(s)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }

    if (uiState.showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDeleteAllDialog,
            title = { Text("Clear Scan History?") },
            text = { Text("Are you sure you want to delete all scan records? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = viewModel::onDeleteAllScans) {
                    Text("Delete All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDeleteAllDialog) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun FilterOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Navy else Color(0xFFF1F5F9),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Navy,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun ActiveFilterChip(
    label: String,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFE0EAFE),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClear)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                color = Navy,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                imageVector = Icons.Filled.Clear,
                contentDescription = "Remove filter",
                tint = AccentBlue,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun ScanHistoryCard(
    scan: ScanHistory,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val riskColor = when (scan.riskLevel.uppercase()) {
        "SAFE" -> Color(0xFF168653)
        "SUSPICIOUS" -> Color(0xFFDA8A00)
        "HIGH_RISK", "HIGH RISK" -> Color(0xFFD93636)
        else -> AccentBlue
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFEAF0FF)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = scan.scanType.uppercase(),
                            color = AccentBlue,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    shape = CircleShape,
                    color = riskColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = scan.riskLevel.replace("_", " "),
                        color = riskColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = scan.scannedContent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Navy,
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = Color(0xFFF1F3F6))

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Checked on ${formatScanDate(scan.scannedAt)}",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.weight(1f)
                )

                if (canDelete) {
                    TextButton(onClick = onDelete) {
                        Text(
                            text = "Delete",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryState(
    hasFiltersOrSearch: Boolean,
    onResetFilters: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🛡️",
                fontSize = 42.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (hasFiltersOrSearch) "No matching checks" else "No additional checks",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Navy
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (hasFiltersOrSearch) {
                    "Try clearing your search or filter selections."
                } else {
                    "Your scan history will appear here."
                },
                color = Color(0xFF94A3B8),
                fontSize = 13.sp
            )
            if (hasFiltersOrSearch) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = onResetFilters) {
                    Text("Reset Filters", color = Navy)
                }
            }
        }
    }
}

private fun formatScanDate(timestamp: Long): String {
    return SimpleDateFormat(
        "d MMM, h:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
}
