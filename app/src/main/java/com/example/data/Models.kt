package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

enum class AppLanguage(val code: String) {
    EN("en"),
    UR("ur")
}

enum class UserRole {
    CITIZEN,
    MODERATOR,
    ADMIN
}

enum class HazardCategory(
    val id: String,
    val labelEn: String,
    val labelUr: String
) {
    POTHOLE("pothole", "Potholes & Damaged Roads", "گڑھے اور خراب سڑکیں"),
    MANHOLE("manhole", "Open / Damaged Manholes", "کھلے یا ٹوٹے مین ہول"),
    TRAFFIC_SIGNAL("traffic_signal", "Broken Traffic Signals", "خراب ٹریفک سگنلز"),
    STREETLIGHT("streetlight", "Non-functional Streetlights", "بند اسٹریٹ لائٹس"),
    WATERLOGGING("waterlogging", "Waterlogging & Flooded Roads", "پانی کا کھڑا ہونا اور سیلاب"),
    OBSTRUCTION("obstruction", "Road Obstructions", "سڑک پر رکاوٹیں"),
    DIVIDER("divider", "Damaged Road Dividers", "ٹوٹے ہوئے روڈ ڈیوائیڈرز"),
    OTHER("other", "Other Road Safety Hazards", "دیگر سڑک کے خطرات");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.UR) labelUr else labelEn

    companion object {
        fun fromId(id: String): HazardCategory =
            entries.firstOrNull { it.id == id } ?: OTHER
    }
}

enum class HazardSeverity(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val weight: Int
) {
    LOW("low", "Low", "کم", 1),
    MEDIUM("medium", "Medium", "درمیانہ", 2),
    HIGH("high", "High", "زیادہ", 3),
    CRITICAL("critical", "Critical", "انتہائی خطرناک", 4);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.UR) labelUr else labelEn

    companion object {
        fun fromId(id: String): HazardSeverity =
            entries.firstOrNull { it.id == id } ?: MEDIUM
    }
}

enum class ReportStatus(
    val id: String,
    val labelEn: String,
    val labelUr: String
) {
    PENDING("pending", "Pending", "زیر التواء"),
    UNDER_REVIEW("under_review", "Under Review", "زیرِ جائزہ"),
    VERIFIED("verified", "Verified", "تصدیق شدہ"),
    ASSIGNED("assigned", "Assigned", "تفویض شدہ"),
    IN_PROGRESS("in_progress", "In Progress", "جاری کام"),
    RESOLUTION_REVIEW("resolution_review", "Resolution Review", "حل کا جائزہ"),
    RESOLVED("resolved", "Resolved", "حل شدہ"),
    REJECTED("rejected", "Rejected", "مسترد شدہ");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.UR) labelUr else labelEn

    val isActive: Boolean
        get() = this != RESOLVED && this != REJECTED

    companion object {
        fun fromId(id: String): ReportStatus =
            entries.firstOrNull { it.id == id } ?: PENDING
    }
}

enum class PilotNeighborhood(
    val id: String,
    val labelEn: String,
    val labelUr: String,
    val lat: Double,
    val lng: Double,
    val isPrimaryPilot: Boolean = false
) {
    GULSHAN("gulshan", "Gulshan-e-Iqbal", "گلشنِ اقبال", 24.9204, 67.0942, true),
    NORTH_NAZIMABAD("north_nazimabad", "North Nazimabad", "نارتھ ناظم آباد", 24.9372, 67.0422),
    CLIFTON("clifton", "Clifton", "کلفٹن", 24.8138, 67.0300),
    SADDAR("saddar", "Saddar", "صدر", 24.8607, 67.0291),
    KORANGI("korangi", "Korangi", "کورنگی", 24.8350, 67.1336);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.UR) labelUr else labelEn

    companion object {
        fun fromId(id: String): PilotNeighborhood =
            entries.firstOrNull { it.id == id } ?: GULSHAN
    }
}

object KarachiGeo {
    const val MIN_LAT = 24.7850
    const val MAX_LAT = 24.9850
    const val MIN_LNG = 66.9700
    const val MAX_LNG = 67.2000

    fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun formatLocation(lat: Double, lng: Double, approximate: Boolean): String {
        return if (approximate) {
            "~%.2f°N, %.2f°E".format(lat, lng)
        } else {
            "%.5f°N, %.5f°E".format(lat, lng)
        }
    }

