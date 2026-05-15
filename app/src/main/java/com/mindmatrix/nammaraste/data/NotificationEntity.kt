package com.mindmatrix.nammaraste.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.mindmatrix.nammaraste.viewmodel.UserRole

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long,
    val targetRole: UserRole,
    val isRead: Boolean = false,
    val reportId: Int? = null
)
