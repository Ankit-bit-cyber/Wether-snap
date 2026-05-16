package com.example.weathersnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "draft_reports")
data class DraftReportEntity(
    @PrimaryKey val id: Int = 1, // Only one draft at a time
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val notes: String,
    val imagePath: String?,
    val originalImageSize: Long,
    val compressedImageSize: Long
)
