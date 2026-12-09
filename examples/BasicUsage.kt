/**
 * BigDataCloud Kotlin Client — Usage Examples
 * These snippets are designed for an Android Activity or ViewModel.
 */

import android.Manifest
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bigdatacloud.BigDataCloudClient
import com.bigdatacloud.models.BigDataCloudException
import com.bigdatacloud.models.LookupSource
import kotlinx.coroutines.launch

class ExampleActivity : AppCompatActivity() {

    private lateinit var client: BigDataCloudClient

    // Step 1: Request location permissions at runtime
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Fine or coarse granted — proceed with geocoding
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            resolveLocation()
        } else {
            // User denied all location — client will use IP-based fallback
            resolveLocation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        client = BigDataCloudClient(this, localityLanguage = "en")

        // Request location permissions
        locationPermissionRequest.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    private fun resolveLocation() {
        lifecycleScope.launch {
            try {
                // Get current location and reverse geocode it
                val response = client.reverseGeocode()

                // Check how the location was obtained
                val sourceLabel = when (response.lookupSource) {
                    LookupSource.COORDINATES -> "GPS/Network location"
                    LookupSource.IP_GEOLOCATION -> "IP-based location (grant location permission for accuracy)"
                }

                Log.d("BDC", "${response.city}, ${response.countryName} ($sourceLabel)")
                Log.d("BDC", "Locality: ${response.locality}")
                Log.d("BDC", "Postcode: ${response.postcode}")
                Log.d("BDC", "Plus Code: ${response.plusCode}")
                Log.d("BDC", "Coordinates: ${response.latitude}, ${response.longitude}")

                // Warn user if IP fallback was used
                if (response.lookupSource == LookupSource.IP_GEOLOCATION) {
                    Log.w("BDC", "Using IP location. Grant location permission for better accuracy.")
                }

            } catch (e: BigDataCloudException) {
                when (e.statusCode) {
                    400 -> {
                        Log.e("BDC", "Invalid coordinates: ${e.message}")
                    }
                    402 -> {
                        Log.e("BDC", "Fair-use policy violation: ${e.message}")
                        // This should not happen with normal client-side use
                        // If you see this, check that you're not caching coordinates
                        // or making server-side requests
                    }
                    0 -> {
                        Log.e("BDC", "Network error: ${e.message}")
                    }
                    else -> {
                        Log.e("BDC", "API error ${e.statusCode}: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                Log.e("BDC", "Unexpected error: ${e.message}")
            }
        }
    }
}

// Example: Cancellable location resolution
suspend fun resolveCancellable(client: BigDataCloudClient) {
    val job = kotlinx.coroutines.GlobalScope.launch {
        val response = client.reverseGeocode()
        println("${response.city}, ${response.countryName}")
    }
    
    // Cancel the request if needed
    // job.cancel()
}

// Fair Use Policy:
// https://www.bigdatacloud.com/docs/article/fair-use-policy-for-free-client-side-reverse-geocoding-api
//
// This library resolves the current device's real-time GPS location only.
// Pre-stored, cached, or externally-sourced coordinates are NOT allowed and
// will result in a 402 error and temporary IP ban.
//
// For server-side use, see the keyed BigDataCloud API and SDKs:
// https://www.bigdatacloud.com/docs/sdks
