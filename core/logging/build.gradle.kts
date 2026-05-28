plugins {
    id("jensen.android.library")
}

android {
    namespace = "com.example.jensenkotlinapp.core.logging"

    compileSdk {
        version =
            release(36) {
                minorApiLevel = 1
            }
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        minSdk = 26
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
}
