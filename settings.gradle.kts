pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS) {
    }
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "BGMI-LITE-GFX-PRO"
include(":app")
