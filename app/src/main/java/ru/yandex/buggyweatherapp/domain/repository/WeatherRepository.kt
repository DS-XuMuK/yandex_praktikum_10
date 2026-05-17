package ru.yandex.buggyweatherapp.domain.repository

import ru.yandex.buggyweatherapp.domain.model.Location
import ru.yandex.buggyweatherapp.domain.model.WeatherData

internal interface WeatherRepository {
    suspend fun getWeatherData(location: Location): Result<WeatherData>
    suspend fun getWeatherByCity(cityName: String): Result<WeatherData>
}