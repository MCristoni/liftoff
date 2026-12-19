plugins {
    alias(libs.plugins.liftoff.android.library)
    alias(libs.plugins.liftoff.android.compose)
}

android {
    namespace = "io.github.mcristoni.liftoff.core.designsystem"
}

dependencies {
    api(project(":core:model"))
    api(libs.coil.compose)

    testImplementation(project(":core:testing"))
}
