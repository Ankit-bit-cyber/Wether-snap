package com.example.weathersnap.data.remote.dto

import com.google.gson.annotations.SerializedName

data class WeatherResponseDto(
    @SerializedName("current") val current: CurrentWeatherDto? = null
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double = 0.0,
    @SerializedName("relative_humidity_2m") val humidity: Int = 0,
    @SerializedName("wind_speed_10m") val windSpeed: Double = 0.0,
    @SerializedName("surface_pressure") val pressure: Double = 0.0,
    @SerializedName("weather_code") val weatherCode: Int = 0
)
