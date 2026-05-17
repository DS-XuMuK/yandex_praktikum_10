package ru.yandex.buggyweatherapp.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.domain.model.Location
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository
import ru.yandex.buggyweatherapp.presentation.model.WeatherScreenState
import javax.inject.Inject

private const val REFRESH_DELAY_MS = 60000L

@HiltViewModel
internal class WeatherViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _weatherScreenState = MutableStateFlow<WeatherScreenState>(WeatherScreenState.Loading)
    val weatherScreenState: StateFlow<WeatherScreenState> = _weatherScreenState.asStateFlow()

    private val _currentLocationState = MutableStateFlow<Location?>(null)
    val currentLocationState: StateFlow<Location?> = _currentLocationState.asStateFlow()

    private val _cityNameState = MutableStateFlow<String?>(null)
    val cityNameState: StateFlow<String?> = _cityNameState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        fetchCurrentLocationWeather()
        startAutoRefresh()
    }

    fun fetchCurrentLocationWeather() {
        _weatherScreenState.update { WeatherScreenState.Loading }

        locationRepository.getCurrentLocation { location ->
            if (location != null) {
                _currentLocationState.update { location }

                val cityNameFromLocation = locationRepository.getCityNameFromLocation(location)
                _cityNameState.update { cityNameFromLocation }

                getWeatherForLocation(location)
            } else {
                _weatherScreenState.update {
                    WeatherScreenState.Error(context.getString(R.string.location_error))
                }
            }
        }
    }

    fun getWeatherForLocation(location: Location) {
        _weatherScreenState.update { WeatherScreenState.Loading }

        viewModelScope.launch {
            val result = weatherRepository.getWeatherData(location)
            result.getOrNull()?.let { data ->
                _weatherScreenState.update { WeatherScreenState.Success(data) }
            } ?: result.exceptionOrNull()?.let { exception ->
                _weatherScreenState.update {
                    WeatherScreenState.Error(exception.message ?: context.getString(R.string.unknown_error))
                }
            }
        }
    }

    fun searchWeatherByCity(city: String) {
        if (city.isBlank()) {
            _weatherScreenState.update { WeatherScreenState.Error(context.getString(R.string.city_name_error)) }
            return
        }

        _weatherScreenState.update { WeatherScreenState.Loading }

        viewModelScope.launch {
            val result = weatherRepository.getWeatherByCity(city)
            result.getOrNull()?.let { data ->
                _weatherScreenState.update { WeatherScreenState.Success(data) }
                _cityNameState.update { data.cityName }
                _currentLocationState.update { Location(0.0, 0.0, data.cityName) }
            } ?: result.exceptionOrNull()?.let { exception ->
                _weatherScreenState.update { WeatherScreenState.Error(exception.message ?: context.getString(R.string.unknown_error)) }
            }
        }
    }

    private fun startAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            _currentLocationState.value?.let {
                getWeatherForLocation(it)
            }
            delay(REFRESH_DELAY_MS)
        }
    }

    fun toggleFavorite() {
        (_weatherScreenState.value as? WeatherScreenState.Success)?.let { successState ->
            _weatherScreenState.update {
                WeatherScreenState.Success(
                    successState.weatherData.copy(
                        isFavorite = !successState.weatherData.isFavorite
                    )
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        refreshJob?.cancel()
    }
}