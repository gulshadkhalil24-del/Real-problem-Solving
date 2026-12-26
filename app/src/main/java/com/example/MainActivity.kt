package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.PreferencesManager
import com.example.data.RaastaSafeRepository
import com.example.i18n.stringsFor
import com.example.ui.AppMode
import com.example.ui.CitizenTab
import com.example.ui.RaastaSafeViewModel
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.CitizenHomeScreen
import com.example.ui.screens.ExploreMapScreen
import com.example.ui.screens.InfoPageScreen
import com.example.ui.screens.IssueDetailScreen
import com.example.ui.screens.LandingScreen
import com.example.ui.screens.MyReportsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ReportWizardScreen
import com.example.ui.theme.RaastaSafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repo = RaastaSafeRepository(db)
        val prefs = PreferencesManager(applicationContext)

        setContent {
            val viewModel: RaastaSafeViewModel = viewModel(
                factory = RaastaSafeViewModel.Factory(repo, prefs)
            )
            RaastaSafeAppRoot(viewModel)
        }
    }
}

@Composable
private fun RaastaSafeAppRoot(viewModel: RaastaSafeViewModel) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val appMode by viewModel.appMode.collectAsStateWithLifecycle()
    val citizenTab by viewModel.citizenTab.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()
    val activeInfoPage by viewModel.activeInfoPage.collectAsStateWithLifecycle()
    val isReportingOpen by viewModel.isReportingOpen.collectAsStateWithLifecycle()
    val selectedReportId by viewModel.selectedReportId.collectAsStateWithLifecycle()
    val draft by viewModel.reportDraft.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allReports by viewModel.allReports.collectAsStateWithLifecycle()
    val myReports by viewModel.myReports.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val notifications by viewModel.allNotifications.collectAsStateWithLifecycle()
    val auditLogs by viewModel.allAuditLogs.collectAsStateWithLifecycle()
    val enabledCategories by viewModel.enabledCategories.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()

    val strings = stringsFor(prefs.language)
    val darkTheme = when (appMode) {
        AppMode.LANDING -> false
        AppMode.CITIZEN -> prefs.citizenDarkMode
        AppMode.ADMIN -> !prefs.adminLightMode
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            snackbarHostState.showSnackbar(toastMessage!!)
            viewModel.clearToast()
        }
    }

    RaastaSafeTheme(
        darkTheme = darkTheme,
        language = prefs.language
    ) {
        when {
            activeInfoPage != null -> {
                InfoPageScreen(
                    page = activeInfoPage!!,
                    strings = strings,
                    language = prefs.language,
                    onBack = viewModel::closeInfoPage
                )
            }

            isReportingOpen -> {
                ReportWizardScreen(
                    strings = strings,
                    language = prefs.language,
                    draft = draft,
                    enabledCategories = enabledCategories,
                    isSubmitting = isSubmitting,
                    onUpdateDraft = viewModel::updateDraft,
                    onRefreshDuplicates = viewModel::refreshDuplicatesForDraft,
                    onSubmit = viewModel::submitDraftReport,
                    onOpenSubmittedReport = { reportId ->
                        viewModel.closeReportingWizard()
                        viewModel.openReportDetails(reportId)
                    },
                    onClose = viewModel::closeReportingWizard
                )
            }

            selectedReportId != null -> {
                val reportId = selectedReportId!!
                val report by remember(reportId) { viewModel.observeReport(reportId) }
                    .collectAsStateWithLifecycle(initialValue = null)
                val history by remember(reportId) { viewModel.observeStatusHistory(reportId) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val confirmations by remember(reportId) { viewModel.observeConfirmations(reportId) }
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                IssueDetailScreen(
                    strings = strings,
                    language = prefs.language,
                    report = report,
                    history = history,
                    confirmations = confirmations,
                    currentUserId = currentUser?.id.orEmpty(),
                    approximateLocation = prefs.privacyApproximateLocation,
                    onToggleConfirm = { viewModel.toggleConfirm(reportId) },
                    onToggleFollow = { viewModel.toggleFollow(reportId) },
                    onFlagReport = { reason -> viewModel.flagReport(reportId, reason) },
                    onBack = viewModel::closeReportDetails
                )
            }

            appMode == AppMode.LANDING -> {
                LandingScreen(
                    strings = strings,
                    language = prefs.language,
                    reports = allReports,
                    onToggleLanguage = viewModel::toggleLanguage,
                    onReportClick = { viewModel.openReportingWizard() },
                    onExploreMapClick = { viewModel.enterCitizenApp(CitizenTab.MAP) },
                    onEnterAppClick = { tab -> viewModel.enterCitizenApp(tab) },
                    onOpenAdminClick = viewModel::openAdminConsole,
                    onOpenInfoPage = viewModel::openInfoPage
                )
            }

            appMode == AppMode.ADMIN -> {
                AdminConsoleScreen(
                    strings = strings,
                    language = prefs.language,
                    adminTab = adminTab,
                    adminLightMode = prefs.adminLightMode,
                    analytics = analytics,
                    reports = allReports,
                    users = allUsers,
                    enabledCategories = enabledCategories,
                    auditLogs = auditLogs,
                    onSelectTab = viewModel::setAdminTab,
                    onToggleAdminLightMode = viewModel::setAdminLightMode,
                    onReportClick = viewModel::openReportDetails,
                    onTransitionStatus = viewModel::updateReportStatus,
                    onToggleCategory = viewModel::toggleCategory,
                    onUpdateUserRole = viewModel::updateUserRole,
                    onToggleUserSuspended = viewModel::toggleUserSuspended,
                    onReturnToCitizen = { viewModel.enterCitizenApp(CitizenTab.HOME) }
                )
            }

            else -> {
                val unreadCount = notifications.count { !it.isRead }
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useRail = maxWidth >= 840.dp
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            if (!useRail) {
                                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                                    CitizenNavDestinations(
                                        strings = strings,
                                        selected = citizenTab,
                                        unreadCount = unreadCount,
                                        onSelect = viewModel::setCitizenTab
                                    ).forEach { item ->
                                        NavigationBarItem(
                                            selected = item.selected,
                                            onClick = item.onClick,
                                            icon = item.icon,
                                            label = { Text(item.label, maxLines = 1) }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (useRail) {
                                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                                    CitizenNavDestinations(
                                        strings = strings,
                                        selected = citizenTab,
                                        unreadCount = unreadCount,
                                        onSelect = viewModel::setCitizenTab
                                    ).forEach { item ->
                                        NavigationRailItem(
                                            selected = item.selected,
                                            onClick = item.onClick,
                                            icon = item.icon,
                                            label = { Text(item.label, maxLines = 1) }
                                        )
                                    }
                                }
                            }
                            when (citizenTab) {
                                CitizenTab.HOME -> CitizenHomeScreen(
                                    strings = strings,
                                    language = prefs.language,
                                    user = currentUser,
                                    myReports = myReports,
                                    allReports = allReports,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onQuickReport = { viewModel.openReportingWizard() },
                                    onExploreMap = { viewModel.setCitizenTab(CitizenTab.MAP) },
                                    onReportClick = viewModel::openReportDetails,
                                    onOpenInfoPage = viewModel::openInfoPage
                                )
                                CitizenTab.MAP -> ExploreMapScreen(
                                    strings = strings,
                                    language = prefs.language,
                                    reports = allReports,
                                    approximateLocation = prefs.privacyApproximateLocation,
                                    onReportClick = viewModel::openReportDetails,
                                    onCreateReport = { viewModel.openReportingWizard() }
                                )
                                CitizenTab.REPORTS -> MyReportsScreen(
                                    strings = strings,
                                    language = prefs.language,
                                    reports = myReports,
                                    onReportClick = viewModel::openReportDetails,
                                    onCreateReport = { viewModel.openReportingWizard() }
                                )
                                CitizenTab.ALERTS -> NotificationsScreen(
                                    strings = strings,
                                    language = prefs.language,
                                    notifications = notifications,
                                    onNotificationClick = { notif ->
                                        viewModel.markNotificationRead(notif.id)
                                        if (notif.relatedReportId.isNotBlank()) {
                                            viewModel.openReportDetails(notif.relatedReportId)
                                        }
                                    },
                                    onMarkAllRead = viewModel::markAllNotificationsRead
                                )
                                CitizenTab.PROFILE -> ProfileSettingsScreen(
                                    strings = strings,
                                    prefs = prefs,
                                    user = currentUser,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSetCitizenDarkMode = viewModel::setCitizenDarkMode,
                                    onSetPrivacyApprox = viewModel::setPrivacyApproxLocation,
                                    onSwitchWorkspaceRole = viewModel::switchWorkspaceRole,
                                    onOpenAdminConsole = viewModel::openAdminConsole,
                                    onOpenLanding = viewModel::openLanding,
                                    onOpenInfoPage = viewModel::openInfoPage,
                                    onRegister = viewModel::registerLocalAccount,
                                    onLogin = viewModel::loginLocalAccount,
                                    onSignOutToGuest = viewModel::switchToGuest
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class NavItemSpec(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit
)

private fun CitizenNavDestinations(
    strings: com.example.i18n.AppStrings,
    selected: CitizenTab,
    unreadCount: Int,
    onSelect: (CitizenTab) -> Unit
): List<NavItemSpec> = listOf(
    NavItemSpec(
        label = strings.navHome,
        selected = selected == CitizenTab.HOME,
        onClick = { onSelect(CitizenTab.HOME) },
        icon = { Icon(if (selected == CitizenTab.HOME) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = strings.navHome) }
    ),
    NavItemSpec(
        label = strings.navMap,
        selected = selected == CitizenTab.MAP,
        onClick = { onSelect(CitizenTab.MAP) },
        icon = { Icon(if (selected == CitizenTab.MAP) Icons.Filled.Map else Icons.Outlined.Map, contentDescription = strings.navMap) }
    ),
    NavItemSpec(
        label = strings.navReports,
        selected = selected == CitizenTab.REPORTS,
        onClick = { onSelect(CitizenTab.REPORTS) },
        icon = { Icon(if (selected == CitizenTab.REPORTS) Icons.Filled.Assignment else Icons.Outlined.Assignment, contentDescription = strings.navReports) }
    ),
    NavItemSpec(
        label = strings.navAlerts,
        selected = selected == CitizenTab.ALERTS,
        onClick = { onSelect(CitizenTab.ALERTS) },
        icon = {
            BadgedBox(
                badge = {
                    if (unreadCount > 0) {
                        Badge { Text(unreadCount.coerceAtMost(99).toString()) }
                    }
                }
            ) {
                Icon(
                    if (selected == CitizenTab.ALERTS) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                    contentDescription = strings.navAlerts
                )
            }
        }
    ),
    NavItemSpec(
        label = strings.navProfile,
        selected = selected == CitizenTab.PROFILE,
        onClick = { onSelect(CitizenTab.PROFILE) },
        icon = { Icon(if (selected == CitizenTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person, contentDescription = strings.navProfile) }
    )
)
