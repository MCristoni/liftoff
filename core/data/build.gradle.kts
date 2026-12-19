plugins {
    alias(libs.plugins.liftoff.android.library)
    alias(libs.plugins.liftoff.hilt)
}

android {
    namespace = "io.github.mcristoni.liftoff.core.data"
}

dependencies {
    api(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    api(libs.kotlinx.coroutines.core)
}
