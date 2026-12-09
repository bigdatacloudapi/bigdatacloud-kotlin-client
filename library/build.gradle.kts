plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    `maven-publish`
    signing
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

publishing {
    publications {
        create<MavenPublication>("release") {
            groupId = "com.bigdatacloud"
            artifactId = "bigdatacloud-client"
            version = "1.0.1"
            
            afterEvaluate {
                from(components["release"])
            }
            
            pom {
                name.set("BigDataCloud Kotlin Client")
                description.set("Official Kotlin/Android client for BigDataCloud's free client-side reverse geocoding API")
                url.set("https://github.com/bigdatacloudapi/bigdatacloud-kotlin-client")
                
                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }
                
                developers {
                    developer {
                        organization.set("BigDataCloud")
                        organizationUrl.set("https://www.bigdatacloud.com")
                    }
                }
                
                scm {
                    connection.set("scm:git:git://github.com/bigdatacloudapi/bigdatacloud-kotlin-client.git")
                    developerConnection.set("scm:git:ssh://github.com/bigdatacloudapi/bigdatacloud-kotlin-client.git")
                    url.set("https://github.com/bigdatacloudapi/bigdatacloud-kotlin-client")
                }
            }
        }
    }
    
    repositories {
        maven {
            name = "CentralPortal"
            url = uri("https://central.sonatype.com/api/v1/publisher/upload")
            credentials {
                username = System.getenv("MAVEN_CENTRAL_USERNAME")
                password = System.getenv("MAVEN_CENTRAL_PASSWORD")
            }
        }
    }
}

signing {
    val signingKey = System.getenv("SIGNING_KEY")
    val signingPassword = System.getenv("SIGNING_PASSWORD")
    if (signingKey != null && signingPassword != null) {
        useInMemoryPgpKeys(signingKey, signingPassword)
        sign(publishing.publications["release"])
    }
}
