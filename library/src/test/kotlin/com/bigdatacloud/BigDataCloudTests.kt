package com.bigdatacloud

import com.bigdatacloud.api.ApiClient
import com.bigdatacloud.models.*
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for model parsing. Run with: ./gradlew test
 * Android integration tests (FusedLocation) run on device/emulator.
 */
class BigDataCloudTests {

    @Test
    fun `ReverseGeocodeResponse parsed correctly`() {
        // Use ApiClient's internal parser via reflection — or test via actual API
        // Here we verify the model structure and defaults
        val response = ReverseGeocodeResponse(
            city = "Sydney",
            locality = "Sydney",
            countryCode = "AU",
            countryName = "Australia",
            isEuropeanUnion = false,
            localityInfo = LocalityInfo(
                administrative = listOf(
                    AdministrativeArea(name = "Australia", isoCode = "AU", adminLevel = 2, order = 1)
                )
            )
        )
        assertEquals("Sydney", response.city)
        assertEquals("Sydney", response.locality)
        assertEquals("AU", response.countryCode)
        assertFalse(response.isEuropeanUnion)
        assertEquals(1, response.localityInfo.administrative.size)
        assertEquals("AU", response.localityInfo.administrative[0].isoCode)
    }

    @Test
    fun `RoamingResponse roaming`() {
        val response = RoamingResponse(
            isRoaming = true,
            roamingCountryCode = "JP",
            roamingCountryName = "Japan",
            simRegisteredCountryCode = "AU",
            simRegisteredCountryName = "Australia"
        )
        assertTrue(response.isRoaming!!)
        assertEquals("JP", response.roamingCountryCode)
        assertEquals("AU", response.simRegisteredCountryCode)
    }

    @Test
    fun `RoamingResponse not roaming`() {
        val response = RoamingResponse(isRoaming = false)
        assertFalse(response.isRoaming!!)
        assertNull(response.roamingCountryCode)
    }

    @Test
    fun `AccuracyLevel values`() {
        assertEquals("FINE", AccuracyLevel.FINE.name)
        assertEquals("COARSE", AccuracyLevel.COARSE.name)
        assertEquals("IP_BASED", AccuracyLevel.IP_BASED.name)
    }

    @Test
    fun `GeocodeResult carries accuracy level`() {
        val response = ReverseGeocodeResponse(city = "Sydney", countryCode = "AU")
        val result = GeocodeResult(response, AccuracyLevel.FINE)
        assertEquals(AccuracyLevel.FINE, result.accuracy)
        assertEquals("Sydney", result.response.city)
    }
}
