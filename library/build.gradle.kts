plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("com.vanniktech.maven.publish")
}

android {
    namespace = "com.bigdatacloud"
    compileSdk = 34

    defaultConfig {
        minSdk = 21
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // AndroidX Core — required for ContextCompat
    implementation("androidx.core:core-ktx:1.12.0")
    
    // Coroutines — for suspend functions
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Google Play Services Location — FusedLocationProviderClient
    implementation("com.google.android.gms:play-services-location:21.1.0")

    // Test dependencies
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("org.json:json:20231013")
}

mavenPublishing {
    publishToMavenCentral(com.vanniktech.maven.publish.SonatypeHost.CENTRAL_PORTAL, automaticRelease = false)
    
    // Only sign when credentials are available (for releases)
    val signingKey = providers.environmentVariable("ORG_GRADLE_PROJECT_signingInMemoryKey")
    if (signingKey.isPresent) {
        signAllPublications()
    }
    
    coordinates("com.bigdatacloud", "bigdatacloud-client", providers.gradleProperty("VERSION_NAME").get())
    
    pom {
        name.set("BigDataCloud Kotlin Client")
        description.set("Official Kotlin/Android client for BigDataCloud's free client-side reverse geocoding API")
        inceptionYear.set("2026")
        url.set("https://github.com/bigdatacloudapi/bigdatacloud-kotlin-client")
        
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }
        
        developers {
            developer {
                id.set("bigdatacloud")
                name.set("BigDataCloud Pty Ltd")
                email.set("support@bigdatacloud.com")
                url.set("https://www.bigdatacloud.com")
                organization.set("BigDataCloud")
                organizationUrl.set("https://www.bigdatacloud.com")
            }
        }
        
        scm {
            url.set("https://github.com/bigdatacloudapi/bigdatacloud-kotlin-client")
            connection.set("scm:git:git://github.com/bigdatacloudapi/bigdatacloud-kotlin-client.git")
            developerConnection.set("scm:git:ssh://git@github.com/bigdatacloudapi/bigdatacloud-kotlin-client.git")
        }
    }
}
