package com.bigdatacloud.models

/**
 * Describes how the location used for geocoding was obtained.
 * Always prefer [FINE] — [IP_BASED] is a last-resort fallback only.
 */
enum class AccuracyLevel {
    /** GPS coordinates used — highest accuracy. */
    FINE,

    /**
     * Network or cell-tower coordinates used — lower accuracy but still real device location.
     * Only used when fine location permission is denied.
     */
    COARSE,

    /**
     * No coordinates available. The server uses the caller's IP address to estimate location.
     * This is a degraded fallback — not a feature. Always inform the user and encourage
     * them to grant location permission.
     */
    IP_BASED
}

/** Response from the free reverse geocoding endpoint. */
data class ReverseGeocodeResponse(
    val city: String = "",
    /** Locality name (e.g. suburb or district). Mapped from `localityName` in JSON. */
    val locality: String = "",
    val postcode: String = "",
    val plusCode: String = "",
    val principalSubdivision: String = "",
    val principalSubdivisionCode: String = "",
    val countryName: String = "",
    /** ISO 3166-1 alpha-2 country code. */
    val countryCode: String = "",
    val continent: String = "",
    val continentCode: String = "",
    val isEuropeanUnion: Boolean = false,
    val localityInfo: LocalityInfo = LocalityInfo()
)

data class LocalityInfo(
    val administrative: List<AdministrativeArea> = emptyList(),
    val informative: List<AdministrativeArea> = emptyList()
)

data class AdministrativeArea(
    val name: String = "",
    val description: String = "",
    val isoName: String? = null,
    val isoCode: String? = null,
    val adminLevel: Int = 0,
    val order: Int = 0
)

/** Response from the am-i-roaming endpoint. */
data class RoamingResponse(
    /** True when the IP-detected country differs from the SIM's registered country. */
    val isRoaming: Boolean? = null,
    /** Country code detected from the caller's IP address. */
    val roamingCountryCode: String? = null,
    val roamingCountryName: String? = null,
    /** Country code where the SIM is registered. */
    val simRegisteredCountryCode: String? = null,
    val simRegisteredCountryName: String? = null
)

/** A geocoding result together with the accuracy level of the location used. */
data class GeocodeResult(
    /** The resolved location data. */
    val response: ReverseGeocodeResponse,
    /** How the location was determined. */
    val accuracy: AccuracyLevel
)

/** Thrown when the BigDataCloud API returns an error. */
class BigDataCloudException(
    message: String,
    val statusCode: Int = 0
) : Exception(message)
