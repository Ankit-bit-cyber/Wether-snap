package com.example.weathersnap.data.repository

import com.example.weathersnap.data.mapper.toDomain
import com.example.weathersnap.data.remote.api.GeocodingApi
import com.example.weathersnap.data.remote.api.WeatherApi
import com.example.weathersnap.domain.model.City
import com.example.weathersnap.domain.model.WeatherSnapshot
import com.example.weathersnap.domain.repository.WeatherRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val geocodingApi: GeocodingApi,
    private val weatherApi: WeatherApi
) : WeatherRepository {

    // In-memory cache for city suggestions
    private val cityCache = mutableMapOf<String, List<City>>()

    override suspend fun searchCities(query: String): Result<List<City>> {
        val normalizedQuery = query.trim().lowercase()
        cityCache[normalizedQuery]?.let { return Result.success(it) }

        return try {
            val response = geocodingApi.searchCities(query)
            val cities = response.results?.map { it.toDomain() } ?: emptyList()
            cityCache[normalizedQuery] = cities
            Result.success(cities)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getWeather(
        latitude: Double,
        longitude: Double,
        cityName: String
    ): Result<WeatherSnapshot> {
        return try {
            val response = weatherApi.getWeather(latitude, longitude)
            val current = response.current
                ?: return Result.failure(Exception("No weather data available"))
            Result.success(current.toDomain(cityName, latitude, longitude))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
