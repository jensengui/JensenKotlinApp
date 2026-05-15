package com.example.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Convention plugin for Android application modules (typically `:app`).
 *
 * Applies the `com.android.application` and `org.jetbrains.kotlin.plugin.compose` plugins,
 * sets Java 11 source/target compatibility, and enables Compose build features.
 *
 * This plugin does **not** configure dependencies, build types, product flavors,
 * or signing configs — those belong in the consuming module's own build script.
 *
 * Using a convention plugin avoids duplicating the same Android + Compose + JVM
 * configuration across every application module in a multi-module project.
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.plugin.compose")
            }

            extensions.configure<ApplicationExtension> {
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
