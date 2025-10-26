package com.example.hicklogger.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hikes")
data class Hike(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val location: String,
    val dateMillis: Long,
    val parkingAvailable: Boolean,
    val lengthKm: Double,
    val difficulty: String,
    val description: String?,
    val customField1: String?,
    val customField2: String?
)