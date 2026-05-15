package com.mindmatrix.nammaraste.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "maintenance_logs")
data class MaintenanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roadId: Int,
    val repairDate: Long,
    val repairDescription: String,
    val cost: Double,
    val contractorName: String
)
