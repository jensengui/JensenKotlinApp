plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
}

repositories {
    google()
    mavenCentral()
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "jensen.android.application"
            implementationClass = "com.example.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "jensen.android.library"
            implementationClass = "com.example.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("kotlinLibrary") {
            id = "jensen.kotlin.library"
            implementationClass = "com.example.buildlogic.KotlinLibraryConventionPlugin"
        }
    }
}

dependencies {
    implementation("com.android.tools.build:gradle:9.2.1")
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:2.2.10")
}
