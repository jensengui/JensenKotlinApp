plugins {
    id("jensen.kotlin.library")
}

dependencies {
    implementation(project(":core:common"))
    api(project(":core:model"))
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
}
