package com.mindmatrix.nammaraste.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.mindmatrix.nammaraste.viewmodel.UserRole
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoad(road: RoadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContractor(contractor: ContractorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDamageReport(report: DamageReportEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceLog(log: MaintenanceLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE damage_reports SET isResolved = :isResolved WHERE id = :reportId")
    suspend fun updateReportStatus(reportId: Int, isResolved: Boolean)

    @Query("SELECT * FROM roads")
    fun getAllRoads(): Flow<List<RoadEntity>>

    @Query("SELECT * FROM roads WHERE id = :roadId")
    fun getRoadById(roadId: Int): Flow<RoadEntity>

    @Query("SELECT * FROM contractors WHERE id = :contractorId")
    fun getContractorById(contractorId: Int): Flow<ContractorEntity>

    @Query("SELECT * FROM damage_reports ORDER BY timestamp DESC")
    fun getAllDamageReports(): Flow<List<DamageReportEntity>>

    @Query("SELECT * FROM damage_reports WHERE id = :reportId")
    suspend fun getDamageReportById(reportId: Int): DamageReportEntity?

    @Query("SELECT * FROM damage_reports WHERE roadId = :roadId ORDER BY timestamp DESC")
    fun getDamageReportsForRoad(roadId: Int): Flow<List<DamageReportEntity>>

    @Query("SELECT * FROM maintenance_logs WHERE roadId = :roadId ORDER BY repairDate DESC")
    fun getMaintenanceLogsForRoad(roadId: Int): Flow<List<MaintenanceLogEntity>>

    @Query("SELECT COUNT(*) FROM damage_reports")
    fun getTotalReportsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM damage_reports WHERE isResolved = 1")
    fun getResolvedReportsCount(): Flow<Int>

    @Query("SELECT * FROM notifications WHERE targetRole = :role ORDER BY timestamp DESC")
    fun getNotificationsForRole(role: UserRole): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE targetRole = :role AND isRead = 0")
    fun getUnreadNotificationsCount(role: UserRole): Flow<Int>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationAsRead(notificationId: Int)

    @Query("DELETE FROM roads")
    suspend fun deleteAllRoads()

    @Query("DELETE FROM contractors")
    suspend fun deleteAllContractors()

    @Query("DELETE FROM maintenance_logs")
    suspend fun deleteAllMaintenanceLogs()

    @Query("DELETE FROM damage_reports")
    suspend fun deleteAllDamageReports()

    @Query("DELETE FROM notifications")
    suspend fun deleteAllNotifications()

    @Query("SELECT COUNT(*) FROM damage_reports WHERE roadId = :roadId")
    fun getDamageReportCountForRoad(roadId: Int): Flow<Int>
}
