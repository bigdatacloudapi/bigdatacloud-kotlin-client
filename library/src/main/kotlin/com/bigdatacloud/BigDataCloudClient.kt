package com.bigdatacloud

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.bigdatacloud.api.ApiClient
import com.bigdatacloud.models.*
import com.google.android.gms.location.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Official Kotlin/Android client for BigDataCloud free APIs.
 *
 * No API key required. Uses `api.bigdatacloud.net`.
 *
 * ## Location strategy
 * 1. **Fine location (GPS)** — always requested first. Best accuracy.
 * 2. **Coarse location (network/cell)** — used automatically when GPS accuracy
 *    is reduced or FINE permission was denied but COARSE was granted.
 * 3. **IP-based** — only when the user denies all location access. Always
 *    indicated via [AccuracyLevel.IP_BASED]. Never use as a deliberate shortcut.
 *
 * ## Usage
 * ```kotlin
 * val client = BigDataCloudClient(context)
 *
 * // In a coroutine or suspend function:
 * val result = client.reverseGeocode()
 * Log.d("BDC", "${result.response.city} — accuracy: ${result.accuracy}")
 *
 * val roaming = client.amIRoaming()
 * Log.d("BDC", "Roaming: ${roaming.isRoaming}")
 * ```
 *
 * ## Permissions
 * Add to your `AndroidManifest.xml`:
 * ```xml
 * <uses-permission android:name="android.permission.INTERNET" />
 * <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
 * <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
 * ```
 * Request permissions from the user at runtime before calling [reverseGeocode].
 */
class BigDataCloudClient(
    private val context: Context,
    private val localityLanguage: String = "en"
) {
    private val fusedLocation: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    // MARK: - Reverse Geocoding

    /**
     * Resolves the device's current location to a readable place name.
     *
     * Requests fine GPS location first. Falls back to coarse if FINE is denied
     * but COARSE is granted. If all location is denied, falls back to IP-based
     * geocoding — clearly indicated via [AccuracyLevel.IP_BASED] in the result.
     *
     * > **Important:** If accuracy is [AccuracyLevel.IP_BASED], inform the user
     * > and encourage them to grant location permission. Never present IP-based
     * > results as if they were GPS-based.
     *
     * @return [GeocodeResult] containing the response and accuracy level.
     */
    suspend fun reverseGeocode(): GeocodeResult = withContext(Dispatchers.IO) {
        val location = getBestLocation()
        if (location != null) {
            val accuracy = accuracyLevel(location)
            val response = ApiClient.reverseGeocode(
                latitude = location.latitude,
                longitude = location.longitude,
                localityLanguage = localityLanguage
            )
            GeocodeResult(response, accuracy)
        } else {
            // All location denied — IP-based fallback
            val response = ApiClient.reverseGeocode(
                latitude = null,
                longitude = null,
                localityLanguage = localityLanguage
            )
            GeocodeResult(response, AccuracyLevel.IP_BASED)
        }
    }

    // Fair use — no coordinate override provided intentionally.
    //
    // This API is governed by BigDataCloud's Free Client-Side API Fair Use Policy:
    // https://www.bigdatacloud.com/docs/article/fair-use-policy-for-free-client-side-reverse-geocoding-api
    //
    // Key rules:
    // - Client-side use ONLY. Requests must originate from the device whose location is being resolved.
    // - Real-time coordinates ONLY. Only the current, live location of the calling device is permitted.
    //   Pre-stored, cached, or externally-sourced coordinates are NOT allowed.
    // - Coordinates must be obtained with user consent via platform geolocation APIs (GPS/WiFi).
    //
    // Violations result in a 402 error and IP ban.
    // If your use case doesn't fit, use the server-side API (50,000 free queries/month with an API key):
    // https://www.bigdatacloud.com/docs/sdks

    // MARK: - Roaming Detection

    /**
     * Checks whether the device is currently roaming.
     *
     * Compares the IP-detected country with the SIM's registered country.
     * No location permission required.
     */
    suspend fun amIRoaming(): RoamingResponse = withContext(Dispatchers.IO) {
        ApiClient.amIRoaming()
    }

    // MARK: - Internal location helpers

    @SuppressLint("MissingPermission")
    private suspend fun getBestLocation(): Location? {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) return null

        // Request fine if available, coarse otherwise
        val priority = if (hasFine)
            Priority.PRIORITY_HIGH_ACCURACY      // GPS
        else
            Priority.PRIORITY_BALANCED_POWER_ACCURACY  // Network/cell

        return suspendCancellableCoroutine { cont ->
            val request = CurrentLocationRequest.Builder()
                .setPriority(priority)
                .setMaxUpdateAgeMillis(10_000L)
                .setDurationMillis(10_000L)
                .build()

            fusedLocation.getCurrentLocation(request, null)
                .addOnSuccessListener { location ->
                    cont.resume(location)
                }
                .addOnFailureListener { e ->
                    // Location request failed — fall back to IP
                    cont.resume(null)
                }
        }
    }

    private fun accuracyLevel(location: Location): AccuracyLevel {
        // < 100m horizontal accuracy = fine GPS
        return if (location.accuracy < 100f) AccuracyLevel.FINE else AccuracyLevel.COARSE
    }
}
