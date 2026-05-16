package com.example.weathersnap.data.repository

import com.example.weathersnap.data.local.dao.WeatherReportDao
import com.example.weathersnap.data.mapper.toDomain
import com.example.weathersnap.data.mapper.toEntity
import com.example.weathersnap.domain.model.WeatherReport
import com.example.weathersnap.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val dao: WeatherReportDao
) : ReportRepository {

    override fun getAllReports(): Flow<List<WeatherReport>> =
        dao.getAllReports().map { entities -> entities.map { it.toDomain() } }

    override suspend fun saveReport(report: WeatherReport) {
        dao.insertReport(report.toEntity())
    }

    override suspend fun deleteReport(id: Int) {
        dao.deleteReport(id)
    }

    override suspend fun saveDraft(draft: com.example.weathersnap.presentation.state.CreateReportState) {
        val snapshot = draft.weatherSnapshot ?: return
        val entity = com.example.weathersnap.data.local.entity.DraftReportEntity(
            cityName = snapshot.cityName,
            latitude = snapshot.latitude,
            longitude = snapshot.longitude,
            temperature = snapshot.temperature,
            condition = snapshot.condition,
            humidity = snapshot.humidity,
            windSpeed = snapshot.windSpeed,
            pressure = snapshot.pressure,
            notes = draft.notes,
            imagePath = draft.capturedImagePath,
            originalImageSize = draft.originalImageSize,
            compressedImageSize = draft.compressedImageSize
        )
        dao.insertDraft(entity)
    }

    override suspend fun getDraft(): com.example.weathersnap.presentation.state.CreateReportState? {
        val entity = dao.getDraft() ?: return null
        return com.example.weathersnap.presentation.state.CreateReportState(
            weatherSnapshot = com.example.weathersnap.domain.model.WeatherSnapshot(
                cityName = entity.cityName,
                latitude = entity.latitude,
                longitude = entity.longitude,
                temperature = entity.temperature,
                condition = entity.condition,
                humidity = entity.humidity,
                windSpeed = entity.windSpeed,
                pressure = entity.pressure
            ),
            capturedImagePath = entity.imagePath,
            notes = entity.notes,
            originalImageSize = entity.originalImageSize,
            compressedImageSize = entity.compressedImageSize
        )
    }

    override suspend fun clearDraft() {
        dao.clearDraft()
    }
}
