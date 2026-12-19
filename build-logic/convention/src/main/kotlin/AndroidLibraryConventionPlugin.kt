import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")

        extensions.configure<LibraryExtension> {
            compileSdk {
                version = release(LiftoffBuild.COMPILE_SDK) { minorApiLevel = LiftoffBuild.COMPILE_SDK_MINOR }
            }
            defaultConfig {
                minSdk = LiftoffBuild.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = LiftoffBuild.JAVA_VERSION
                targetCompatibility = LiftoffBuild.JAVA_VERSION
            }
            testOptions {
                unitTests {
                    isIncludeAndroidResources = true
                    isReturnDefaultValues = true
                }
            }
        }

        configureKotlinCompilation()
        configureQuality(coveredVariant = "debug")
        addCommonTestDependencies()
    }
}

internal fun Project.addCommonTestDependencies() {
    dependencies {
        "testImplementation"(libs.lib("junit"))
        "testImplementation"(libs.lib("mockk"))
        "testImplementation"(libs.lib("turbine"))
        "testImplementation"(libs.lib("kotlinx-coroutines-test"))
        "testImplementation"(libs.lib("robolectric"))
        "testImplementation"(libs.lib("androidx-test-core"))
        "testImplementation"(libs.lib("androidx-test-ext-junit"))
    }
}
