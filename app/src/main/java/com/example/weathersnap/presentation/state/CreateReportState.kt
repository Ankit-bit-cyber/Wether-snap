package com.example.weathersnap.presentation.state

import com.example.weathersnap.domain.model.WeatherSnapshot

data class CreateReportState(
    val weatherSnapshot: WeatherSnapshot? = null,
    val capturedImagePath: String? = null,
    val notes: String = "",
    val originalImageSize: Long = 0L,
    val compressedImageSize: Long = 0L,
    val isSaving: Boolean = false,
    val saveError: String? = null,
    val saveSuccess: Boolean = false
)
