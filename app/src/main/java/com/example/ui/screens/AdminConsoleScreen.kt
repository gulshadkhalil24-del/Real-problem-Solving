package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AssignmentInd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AnalyticsSnapshot
import com.example.data.AppLanguage
import com.example.data.AuditLogEntity
import com.example.data.HazardCategory
import com.example.data.HazardReportEntity
import com.example.data.HazardSeverity
import com.example.data.ReportStatus
import com.example.data.UserProfileEntity
import com.example.data.UserRole
import com.example.i18n.AppStrings
import com.example.ui.AdminTab
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KarachiInteractiveMap
import com.example.ui.components.ReportSummaryCard
import com.example.ui.components.StatMetricCard
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.severityColor
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminConsoleScreen(
    strings: AppStrings,
    language: AppLanguage,
    adminTab: AdminTab,
    adminLightMode: Boolean,
    analytics: AnalyticsSnapshot,
    reports: List<HazardReportEntity>,
    users: List<UserProfileEntity>,
    enabledCategories: Set<String>,
    auditLogs: List<AuditLogEntity>,
    onSelectTab: (AdminTab) -> Unit,
    onToggleAdminLightMode: (Boolean) -> Unit,
    onReportClick: (String) -> Unit,
    onTransitionStatus: (
        reportId: String,
        newStatus: ReportStatus,
        reason: String,
        assignedTeam: String?,
        duplicateOf: String?,
        resolutionNote: String?,
        resolutionEvidenceUri: String?
    ) -> Unit,
    onToggleCategory: (HazardCategory, Boolean) -> Unit,
    onUpdateUserRole: (String, UserRole) -> Unit,
    onToggleUserSuspended: (String, Boolean) -> Unit,
    onReturnToCitizen: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("RaastaSafe Console", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (language == AppLanguage.UR) "ماڈریٹر اور ایڈمن پینل" else "Moderation · Analytics · Operations",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onReturnToCitizen) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = strings.returnToCitizen)
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleAdminLightMode(!adminLightMode) }) {
                        Icon(Icons.Outlined.LightMode, contentDescription = strings.settingsAdminLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = adminTab == AdminTab.OVERVIEW,
                    onClick = { onSelectTab(AdminTab.OVERVIEW) },
                    icon = { Icon(Icons.Outlined.Dashboard, contentDescription = strings.adminOverview) },
                    label = { Text(strings.adminOverview, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = adminTab == AdminTab.QUEUE,
                    onClick = { onSelectTab(AdminTab.QUEUE) },
                    icon = { Icon(Icons.Outlined.FactCheck, contentDescription = strings.adminQueue) },
                    label = { Text(strings.adminQueue, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = adminTab == AdminTab.MANAGE,
                    onClick = { onSelectTab(AdminTab.MANAGE) },
                    icon = { Icon(Icons.Outlined.People, contentDescription = strings.adminManage) },
                    label = { Text(strings.adminManage, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = adminTab == AdminTab.AUDIT,
                    onClick = { onSelectTab(AdminTab.AUDIT) },
                    icon = { Icon(Icons.Outlined.History, contentDescription = strings.adminAudit) },
                    label = { Text(strings.adminAudit, maxLines = 1) }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (adminTab) {
                AdminTab.OVERVIEW -> AdminOverviewPane(
                    strings = strings,
                    language = language,
                    darkMap = !adminLightMode,
                    analytics = analytics,
                    reports = reports,
                    onReportClick = onReportClick
                )
                AdminTab.QUEUE -> AdminQueuePane(
                    strings = strings,
                    language = language,
                    reports = reports,
                    onReportClick = onReportClick,
                    onTransitionStatus = onTransitionStatus
                )
                AdminTab.MANAGE -> AdminManagePane(
                    strings = strings,
                    language = language,
                    users = users,
                    enabledCategories = enabledCategories,
                    onToggleCategory = onToggleCategory,
                    onUpdateUserRole = onUpdateUserRole,
                    onToggleUserSuspended = onToggleUserSuspended
                )
                AdminTab.AUDIT -> AdminAuditPane(
                    strings = strings,
                    auditLogs = auditLogs,
                    onReturnToCitizen = onReturnToCitizen
                )
            }
        }
    }
}

@Composable
private fun AdminOverviewPane(
    strings: AppStrings,
    language: AppLanguage,
    darkMap: Boolean,
    analytics: AnalyticsSnapshot,
    reports: List<HazardReportEntity>,
    onReportClick: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard(strings.statTotal, analytics.totalReports.toString(), PrimaryBlue, Modifier.weight(1f))
                StatMetricCard(strings.statPending, analytics.pendingReports.toString(), WarningAmber, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard(strings.statVerified, analytics.verifiedReports.toString(), PrimaryBlue, Modifier.weight(1f))
                StatMetricCard(strings.statCritical, analytics.criticalReports.toString(), CriticalRed, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard(strings.statInProgress, analytics.inProgressReports.toString(), WarningAmber, Modifier.weight(1f))
                StatMetricCard(strings.statResolved, analytics.resolvedReports.toString(), SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatMetricCard(strings.statVerifyRate, "${analytics.verificationRatePercent}%", PrimaryBlue, Modifier.weight(1f))
                StatMetricCard(strings.statResolveRate, "${analytics.resolutionRatePercent}%", SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val avgVer = analytics.avgVerificationHours?.let { "%.1fh".format(it) } ?: "—"
                val avgRes = analytics.avgResolutionHours?.let { "%.1fh".format(it) } ?: "—"
                StatMetricCard(strings.statAvgVerifyTime, avgVer, PrimaryBlue, Modifier.weight(1f))
                StatMetricCard(strings.statAvgResolveTime, avgRes, SuccessGreen, Modifier.weight(1f))
            }
        }

        // Map widget
        item {
            KarachiInteractiveMap(
                reports = reports,
                language = language,
                darkStyle = darkMap,
                onReportClick = { onReportClick(it.reportId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }

        if (analytics.totalReports == 0) {
            item {
                EmptyStatePanel(
                    title = strings.emptyAnalyticsTitle,
                    body = strings.emptyAnalyticsBody,
                    showIllustration = false
                )
            }
        } else {
            // Distribution charts built purely from Room DB counts
            item {
                DistributionChartCard(
                    title = if (language == AppLanguage.UR) "قسم کے لحاظ سے رپورٹس" else "Reports by Category",
                    items = analytics.byCategory.entries
                        .filter { it.value > 0 }
                        .sortedByDescending { it.value }
                        .map { Triple(it.key.label(language), it.value, PrimaryBlue) },
                    total = analytics.totalReports
                )
            }
            item {
                DistributionChartCard(
                    title = if (language == AppLanguage.UR) "علاقے کے لحاظ سے رپورٹس" else "Reports by Neighborhood",
                    items = analytics.byNeighborhood.entries
                        .filter { it.value > 0 }
                        .sortedByDescending { it.value }
                        .map { Triple(it.key.label(language), it.value, SuccessGreen) },
                    total = analytics.totalReports
                )
            }
            item {
                DistributionChartCard(
                    title = if (language == AppLanguage.UR) "شدت کی تقسیم" else "Severity Distribution",
                    items = HazardSeverity.entries.map { s ->
                        Triple(s.label(language), analytics.bySeverity[s] ?: 0, severityColor(s))
                    }.filter { it.second > 0 },
                    total = analytics.totalReports
                )
            }
        }
    }
}

@Composable
private fun DistributionChartCard(
    title: String,
    items: List<Triple<String, Int, Color>>,
    total: Int
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            items.forEach { (label, count, color) ->
                val frac = if (total > 0) count.toFloat() / total.toFloat() else 0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, style = MaterialTheme.typography.bodySmall)
                        Text("$count (${(frac * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall, color = color)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac.coerceAtLeast(0.03f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminQueuePane(
    strings: AppStrings,
    language: AppLanguage,
    reports: List<HazardReportEntity>,
    onReportClick: (String) -> Unit,
    onTransitionStatus: (
        String, ReportStatus, String, String?, String?, String?, String?
    ) -> Unit
) {
    var filterStatus by remember { mutableStateOf<ReportStatus?>(null) }
    var flaggedOnly by remember { mutableStateOf(false) }

    var actionTarget by remember { mutableStateOf<Pair<HazardReportEntity, ReportStatus>?>(null) }
    var reasonInput by remember { mutableStateOf("") }
    var teamInput by remember { mutableStateOf("") }
    var dupIdInput by remember { mutableStateOf("") }
    var resolutionEvidenceUri by remember { mutableStateOf<String?>(null) }

    val evidencePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        resolutionEvidenceUri = uri?.toString()
    }

    val filtered = remember(reports, filterStatus, flaggedOnly) {
        reports.filter { r ->
            val stOk = filterStatus == null || r.status == filterStatus
            val flOk = !flaggedOnly || r.flagCount > 0
            stOk && flOk
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterStatus == null && !flaggedOnly,
                        onClick = { filterStatus = null; flaggedOnly = false },
                        label = { Text("${strings.filterAll} (${reports.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = flaggedOnly,
                        onClick = { flaggedOnly = !flaggedOnly },
                        label = { Text("Flagged (${reports.count { it.flagCount > 0 }})") }
                    )
                }
                items(ReportStatus.entries) { st ->
                    FilterChip(
                        selected = filterStatus == st,
                        onClick = { filterStatus = if (filterStatus == st) null else st },
                        label = { Text("${st.label(language)} (${reports.count { it.status == st }})") }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyQueueTitle,
                    body = strings.emptyQueueBody,
                    showIllustration = false
                )
            }
        } else {
            items(filtered, key = { it.reportId }) { report ->
                ReportSummaryCard(
                    report = report,
                    language = language,
                    onClick = { onReportClick(report.reportId) },
                    trailingContent = {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (report.status == ReportStatus.PENDING) {
                                QueueActionChip(strings.actionStartReview, PrimaryBlue) {
                                    onTransitionStatus(report.reportId, ReportStatus.UNDER_REVIEW, "Inspection started by moderator", null, null, null, null)
                                }
                            }
                            if (report.status == ReportStatus.PENDING || report.status == ReportStatus.UNDER_REVIEW) {
                                QueueActionChip(strings.actionVerify, SuccessGreen) {
                                    actionTarget = report to ReportStatus.VERIFIED
                                    reasonInput = "Evidence & location verified."
                                }
                                QueueActionChip(strings.actionReject, CriticalRed) {
                                    actionTarget = report to ReportStatus.REJECTED
                                    reasonInput = ""
                                }
                            }
                            if (report.status == ReportStatus.VERIFIED) {
                                QueueActionChip(strings.actionAssign, PrimaryBlue) {
                                    actionTarget = report to ReportStatus.ASSIGNED
                                    reasonInput = "Assigned for field inspection."
                                    teamInput = report.assignedTeam
                                }
                            }
                            if (report.status == ReportStatus.ASSIGNED) {
                                QueueActionChip(strings.actionMarkInProgress, WarningAmber) {
                                    onTransitionStatus(report.reportId, ReportStatus.IN_PROGRESS, "Work started on site", null, null, null, null)
                                }
                            }
                            if (report.status == ReportStatus.IN_PROGRESS || report.status == ReportStatus.RESOLUTION_REVIEW) {
                                QueueActionChip(strings.actionMarkResolved, SuccessGreen) {
                                    actionTarget = report to ReportStatus.RESOLVED
                                    reasonInput = ""
                                    resolutionEvidenceUri = null
                                }
                            }
                        }
                    }
                )
            }
        }
    }

    val target = actionTarget
    if (target != null) {
        val (report, nextStatus) = target
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            title = { Text("${nextStatus.label(language)} · ${report.reportId}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (nextStatus == ReportStatus.ASSIGNED) {
                        OutlinedTextField(
                            value = teamInput,
                            onValueChange = { teamInput = it },
                            label = { Text(strings.assignedTeamHint) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = reasonInput,
                        onValueChange = { reasonInput = it },
                        label = {
                            Text(if (nextStatus == ReportStatus.RESOLVED) strings.resolutionNoteHint else strings.reasonPrompt)
                        },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (nextStatus == ReportStatus.REJECTED) {
                        OutlinedTextField(
                            value = dupIdInput,
                            onValueChange = { dupIdInput = it },
                            label = { Text("Duplicate of Report ID (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (nextStatus == ReportStatus.RESOLVED) {
                        OutlinedButton(
                            onClick = {
                                evidencePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (resolutionEvidenceUri != null) "Evidence photo attached" else "Attach repair photo")
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTransitionStatus(
                            report.reportId,
                            nextStatus,
                            reasonInput,
                            if (nextStatus == ReportStatus.ASSIGNED) teamInput.ifBlank { "Civic Field Team" } else null,
                            dupIdInput.ifBlank { null },
                            if (nextStatus == ReportStatus.RESOLVED) reasonInput else null,
                            resolutionEvidenceUri
                        )
                        reasonInput = ""
                        teamInput = ""
                        dupIdInput = ""
                        resolutionEvidenceUri = null
                        actionTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (nextStatus == ReportStatus.REJECTED) CriticalRed else PrimaryBlue
                    )
                ) {
                    Text(strings.btnConfirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { actionTarget = null }) { Text(strings.btnCancel) }
            }
        )
    }
}

@Composable
private fun QueueActionChip(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminManagePane(
    strings: AppStrings,
    language: AppLanguage,
    users: List<UserProfileEntity>,
    enabledCategories: Set<String>,
    onToggleCategory: (HazardCategory, Boolean) -> Unit,
    onUpdateUserRole: (String, UserRole) -> Unit,
    onToggleUserSuspended: (String, Boolean) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 Users, 1 Categories
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = subTab == 0, onClick = { subTab = 0 }, label = { Text("${strings.usersTab} (${users.size})") })
                FilterChip(selected = subTab == 1, onClick = { subTab = 1 }, label = { Text(strings.categoriesTab) })
            }
        }
        if (subTab == 0) {
            items(users, key = { it.id }) { u ->
                val isSuspended = u.accountStatus == "SUSPENDED"
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(u.name, style = MaterialTheme.typography.titleSmall)
                                Text(u.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { onToggleUserSuspended(u.id, !isSuspended) }) {
                                Text(if (isSuspended) "Restore" else "Suspend", color = if (isSuspended) SuccessGreen else CriticalRed)
                            }
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            UserRole.entries.forEach { role ->
                                FilterChip(
                                    selected = u.role == role.name,
                                    onClick = { onUpdateUserRole(u.id, role) },
                                    label = { Text(role.name) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(HazardCategory.entries, key = { it.id }) { cat ->
                val enabled = cat.id in enabledCategories
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cat.label(language), style = MaterialTheme.typography.titleSmall)
                            Text(cat.id, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = enabled, onCheckedChange = { onToggleCategory(cat, it) })
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAuditPane(
    strings: AppStrings,
    auditLogs: List<AuditLogEntity>,
    onReturnToCitizen: () -> Unit
) {
    val checklist = listOf(
        "Gulshan-e-Iqbal pilot scope clearly labeled" to true,
        "English & Urdu RTL localization complete" to true,
        "Zero-permission Android Photo Picker enabled" to true,
        "No fake government partnership claims" to true,
        "Evidence required before Resolved status" to true,
        "Cloud backend (Firebase) enabled for multi-user sync" to false
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.RocketLaunch, contentDescription = null, tint = PrimaryBlue)
                        Text(strings.roadmapTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    checklist.forEach { (label, done) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(
                                if (done) Icons.Outlined.CheckCircle else Icons.Outlined.Close,
                                contentDescription = null,
                                tint = if (done) SuccessGreen else WarningAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(label, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(onClick = onReturnToCitizen, modifier = Modifier.fillMaxWidth().testTag("admin_return_citizen")) {
                        Text(strings.returnToCitizen)
                    }
                }
            }
        }
        item {
            Text("Audit Logs (${auditLogs.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (auditLogs.isEmpty()) {
            item {
                Text("No audit entries recorded yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            items(auditLogs, key = { it.id }) { log ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.labelLarge, color = PrimaryBlue)
                            Text(formatRelativeDate(log.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${log.targetType} · ${log.targetId}", style = MaterialTheme.typography.bodySmall)
                        Text(log.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${log.actorName} (${log.actorRole})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
