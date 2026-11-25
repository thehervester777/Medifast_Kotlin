import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Push notifications: drop the Firebase project's google-services.json into androidApp/ to enable FCM.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Play Store signing: create androidApp/keystore.properties (storeFile, storePassword, keyAlias,
// keyPassword). Without it, release builds are signed with the debug key for local installs.
val keystoreProps = file("keystore.properties").takeIf { it.exists() }?.let { f ->
    Properties().apply { f.inputStream().use { load(it) } }
}

// Point the app at a live API instead of the offline demo: ./gradlew :androidApp:assembleRelease -PmedgetApiUrl=http://192.168.0.10:3000/api/v1/
val apiUrl = (findProperty("medgetApiUrl") as String?)?.trim().orEmpty()

android {
    namespace = "com.medget.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.medget.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "MEDGET_API_URL", "\"$apiUrl\"")
        // Plain http is only allowed when the API URL is http (a computer on the local network).
        manifestPlaceholders["usesCleartext"] = if (apiUrl.startsWith("http://")) "true" else "false"
    }

    signingConfigs {
        if (keystoreProps != null) {
            create("upload") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("upload") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    // Firebase brings an old Fragment transitively; the permission prompt needs 1.3+.
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.profileinstaller)
    implementation(libs.compose.runtime)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}
