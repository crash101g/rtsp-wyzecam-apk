import java.util.Properties

plugins { id("com.android.application") }

// Release signing: keystore.properties in the project root (storeFile, storePassword,
// keyAlias, keyPassword). Keep that keystore: Android only installs updates signed
// with the same key. Falls back to the debug key if the file is missing.
val signing = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

val media3 = "1.8.0"

android {
    namespace = "app.wyzecamrtsp"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "app.wyzecamrtsp.tv"
        minSdk = 25
        targetSdk = 35
        versionCode = 8
        versionName = "1.0.7"
    }

    signingConfigs {
        create("release") {
            signing.getProperty("storeFile")?.let {
                storeFile = rootProject.file(it)
                storePassword = signing.getProperty("storePassword")
                keyAlias = signing.getProperty("keyAlias")
                keyPassword = signing.getProperty("keyPassword")
            }
        }
    }

    // Fire OS 6 / Android 7.1: java.util.Base64 (Sdp.kt) comes from the desugaring library below
    compileOptions { isCoreLibraryDesugaringEnabled = true }

    testOptions { unitTests.isReturnDefaultValues = true }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release").takeIf { it.storeFile != null }
                ?: signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation("androidx.annotation:annotation:1.9.1")
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-rtsp:$media3")
    implementation("androidx.media3:media3-ui:$media3")
    implementation("com.google.zxing:core:3.5.3")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    testImplementation("junit:junit:4.13.2")
}
