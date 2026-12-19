import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")

        extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(LiftoffBuild.COMPILE_SDK) { minorApiLevel = LiftoffBuild.COMPILE_SDK_MINOR }
            }
            defaultConfig {
                minSdk = LiftoffBuild.MIN_SDK
                targetSdk = LiftoffBuild.TARGET_SDK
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
