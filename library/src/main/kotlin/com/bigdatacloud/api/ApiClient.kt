package com.bigdatacloud.api

import com.bigdatacloud.models.BigDataCloudException
import com.bigdatacloud.models.ReverseGeocodeResponse
import com.bigdatacloud.models.RoamingResponse
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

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
            append("localityLanguage=").append(localityLanguage)
            if (latitude != null && longitude != null) {
                append("&latitude=").append(latitude)
                append("&longitude=").append(longitude)
            }
        }
        val json = get("reverse-geocode-client?$params")
        return parseReverseGeocode(json)
    }

    fun amIRoaming(): RoamingResponse {
        val json = get("am-i-roaming")
        return parseRoaming(json)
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
                throw BigDataCloudException("API error HTTP $code on '$path'", code)
            }
            val body = conn.inputStream.bufferedReader().readText()
            return JSONObject(body)
        } catch (e: BigDataCloudException) {
            throw e
        } catch (e: IOException) {
            throw BigDataCloudException("Network error: ${e.message}")
        } finally {
            conn.disconnect()
        }
    }

    private fun parseReverseGeocode(j: JSONObject): ReverseGeocodeResponse {
        val adminArray = j.optJSONObject("localityInfo")
            ?.optJSONArray("administrative")
        val informativeArray = j.optJSONObject("localityInfo")
            ?.optJSONArray("informative")

        return ReverseGeocodeResponse(
            city = j.optString("city"),
            locality = j.optString("localityName"),
            postcode = j.optString("postcode"),
            plusCode = j.optString("plusCode"),
            principalSubdivision = j.optString("principalSubdivision"),
            principalSubdivisionCode = j.optString("principalSubdivisionCode"),
            countryName = j.optString("countryName"),
            countryCode = j.optString("countryCode"),
            continent = j.optString("continent"),
            continentCode = j.optString("continentCode"),
            isEuropeanUnion = j.optBoolean("isEuropeanUnion"),
            localityInfo = com.bigdatacloud.models.LocalityInfo(
                administrative = adminArray?.let { arr ->
                    (0 until arr.length()).map { i ->
                        val a = arr.getJSONObject(i)
                        com.bigdatacloud.models.AdministrativeArea(
                            name = a.optString("name"),
                            description = a.optString("description"),
                            isoName = a.optString("isoName").takeIf { it.isNotEmpty() },
                            isoCode = a.optString("isoCode").takeIf { it.isNotEmpty() },
                            adminLevel = a.optInt("adminLevel"),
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
                            adminLevel = a.optInt("adminLevel"),
                            order = a.optInt("order")
                        )
                    }
                } ?: emptyList()
            )
        )
    }

    private fun parseRoaming(j: JSONObject): RoamingResponse {
        return RoamingResponse(
            isRoaming = if (j.has("isRoaming")) j.getBoolean("isRoaming") else null,
            roamingCountryCode = j.optString("roamingCountryCode").takeIf { it.isNotEmpty() },
            roamingCountryName = j.optString("roamingCountryName").takeIf { it.isNotEmpty() },
            simRegisteredCountryCode = j.optString("simRegisteredCountryCode").takeIf { it.isNotEmpty() },
            simRegisteredCountryName = j.optString("simRegisteredCountryName").takeIf { it.isNotEmpty() }
        )
    }
}
