plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
dependencies {
    implementation("com.github.mwiede:jsch:0.2.21")
}

android {
    namespace = "com.tercmd.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.tercmd.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "0.3.0"
    }
}
