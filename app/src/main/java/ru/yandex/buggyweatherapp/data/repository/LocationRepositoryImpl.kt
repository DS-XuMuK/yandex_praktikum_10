package ru.yandex.buggyweatherapp.data.repository

import android.content.Context
import android.location.Geocoder
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import ru.yandex.buggyweatherapp.domain.model.Location
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import java.util.Locale
import javax.inject.Inject

private const val TAG = "LocationRepository"
private const val LOCATION_REQUEST_INTERVAL_MS = 10000L
private const val LOCATION_REQUEST_MIN_UPDATE_INTERVAL_MS = 5000L

internal class LocationRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient,
) : LocationRepository {
    private var currentLocation: Location? = null

    private var locationCallback: ((Location?) -> Unit)? = null

    override fun getCurrentLocation(callback: (Location?) -> Unit) {
        try {
            locationCallback = callback
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        val userLocation = Location(
                            latitude = location.latitude,
                            longitude = location.longitude,
                        )
                        currentLocation = userLocation
                        callback(userLocation)
                    } else {
                        requestLocationUpdates(callback)
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error getting location", exception)
                    callback(null)
                }
        } catch (exception: SecurityException) {
            Log.e(TAG, "Location permission not granted", exception)
            callback(null)
        }
    }

    private fun requestLocationUpdates(callback: (Location?) -> Unit) {
        try {
            val locationRequest = LocationRequest.Builder(
                /* priority = */ Priority.PRIORITY_HIGH_ACCURACY,
                /* intervalMillis = */ LOCATION_REQUEST_INTERVAL_MS,
            )
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(LOCATION_REQUEST_MIN_UPDATE_INTERVAL_MS)
                .build()

            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        val userLocation = Location(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                        currentLocation = userLocation
                        callback(userLocation)
                    }
                }
            }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (exception: SecurityException) {
            Log.e(TAG, "Location permission not granted", exception)
            callback(null)
        }
    }

    override fun getCityNameFromLocation(location: Location): String? {
        try {
            val geocoder = Geocoder(context, Locale.getDefault())

            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)

            return if (!addresses.isNullOrEmpty()) {
                val address = addresses.first()
                address.locality ?: (address.subAdminArea ?: address.adminArea)
            } else {
                null
            }
        } catch (exception: Exception) {
            Log.e(TAG, "Error getting city name", exception)
            return null
        }
    }
}