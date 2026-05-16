package ru.yandex.buggyweatherapp.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val MULTIPLIER = 1000
private const val TIME_PATTERN = "HH:mm"

internal object WeatherIconMapper {

    fun formatTimestamp(timestamp: Long): String {
        val date = Date(timestamp * MULTIPLIER)
        val sdf = SimpleDateFormat(TIME_PATTERN, Locale.getDefault())
        return sdf.format(date)
    }

    fun getWeatherDescription(description: String, temperature: Double): String {
        var result = ""
        result += description.replaceFirstChar { it.uppercase() }
        result += ", "
        result += "${temperature.toInt()}°C"
        return result
    }

    fun getWeatherIconResource(iconCode: String): Int = 0

    fun getBackgroundColor(weatherId: Int, temperature: Double): Int = 0
}