package com.example.weathersnap.presentation.state

import com.example.weathersnap.domain.model.WeatherReport

data class SavedReportsState(
    val reports: List<WeatherReport> = emptyList(),
    val isLoading: Boolean = false
)
