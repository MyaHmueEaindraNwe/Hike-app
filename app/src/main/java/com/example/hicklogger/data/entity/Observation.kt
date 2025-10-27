package com.example.hicklogger.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "observations")
data class Observation(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hikeId: Long,
    val observation: String,
    val time: String,
    val comments: String? = null
)
