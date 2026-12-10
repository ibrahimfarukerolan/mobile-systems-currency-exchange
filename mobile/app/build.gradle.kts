import java.net.URI

plugins {
    id("com.android.application") version "8.13.2"
    id("org.jetbrains.kotlin.android") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
}

val debugApi = providers.gradleProperty("lab06ApiBaseUrl").orElse("http://10.0.2.2:8080/")
val releaseApi = providers.gradleProperty("lab06ReleaseApiBaseUrl").orElse("https://example.invalid/")
fun apiUrl(value: String, allowedSchemes: Set<String>): String {
    val uri = URI(value)
    require(uri.scheme in allowedSchemes && uri.host != null && uri.userInfo == null &&
        uri.query == null && uri.fragment == null && value.endsWith("/") &&
        '"' !in value && '\\' !in value) {
        "Use an absolute API URL with a trailing slash and no credentials, query, or fragment."
    }
    return "\"$value\""
}

android {
    namespace = "com.currencyexchange.mobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.currencyexchange.mobile"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", apiUrl(debugApi.get(), setOf("http", "https")))
        }
        release {
            buildConfigField("String", "API_BASE_URL", apiUrl(releaseApi.get(), setOf("https")))
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    implementation("com.squareup.moshi:moshi-kotlin:1.15.2")
    implementation(kotlin("reflect"))
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
}
