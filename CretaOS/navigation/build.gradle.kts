plugins { alias(libs.plugins.android.library) }
android {
    namespace = "com.cretaos.navigation"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 23 }
}
