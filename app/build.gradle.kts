plugins {
 id("com.android.application")
 id("org.jetbrains.kotlin.android")
 id("org.jetbrains.kotlin.plugin.compose")
}
val releaseVersionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 1
val releaseVersionName = System.getenv("VERSION_NAME") ?: "1.0.0"
val signingStoreFile = System.getenv("ANDROID_KEYSTORE_FILE")
val signingStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val signingKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
val signingKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
android {
 namespace = "com.mybuddy.ai"
 compileSdk = 35
 defaultConfig {
  applicationId = "com.mybuddy.ai"
  minSdk = 26
  targetSdk = 35
  versionCode = releaseVersionCode
  versionName = releaseVersionName
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 signingConfigs {
  create("release") {
   if (signingStoreFile != null && signingStorePassword != null && signingKeyAlias != null && signingKeyPassword != null) {
    storeFile = file(signingStoreFile)
    storePassword = signingStorePassword
    keyAlias = signingKeyAlias
    keyPassword = signingKeyPassword
   }
  }
 }
 buildTypes { getByName("release") { signingConfig = signingConfigs.getByName("release"); isMinifyEnabled = false } }
 buildFeatures { compose = true }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.12.01"))
 implementation("androidx.activity:activity-compose:1.10.0")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.ui:ui-tooling-preview")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.material:material-icons-extended")
 debugImplementation("androidx.compose.ui:ui-tooling")
}
