plugins {
    id("jensen.kotlin.library")
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.datastore.preferences.core)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
}
