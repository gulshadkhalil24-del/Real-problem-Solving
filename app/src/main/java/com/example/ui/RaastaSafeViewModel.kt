package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AnalyticsSnapshot
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.AuditLogEntity
import com.example.data.ConfirmationEntity
import com.example.data.DuplicateCandidate
import com.example.data.HazardCategory
import com.example.data.HazardReportEntity
import com.example.data.HazardSeverity
import com.example.data.NotificationEntity
import com.example.data.PilotNeighborhood
import com.example.data.PreferencesManager
import com.example.data.RaastaSafeRepository
import com.example.data.ReportStatus
import com.example.data.StatusHistoryEntity
import com.example.data.UserProfileEntity
import com.example.data.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppMode {
    LANDING,
    CITIZEN,
    ADMIN
}

enum class CitizenTab {
    HOME,
    MAP,
    REPORTS,
    ALERTS,
    PROFILE
}

enum class AdminTab {
    OVERVIEW,
    QUEUE,
    MANAGE,
    AUDIT
}

enum class InfoPageType {
    ABOUT,
    HOW_IT_WORKS,
    SAFETY,
    PRIVACY_SCOPE
}

data class ReportDraft(
    val category: HazardCategory = HazardCategory.POTHOLE,
    val photoUris: List<String> = emptyList(),
    val latitude: Double = PilotNeighborhood.GULSHAN.lat,
    val longitude: Double = PilotNeighborhood.GULSHAN.lng,
    val neighborhood: PilotNeighborhood = PilotNeighborhood.GULSHAN,
    val address: String = "",
    val title: String = "",
    val description: String = "",
    val severity: HazardSeverity = HazardSeverity.MEDIUM,
    val duplicates: List<DuplicateCandidate> = emptyList(),
    val submittedReport: HazardReportEntity? = null
)

