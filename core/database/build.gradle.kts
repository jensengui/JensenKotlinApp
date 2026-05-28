plugins {
    id("jensen.android.library")
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.jensenkotlinapp.core.database"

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
    api(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
}
