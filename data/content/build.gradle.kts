plugins {
    id("jensen.android.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.example.jensenkotlinapp.data.content"

    compileSdk {
        version =
            release(36) {
                minorApiLevel = 1
            }
    }

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(project(":domain:content"))
    implementation(project(":core:network"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.retrofit.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.junit)
}
