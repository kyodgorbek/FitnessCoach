plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}
android {
    namespace = "com.yodgorbek.fitnesscoach.di"
    compileSdk = 35
    defaultConfig { minSdk = 26 }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":feature_chat"))
    implementation(project(":feature_workout"))
    implementation(project(":feature_progress"))
    implementation(project(":feature_nutrition"))
    implementation(project(":core"))
    implementation(libs.koin.android)
    implementation(libs.room.runtime)
    api(libs.koin.annotations)
}
