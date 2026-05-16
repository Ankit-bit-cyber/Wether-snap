package com.example.weathersnap.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.domain.repository.ReportRepository
import com.example.weathersnap.presentation.state.SavedReportsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SavedReportsViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SavedReportsState(isLoading = true))
    val state: StateFlow<SavedReportsState> = _state.asStateFlow()

    init {
        reportRepository.getAllReports()
            .onEach { reports ->
                _state.update {
                    it.copy(reports = reports, isLoading = false)
                }
            }
            .launchIn(viewModelScope)
    }
}
