package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.Calendar
import java.util.UUID
import kotlin.math.max

class RaastaSafeRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val reportDao = db.reportDao()
    private val notificationDao = db.notificationDao()
    private val auditDao = db.auditDao()
    private val categoryDao = db.categoryDao()

    val allReports: Flow<List<HazardReportEntity>> = reportDao.observeAllReports()
    val allUsers: Flow<List<UserProfileEntity>> = userDao.observeAllUsers()
    val allNotifications: Flow<List<NotificationEntity>> = notificationDao.observeAllNotifications()
    val allAuditLogs: Flow<List<AuditLogEntity>> = auditDao.observeAllLogs()
    val allStatusHistory: Flow<List<StatusHistoryEntity>> = reportDao.observeAllStatusHistory()

    val enabledCategories: Flow<Set<String>> = categoryDao.observeCategorySettings().map { list ->
        val disabled = list.filter { !it.isEnabled }.map { it.categoryId }.toSet()
        HazardCategory.entries.map { it.id }.filter { it !in disabled }.toSet()
    }

    val analytics: Flow<AnalyticsSnapshot> = combine(
        allReports,
        allStatusHistory
    ) { reports, history ->
        computeAnalytics(reports, history)
    }

    fun observeReport(reportId: String): Flow<HazardReportEntity?> = reportDao.observeReport(reportId)
    fun observeStatusHistory(reportId: String): Flow<List<StatusHistoryEntity>> = reportDao.observeStatusHistory(reportId)
    fun observeConfirmations(reportId: String): Flow<List<ConfirmationEntity>> = reportDao.observeConfirmationsForReport(reportId)
    fun observeReportsByUser(userId: String): Flow<List<HazardReportEntity>> = reportDao.observeReportsByUser(userId)

    suspend fun ensureDefaultCategories() {
        val current = categoryDao.observeCategorySettings().first()
        if (current.isEmpty()) {
            HazardCategory.entries.forEach { cat ->
                categoryDao.upsertSetting(CategorySettingEntity(cat.id, true))
            }
        }
    }

    suspend fun toggleCategoryEnabled(
        category: HazardCategory,
        enabled: Boolean,
        actor: UserProfileEntity
    ) {
        categoryDao.upsertSetting(CategorySettingEntity(category.id, enabled))
        auditDao.insertLog(
            AuditLogEntity(
                actorName = actor.name,
                actorRole = actor.role,
                action = if (enabled) "CATEGORY_ENABLED" else "CATEGORY_DISABLED",
                targetType = "CATEGORY",
                targetId = category.id,
                details = "${category.labelEn} set to ${if (enabled) "enabled" else "disabled"}"
            )
        )
    }

    private fun hashPassword(raw: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$raw".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    suspend fun registerLocalUser(
        name: String,
        email: String,
        password: String,
        role: UserRole = UserRole.CITIZEN
    ): Result<UserProfileEntity> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Name must be at least 2 characters."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val existing = userDao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists on this device."))
        }
        val id = "usr_" + UUID.randomUUID().toString().take(8)
        val user = UserProfileEntity(
            id = id,
            name = cleanName,
            email = cleanEmail,
            passwordHash = hashPassword(password, id),
            role = role.name,
            isEmailVerified = true // local workspace account
        )
        userDao.upsertUser(user)
        auditDao.insertLog(
            AuditLogEntity(
                actorName = user.name,
                actorRole = user.role,
                action = "USER_REGISTERED",
                targetType = "USER",
                targetId = user.id,
                details = "Local account registered with role ${role.name}"
            )
        )
        return Result.success(user)
    }

    suspend fun loginLocalUser(email: String, password: String): Result<UserProfileEntity> {
        val cleanEmail = email.trim().lowercase()
        val existing = userDao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No local account found for this email."))
        val expected = hashPassword(password, existing.id)
        if (existing.passwordHash != expected) {
            return Result.failure(IllegalArgumentException("Incorrect password."))
        }
        if (existing.accountStatus == "SUSPENDED") {
            return Result.failure(IllegalStateException("This account is suspended."))
        }
        return Result.success(existing)
    }

    suspend fun getOrCreateGuestCitizen(): UserProfileEntity {
        val existing = userDao.getUserById("local_citizen")
        if (existing != null) return existing
        val guest = UserProfileEntity(
            id = "local_citizen",
            name = "Karachi Resident",
            email = "resident@local.device",
            role = UserRole.CITIZEN.name,
            isEmailVerified = false
        )
        userDao.upsertUser(guest)
        return guest
    }

    suspend fun updateUserProfile(user: UserProfileEntity) {
        userDao.upsertUser(user)
    }

    suspend fun updateUserRole(targetUserId: String, newRole: UserRole, actor: UserProfileEntity) {
        userDao.updateUserRole(targetUserId, newRole.name)
        auditDao.insertLog(
            AuditLogEntity(
                actorName = actor.name,
                actorRole = actor.role,
                action = "ROLE_UPDATED",
                targetType = "USER",
                targetId = targetUserId,
                details = "Role changed to ${newRole.name}"
            )
        )
    }

    suspend fun toggleUserStatus(targetUserId: String, suspended: Boolean, actor: UserProfileEntity) {
        val status = if (suspended) "SUSPENDED" else "ACTIVE"
        userDao.updateAccountStatus(targetUserId, status)
        auditDao.insertLog(
            AuditLogEntity(
                actorName = actor.name,
                actorRole = actor.role,
                action = if (suspended) "USER_SUSPENDED" else "USER_RESTORED",
                targetType = "USER",
                targetId = targetUserId,
                details = "Account status set to $status"
            )
        )
    }

    suspend fun findPossibleDuplicates(
        category: HazardCategory,
        lat: Double,
        lng: Double,
        description: String
    ): List<DuplicateCandidate> {
        val existing = allReports.first().filter { it.status.isActive }
        val now = System.currentTimeMillis()
        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
        return existing.mapNotNull { report ->
            val distance = KarachiGeo.haversineMeters(lat, lng, report.latitude, report.longitude)
            val sim = KarachiGeo.tokenSimilarity(description, "${report.title} ${report.description}")
            val sameCat = report.category == category
            val recent = (now - report.createdAt) <= thirtyDaysMs

            if (!recent) return@mapNotNull null
            val geoScore = when {
                distance <= 150 -> 0.65
                distance <= 350 -> 0.45
                distance <= 700 -> 0.25
                else -> 0.0
            }
            val catScore = if (sameCat) 0.25 else 0.0
            val textScore = sim * 0.35
            val totalScore = (geoScore + catScore + textScore).coerceAtMost(1.0)
            if ((sameCat && distance <= 500) || (distance <= 250 && sim >= 0.2) || totalScore >= 0.50) {
                DuplicateCandidate(report, distance, sim, totalScore)
            } else {
                null
            }
        }.sortedByDescending { it.score }
    }

    suspend fun submitReport(
        title: String,
        description: String,
        category: HazardCategory,
        severity: HazardSeverity,
        latitude: Double,
        longitude: Double,
        neighborhood: PilotNeighborhood,
        address: String,
        photoUris: List<String>,
        submitter: UserProfileEntity
    ): Result<HazardReportEntity> {
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.length < 4) return Result.failure(IllegalArgumentException("Title is too short."))
        if (cleanDesc.length < 10) return Result.failure(IllegalArgumentException("Please provide more hazard details (min 10 chars)."))

        val year = Calendar.getInstance().get(Calendar.YEAR)
        val seq = reportDao.countReports() + 1
        val suffix = UUID.randomUUID().toString().take(2).uppercase()
        val reportId = "RSK-$year-${seq.toString().padStart(4, '0')}$suffix"
        val now = System.currentTimeMillis()

        val report = HazardReportEntity(
            reportId = reportId,
            title = cleanTitle,
            description = cleanDesc,
            categoryId = category.id,
            severityId = severity.id,
            latitude = latitude,
            longitude = longitude,
            neighborhoodId = neighborhood.id,
            address = address.trim().ifEmpty { neighborhood.labelEn },
            photoUrisCsv = photoUris.joinToString("|"),
            submittedByUserId = submitter.id,
            submittedByName = submitter.name,
            statusId = ReportStatus.PENDING.id,
            followerCount = 1,
            createdAt = now,
            updatedAt = now
        )
        reportDao.insertReport(report)
        reportDao.insertConfirmation(
            ConfirmationEntity(reportId, submitter.id, "FOLLOW", createdAt = now)
        )
        reportDao.insertStatusHistory(
            StatusHistoryEntity(
                reportId = reportId,
                previousStatusId = "",
                newStatusId = ReportStatus.PENDING.id,
                changedByName = submitter.name,
                changedByRole = submitter.role,
                reason = "Report submitted for moderator verification.",
                timestamp = now
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                recipientUserId = submitter.id,
                titleEn = "Report Submitted ($reportId)",
                titleUr = "رپورٹ جمع ہو گئی ($reportId)",
                messageEn = "Your ${category.labelEn} report in ${neighborhood.labelEn} is queued for review.",
                messageUr = "${neighborhood.labelUr} میں آپ کی ${category.labelUr} کی رپورٹ جائزے کے لیے بھیج دی گئی ہے۔",
                type = "REPORT_SUBMITTED",
                relatedReportId = reportId,
                createdAt = now
            )
        )
        auditDao.insertLog(
            AuditLogEntity(
                actorName = submitter.name,
                actorRole = submitter.role,
                action = "REPORT_SUBMITTED",
                targetType = "REPORT",
                targetId = reportId,
                details = "${category.labelEn} (${severity.labelEn}) in ${neighborhood.labelEn}",
                timestamp = now
            )
        )
        return Result.success(report)
    }

    suspend fun transitionStatus(
        reportId: String,
        newStatus: ReportStatus,
        reason: String,
        actor: UserProfileEntity,
        assignedTeam: String? = null,
        duplicateOfReportId: String? = null,
        resolutionNote: String? = null,
        resolutionEvidenceUri: String? = null
    ): Result<Unit> {
        val current = reportDao.getReportById(reportId)
            ?: return Result.failure(IllegalArgumentException("Report not found."))
        val cleanReason = reason.trim()
        if (newStatus == ReportStatus.REJECTED && cleanReason.length < 5) {
            return Result.failure(IllegalArgumentException("Rejection requires a clear reason."))
        }
        if (newStatus == ReportStatus.RESOLVED && resolutionNote.isNullOrBlank() && current.resolutionNote.isBlank()) {
            return Result.failure(IllegalArgumentException("Resolution evidence note is required before marking resolved."))
        }
        val now = System.currentTimeMillis()
        val updated = current.copy(
            statusId = newStatus.id,
            assignedTeam = assignedTeam ?: current.assignedTeam,
            duplicateOfReportId = duplicateOfReportId ?: current.duplicateOfReportId,
            resolutionNote = resolutionNote ?: current.resolutionNote,
            resolutionEvidenceUri = resolutionEvidenceUri ?: current.resolutionEvidenceUri,
            updatedAt = now
        )
        reportDao.updateReport(updated)
        reportDao.insertStatusHistory(
            StatusHistoryEntity(
                reportId = reportId,
                previousStatusId = current.statusId,
                newStatusId = newStatus.id,
                changedByName = actor.name,
                changedByRole = actor.role,
                reason = cleanReason.ifEmpty { "Status updated to ${newStatus.labelEn}." },
                timestamp = now
            )
        )
        notificationDao.insertNotification(
            NotificationEntity(
                recipientUserId = current.submittedByUserId,
                titleEn = "Update on $reportId",
                titleUr = "$reportId کی تازہ صورتحال",
                messageEn = "Status changed from ${current.status.labelEn} to ${newStatus.labelEn}.",
                messageUr = "صورتحال ${current.status.labelUr} سے تبدیل ہو کر ${newStatus.labelUr} ہو گئی ہے۔",
                type = "STATUS_UPDATE",
                relatedReportId = reportId,
                createdAt = now
            )
        )
        auditDao.insertLog(
            AuditLogEntity(
                actorName = actor.name,
                actorRole = actor.role,
                action = "STATUS_${newStatus.id.uppercase()}",
                targetType = "REPORT",
                targetId = reportId,
                details = cleanReason.ifEmpty { "${current.status.labelEn} -> ${newStatus.labelEn}" },
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun toggleConfirm(reportId: String, user: UserProfileEntity): Boolean {
        val current = reportDao.getReportById(reportId) ?: return false
        val existing = reportDao.getConfirmation(reportId, user.id, "CONFIRM")
        return if (existing != null) {
            reportDao.deleteConfirmation(reportId, user.id, "CONFIRM")
            reportDao.updateReport(current.copy(confirmCount = max(0, current.confirmCount - 1)))
            false
        } else {
            reportDao.insertConfirmation(ConfirmationEntity(reportId, user.id, "CONFIRM"))
            reportDao.updateReport(current.copy(confirmCount = current.confirmCount + 1))
            auditDao.insertLog(
                AuditLogEntity(
                    actorName = user.name,
                    actorRole = user.role,
                    action = "ISSUE_CONFIRMED",
                    targetType = "REPORT",
                    targetId = reportId,
                    details = "Community member confirmed hazard"
                )
            )
            true
        }
    }

    suspend fun toggleFollow(reportId: String, user: UserProfileEntity): Boolean {
        val current = reportDao.getReportById(reportId) ?: return false
        val existing = reportDao.getConfirmation(reportId, user.id, "FOLLOW")
        return if (existing != null) {
            reportDao.deleteConfirmation(reportId, user.id, "FOLLOW")
            reportDao.updateReport(current.copy(followerCount = max(0, current.followerCount - 1)))
            false
        } else {
            reportDao.insertConfirmation(ConfirmationEntity(reportId, user.id, "FOLLOW"))
            reportDao.updateReport(current.copy(followerCount = current.followerCount + 1))
            true
        }
    }

    suspend fun flagReport(reportId: String, reason: String, user: UserProfileEntity): Result<Unit> {
        val current = reportDao.getReportById(reportId)
            ?: return Result.failure(IllegalArgumentException("Report not found."))
        val existing = reportDao.getConfirmation(reportId, user.id, "FLAG")
        if (existing != null) {
            return Result.failure(IllegalStateException("You have already flagged this report."))
        }
        reportDao.insertConfirmation(ConfirmationEntity(reportId, user.id, "FLAG", reason.trim()))
        reportDao.updateReport(current.copy(flagCount = current.flagCount + 1))
        auditDao.insertLog(
            AuditLogEntity(
                actorName = user.name,
                actorRole = user.role,
                action = "REPORT_FLAGGED",
                targetType = "REPORT",
                targetId = reportId,
                details = reason.trim().ifEmpty { "Flagged for inaccurate info" }
            )
        )
        return Result.success(Unit)
    }

    suspend fun markNotificationRead(id: Long) = notificationDao.markAsRead(id)
    suspend fun markAllNotificationsRead() = notificationDao.markAllRead()

    private fun computeAnalytics(
        reports: List<HazardReportEntity>,
        history: List<StatusHistoryEntity>
    ): AnalyticsSnapshot {
        if (reports.isEmpty()) return AnalyticsSnapshot()
        val total = reports.size
        val pending = reports.count { it.status == ReportStatus.PENDING }
        val underReview = reports.count { it.status == ReportStatus.UNDER_REVIEW }
        val verified = reports.count {
            it.status in setOf(
                ReportStatus.VERIFIED,
                ReportStatus.ASSIGNED,
                ReportStatus.IN_PROGRESS,
                ReportStatus.RESOLUTION_REVIEW,
                ReportStatus.RESOLVED
            )
        }
        val critical = reports.count { it.severity == HazardSeverity.CRITICAL && it.status.isActive }
        val inProgress = reports.count {
            it.status in setOf(ReportStatus.ASSIGNED, ReportStatus.IN_PROGRESS, ReportStatus.RESOLUTION_REVIEW)
        }
        val resolved = reports.count { it.status == ReportStatus.RESOLVED }
        val rejected = reports.count { it.status == ReportStatus.REJECTED }

        val historyByReport = history.groupBy { it.reportId }
        val verifyDurationsHours = reports.mapNotNull { r ->
            val v = historyByReport[r.reportId]?.firstOrNull { it.newStatusId == ReportStatus.VERIFIED.id }
            v?.let { max(0L, it.timestamp - r.createdAt) / 3600000.0 }
        }
        val resolveDurationsHours = reports.mapNotNull { r ->
            val res = historyByReport[r.reportId]?.firstOrNull { it.newStatusId == ReportStatus.RESOLVED.id }
            res?.let { max(0L, it.timestamp - r.createdAt) / 3600000.0 }
        }

        return AnalyticsSnapshot(
            totalReports = total,
            pendingReports = pending,
            underReviewReports = underReview,
            verifiedReports = verified,
            criticalReports = critical,
            inProgressReports = inProgress,
            resolvedReports = resolved,
            rejectedReports = rejected,
            verificationRatePercent = ((verified * 100.0) / total).toInt(),
            resolutionRatePercent = if (verified > 0) ((resolved * 100.0) / verified).toInt() else 0,
            avgVerificationHours = verifyDurationsHours.takeIf { it.isNotEmpty() }?.average(),
            avgResolutionHours = resolveDurationsHours.takeIf { it.isNotEmpty() }?.average(),
            byCategory = HazardCategory.entries.associateWith { cat -> reports.count { it.category == cat } },
            byNeighborhood = PilotNeighborhood.entries.associateWith { n -> reports.count { it.neighborhood == n } },
            bySeverity = HazardSeverity.entries.associateWith { s -> reports.count { it.severity == s } }
        )
    }
}
