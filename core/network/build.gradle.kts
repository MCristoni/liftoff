plugins {
    alias(libs.plugins.liftoff.android.library)
    alias(libs.plugins.liftoff.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.mcristoni.liftoff.core.network"
    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        buildConfigField("String", "API_BASE_URL", "\"https://api.spaceflightnewsapi.net/\"")
    }
}

dependencies {
    api(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.okhttp.mockwebserver)
}
