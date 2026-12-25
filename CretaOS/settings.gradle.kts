pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "CretaOS"
include(":app", ":core", ":domain", ":data", ":ui", ":vehicle", ":media", ":navigation", ":settings")
