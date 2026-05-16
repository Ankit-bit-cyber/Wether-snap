package com.example.weathersnap.domain.model

data class WeatherReport(
    val id: Int = 0,
    val cityName: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val notes: String,
    val imagePath: String,
    val originalImageSize: Long,
    val compressedImageSize: Long,
    val timestamp: Long
)
