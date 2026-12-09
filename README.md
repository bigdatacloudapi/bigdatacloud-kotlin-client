# BigDataCloud Kotlin Client

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-API%2021%2B-green)](library/build.gradle.kts)

Official Kotlin/Android client for BigDataCloud's free client-side reverse geocoding API.

**No API key required.** Uses `api.bigdatacloud.net`.

> This library is for CLIENT-SIDE use only. They resolve the current device's real-time GPS location only. See the [Fair Use Policy](https://www.bigdatacloud.com/docs/article/fair-use-policy-for-free-client-side-reverse-geocoding-api).
>
> For server-side use or when you already have coordinates from another source, use the [keyed Reverse Geocoding API](https://www.bigdatacloud.com/docs/reverse-geocoding/reverse-geocode-to-city-api) and [server-side SDKs](https://www.bigdatacloud.com/docs/sdks) instead.

## Installation

Add to your app's `build.gradle.kts`:

```kotlin
dependencies {
    implementation("com.bigdatacloud:bigdatacloud-client:1.0.1")
}
```

## Permissions

Your app must declare and request at runtime:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

**Note:** The library itself does NOT declare location permissions in its manifest, so your app must add them.

Request permissions from the user at runtime before calling `reverseGeocode()`.

## Quick Start

```kotlin
val client = BigDataCloudClient(context)

// In a coroutine or ViewModel:
lifecycleScope.launch {
    try {
        val response = client.reverseGeocode()
        println("${response.city}, ${response.countryName}")
        println("Source: ${response.lookupSource}") // COORDINATES or IP_GEOLOCATION
    } catch (e: BigDataCloudException) {
        when (e.statusCode) {
            402 -> {
                // Fair-use violation — IP temporarily banned
                Log.e("BDC", "Fair-use policy violation: ${e.message}")
            }
            400 -> {
                // Invalid coordinates
                Log.e("BDC", "Invalid coordinates: ${e.message}")
            }
            else -> {
                // Network or other error
                Log.e("BDC", "Error: ${e.message}")
            }
        }
    }
}
```

## Location Strategy

The client follows a strict location priority:

1. **GPS (fine location)** — `PRIORITY_HIGH_ACCURACY` with fresh fix (maximumAge 0). Always requested first.
2. **Network/cell (coarse location)** — `PRIORITY_BALANCED_POWER_ACCURACY`. Used when FINE is unavailable.
3. **IP-based** — No coordinates sent. Server uses caller's IP. Only when all location is denied. The response's `lookupSource` will be `IP_GEOLOCATION`.

Always check the `lookupSource` field:

```kotlin
val response = client.reverseGeocode()

when (response.lookupSource) {
    LookupSource.COORDINATES -> {
        // GPS or network coordinates were used
        Log.d("BDC", "Accurate location: ${response.city}")
    }
    LookupSource.IP_GEOLOCATION -> {
        // IP fallback — encourage user to grant location permission
        Log.w("BDC", "Using IP location. Grant location permission for better accuracy.")
    }
}
```

## Response Fields

The `ReverseGeocodeResponse` includes:

- `latitude`, `longitude` — Coordinates used or estimated
- `lookupSource` — `COORDINATES` or `IP_GEOLOCATION`
- `localityLanguageRequested` — Requested language (optional)
- `city`, `locality` — City and locality/suburb (optional)
- `postcode`, `plusCode` — Postal code and Plus Code (optional)
- `principalSubdivision`, `principalSubdivisionCode` — State/province (optional)
- `countryName`, `countryCode` — Country (optional)
- `continent`, `continentCode` — Continent (optional)
- `fips` — US FIPS code (optional, US only)
- `csdCode` — Canada CSD code (optional, Canada only)
- `localityInfo` — Administrative and informative areas

Ocean points may return empty strings for most fields.

## Error Handling

```kotlin
try {
    val response = client.reverseGeocode()
    // Use response
} catch (e: BigDataCloudException) {
    when (e.statusCode) {
        400 -> {
            // Invalid coordinates (should not happen with device GPS)
            Log.e("BDC", "Invalid coordinates: ${e.message}")
        }
        402 -> {
            // Fair-use policy violation — IP temporarily banned
            // This happens when the library is misused (e.g. server-side calls,
            // cached coordinates, or excessive requests)
            Log.e("BDC", "Fair-use violation: ${e.message}")
            // Inform user and stop making requests
        }
        0 -> {
            // Network error (no internet, timeout, etc.)
            Log.e("BDC", "Network error: ${e.message}")
        }
        else -> {
            // Other API error
            Log.e("BDC", "API error ${e.statusCode}: ${e.message}")
        }
    }
}
```

## Coroutine Cancellation

The library supports coroutine cancellation. Cancelling the coroutine will also cancel the location request:

```kotlin
val job = lifecycleScope.launch {
    val response = client.reverseGeocode()
    // ...
}

// Cancel the request
job.cancel()
```

## Fair Use Policy

This library uses `api.bigdatacloud.net`, governed by BigDataCloud's [Fair Use Policy](https://www.bigdatacloud.com/docs/article/fair-use-policy-for-free-client-side-reverse-geocoding-api).

**Key rules:**

- **Client-side only.** Requests must originate from the device whose location is being resolved.
- **Real-time coordinates only.** Only the current, live location of the calling device is permitted. Pre-stored, cached, or externally-sourced coordinates are NOT allowed.
- **Fresh fixes only.** The library requests fresh GPS fixes (maximumAge 0).
- **User consent required.** Coordinates must be obtained with the user's permission.

Violations result in a **402 error and temporary IP ban**.

This library enforces these rules by design: it only resolves the current device's location and does not cache or persist coordinates.

## Privacy

Requests to this free endpoint carry no API key, so BigDataCloud cannot link them to any app, website or person. BigDataCloud does not log requests in full; it keeps only limited samples of request data for service monitoring and abuse prevention. See the [BigDataCloud Privacy and Cookie Policy](https://www.bigdatacloud.com/privacy-and-cookie-policy).

The library itself does not log or store coordinates on the device.

## API Documentation

See the full API documentation at:
https://www.bigdatacloud.com/docs/api/free-reverse-geocode-to-city-api

## Requirements

- Android API 21+
- Kotlin coroutines
- Google Play Services Location

## License

MIT — see [LICENSE](LICENSE).
