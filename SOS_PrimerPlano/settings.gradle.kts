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
    }
}

rootProject.name = "MotoSOS"
include(":app")
include(":domain")
include(":core:common")
include(":core:security")
include(":core:permissions")
include(":core:permissions-android")
include(":data:network")
include(":data:local")
include(":data:repository")
include(":service:monitoring")
include(":ui:designsystem")
include(":ui:navigation")
include(":ui:emergency")
include(":ui:driver")
include(":ui:monitor")
include(":ui:permissions")
 
