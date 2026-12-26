package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppLanguage
import com.example.data.ConfirmationEntity
import com.example.data.HazardReportEntity
import com.example.data.KarachiGeo
import com.example.data.ReportStatus
import com.example.data.StatusHistoryEntity
import com.example.i18n.AppStrings
import com.example.ui.components.KarachiInteractiveMap
import com.example.ui.components.SeverityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatRelativeDate
import com.example.ui.components.statusColor
import com.example.ui.theme.CriticalRed
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueDetailScreen(
    strings: AppStrings,
    language: AppLanguage,
    report: HazardReportEntity?,
    history: List<StatusHistoryEntity>,
    confirmations: List<ConfirmationEntity>,
    currentUserId: String,
    approximateLocation: Boolean,
    onToggleConfirm: () -> Unit,
    onToggleFollow: () -> Unit,
    onFlagReport: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var showFlagDialog by remember { mutableStateOf(false) }
    var flagReason by remember { mutableStateOf("") }

    val hasConfirmed = confirmations.any { it.userId == currentUserId && it.type == "CONFIRM" }
    val hasFollowed = confirmations.any { it.userId == currentUserId && it.type == "FOLLOW" }
    val hasFlagged = confirmations.any { it.userId == currentUserId && it.type == "FLAG" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(report?.reportId ?: strings.issueDetailTitle, style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = strings.btnBack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        if (report == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Report not found", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Core info card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(report.status, language)
                            SeverityBadge(report.severity, language)
                        }
                        Text(report.title, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${report.category.label(language)} · ${report.neighborhood.label(language)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryBlue
                        )
                        Text(report.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${strings.submittedByLabel}: ${report.submittedByName} · ${formatRelativeDate(report.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                                Text(
                                    text = "${report.address} (${KarachiGeo.formatLocation(report.latitude, report.longitude, approximateLocation)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (report.assignedTeam.isNotBlank()) {
                                    Text(
                                        text = "Assigned: ${report.assignedTeam}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = PrimaryBlue
                                    )
                                }
                                if (report.duplicateOfReportId.isNotBlank()) {
                                    Text(
                                        text = "Linked duplicate of: ${report.duplicateOfReportId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarningAmber
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Photos
            if (report.photoUris.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(report.photoUris) { uriStr ->
                            AsyncImage(
                                model = Uri.parse(uriStr),
                                contentDescription = "Hazard photo evidence",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            }

            // Community verification actions
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.communityLabel, style = MaterialTheme.typography.titleSmall)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onToggleConfirm,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (hasConfirmed) SuccessGreen else PrimaryBlue
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("confirm_issue_button")
                            ) {
                                Icon(
                                    if (hasConfirmed) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("${if (hasConfirmed) strings.btnConfirmed else strings.btnConfirmIssue} (${report.confirmCount})", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onToggleFollow,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("follow_issue_button")
                            ) {
                                Icon(
                                    if (hasFollowed) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("${report.followerCount}", maxLines = 1)
                            }
                        }
                        OutlinedButton(
                            onClick = { showFlagDialog = true },
                            enabled = !hasFlagged,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (hasFlagged) MaterialTheme.colorScheme.outline else CriticalRed.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CriticalRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (hasFlagged) "Flagged for Review (${report.flagCount})" else "${strings.btnFlagInfo} (${report.flagCount})")
                        }
                    }
                }
            }

            // Mini Map Location
            item {
                KarachiInteractiveMap(
                    reports = listOf(report),
                    language = language,
                    darkStyle = MaterialTheme.colorScheme.background == DeepNavy,
                    selectedReportId = report.reportId,
                    focusNeighborhood = report.neighborhood,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            // Resolution Evidence (only shown when present)
            if (report.resolutionNote.isNotBlank() || report.resolutionEvidenceUri.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SuccessGreen.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                Text(strings.resolutionEvidenceTitle, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            if (report.resolutionNote.isNotBlank()) {
                                Text(report.resolutionNote, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (report.resolutionEvidenceUri.isNotBlank()) {
                                AsyncImage(
                                    model = Uri.parse(report.resolutionEvidenceUri),
                                    contentDescription = "Resolution evidence photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }
                }
            }

            // Transparent status timeline
            item {
                Text(strings.statusTimelineLabel, style = MaterialTheme.typography.titleMedium)
            }
            items(history, key = { it.id }) { entry ->
                val st = ReportStatus.fromId(entry.newStatusId)
                val dotColor = statusColor(st)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(st.label(language), style = MaterialTheme.typography.titleSmall, color = dotColor)
                                Text(formatRelativeDate(entry.timestamp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(entry.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("${entry.changedByName} (${entry.changedByRole})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    if (showFlagDialog) {
        AlertDialog(
            onDismissRequest = { showFlagDialog = false },
            title = { Text(strings.flagDialogTitle) },
            text = {
                OutlinedTextField(
                    value = flagReason,
                    onValueChange = { flagReason = it },
                    label = { Text(strings.flagDialogHint) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onFlagReport(flagReason)
                        flagReason = ""
                        showFlagDialog = false
                    }
                ) { Text(strings.btnConfirm, color = CriticalRed) }
            },
            dismissButton = {
                TextButton(onClick = { showFlagDialog = false }) { Text(strings.btnCancel) }
            }
        )
    }
}
