plugins {
    id("jensen.android.library")
}

android {
    namespace = "com.example.jensenkotlinapp.data.session"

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
    implementation(project(":domain:session"))
    implementation(project(":core:security"))
    implementation(project(":core:model"))
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.androidx.datastore.preferences.core)
}