    fun nearestNeighborhood(lat: Double, lng: Double): PilotNeighborhood {
        return PilotNeighborhood.entries.minByOrNull {
            haversineMeters(lat, lng, it.lat, it.lng)
        } ?: PilotNeighborhood.GULSHAN
    }

    fun tokenSimilarity(a: String, b: String): Double {
        val stopWords = setOf("the", "and", "near", "road", "on", "at", "in", "of", "to", "a", "is", "for", "with")
        val tokensA = a.lowercase().split(Regex("[^a-z0-9\\u0600-\\u06FF]+"))
            .filter { it.length >= 2 && it !in stopWords }.toSet()
        val tokensB = b.lowercase().split(Regex("[^a-z0-9\\u0600-\\u06FF]+"))
            .filter { it.length >= 2 && it !in stopWords }.toSet()
        if (tokensA.isEmpty() || tokensB.isEmpty()) return 0.0
        val intersection = tokensA.intersect(tokensB).size.toDouble()
        val union = tokensA.union(tokensB).size.toDouble()
        return intersection / union
    }
}

@Entity(tableName = "users")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val passwordHash: String = "",
    val role: String = UserRole.CITIZEN.name,
    val preferredLanguage: String = AppLanguage.EN.code,
    val accountStatus: String = "ACTIVE",
    val isEmailVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class HazardReportEntity(
    @PrimaryKey val reportId: String,
    val title: String,
    val description: String,
    val categoryId: String,
    val severityId: String,
    val latitude: Double,
    val longitude: Double,
    val neighborhoodId: String,
    val address: String,
    val photoUrisCsv: String = "",
    val submittedByUserId: String,
    val submittedByName: String,
    val statusId: String = ReportStatus.PENDING.id,
    val assignedTeam: String = "",
    val duplicateOfReportId: String = "",
    val resolutionNote: String = "",
    val resolutionEvidenceUri: String = "",
    val confirmCount: Int = 0,
    val flagCount: Int = 0,
    val followerCount: Int = 1,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val photoUris: List<String>
        get() = photoUrisCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    val category: HazardCategory get() = HazardCategory.fromId(categoryId)
    val severity: HazardSeverity get() = HazardSeverity.fromId(severityId)
    val status: ReportStatus get() = ReportStatus.fromId(statusId)
    val neighborhood: PilotNeighborhood get() = PilotNeighborhood.fromId(neighborhoodId)
}

@Entity(tableName = "status_history")
data class StatusHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: String,
    val previousStatusId: String,
    val newStatusId: String,
    val changedByName: String,
    val changedByRole: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "confirmations", primaryKeys = ["reportId", "userId", "type"])
data class ConfirmationEntity(
    val reportId: String,
    val userId: String,
    val type: String, // CONFIRM, FOLLOW, FLAG
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipientUserId: String,
    val titleEn: String,
    val titleUr: String,
    val messageEn: String,
    val messageUr: String,
    val type: String, // REPORT_SUBMITTED, STATUS_UPDATE, MODERATION, ALERT
    val relatedReportId: String = "",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "category_settings")
data class CategorySettingEntity(
    @PrimaryKey val categoryId: String,
    val isEnabled: Boolean = true
)

data class DuplicateCandidate(
    val report: HazardReportEntity,
    val distanceMeters: Double,
    val textSimilarity: Double,
    val score: Double
)

data class AnalyticsSnapshot(
    val totalReports: Int = 0,
    val pendingReports: Int = 0,
    val underReviewReports: Int = 0,
    val verifiedReports: Int = 0,
    val criticalReports: Int = 0,
    val inProgressReports: Int = 0,
    val resolvedReports: Int = 0,
    val rejectedReports: Int = 0,
    val verificationRatePercent: Int = 0,
    val resolutionRatePercent: Int = 0,
    val avgVerificationHours: Double? = null,
    val avgResolutionHours: Double? = null,
    val byCategory: Map<HazardCategory, Int> = emptyMap(),
    val byNeighborhood: Map<PilotNeighborhood, Int> = emptyMap(),
    val bySeverity: Map<HazardSeverity, Int> = emptyMap()
)
