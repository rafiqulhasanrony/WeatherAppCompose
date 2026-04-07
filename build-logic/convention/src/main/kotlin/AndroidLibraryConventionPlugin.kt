import com.android.build.api.dsl.LibraryExtension
import com.example.weatherapp.configureUnitTesting
import com.example.weatherapp.configureKotlinAndroid
import com.example.weatherapp.configureSpotlessForAndroid
import com.example.weatherapp.constant.ProjectConfig
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.library")
            apply(plugin = "weatherapp.android.lint")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                testOptions.targetSdk = ProjectConfig.TARGET_SDK_VERSION
                lint.targetSdk = ProjectConfig.TARGET_SDK_VERSION
                testOptions.animationsDisabled = true
                // The resource prefix is derived from the module name,
                // so resources inside ":core:module1" must be prefixed with "core_module1_"
                resourcePrefix =
                    path.split("""\W""".toRegex()).drop(1).distinct().joinToString(separator = "_")
                        .lowercase() + "_"
            }
            configureSpotlessForAndroid()
            configureUnitTesting()
        }
    }
}
