plugins { alias(libs.plugins.android.library) }
android {
    namespace = "com.cretaos.media"
    compileSdk { version = release(37) { minorApiLevel = 1 } }
    defaultConfig { minSdk = 23 }
}
