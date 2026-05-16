package com.example.weathersnap.domain.repository

import com.example.weathersnap.domain.model.City
import com.example.weathersnap.domain.model.WeatherSnapshot

interface WeatherRepository {
    suspend fun searchCities(query: String): Result<List<City>>
    suspend fun getWeather(latitude: Double, longitude: Double, cityName: String): Result<WeatherSnapshot>
}
