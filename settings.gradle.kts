pluginManagement {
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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

rootProject.name = "Math Brainiac"
include(":app")
include(":feature")
include(":core")
include(":feature:home")
include(":core:data")
include(":core:model")
include(":core:datastore")
include(":core:ui")
include(":core:common")
include(":feature:leaderboard")
include(":feature:setting")
include(":feature:game_overview")
include(":feature:game")
include(":feature:game_result")
