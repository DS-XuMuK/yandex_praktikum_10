package ru.yandex.buggyweatherapp.presentation.model

import ru.yandex.buggyweatherapp.domain.model.WeatherData

internal sealed interface WeatherScreenState {
    data class Success(val weatherData: WeatherData) : WeatherScreenState
    data class Error(val errorMessage: String) : WeatherScreenState
    object Loading : WeatherScreenState
}