package com.mindmatrix.nammaraste.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "damage_reports")
data class DamageReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roadId: Int,
    val roadName: String,
    val address: String = "",
    val pincode: String = "",
    val contractorName: String = "",
    val contractorPhone: String = "",
    val timestamp: Long,
    val latitude: Double,
    val longitude: Double,
    val imageUri: String,
    val description: String,
    val isResolved: Boolean = false
)
