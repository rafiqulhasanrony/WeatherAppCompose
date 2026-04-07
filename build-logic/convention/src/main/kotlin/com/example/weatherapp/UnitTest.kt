package com.example.weatherapp

import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

/**
 * Configure unit testing dependencies for Android modules.
 * Applies JUnit5 plugin and adds common test dependencies.
 */
internal fun Project.configureUnitTesting() {
    apply(plugin = "de.mannodermaus.android-junit5")

    dependencies {
        if (path != ":core:testing") {
            "testImplementation"(project(":core:testing"))
        }
        "testImplementation"(libs.findLibrary("kotlin.test").get())
        "testImplementation"(libs.findLibrary("junit5").get())
        "testRuntimeOnly"(libs.findLibrary("junit5.jupiter.engine").get())
        "testImplementation"(libs.findLibrary("junit5.params").get())
        "testImplementation"(libs.findLibrary("mockk").get())
        "testImplementation"(libs.findLibrary("turbine").get())
    }
}
