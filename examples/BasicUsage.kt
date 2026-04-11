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
import com.bigdatacloud.models.AccuracyLevel
import kotlinx.coroutines.launch

class ExampleActivity : AppCompatActivity() {

    private lateinit var client: BigDataCloudClient

    // Step 1: Request fine location permission at runtime
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Fine or coarse granted — proceed with geocoding
        // The client handles whichever is available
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

        // Request fine location first — never skip straight to coarse or IP
        locationPermissionRequest.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    private fun resolveLocation() {
        lifecycleScope.launch {
            try {
                // Example 1: Automatic — GPS first, coarse fallback, IP if denied
                val result = client.reverseGeocode()

                // Always show the user what accuracy level is in use
                val accuracyLabel = when (result.accuracy) {
                    AccuracyLevel.FINE -> "GPS location"
                    AccuracyLevel.COARSE -> "Approximate location"
                    AccuracyLevel.IP_BASED -> "IP-based location — enable location for better accuracy"
                }

                Log.d("BDC", "${result.response.city}, ${result.response.countryName} ($accuracyLabel)")
                Log.d("BDC", "Subdivision: ${result.response.principalSubdivision}")

            } catch (e: Exception) {
                Log.e("BDC", "Geocoding failed: ${e.message}")
            }
        }
    }
}

// Example 2: Using known coordinates
suspend fun geocodeKnownCoordinates(client: BigDataCloudClient) {
    // Pass the accuracy that reflects how you obtained the coordinates
    val result = client.reverseGeocode(
        latitude = -33.8688,
        longitude = 151.2093,
        accuracy = AccuracyLevel.FINE  // or COARSE if from network/cell
    )
    println("${result.response.city}, ${result.response.countryName} (${result.accuracy})")

// Example 3: Roaming detection (no location permission needed)
suspend fun checkRoaming(client: BigDataCloudClient) {
    val roaming = client.amIRoaming()
    if (roaming.isRoaming == true) {
        println("Roaming in ${roaming.roamingCountryName}")
        println("Home: ${roaming.simRegisteredCountryName}")
    } else {
        println("Not roaming")
    }
}
