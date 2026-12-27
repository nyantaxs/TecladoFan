plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
    namespace = "com.fan.teclado"
    compileSdk = 35
    defaultConfig { applicationId = "com.fan.teclado"; minSdk = 26; targetSdk = 34; versionCode = 4; versionName = "0.4" }
    signingConfigs {
        getByName("debug") {
            storeFile = file("fan.p12"); storeType = "pkcs12"
            storePassword = "tecladofan"; keyAlias = "fan"; keyPassword = "tecladofan"
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
