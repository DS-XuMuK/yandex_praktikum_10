package ru.yandex.buggyweatherapp.data.repository

import android.util.Log
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.yandex.buggyweatherapp.domain.api.RetrofitInstance
import ru.yandex.buggyweatherapp.domain.model.Location
import ru.yandex.buggyweatherapp.domain.model.WeatherData
import ru.yandex.buggyweatherapp.domain.repository.WeatherRepository
import javax.inject.Inject

private const val TAG = "WeatherRepository"

internal class WeatherRepositoryImpl @Inject constructor() : WeatherRepository {

    private val weatherApi = RetrofitInstance.weatherApi

    private var cachedWeatherData: WeatherData? = null

    override suspend fun getWeatherData(location: Location): Result<WeatherData> =
        withContext(Dispatchers.IO) {
            try {
                val response = weatherApi.getCurrentWeather(location.latitude, location.longitude)
                if (response.isSuccessful && response.body() != null) {
                    val weatherData = parseWeatherData(response.body()!!, location)
                    cachedWeatherData = weatherData
                    Result.success(weatherData)
                } else {
                    Result.failure(Exception("API Error: ${response.code()}"))
                }
            } catch (exception: Exception) {
                Log.e(TAG, "Error fetching weather", exception)
                Result.failure(exception)
            }
        }

    override suspend fun getWeatherByCity(cityName: String): Result<WeatherData> =
        withContext(Dispatchers.IO) {
            try {
                val response = weatherApi.getWeatherByCity(cityName)
                if (response.isSuccessful && response.body() != null) {
                    val json = response.body()!!
                    val location = extractLocationFromResponse(json)
                    val weatherData = parseWeatherData(json, location)
                    Result.success(weatherData)
                } else {
                    Result.failure(Exception("Error fetching weather data: ${response.code()}"))
                }
            } catch (exception: Exception) {
                Log.e(TAG, "Error fetching weather by city", exception)
                Result.failure(exception)
            }
        }

    private fun parseWeatherData(json: JsonObject, location: Location): WeatherData {
        val main = json.getAsJsonObject("main")
        val wind = json.getAsJsonObject("wind")
        val sys = json.getAsJsonObject("sys")
        val weather = json.getAsJsonArray("weather").get(0).asJsonObject
        val clouds = json.getAsJsonObject("clouds")

        return WeatherData(
            cityName = json.get("name").asString,
            country = sys.get("country").asString,
            temperature = main.get("temp").asDouble,
            feelsLike = main.get("feels_like").asDouble,
            minTemp = main.get("temp_min").asDouble,
            maxTemp = main.get("temp_max").asDouble,
            humidity = main.get("humidity").asInt,
            pressure = main.get("pressure").asInt,
            windSpeed = wind.get("speed").asDouble,
            windDirection = if (wind.has("deg")) wind.get("deg").asInt else 0,
            description = weather.get("description").asString,
            icon = weather.get("icon").asString,
            cloudiness = clouds.get("all").asInt,
            sunriseTime = sys.get("sunrise").asLong,
            sunsetTime = sys.get("sunset").asLong,
            timezone = json.get("timezone").asInt,
            timestamp = json.get("dt").asLong,
            rawApiData = json.toString(),
            rain = if (json.has("rain") && json.getAsJsonObject("rain").has("1h"))
                json.getAsJsonObject("rain").get("1h").asDouble else null,
            snow = if (json.has("snow") && json.getAsJsonObject("snow").has("1h"))
                json.getAsJsonObject("snow").get("1h").asDouble else null
        )
    }

    private fun extractLocationFromResponse(json: JsonObject): Location {
        val coord = json.getAsJsonObject("coord")
        val lat = coord.get("lat").asDouble
        val lon = coord.get("lon").asDouble
        val name = json.get("name").asString

        return Location(lat, lon, name)
    }
}