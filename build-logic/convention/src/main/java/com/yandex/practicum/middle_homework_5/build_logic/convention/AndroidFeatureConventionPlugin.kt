import com.android.build.gradle.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidFeatureConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply(pluginId("android-library"))
            pluginManager.apply(pluginId("kotlin-android"))
            pluginManager.apply(pluginId("kotlin-compose"))

            extensions.configure<LibraryExtension> {
                compileSdk = version("compile-sdk").toInt()

                defaultConfig {
                    minSdk = version("min-sdk").toInt()
                    targetSdk = version("target-sdk").toInt()
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }

                buildTypes {
                    release {
                        isMinifyEnabled = false
                    }
                }

                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }

                buildFeatures {
                    compose = true
                }
            }
            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget = JvmTarget.JVM_11
                }
            }

            dependencies {
                implementation(library("koin-compose"))
                implementation(library("androidx-material3"))
                implementation(library("androidx-core-ktx"))
                implementation(platform(library("androidx-compose-bom")))
                debugImplementation(library("androidx-ui-tooling"))
            }
        }
    }
}

private fun Project.implementation(dependency: Any) {
    dependencies.add("implementation", dependency)
}

private fun Project.debugImplementation(dependency: Any) {
    dependencies.add("debugImplementation", dependency)
}

private fun Project.getLibs() =
    extensions.getByType(VersionCatalogsExtension::class.java).named("libs")

private fun Project.pluginId(alias: String) = getLibs().findPlugin(alias).get().get().pluginId
private fun Project.library(alias: String) = getLibs().findLibrary(alias).get()
private fun Project.version(alias: String) = getLibs().findVersion(alias).get().requiredVersion