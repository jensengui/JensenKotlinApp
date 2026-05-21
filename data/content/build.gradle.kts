plugins {
    id("jensen.kotlin.library")
}

dependencies {
    implementation(project(":domain:content"))
    implementation(project(":core:network"))
    implementation(project(":core:common"))
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
}
