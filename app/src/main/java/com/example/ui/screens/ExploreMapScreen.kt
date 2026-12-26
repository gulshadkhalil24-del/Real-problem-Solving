package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HazardCategory
import com.example.data.HazardReportEntity
import com.example.data.HazardSeverity
import com.example.data.KarachiGeo
import com.example.data.ReportStatus
import com.example.i18n.AppStrings
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KarachiInteractiveMap
import com.example.ui.components.ReportSummaryCard
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue

@Composable
fun ExploreMapScreen(
    strings: AppStrings,
    language: AppLanguage,
    reports: List<HazardReportEntity>,
    approximateLocation: Boolean,
    onReportClick: (String) -> Unit,
    onCreateReport: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<HazardCategory?>(null) }
    var selectedSeverity by remember { mutableStateOf<HazardSeverity?>(null) }
    var verifiedOnly by remember { mutableStateOf(false) }
    var unresolvedOnly by remember { mutableStateOf(false) }
    var focusedReport by remember { mutableStateOf<HazardReportEntity?>(null) }

    val filtered = remember(reports, searchQuery, selectedCategory, selectedSeverity, verifiedOnly, unresolvedOnly) {
        reports.filter { r ->
            val matchesQuery = searchQuery.isBlank() ||
                r.neighborhood.labelEn.contains(searchQuery, ignoreCase = true) ||
                r.neighborhood.labelUr.contains(searchQuery, ignoreCase = true) ||
                r.address.contains(searchQuery, ignoreCase = true) ||
                r.title.contains(searchQuery, ignoreCase = true) ||
                r.reportId.contains(searchQuery, ignoreCase = true)
            val matchesCat = selectedCategory == null || r.category == selectedCategory
            val matchesSev = selectedSeverity == null || r.severity == selectedSeverity
            val matchesVer = !verifiedOnly || r.status in setOf(
                ReportStatus.VERIFIED, ReportStatus.ASSIGNED, ReportStatus.IN_PROGRESS, ReportStatus.RESOLUTION_REVIEW, ReportStatus.RESOLVED
            )
            val matchesUnres = !unresolvedOnly || r.status.isActive
            matchesQuery && matchesCat && matchesSev && matchesVer && matchesUnres
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(strings.ctaExploreMap, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        text = "${filtered.size} / ${reports.size} · ${if (approximateLocation) strings.approxLocationTag else strings.exactLocationTag}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onCreateReport,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("map_report_fab")
                ) {
                    Icon(Icons.Outlined.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.stepConfirm.takeIf { false } ?: if (language == AppLanguage.UR) "نیا" else "Report")
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchAreaHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_search_input")
            )
        }

        // Quick filter row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = verifiedOnly,
                        onClick = { verifiedOnly = !verifiedOnly },
                        label = { Text(strings.filterVerifiedOnly) }
                    )
                }
                item {
                    FilterChip(
                        selected = unresolvedOnly,
                        onClick = { unresolvedOnly = !unresolvedOnly },
                        label = { Text(strings.filterUnresolvedOnly) }
                    )
                }
                items(HazardSeverity.entries) { sev ->
                    FilterChip(
                        selected = selectedSeverity == sev,
                        onClick = { selectedSeverity = if (selectedSeverity == sev) null else sev },
                        label = { Text(sev.label(language)) }
                    )
                }
            }
        }

        // Category chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(strings.filterAll) }
                    )
                }
                items(HazardCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label(language), maxLines = 1) }
                    )
                }
            }
        }

        // Interactive Karachi Map
        item {
            KarachiInteractiveMap(
                reports = filtered,
                language = language,
                darkStyle = MaterialTheme.colorScheme.background == DeepNavy,
                selectedReportId = focusedReport?.reportId,
                onReportClick = { focusedReport = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            )
        }

        // Focused marker popup card
        val popup = focusedReport
        if (popup != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, PrimaryBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onReportClick(popup.reportId) }
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(popup.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            IconButton(onClick = { focusedReport = null }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Dismiss")
                            }
                        }
                        Text(
                            text = "${popup.neighborhood.label(language)} · ${KarachiGeo.formatLocation(popup.latitude, popup.longitude, approximateLocation)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { onReportClick(popup.reportId) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(strings.issueDetailTitle)
                        }
                    }
                }
            }
        }

        // Matching list
        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyNearbyTitle,
                    body = strings.emptyNearbyBody,
                    ctaLabel = strings.ctaReportProblem,
                    onCtaClick = onCreateReport
                )
            }
        } else {
            items(filtered, key = { it.reportId }) { report ->
                ReportSummaryCard(
                    report = report,
                    language = language,
                    onClick = { onReportClick(report.reportId) }
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
