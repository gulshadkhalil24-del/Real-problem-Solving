package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeAllUsers(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserProfileEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Query("UPDATE users SET role = :role WHERE id = :userId")
    suspend fun updateUserRole(userId: String, role: String)

    @Query("UPDATE users SET accountStatus = :status WHERE id = :userId")
    suspend fun updateAccountStatus(userId: String, status: String)
}

@Dao
interface ReportDao {
    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeAllReports(): Flow<List<HazardReportEntity>>

    @Query("SELECT * FROM reports WHERE reportId = :reportId LIMIT 1")
    fun observeReport(reportId: String): Flow<HazardReportEntity?>

    @Query("SELECT * FROM reports WHERE reportId = :reportId LIMIT 1")
    suspend fun getReportById(reportId: String): HazardReportEntity?

    @Query("SELECT * FROM reports WHERE submittedByUserId = :userId ORDER BY createdAt DESC")
    fun observeReportsByUser(userId: String): Flow<List<HazardReportEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertReport(report: HazardReportEntity)

    @Update
    suspend fun updateReport(report: HazardReportEntity)

    @Query("DELETE FROM reports WHERE reportId = :reportId")
    suspend fun deleteReport(reportId: String)

    @Query("SELECT * FROM status_history WHERE reportId = :reportId ORDER BY timestamp ASC")
    fun observeStatusHistory(reportId: String): Flow<List<StatusHistoryEntity>>

    @Query("SELECT * FROM status_history ORDER BY timestamp ASC")
    fun observeAllStatusHistory(): Flow<List<StatusHistoryEntity>>

    @Insert
    suspend fun insertStatusHistory(entry: StatusHistoryEntity)

    @Query("SELECT * FROM confirmations WHERE reportId = :reportId")
    fun observeConfirmationsForReport(reportId: String): Flow<List<ConfirmationEntity>>

    @Query("SELECT * FROM confirmations WHERE reportId = :reportId AND userId = :userId AND type = :type LIMIT 1")
    suspend fun getConfirmation(reportId: String, userId: String, type: String): ConfirmationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfirmation(confirmation: ConfirmationEntity)

    @Query("DELETE FROM confirmations WHERE reportId = :reportId AND userId = :userId AND type = :type")
    suspend fun deleteConfirmation(reportId: String, userId: String, type: String)

    @Query("SELECT COUNT(*) FROM reports")
    suspend fun countReports(): Int
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAllNotifications(): Flow<List<NotificationEntity>>

    @Insert
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Long)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun observeAllLogs(): Flow<List<AuditLogEntity>>

    @Insert
    suspend fun insertLog(log: AuditLogEntity)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM category_settings")
    fun observeCategorySettings(): Flow<List<CategorySettingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetting(setting: CategorySettingEntity)
}
