package com.bigdatacloud

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import com.bigdatacloud.api.ApiClient
import com.bigdatacloud.models.ReverseGeocodeResponse
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationToken
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.gms.tasks.OnTokenCanceledListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Official Kotlin/Android client for BigDataCloud's free reverse geocoding API.
 *
 * No API key required. Uses `api.bigdatacloud.net`.
 *
 * They resolve the current device's real-time GPS location only.
 * See [Fair Use Policy](https://www.bigdatacloud.com/docs/article/fair-use-policy-for-free-client-side-apis).
 *
 * ## Location strategy
 * 1. **Fine location (GPS)** — always requested first with fresh fix (maximumAge 0).
 * 2. **Coarse location (network/cell)** — used automatically when FINE permission
 *    is denied but COARSE was granted.
 * 3. **IP-based** — only when the user denies all location access. Result's
 *    `lookupSource` will be `IP_GEOLOCATION`. Always inform the user and encourage
 *    them to grant location permission for accurate results.
 *
 * ## Usage
 * ```kotlin
 * val client = BigDataCloudClient(context)
 *
 * // In a coroutine or suspend function:
 * val response = client.reverseGeocode()
 * Log.d("BDC", "${response.city}, ${response.countryName}")
 * Log.d("BDC", "Source: ${response.lookupSource}")
 * ```
 *
 * ## Permissions
 * Your app must declare and request at runtime:
 * ```xml
 * <uses-permission android:name="android.permission.INTERNET" />
 * <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
 * <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
 * ```
 * The library itself does NOT declare location permissions in its manifest,
 * so your app must add them.
 *
 * ## Fair Use
 * This library is for CLIENT-SIDE use only. It resolves the current device's
 * real-time GPS location. Do not cache coordinates or use externally-sourced
 * coordinates with this endpoint. Violations result in HTTP 402 and IP ban.
 *
 * For server-side use, see [BigDataCloud SDKs](https://www.bigdatacloud.com/docs/sdks).
 */
class BigDataCloudClient(
    private val context: Context,
    private val localityLanguage: String = "en"
) {
    private val fusedLocation: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    /**
     * Resolves the device's current location to a readable place name.
     *
     * Requests a fresh GPS fix (maximumAge 0) if FINE_LOCATION is granted,
     * or network location if only COARSE_LOCATION is granted. If all location
     * permissions are denied or unavailable, calls the endpoint with no coordinates
     * (IP geolocation fallback).
     *
     * This function supports coroutine cancellation: cancelling the coroutine
     * will also cancel the location request.
     *
     * @return [ReverseGeocodeResponse] with `lookupSource` indicating how the
     *         location was obtained (COORDINATES or IP_GEOLOCATION).
     * @throws BigDataCloudException on API errors (400, 402, etc.) or network failures.
     */
    suspend fun reverseGeocode(): ReverseGeocodeResponse = withContext(Dispatchers.IO) {
        val location = getCurrentLocation()
        ApiClient.reverseGeocode(
            latitude = location?.latitude,
            longitude = location?.longitude,
            localityLanguage = localityLanguage
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(): android.location.Location? {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) return null

        val priority = if (hasFine)
            Priority.PRIORITY_HIGH_ACCURACY
        else
            Priority.PRIORITY_BALANCED_POWER_ACCURACY

        return suspendCancellableCoroutine { cont ->
            val tokenSource = CancellationTokenSource()
            
            cont.invokeOnCancellation {
                tokenSource.cancel()
            }
            
            val request = CurrentLocationRequest.Builder()
                .setPriority(priority)
                .setMaxUpdateAgeMillis(0)
                .setDurationMillis(10_000L)
                .build()

            fusedLocation.getCurrentLocation(request, tokenSource.token)
                .addOnSuccessListener { location ->
                    if (cont.isActive) {
                        cont.resume(location)
                    }
                }
                .addOnFailureListener { e ->
                    if (cont.isActive) {
                        cont.resume(null)
                    }
                }
                .addOnCanceledListener {
                    if (cont.isActive) {
                        cont.resume(null)
                    }
                }
        }
    }
}
