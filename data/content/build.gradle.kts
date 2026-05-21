plugins {
    id("jensen.kotlin.library")
    id("org.jetbrains.kotlin.plugin.serialization")
}

dependencies {
    implementation(project(":domain:content"))
    implementation(project(":core:network"))
    implementation(project(":core:common"))
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.retrofit.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.junit)
}
