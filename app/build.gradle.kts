plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.wastatushduploader"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.wastatushduploader"
        minSdk = 23
        targetSdk = 35
        versionCode = 3
        versionName = "3.0"
    }
}
