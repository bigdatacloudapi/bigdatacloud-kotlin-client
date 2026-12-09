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
    
    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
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
    signAllPublications()
    
    coordinates("com.bigdatacloud", "bigdatacloud-client", "1.0.1")
    
    pom {
        name.set("BigDataCloud Kotlin Client")
        description.set("Official Kotlin/Android client for BigDataCloud's free client-side reverse geocoding API")
        inceptionYear.set("2024")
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
