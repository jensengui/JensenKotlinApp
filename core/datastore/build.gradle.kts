plugins {
    id("jensen.android.library")
}

android {
    namespace = "com.example.jensenkotlinapp.core.datastore"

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
    implementation(libs.androidx.datastore.preferences)
}
