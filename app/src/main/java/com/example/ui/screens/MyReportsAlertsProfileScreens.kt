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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.HazardReportEntity
import com.example.data.NotificationEntity
import com.example.data.ReportStatus
import com.example.data.UserProfileEntity
import com.example.data.UserRole
import com.example.i18n.AppStrings
import com.example.ui.InfoPageType
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ReportSummaryCard
import com.example.ui.components.formatRelativeDate
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.WarningAmber

@Composable
fun MyReportsScreen(
    strings: AppStrings,
    language: AppLanguage,
    reports: List<HazardReportEntity>,
    onReportClick: (String) -> Unit,
    onCreateReport: () -> Unit
) {
    var selectedStatus by remember { mutableStateOf<ReportStatus?>(null) }
    val filtered = remember(reports, selectedStatus) {
        if (selectedStatus == null) reports else reports.filter { it.status == selectedStatus }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.navReports, style = MaterialTheme.typography.headlineMedium)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedStatus == null,
                        onClick = { selectedStatus = null },
                        label = { Text("${strings.filterAll} (${reports.size})") }
                    )
                }
                items(ReportStatus.entries) { st ->
                    val count = reports.count { it.status == st }
                    FilterChip(
                        selected = selectedStatus == st,
                        onClick = { selectedStatus = if (selectedStatus == st) null else st },
                        label = { Text("${st.label(language)} ($count)") }
                    )
                }
            }
        }
        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyReportsTitle,
                    body = strings.emptyReportsBody,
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

@Composable
fun NotificationsScreen(
    strings: AppStrings,
    language: AppLanguage,
    notifications: List<NotificationEntity>,
    onNotificationClick: (NotificationEntity) -> Unit,
    onMarkAllRead: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.navAlerts, style = MaterialTheme.typography.headlineMedium)
                if (notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead) {
                        Icon(Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.markAllRead)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = strings.emptyAlertsTitle,
                    body = strings.emptyAlertsBody,
                    showIllustration = false
                )
            }
        } else {
            items(notifications, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNotificationClick(item) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (item.isRead) MaterialTheme.colorScheme.surface else PrimaryBlue.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, if (item.isRead) MaterialTheme.colorScheme.outline else PrimaryBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.NotificationsNone, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = if (language == AppLanguage.UR) item.titleUr else item.titleEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(formatRelativeDate(item.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = if (language == AppLanguage.UR) item.messageUr else item.messageEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    strings: AppStrings,
    prefs: AppPreferences,
    user: UserProfileEntity?,
    onToggleLanguage: () -> Unit,
    onSetCitizenDarkMode: (Boolean) -> Unit,
    onSetPrivacyApprox: (Boolean) -> Unit,
    onSwitchWorkspaceRole: (UserRole) -> Unit,
    onOpenAdminConsole: () -> Unit,
    onOpenLanding: () -> Unit,
    onOpenInfoPage: (InfoPageType) -> Unit,
    onRegister: (String, String, String, UserRole, () -> Unit) -> Unit,
    onLogin: (String, String, () -> Unit) -> Unit,
    onSignOutToGuest: () -> Unit
) {
    var showAuthDialog by remember { mutableStateOf(false) }
    var isRegisterMode by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.navProfile, style = MaterialTheme.typography.headlineMedium)
        }

        // User identity card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user?.name ?: "Karachi Resident", style = MaterialTheme.typography.titleMedium)
                            Text(user?.email ?: "resident@local.device", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "Role: ${user?.role ?: UserRole.CITIZEN.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryBlue
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { isRegisterMode = true; showAuthDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("open_auth_button")
                        ) {
                            Text(strings.btnCreateAccount, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { isRegisterMode = false; showAuthDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(strings.btnSignIn, maxLines = 1)
                        }
                    }
                    if (user != null && user.id != "local_citizen") {
                        TextButton(onClick = onSignOutToGuest, modifier = Modifier.align(Alignment.End)) {
                            Text(strings.btnSignOut)
                        }
                    }
                }
            }
        }

        // Local preview honesty banner
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarningAmber.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                    Text(strings.localModeNotice, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Settings group
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleLanguage)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Language, contentDescription = null, tint = PrimaryBlue)
                            Text(strings.settingsLanguage, style = MaterialTheme.typography.bodyLarge)
                        }
                        Text(if (prefs.language == AppLanguage.UR) "اردو (RTL)" else "English (LTR)", color = PrimaryBlue, style = MaterialTheme.typography.labelLarge)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.DarkMode, contentDescription = null, tint = PrimaryBlue)
                            Text(strings.settingsCitizenDark, style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(checked = prefs.citizenDarkMode, onCheckedChange = onSetCitizenDarkMode)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Outlined.LocationOff, contentDescription = null, tint = PrimaryBlue)
                            Text(strings.settingsPrivacyApprox, style = MaterialTheme.typography.bodyLarge)
                        }
                        Switch(checked = prefs.privacyApproximateLocation, onCheckedChange = onSetPrivacyApprox)
                    }
                }
            }
        }

        // Workspace Role Switcher + Admin Console
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.settingsWorkspaceRole, style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserRole.entries.forEach { role ->
                            FilterChip(
                                selected = user?.role == role.name,
                                onClick = { onSwitchWorkspaceRole(role) },
                                label = { Text(role.name) }
                            )
                        }
                    }
                    Button(
                        onClick = onOpenAdminConsole,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_admin_console_button")
                    ) {
                        Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.openAdminConsole)
                    }
                }
            }
        }

        // Public pages shortcuts
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    ProfileLinkRow(strings.brandName + " Landing Page", Icons.Outlined.Home, onOpenLanding)
                    ProfileLinkRow(strings.pageAbout, Icons.Outlined.Info) { onOpenInfoPage(InfoPageType.ABOUT) }
                    ProfileLinkRow(strings.pageSafetyInfo, Icons.Outlined.Security) { onOpenInfoPage(InfoPageType.SAFETY) }
                    ProfileLinkRow(strings.pagePrivacyTerms, Icons.Outlined.PrivacyTip) { onOpenInfoPage(InfoPageType.PRIVACY_SCOPE) }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAuthDialog) {
        LocalAuthDialog(
            strings = strings,
            isRegister = isRegisterMode,
            onToggleMode = { isRegisterMode = !isRegisterMode },
            onDismiss = { showAuthDialog = false },
            onRegister = { name, email, pass, role ->
                onRegister(name, email, pass, role) { showAuthDialog = false }
            },
            onLogin = { email, pass ->
                onLogin(email, pass) { showAuthDialog = false }
            }
        )
    }
}

@Composable
private fun ProfileLinkRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LocalAuthDialog(
    strings: AppStrings,
    isRegister: Boolean,
    onToggleMode: () -> Unit,
    onDismiss: () -> Unit,
    onRegister: (String, String, String, UserRole) -> Unit,
    onLogin: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.CITIZEN) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isRegister) strings.authRegisterTitle else strings.authSignInTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isRegister) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text(strings.authNameLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text(strings.authEmailLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(strings.authPasswordLabel) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isRegister) {
                    Text(strings.authRoleLabel, style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UserRole.entries.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { selectedRole = role },
                                label = { Text(role.name) }
                            )
                        }
                    }
                }
                TextButton(onClick = onToggleMode) {
                    Text(if (isRegister) "Already have an account? Sign In" else "Need an account? Register")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isRegister) onRegister(name, email, password, selectedRole)
                    else onLogin(email, password)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text(if (isRegister) strings.btnCreateAccount else strings.btnSignIn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.btnCancel) }
        }
    )
}
