package com.example.weathersnap.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.domain.model.WeatherReport
import com.example.weathersnap.domain.model.WeatherSnapshot
import com.example.weathersnap.domain.repository.ReportRepository
import com.example.weathersnap.presentation.state.CreateReportState
import com.example.weathersnap.utils.ImageUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(CreateReportState())
    val state: StateFlow<CreateReportState> = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val draft = reportRepository.getDraft()
            if (draft != null) {
                withContext(Dispatchers.Main) {
                    _state.value = draft
                }
            }
        }
    }

    private fun saveDraft() {
        viewModelScope.launch(Dispatchers.IO) {
            reportRepository.saveDraft(_state.value)
        }
    }

    fun initWithSnapshot(snapshot: WeatherSnapshot) {
        if (_state.value.weatherSnapshot == null) {
            _state.update { it.copy(weatherSnapshot = snapshot) }
            saveDraft()
        }
    }

    fun onImageCaptured(imagePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val oldImagePath = _state.value.capturedImagePath
                if (oldImagePath != null) {
                    ImageUtils.deleteTempFile(oldImagePath)
                }
                
                val sourceFile = java.io.File(imagePath)
                val result = ImageUtils.compressImage(context, sourceFile)
                // Delete original uncompressed photo from camera to save space
                try {
                    sourceFile.delete()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                withContext(Dispatchers.Main) {
                    _state.update {
                        it.copy(
                            capturedImagePath = result.compressedFile.absolutePath,
                            originalImageSize = result.originalSize,
                            compressedImageSize = result.compressedSize
                        )
                    }
                    saveDraft()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _state.update { it.copy(saveError = "Image compression failed: ${e.message}") }
                }
            }
        }
    }

    fun onNotesChanged(notes: String) {
        _state.update { it.copy(notes = notes) }
        saveDraft()
    }

    fun saveReport() {
        val snapshot = _state.value.weatherSnapshot ?: return
        val imagePath = _state.value.capturedImagePath ?: return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, saveError = null) }
            try {
                val report = WeatherReport(
                    cityName = snapshot.cityName,
                    temperature = snapshot.temperature,
                    condition = snapshot.condition,
                    humidity = snapshot.humidity,
                    windSpeed = snapshot.windSpeed,
                    pressure = snapshot.pressure,
                    notes = _state.value.notes,
                    imagePath = imagePath,
                    originalImageSize = _state.value.originalImageSize,
                    compressedImageSize = _state.value.compressedImageSize,
                    timestamp = System.currentTimeMillis()
                )
                withContext(Dispatchers.IO) {
                    reportRepository.saveReport(report)
                    reportRepository.clearDraft()
                    // Cleanup old draft temp files is not strictly needed for final save because the saved report entity now points to it.
                    // Actually, since the saved report references the same imagePath, we shouldn't delete it here.
                }
                _state.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        saveError = e.message ?: "Failed to save report"
                    )
                }
            }
        }
    }

    fun discardDraft() {
        viewModelScope.launch(Dispatchers.IO) {
            _state.value.capturedImagePath?.let { ImageUtils.deleteTempFile(it) }
            reportRepository.clearDraft()
        }
    }

    fun resetSaveSuccess() {
        _state.update { it.copy(saveSuccess = false) }
    }
}
