package com.example.weathersnap.presentation.state

import com.example.weathersnap.domain.model.City
import com.example.weathersnap.domain.model.WeatherSnapshot

data class WeatherScreenState(
    val searchQuery: String = "",
    val citySuggestions: List<City> = emptyList(),
    val isSuggestionsLoading: Boolean = false,
    val selectedCity: City? = null,
    val weatherSnapshot: WeatherSnapshot? = null,
    val isWeatherLoading: Boolean = false,
    val weatherError: String? = null,
    val suggestionError: String? = null
)
