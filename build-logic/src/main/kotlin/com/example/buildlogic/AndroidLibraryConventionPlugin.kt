package com.example.buildlogic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Android library modules (e.g. `:core:designsystem`, `:core:logging`).
 *
 * Applies the `com.android.library` and `org.jetbrains.kotlin.plugin.compose` plugins,
 * sets Java 11 source/target compatibility, and enables Compose build features.
 *
 * This plugin does **not** configure dependencies, namespace, minSdk, or build types —
 * those are specific to each library module and should be declared in the module's
 * own build script.
 *
 * Centralising Android library boilerplate in a convention plugin ensures every
 * library module uses a consistent JVM target and Compose setup without copying
 * the same block into every build.gradle.kts.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            extensions.configure<LibraryExtension> {
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
                buildFeatures {
                    compose = true
                }
            }
        }
    }
}
