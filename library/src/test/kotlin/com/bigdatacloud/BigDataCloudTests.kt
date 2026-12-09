package com.bigdatacloud

import com.bigdatacloud.api.ApiClient
import com.bigdatacloud.models.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for API parsing with recorded fixtures.
 * Run with: ./gradlew test
 * 
 * These tests do NOT hit the live API — they use recorded responses.
 */
class BigDataCloudTests {

    @Test
    fun `Parse Adelaide coordinates response`() {
        val json = JSONObject(
            """
            {
                "latitude": -34.9285,
                "longitude": 138.6007,
                "lookupSource": "coordinates",
                "localityLanguageRequested": "en",
                "continent": "Oceania",
                "continentCode": "OC",
                "countryName": "Australia",
                "countryCode": "AU",
                "principalSubdivision": "South Australia",
                "principalSubdivisionCode": "AU-SA",
                "city": "Adelaide",
                "locality": "Adelaide city centre",
                "postcode": "5000",
                "plusCode": "4QQW3JC2+J7",
                "localityInfo": {
                    "administrative": [
                        {
                            "name": "Australia",
                            "description": "country in Oceania",
                            "isoName": "Australia",
                            "isoCode": "AU",
                            "adminLevel": 2,
                            "order": 1
                        },
                        {
                            "name": "South Australia",
                            "description": "state of Australia",
                            "isoName": "South Australia",
                            "isoCode": "AU-SA",
                            "adminLevel": 4,
                            "order": 2
                        }
                    ],
                    "informative": [
                        {
                            "name": "Adelaide",
                            "description": "capital city of South Australia, Australia",
                            "order": 3
                        }
                    ]
                }
            }
            """.trimIndent()
        )

        val response = parseReverseGeocodeForTest(json)

        assertEquals(-34.9285, response.latitude, 0.0001)
        assertEquals(138.6007, response.longitude, 0.0001)
        assertEquals(LookupSource.COORDINATES, response.lookupSource)
        assertEquals("en", response.localityLanguageRequested)
        assertEquals("Adelaide", response.city)
        assertEquals("Adelaide city centre", response.locality)
        assertEquals("5000", response.postcode)
        assertEquals("4QQW3JC2+J7", response.plusCode)
        assertEquals("AU", response.countryCode)
        assertEquals("Australia", response.countryName)
        assertEquals("AU-SA", response.principalSubdivisionCode)
        
        assertEquals(2, response.localityInfo.administrative.size)
        assertEquals("Australia", response.localityInfo.administrative[0].name)
        assertEquals(2, response.localityInfo.administrative[0].adminLevel)
        assertEquals("South Australia", response.localityInfo.administrative[1].name)
        
        assertEquals(1, response.localityInfo.informative.size)
        assertEquals("Adelaide", response.localityInfo.informative[0].name)
        assertNull(response.localityInfo.informative[0].adminLevel)
    }

    @Test
    fun `Parse ocean point with empty fields`() {
        val json = JSONObject(
            """
            {
                "latitude": -35.5,
                "longitude": 140.0,
                "lookupSource": "coordinates",
                "localityLanguageRequested": "en",
                "continent": "",
                "continentCode": "",
                "countryName": "",
                "countryCode": "",
                "principalSubdivision": "",
                "principalSubdivisionCode": "",
                "city": "",
                "locality": "",
                "postcode": "",
                "plusCode": "",
                "localityInfo": {
                    "administrative": [],
                    "informative": []
                }
            }
            """.trimIndent()
        )

        val response = parseReverseGeocodeForTest(json)

        assertEquals(LookupSource.COORDINATES, response.lookupSource)
        assertNull(response.city)
        assertNull(response.locality)
        assertNull(response.countryCode)
        assertEquals(0, response.localityInfo.administrative.size)
        assertEquals(0, response.localityInfo.informative.size)
    }

    @Test
    fun `Parse IP geolocation response`() {
        val json = JSONObject(
            """
            {
                "latitude": 37.7749,
                "longitude": -122.4194,
                "lookupSource": "ip geolocation",
                "localityLanguageRequested": "en",
                "continent": "North America",
                "continentCode": "NA",
                "countryName": "United States of America",
                "countryCode": "US",
                "principalSubdivision": "California",
                "principalSubdivisionCode": "US-CA",
                "city": "San Francisco",
                "locality": "San Francisco",
                "postcode": "",
                "plusCode": "849VQFG5+QG",
                "localityInfo": {
                    "administrative": [],
                    "informative": []
                }
            }
            """.trimIndent()
        )

        val response = parseReverseGeocodeForTest(json)

        assertEquals(LookupSource.IP_GEOLOCATION, response.lookupSource)
        assertEquals("San Francisco", response.city)
        assertEquals("US", response.countryCode)
    }

    @Test
    fun `BigDataCloudException carries status code`() {
        val exception = BigDataCloudException("Test error", 400)
        
        assertEquals("Test error", exception.message)
        assertEquals(400, exception.statusCode)
    }

    @Test
    fun `LookupSource fromApiString maps correctly`() {
        assertEquals(LookupSource.COORDINATES, LookupSource.fromApiString("coordinates"))
        assertEquals(LookupSource.IP_GEOLOCATION, LookupSource.fromApiString("ip geolocation"))
        assertEquals(LookupSource.IP_GEOLOCATION, LookupSource.fromApiString("unknown"))
    }

    @Test
    fun `Parse response with optional FIPS and CSD codes`() {
        val json = JSONObject(
            """
            {
                "latitude": 40.7128,
                "longitude": -74.0060,
                "lookupSource": "coordinates",
                "localityLanguageRequested": "en",
                "countryCode": "US",
                "city": "New York",
                "locality": "Manhattan",
                "fips": "36061",
                "localityInfo": {
                    "administrative": [],
                    "informative": []
                }
            }
            """.trimIndent()
        )

        val response = parseReverseGeocodeForTest(json)

        assertEquals("36061", response.fips)
        assertNull(response.csdCode)
    }

    @Test
    fun `Parse response with missing optional fields`() {
        val json = JSONObject(
            """
            {
                "latitude": 0.0,
                "longitude": 0.0,
                "lookupSource": "coordinates",
                "localityInfo": {
                    "administrative": [],
                    "informative": []
                }
            }
            """.trimIndent()
        )

        val response = parseReverseGeocodeForTest(json)

        assertNull(response.localityLanguageRequested)
        assertNull(response.continent)
        assertNull(response.city)
        assertNull(response.postcode)
    }

    @Test
    fun `Administrative area with no adminLevel`() {
        val json = JSONObject(
            """
            {
                "latitude": 0.0,
                "longitude": 0.0,
                "lookupSource": "coordinates",
                "localityInfo": {
                    "administrative": [],
                    "informative": [
                        {
                            "name": "Test Area",
                            "description": "Test description",
                            "order": 1
                        }
                    ]
                }
            }
            """.trimIndent()
        )

        val response = parseReverseGeocodeForTest(json)

        assertEquals(1, response.localityInfo.informative.size)
        assertEquals("Test Area", response.localityInfo.informative[0].name)
        assertNull(response.localityInfo.informative[0].adminLevel)
    }

    // Helper method that mimics ApiClient's parsing logic for testing
    private fun parseReverseGeocodeForTest(j: JSONObject): ReverseGeocodeResponse {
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
            localityInfo = LocalityInfo(
                administrative = adminArray?.let { arr ->
                    (0 until arr.length()).map { i ->
                        val a = arr.getJSONObject(i)
                        AdministrativeArea(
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
                        AdministrativeArea(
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
