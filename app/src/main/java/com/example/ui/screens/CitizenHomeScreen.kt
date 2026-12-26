package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.HazardReportEntity
import com.example.data.HazardSeverity
import com.example.data.PilotNeighborhood
import com.example.data.ReportStatus
import com.example.data.UserProfileEntity
import com.example.i18n.AppStrings
import com.example.ui.InfoPageType
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.RaastaSafeWordmark
import com.example.ui.components.ReportSummaryCard
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryNavy
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CitizenHomeScreen(
    strings: AppStrings,
    language: AppLanguage,
    user: UserProfileEntity?,
    myReports: List<HazardReportEntity>,
    allReports: List<HazardReportEntity>,
    onToggleLanguage: () -> Unit,
    onQuickReport: () -> Unit,
    onExploreMap: () -> Unit,
    onReportClick: (String) -> Unit,
    onOpenInfoPage: (InfoPageType) -> Unit
) {
    val activeCount = myReports.count { it.status.isActive }
    val verifiedCount = myReports.count { it.status == ReportStatus.VERIFIED || it.status == ReportStatus.RESOLVED }
    val criticalAll = allReports.count { it.severity == HazardSeverity.CRITICAL && it.status.isActive }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header + Language Switch
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RaastaSafeWordmark(
                    brandName = strings.brandName,
                    cityName = strings.brandCity,
                    onDark = MaterialTheme.colorScheme.background == DeepNavy
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleLanguage)
                        .testTag("citizen_language_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.Language, contentDescription = "Switch Language", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                        Text(strings.ctaSwitchToUrdu, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Welcome & Quick Report Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(DeepNavy, SecondaryNavy)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PrimaryBlue.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = strings.localModeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFBFDBFE),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.UR) "خوش آمدید، ${user?.name ?: "شہری"}" else "Welcome, ${user?.name ?: "Resident"}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFCBD5E1)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                        Button(
                            onClick = onQuickReport,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_quick_report_button")
                        ) {
                            Icon(Icons.Outlined.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.ctaReportProblem, maxLines = 1)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onExploreMap)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Map, contentDescription = strings.ctaExploreMap, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }

        // Personal Real-DB Summary Stats
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(strings.sectionMyStats, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(strings.statTotal, myReports.size.toString(), PrimaryBlue, Modifier.weight(1f))
                    StatMetricCard(strings.statPending, activeCount.toString(), WarningAmber, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(strings.statVerified, verifiedCount.toString(), SuccessGreen, Modifier.weight(1f))
                    StatMetricCard(strings.statCritical, criticalAll.toString(), CriticalRed, Modifier.weight(1f))
                }
            }
        }

        // Pilot Neighborhoods strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.sectionPilotAreas, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PilotNeighborhood.entries.forEach { area ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (area.isPrimaryPilot) PrimaryBlue else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = if (area.isPrimaryPilot) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (area.isPrimaryPilot) "${area.label(language)} (Pilot)" else area.label(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent hazards
        item {
            Text(strings.sectionNearbyHazards, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
        }

        if (allReports.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyNearbyTitle,
                    body = strings.emptyNearbyBody,
                    ctaLabel = strings.ctaReportProblem,
                    onCtaClick = onQuickReport
                )
            }
        } else {
            items(allReports.take(5), key = { it.reportId }) { report ->
                ReportSummaryCard(
                    report = report,
                    language = language,
                    onClick = { onReportClick(report.reportId) }
                )
            }
        }

        // Civic Resource shortcuts
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.sectionResources, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickResourceChip(strings.pageAbout, Icons.Outlined.Info, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.ABOUT) }
                    QuickResourceChip(strings.pageSafetyInfo, Icons.Outlined.Security, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.SAFETY) }
                    QuickResourceChip(strings.pagePrivacyTerms, Icons.Outlined.PrivacyTip, Modifier.weight(1f)) { onOpenInfoPage(InfoPageType.PRIVACY_SCOPE) }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickResourceChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}
