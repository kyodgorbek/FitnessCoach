pluginManagement {
    repositories {
        google()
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

rootProject.name = "FitnessCoach"
include(":app", ":core", ":data", ":domain", ":feature_chat", ":feature_workout", ":feature_progress", ":feature_nutrition", ":di")
