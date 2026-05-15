package com.example.buildlogic

import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/**
 * Convention plugin for pure-Kotlin (non-Android) library modules (e.g. `:core:common`, `:core:model`).
 *
 * Applies the `org.jetbrains.kotlin.jvm` plugin and sets the JVM target to 11.
 *
 * This plugin does **not** apply any Android plugin or configure Android-specific
 * features. It is intended for modules that contain only Kotlin source code and
 * must not depend on the Android SDK.
 *
 * Using a convention plugin ensures consistent JVM target across all pure-Kotlin
 * modules and makes it easy to update the target in one place.
 */
class KotlinLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("org.jetbrains.kotlin.jvm")

            extensions.configure<org.gradle.api.plugins.JavaPluginExtension> {
                sourceCompatibility = JavaVersion.VERSION_11
                targetCompatibility = JavaVersion.VERSION_11
            }

            extensions.configure<KotlinJvmProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_11)
                }
            }
        }
    }
}
