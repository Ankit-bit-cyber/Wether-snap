package com.example.weathersnap.domain.repository

import com.example.weathersnap.domain.model.WeatherReport
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    fun getAllReports(): Flow<List<WeatherReport>>
    suspend fun saveReport(report: WeatherReport)
    suspend fun deleteReport(id: Int)
    
    suspend fun saveDraft(draft: com.example.weathersnap.presentation.state.CreateReportState)
    suspend fun getDraft(): com.example.weathersnap.presentation.state.CreateReportState?
    suspend fun clearDraft()
}
