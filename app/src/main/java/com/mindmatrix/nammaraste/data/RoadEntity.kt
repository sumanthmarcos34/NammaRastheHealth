package com.mindmatrix.nammaraste.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roads")
data class RoadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val contractorId: Int,
    val warrantyPeriodMonths: Int,
    val totalLengthKm: Double,
    val startLat: Double,
    val startLng: Double,
    val endLat: Double,
    val endLng: Double,
    val completionDate: Long = 0L
)
