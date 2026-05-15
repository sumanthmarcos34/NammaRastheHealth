package com.mindmatrix.nammaraste.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contractors")
data class ContractorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val contactPhone: String,
    val companyName: String,
    val rating: Float
)
