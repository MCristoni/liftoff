plugins {
    alias(libs.plugins.liftoff.android.library)
}

android {
    namespace = "io.github.mcristoni.liftoff.core.testing"
}

dependencies {
    api(project(":core:data"))
    api(project(":core:model"))
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
}
