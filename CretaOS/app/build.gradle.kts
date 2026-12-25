plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
}
android {
    namespace = "com.cretaos.launcher"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "com.cretaos.launcher"
        minSdk = 23 // provisional until the head unit is known
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }
    buildFeatures { compose = true }
}
dependencies {
    implementation(project(":ui"))
    implementation(project(":domain"))
    implementation(libs.activity.compose)
}
