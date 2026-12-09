package com.bigdatacloud.api

import com.bigdatacloud.models.BigDataCloudException
import com.bigdatacloud.models.LookupSource
import com.bigdatacloud.models.ReverseGeocodeResponse
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

private const val BASE_URL = "https://api.bigdatacloud.net/data/"
private const val TIMEOUT_MS = 30_000

/**
 * Internal HTTP client using Android's stdlib HttpURLConnection.
 * No third-party HTTP library needed.
 */
internal object ApiClient {

    fun reverseGeocode(
        latitude: Double?,
        longitude: Double?,
        localityLanguage: String
    ): ReverseGeocodeResponse {
        val params = buildString {
            append("localityLanguage=").append(URLEncoder.encode(localityLanguage, "UTF-8"))
            if (latitude != null && longitude != null) {
                append("&latitude=").append(latitude)
                append("&longitude=").append(longitude)
            }
        }
        val json = get("reverse-geocode-client?$params")
        return parseReverseGeocode(json)
    }

    private fun get(path: String): JSONObject {
        val url = URL("$BASE_URL$path")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = TIMEOUT_MS
        conn.readTimeout = TIMEOUT_MS
        conn.requestMethod = "GET"
        conn.setRequestProperty("Accept", "application/json")

        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                val errorBody = try {
                    conn.errorStream?.bufferedReader()?.readText()
                } catch (e: Exception) {
                    null
                }
                
                throw errorFor(code, errorBody)
            }
            val body = conn.inputStream.bufferedReader().readText()
            return JSONObject(body)
        } catch (e: BigDataCloudException) {
            throw e
        } catch (e: IOException) {
            throw BigDataCloudException("Network error: ${e.message}", 0, e)
        } finally {
            conn.disconnect()
        }
    }

    internal fun errorFor(code: Int, errorBody: String?): BigDataCloudException {
        val errorJson = errorBody?.let { 
            try { JSONObject(it) } catch (e: Exception) { null }
        }
        
        val errorMessage = when (code) {
            400 -> {
                val desc = errorJson?.optString("description") ?: "Invalid coordinates"
                "Invalid coordinates: $desc"
            }
            402 -> {
                "Fair-use policy violation: Your IP has been temporarily banned. " +
                "This endpoint is for client-side use only with real-time GPS coordinates. " +
                "See https://www.bigdatacloud.com/docs/article/fair-use-policy-for-free-client-side-reverse-geocoding-api"
            }
            else -> {
                val desc = errorJson?.optString("description") ?: "API error"
                "API error HTTP $code: $desc"
            }
        }
        
        return BigDataCloudException(errorMessage, code)
    }

    internal fun parseReverseGeocode(j: JSONObject): ReverseGeocodeResponse {
        val adminArray = j.optJSONObject("localityInfo")
            ?.optJSONArray("administrative")
        val informativeArray = j.optJSONObject("localityInfo")
            ?.optJSONArray("informative")

        return ReverseGeocodeResponse(
            latitude = j.optDouble("latitude", 0.0),
            longitude = j.optDouble("longitude", 0.0),
            lookupSource = LookupSource.fromApiString(j.optString("lookupSource", "ip geolocation")),
            localityLanguageRequested = j.optString("localityLanguageRequested").takeIf { it.isNotEmpty() },
            continent = j.optString("continent").takeIf { it.isNotEmpty() },
            continentCode = j.optString("continentCode").takeIf { it.isNotEmpty() },
            countryName = j.optString("countryName").takeIf { it.isNotEmpty() },
            countryCode = j.optString("countryCode").takeIf { it.isNotEmpty() },
            principalSubdivision = j.optString("principalSubdivision").takeIf { it.isNotEmpty() },
            principalSubdivisionCode = j.optString("principalSubdivisionCode").takeIf { it.isNotEmpty() },
            city = j.optString("city").takeIf { it.isNotEmpty() },
            locality = j.optString("locality").takeIf { it.isNotEmpty() },
            postcode = j.optString("postcode").takeIf { it.isNotEmpty() },
            plusCode = j.optString("plusCode").takeIf { it.isNotEmpty() },
            fips = j.optString("fips").takeIf { it.isNotEmpty() },
            csdCode = j.optString("csdCode").takeIf { it.isNotEmpty() },
            localityInfo = com.bigdatacloud.models.LocalityInfo(
                administrative = adminArray?.let { arr ->
                    (0 until arr.length()).map { i ->
                        val a = arr.getJSONObject(i)
                        com.bigdatacloud.models.AdministrativeArea(
                            name = a.optString("name"),
                            description = a.optString("description"),
                            isoName = a.optString("isoName").takeIf { it.isNotEmpty() },
                            isoCode = a.optString("isoCode").takeIf { it.isNotEmpty() },
                            adminLevel = if (a.has("adminLevel")) a.optInt("adminLevel") else null,
                            order = a.optInt("order")
                        )
                    }
                } ?: emptyList(),
                informative = informativeArray?.let { arr ->
                    (0 until arr.length()).map { i ->
                        val a = arr.getJSONObject(i)
                        com.bigdatacloud.models.AdministrativeArea(
                            name = a.optString("name"),
                            description = a.optString("description"),
                            isoName = a.optString("isoName").takeIf { it.isNotEmpty() },
                            isoCode = a.optString("isoCode").takeIf { it.isNotEmpty() },
                            adminLevel = if (a.has("adminLevel")) a.optInt("adminLevel") else null,
                            order = a.optInt("order")
                        )
                    }
                } ?: emptyList()
            )
        )
    }
}
