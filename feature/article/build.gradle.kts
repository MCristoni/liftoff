plugins {
    alias(libs.plugins.liftoff.android.feature)
}

android {
    namespace = "io.github.mcristoni.liftoff.feature.article"
}

dependencies {
    implementation(libs.androidx.browser)
}
