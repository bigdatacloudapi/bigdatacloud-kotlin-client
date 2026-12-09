# Changelog

All notable changes to the BigDataCloud Kotlin Client will be documented here.

This project follows [Semantic Versioning](https://semver.org/).

---

## [1.0.1] - 2026-12-09 (Unreleased)

### Fixed
- **Data models**: Use correct API field `locality` (was incorrectly `localityName`)
- **Data models**: Removed non-existent `isEuropeanUnion` field
- **Data models**: Made all optional response fields nullable (city, locality, postcode, etc.)
- **Data models**: Made `adminLevel` nullable for informative areas that don't have it
- **API**: Added proper error handling for HTTP 400 (invalid coordinates) and 402 (fair-use violation)
- **API**: Parse error response body for detailed error messages
- **Location**: Changed `maxUpdateAgeMillis` from 10,000 to 0 (fresh fix only, per fair-use policy)
- **Manifest**: Removed location permissions from library manifest (host app must declare them)

### Added
- **Data models**: Added `LookupSource` enum mapping from API's `lookupSource` field
- **Data models**: Added all response fields: `latitude`, `longitude`, `lookupSource`, `localityLanguageRequested`, `fips`, `csdCode`
- **Dependencies**: Added explicit `androidx.core:core-ktx` dependency
- **Cancellation**: Added coroutine cancellation support via `CancellationToken`
- **Build**: Added Gradle wrapper (8.5)
- **Build**: Configured Maven Central publishing via Sonatype Central Portal
- **Build**: Added sources and javadoc JAR generation
- **Build**: Added POM metadata (license, developers, SCM)
- **Build**: Added signing configuration
- **Tests**: Comprehensive unit tests with recorded fixtures (Adelaide, ocean point, IP geolocation, error cases)
- **CI**: GitHub Actions workflow to build AAR and run tests
- **Release**: GitHub Actions workflow for tag-triggered Maven Central publishing

### Removed
- **Roaming**: Removed all roaming functionality (`amIRoaming()`, `RoamingResponse`)
- **Data models**: Removed `AccuracyLevel` enum (replaced by `LookupSource` from API)
- **Data models**: Removed `GeocodeResult` wrapper (now returns `ReverseGeocodeResponse` directly)

### Changed
- **API**: `reverseGeocode()` now returns `ReverseGeocodeResponse` directly (was `GeocodeResult`)
- **API**: Response's `lookupSource` field indicates whether GPS coordinates or IP geolocation was used
- **Build**: Bumped version to 1.0.1
- **Build**: Updated group ID to `com.bigdatacloud` (was not published)
- **Documentation**: Updated README for Australian English and accurate fair-use policy
- **Documentation**: Updated install instructions to 1.0.1
- **Documentation**: Removed roaming examples
- **Documentation**: Added proper error handling examples including 402
- **Documentation**: Clarified that library does not declare location permissions

---

## [1.0.0] - 2026-04-11

### Initial Release (not published to Maven Central)
- `BigDataCloudClient` — coroutine-based Android client (API 21+)
- `reverseGeocode()` — FusedLocationProviderClient with location fallbacks
- `amIRoaming()` — roaming detection (removed in 1.0.1)
- Typed models: `ReverseGeocodeResponse`, `LocalityInfo`, `AdministrativeArea`
- No API key required — uses `api.bigdatacloud.net` free endpoints
- Zero external HTTP dependencies — stdlib `HttpURLConnection` only

### Known Issues (fixed in 1.0.1)
- Data models used wrong field names (`localityName` instead of `locality`)
- `isEuropeanUnion` field doesn't exist in API
- Not published to any Maven repository (JitPack had no artifacts)
- No Gradle wrapper
- No CI/CD
