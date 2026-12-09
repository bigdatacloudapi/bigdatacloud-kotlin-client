package com.bigdatacloud.models


/**
 * Describes how the location used for geocoding was obtained.
 * Mapped from API's `lookupSource` field.
 */
enum class LookupSource {
    /** GPS coordinates were used. */
    COORDINATES,
    
    /** IP geolocation was used as fallback. */
    IP_GEOLOCATION;
    
    companion object {
        fun fromApiString(value: String): LookupSource = when (value) {
            "coordinates" -> COORDINATES
            "ip geolocation" -> IP_GEOLOCATION
            else -> IP_GEOLOCATION
        }
    }
}

/** Response from the free reverse geocoding endpoint. */
data class ReverseGeocodeResponse(
    val latitude: Double,
    val longitude: Double,
    val lookupSource: LookupSource,
    val localityLanguageRequested: String? = null,
    val continent: String? = null,
    val continentCode: String? = null,
    val countryName: String? = null,
    val countryCode: String? = null,
    val principalSubdivision: String? = null,
    val principalSubdivisionCode: String? = null,
    val city: String? = null,
    val locality: String? = null,
    val postcode: String? = null,
    val plusCode: String? = null,
    val fips: String? = null,
    val csdCode: String? = null,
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
    val adminLevel: Int? = null,
    val order: Int = 0
)

/** Thrown when the BigDataCloud API returns an error. */
class BigDataCloudException(
    message: String,
    val statusCode: Int = 0,
    cause: Throwable? = null
) : Exception(message, cause)
