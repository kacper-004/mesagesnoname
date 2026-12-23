plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "pl.dymek"
    compileSdk = 37
    defaultConfig {
        applicationId = "pl.dymek"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1"
    }
    buildFeatures { compose = true }
}
dependencies {
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("top.yukonga.miuix.kmp:miuix-ui:0.9.4")
}
