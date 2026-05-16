package ru.yandex.buggyweatherapp.utils

import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.CopyOnWriteArrayList

private const val REQUEST_LOCATION_MIN_TIME_MS = 5000L
private const val REQUEST_LOCATION_MIN_DISTANCE_M = 10f
private const val TAG = "LocationTracker"

internal class LocationTracker(
    @param:ApplicationContext private val context: Context,
) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val listeners = CopyOnWriteArrayList<(ru.yandex.buggyweatherapp.domain.model.Location) -> Unit>()

    private val locationListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {

            val newLocation = ru.yandex.buggyweatherapp.domain.model.Location(
                latitude = location.latitude,
                longitude = location.longitude
            )


            notifyListeners(newLocation)
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        }

        override fun onProviderEnabled(provider: String) {}

        override fun onProviderDisabled(provider: String) {}
    }

    fun startTracking() {
        try {

            locationManager.requestLocationUpdates(
                /* provider = */ LocationManager.GPS_PROVIDER,
                /* minTimeMs = */ REQUEST_LOCATION_MIN_TIME_MS, // 5 секунд
                /* minDistanceM = */ REQUEST_LOCATION_MIN_DISTANCE_M, // 10 метров
                /* listener = */ locationListener
            )
        } catch (exception: SecurityException) {
            Log.e(TAG, "Permission denied", exception)
        } catch (exception: Exception) {
            Log.e(TAG, "Error starting location tracking", exception)
        }
    }

    fun addListener(listener: (ru.yandex.buggyweatherapp.domain.model.Location) -> Unit) {
        listeners.add(listener)
    }

    private fun notifyListeners(location: ru.yandex.buggyweatherapp.domain.model.Location) {

        Handler(Looper.getMainLooper()).post {
            for (listener in listeners) {
                listener(location)
            }
        }
    }
}