class RaastaSafeViewModel(
    private val repository: RaastaSafeRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = prefs.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppPreferences())

    val allReports: StateFlow<List<HazardReportEntity>> = repository.allReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserProfileEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<NotificationEntity>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAuditLogs: StateFlow<List<AuditLogEntity>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enabledCategories: StateFlow<Set<String>> = repository.enabledCategories
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            HazardCategory.entries.map { it.id }.toSet()
        )

    val analytics: StateFlow<AnalyticsSnapshot> = repository.analytics
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsSnapshot())

    private val _currentUser = MutableStateFlow<UserProfileEntity?>(null)
    val currentUser: StateFlow<UserProfileEntity?> = _currentUser.asStateFlow()

    val myReports: StateFlow<List<HazardReportEntity>> = combine(allReports, currentUser) { reports, user ->
        if (user == null) emptyList() else reports.filter { it.submittedByUserId == user.id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _appMode = MutableStateFlow(AppMode.LANDING)
    val appMode: StateFlow<AppMode> = _appMode.asStateFlow()

    private val _citizenTab = MutableStateFlow(CitizenTab.HOME)
    val citizenTab: StateFlow<CitizenTab> = _citizenTab.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.OVERVIEW)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    private val _isReportingOpen = MutableStateFlow(false)
    val isReportingOpen: StateFlow<Boolean> = _isReportingOpen.asStateFlow()

    private val _selectedReportId = MutableStateFlow<String?>(null)
    val selectedReportId: StateFlow<String?> = _selectedReportId.asStateFlow()

    private val _activeInfoPage = MutableStateFlow<InfoPageType?>(null)
    val activeInfoPage: StateFlow<InfoPageType?> = _activeInfoPage.asStateFlow()

    private val _reportDraft = MutableStateFlow(ReportDraft())
    val reportDraft: StateFlow<ReportDraft> = _reportDraft.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
            val savedPrefs = prefs.preferencesFlow.first()
            val guest = repository.getOrCreateGuestCitizen()
            val savedUser = if (savedPrefs.currentUserId.isNotBlank()) {
                repository.allUsers.first().firstOrNull { it.id == savedPrefs.currentUserId }
            } else null
            _currentUser.value = savedUser ?: guest
            if (savedPrefs.hasSeenWelcome) {
                _appMode.value = AppMode.CITIZEN
            }
        }
    }

    fun observeReport(reportId: String) = repository.observeReport(reportId)
    fun observeStatusHistory(reportId: String) = repository.observeStatusHistory(reportId)
    fun observeConfirmations(reportId: String) = repository.observeConfirmations(reportId)

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (preferences.value.language == AppLanguage.EN) AppLanguage.UR else AppLanguage.EN
            prefs.setLanguage(next)
        }
    }

    fun setCitizenDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setCitizenDarkMode(enabled) }
    }

    fun setAdminLightMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setAdminLightMode(enabled) }
    }

    fun setPrivacyApproxLocation(enabled: Boolean) {
        viewModelScope.launch { prefs.setPrivacyApproximateLocation(enabled) }
    }

    fun enterCitizenApp(initialTab: CitizenTab = CitizenTab.HOME) {
        viewModelScope.launch { prefs.setHasSeenWelcome(true) }
        _citizenTab.value = initialTab
        _appMode.value = AppMode.CITIZEN
    }

    fun openLanding() {
        _activeInfoPage.value = null
        _appMode.value = AppMode.LANDING
    }

    fun openAdminConsole() {
        _activeInfoPage.value = null
        _selectedReportId.value = null
        _isReportingOpen.value = false
        _appMode.value = AppMode.ADMIN
    }

    fun setCitizenTab(tab: CitizenTab) {
        _citizenTab.value = tab
    }

    fun setAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun openInfoPage(page: InfoPageType) {
        _activeInfoPage.value = page
    }

    fun closeInfoPage() {
        _activeInfoPage.value = null
    }

    fun openReportDetails(reportId: String) {
        _selectedReportId.value = reportId
    }

    fun closeReportDetails() {
        _selectedReportId.value = null
    }

    fun openReportingWizard(initialCategory: HazardCategory? = null) {
        _reportDraft.value = ReportDraft(
            category = initialCategory ?: HazardCategory.POTHOLE
        )
        viewModelScope.launch { prefs.setHasSeenWelcome(true) }
        if (_appMode.value == AppMode.LANDING) {
            _appMode.value = AppMode.CITIZEN
        }
        _isReportingOpen.value = true
    }

    fun closeReportingWizard() {
        _isReportingOpen.value = false
    }

    fun updateDraft(transform: (ReportDraft) -> ReportDraft) {
        _reportDraft.value = transform(_reportDraft.value)
    }

    fun refreshDuplicatesForDraft() {
        val draft = _reportDraft.value
        viewModelScope.launch {
            val found = repository.findPossibleDuplicates(
                category = draft.category,
                lat = draft.latitude,
                lng = draft.longitude,
                description = "${draft.title} ${draft.description}"
            )
            _reportDraft.value = _reportDraft.value.copy(duplicates = found)
        }
    }

    fun submitDraftReport(onSuccess: (HazardReportEntity) -> Unit) {
        val draft = _reportDraft.value
        val user = _currentUser.value ?: return
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.submitReport(
                title = draft.title,
                description = draft.description,
                category = draft.category,
                severity = draft.severity,
                latitude = draft.latitude,
                longitude = draft.longitude,
                neighborhood = draft.neighborhood,
                address = draft.address,
                photoUris = draft.photoUris,
                submitter = user
            )
            _isSubmitting.value = false
            result.onSuccess { saved ->
                _reportDraft.value = _reportDraft.value.copy(submittedReport = saved)
                onSuccess(saved)
            }.onFailure { err ->
                showToast(err.message ?: "Unable to submit report.")
            }
        }
    }

    fun registerLocalAccount(name: String, email: String, password: String, role: UserRole, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.registerLocalUser(name, email, password, role)
                .onSuccess { user ->
                    _currentUser.value = user
                    prefs.setCurrentUserId(user.id)
                    showToast("Account created for ${user.name}")
                    onDone()
                }
                .onFailure { showToast(it.message ?: "Registration failed") }
        }
    }

    fun loginLocalAccount(email: String, password: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.loginLocalUser(email, password)
                .onSuccess { user ->
                    _currentUser.value = user
                    prefs.setCurrentUserId(user.id)
                    showToast("Welcome back, ${user.name}")
                    onDone()
                }
                .onFailure { showToast(it.message ?: "Sign in failed") }
        }
    }

    fun switchToGuest() {
        viewModelScope.launch {
            val guest = repository.getOrCreateGuestCitizen()
            _currentUser.value = guest
            prefs.setCurrentUserId("")
            showToast("Switched to local guest resident")
        }
    }

    fun switchWorkspaceRole(role: UserRole) {
        val current = _currentUser.value ?: return
        val updated = current.copy(role = role.name)
        viewModelScope.launch {
            repository.updateUserProfile(updated)
            _currentUser.value = updated
            showToast("Active role set to ${role.name}")
        }
    }

    fun toggleConfirm(reportId: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val confirmed = repository.toggleConfirm(reportId, user)
            showToast(if (confirmed) "Issue confirmed by you." else "Confirmation removed.")
        }
    }

    fun toggleFollow(reportId: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val followed = repository.toggleFollow(reportId, user)
            showToast(if (followed) "Following updates for this report." else "Unfollowed report.")
        }
    }

    fun flagReport(reportId: String, reason: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            repository.flagReport(reportId, reason, user)
                .onSuccess { showToast("Report flagged for moderator review.") }
                .onFailure { showToast(it.message ?: "Could not flag report.") }
        }
    }

    fun updateReportStatus(
        reportId: String,
        newStatus: ReportStatus,
        reason: String,
        assignedTeam: String? = null,
        duplicateOfReportId: String? = null,
        resolutionNote: String? = null,
        resolutionEvidenceUri: String? = null
    ) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.transitionStatus(
                reportId = reportId,
                newStatus = newStatus,
                reason = reason,
                actor = actor,
                assignedTeam = assignedTeam,
                duplicateOfReportId = duplicateOfReportId,
                resolutionNote = resolutionNote,
                resolutionEvidenceUri = resolutionEvidenceUri
            ).onSuccess {
                showToast("Report updated to ${newStatus.labelEn}")
            }.onFailure {
                showToast(it.message ?: "Status update failed")
            }
        }
    }

    fun toggleCategory(category: HazardCategory, enabled: Boolean) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleCategoryEnabled(category, enabled, actor)
            showToast("${category.labelEn} ${if (enabled) "enabled" else "disabled"}")
        }
    }

    fun updateUserRole(targetUserId: String, role: UserRole) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.updateUserRole(targetUserId, role, actor)
            if (_currentUser.value?.id == targetUserId) {
                _currentUser.value = _currentUser.value?.copy(role = role.name)
            }
            showToast("User role updated to ${role.name}")
        }
    }

    fun toggleUserSuspended(targetUserId: String, suspended: Boolean) {
        val actor = _currentUser.value ?: return
        viewModelScope.launch {
            repository.toggleUserStatus(targetUserId, suspended, actor)
            showToast(if (suspended) "User suspended" else "User restored")
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { repository.markAllNotificationsRead() }
    }

    class Factory(
        private val repository: RaastaSafeRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RaastaSafeViewModel(repository, prefs) as T
        }
    }
}
