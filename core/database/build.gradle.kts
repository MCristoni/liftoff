plugins {
    alias(libs.plugins.liftoff.android.library)
    alias(libs.plugins.liftoff.hilt)
    alias(libs.plugins.room)
}

android {
    namespace = "io.github.mcristoni.liftoff.core.database"
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
}
