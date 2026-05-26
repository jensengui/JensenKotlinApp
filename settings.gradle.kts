pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "JensenKotlinApp"
include(":app")
include(":core:common")
include(":core:model")
include(":core:designsystem")
include(":core:logging")
include(":domain:auth")
include(":data:auth")
include(":feature:login")
include(":core:navigation")
include(":core:network")
include(":core:datastore")
include(":domain:session")
include(":data:session")
include(":feature:home")
include(":domain:content")
include(":data:content")
include(":feature:content")
include(":core:database")
include(":core:security")
