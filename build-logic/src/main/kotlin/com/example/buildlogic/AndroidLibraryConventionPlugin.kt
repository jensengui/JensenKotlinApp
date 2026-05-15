package com.example.buildlogic

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Android library modules (e.g. `:core:designsystem`, `:core:logging`).
 *
 * Applies the `com.android.library` plugin and sets Java 11 source/target
 * compatibility. Modules that need Compose must opt in explicitly:
 * ```
 * plugins { id("jensen.android.library"); id("org.jetbrains.kotlin.plugin.compose") }
 * android { buildFeatures { compose = true } }
 * ```
 *
 * This plugin does **not** configure dependencies, namespace, minSdk, Compose,
 * or build types — those are specific to each library and belong in the
 * module's own build script.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.library")
            }

            extensions.configure<LibraryExtension> {
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_11
                    targetCompatibility = JavaVersion.VERSION_11
                }
            }
        }
    }
}
