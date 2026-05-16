package com.example.weathersnap.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.domain.model.City
import com.example.weathersnap.domain.repository.WeatherRepository
import com.example.weathersnap.presentation.state.WeatherScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherScreenState())
    val state: StateFlow<WeatherScreenState> = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        _searchQuery
            .debounce(400)
            .distinctUntilChanged()
            .filter { it.length > 2 }
            .onEach { query -> fetchCitySuggestions(query) }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        _state.update {
            it.copy(
                searchQuery = query,
                citySuggestions = if (query.length <= 2) emptyList() else it.citySuggestions,
                suggestionError = null
            )
        }
        _searchQuery.value = query
    }

    private fun fetchCitySuggestions(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(isSuggestionsLoading = true, suggestionError = null) }
            weatherRepository.searchCities(query).fold(
                onSuccess = { cities ->
                    _state.update {
                        it.copy(citySuggestions = cities, isSuggestionsLoading = false)
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isSuggestionsLoading = false,
                            suggestionError = error.message ?: "Failed to fetch cities"
                        )
                    }
                }
            )
        }
    }

    fun onCitySelected(city: City) {
        _state.update {
            it.copy(
                selectedCity = city,
                searchQuery = city.displayName,
                citySuggestions = emptyList(),
                weatherSnapshot = null,
                weatherError = null
            )
        }
        fetchWeather(city)
    }

    private fun fetchWeather(city: City) {
        viewModelScope.launch {
            _state.update { it.copy(isWeatherLoading = true, weatherError = null) }
            weatherRepository.getWeather(city.latitude, city.longitude, city.name).fold(
                onSuccess = { snapshot ->
                    _state.update {
                        it.copy(weatherSnapshot = snapshot, isWeatherLoading = false)
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isWeatherLoading = false,
                            weatherError = error.message ?: "Failed to fetch weather"
                        )
                    }
                }
            )
        }
    }

    fun clearWeather() {
        _state.update {
            it.copy(
                searchQuery = "",
                citySuggestions = emptyList(),
                selectedCity = null,
                weatherSnapshot = null,
                weatherError = null
            )
        }
        _searchQuery.value = ""
    }
}
