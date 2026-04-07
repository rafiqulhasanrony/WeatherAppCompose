import com.android.build.api.dsl.LibraryExtension
import com.example.weatherapp.androidTestImplementation
import com.example.weatherapp.debugImplementation
import com.example.weatherapp.implementation
import com.example.weatherapp.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureImplConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "weatherapp.android.library")
            apply(plugin = "weatherapp.hilt")

            extensions.configure<LibraryExtension> {
                testOptions.animationsDisabled = true
                defaultConfig.testInstrumentationRunner = "com.example.baseapp.core.testing.HiltTestRunner"
            }

            dependencies {
                implementation(project(":core:ui"))
                implementation(project(":core:designsystem"))

                implementation(libs.findLibrary("androidx.lifecycle.runtimeCompose").get())
                implementation(libs.findLibrary("androidx.lifecycle.viewModelCompose").get())
                implementation(libs.findLibrary("androidx.hilt.lifecycle.viewModelCompose").get())
                implementation(libs.findLibrary("androidx.navigation3.runtime").get())

                androidTestImplementation(project(":core:testing"))
                androidTestImplementation(libs.findLibrary("hilt.android.testing").get())
                androidTestImplementation(libs.findLibrary("androidx.lifecycle.runtimeTesting").get())
                androidTestImplementation(libs.findLibrary("kotlin.test").get())
                androidTestImplementation(libs.findLibrary("androidx.compose.ui.test").get())
                debugImplementation(libs.findLibrary("androidx.compose.ui.testManifest").get())
            }
        }
    }
}
