import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * A feature module is a Compose UI + ViewModel slice that only talks to the
 * data layer through repository interfaces. Features never depend on each other.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("liftoff.android.library")
        pluginManager.apply("liftoff.android.compose")
        pluginManager.apply("liftoff.hilt")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

        dependencies {
            "implementation"(project(":core:model"))
            "implementation"(project(":core:data"))
            "implementation"(project(":core:designsystem"))

            "implementation"(libs.lib("androidx-lifecycle-runtime-compose"))
            "implementation"(libs.lib("androidx-lifecycle-viewmodel-compose"))
            "implementation"(libs.lib("androidx-navigation-compose"))
            "implementation"(libs.lib("androidx-hilt-lifecycle-viewmodel-compose"))
            "implementation"(libs.lib("kotlinx-serialization-json"))

            "testImplementation"(project(":core:testing"))
        }
    }
}
