package com.example.weathersnap.data.mapper

import com.example.weathersnap.data.local.entity.WeatherReportEntity
import com.example.weathersnap.data.remote.dto.CityDto
import com.example.weathersnap.data.remote.dto.CurrentWeatherDto
import com.example.weathersnap.domain.model.City
import com.example.weathersnap.domain.model.WeatherReport
import com.example.weathersnap.domain.model.WeatherSnapshot

fun CityDto.toDomain(): City = City(
    id = id,
    name = name,
    country = country ?: "",
    latitude = latitude,
    longitude = longitude,
    admin1 = admin1
)

fun CurrentWeatherDto.toDomain(cityName: String, lat: Double, lon: Double): WeatherSnapshot =
    WeatherSnapshot(
        cityName = cityName,
        latitude = lat,
        longitude = lon,
        temperature = temperature,
        condition = weatherCodeToCondition(weatherCode),
        humidity = humidity,
        windSpeed = windSpeed,
        pressure = pressure
    )

fun WeatherReportEntity.toDomain(): WeatherReport = WeatherReport(
    id = id,
    cityName = cityName,
    temperature = temperature,
    condition = condition,
    humidity = humidity,
    windSpeed = windSpeed,
    pressure = pressure,
    notes = notes,
    imagePath = imagePath,
    originalImageSize = originalImageSize,
    compressedImageSize = compressedImageSize,
    timestamp = timestamp
)

fun WeatherReport.toEntity(): WeatherReportEntity = WeatherReportEntity(
    id = id,
    cityName = cityName,
    temperature = temperature,
    condition = condition,
    humidity = humidity,
    windSpeed = windSpeed,
    pressure = pressure,
    notes = notes,
    imagePath = imagePath,
    originalImageSize = originalImageSize,
    compressedImageSize = compressedImageSize,
    timestamp = timestamp
)

fun weatherCodeToCondition(code: Int): String = when (code) {
    0 -> "Clear Sky"
    1 -> "Mainly Clear"
    2 -> "Partly Cloudy"
    3 -> "Overcast"
    45, 48 -> "Foggy"
    51, 53, 55 -> "Drizzle"
    61, 63, 65 -> "Rain"
    71, 73, 75 -> "Snow"
    77 -> "Snow Grains"
    80, 81, 82 -> "Rain Showers"
    85, 86 -> "Snow Showers"
    95 -> "Thunderstorm"
    96, 99 -> "Thunderstorm with Hail"
    else -> "Unknown"
}
