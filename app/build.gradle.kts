import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("io.github.takahirom.roborazzi")
}

val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun cfg(name: String): String =
    (project.findProperty(name) as String?) ?: System.getenv(name) ?: keystoreProps.getProperty(name) ?: ""

android {
    namespace = "com.bqsqwad.iqtester"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.bqsqwad.iqtester"
        minSdk = 24
        targetSdk = 35
        versionCode = cfg("BQIQ_VERSION_CODE").toIntOrNull() ?: 1
        versionName = cfg("BQIQ_VERSION_NAME").ifEmpty { "1.0.0" }
        vectorDrawables { useSupportLibrary = true }
        // Optional community comments backend (Supabase). Empty = comments stay on-device.
        buildConfigField("String", "SUPABASE_URL", "\"${cfg("BQIQ_SUPABASE_URL")}\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"${cfg("BQIQ_SUPABASE_ANON_KEY")}\"")
    }

    flavorDimensions += "store"
    productFlavors {
        create("google") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"Google Play\"")
            buildConfigField("String", "STORE_URL", "\"https://play.google.com/store/apps/details?id=com.bqsqwad.iqtester\"")
        }
        create("amazon") {
            dimension = "store"
            buildConfigField("String", "STORE_NAME", "\"Amazon Appstore\"")
            buildConfigField("String", "STORE_URL", "\"https://www.amazon.com/gp/mas/dl/android?p=com.bqsqwad.iqtester\"")
        }
    }

    signingConfigs {
        create("release") {
            val path = cfg("BQIQ_KEYSTORE_PATH")
            if (path.isNotEmpty()) {
                storeFile = file(path)
                storePassword = cfg("BQIQ_KEYSTORE_PASSWORD")
                keyAlias = cfg("BQIQ_KEY_ALIAS")
                keyPassword = cfg("BQIQ_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (cfg("BQIQ_KEYSTORE_PATH").isNotEmpty()) signingConfig = signingConfigs.getByName("release")
        }
        debug { applicationIdSuffix = ".debug" }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    testOptions { unitTests { isIncludeAndroidResources = true } }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.09.02")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.core:core-splashscreen:1.0.1")
    implementation("androidx.activity:activity-compose:1.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.navigation:navigation-compose:2.8.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    "googleImplementation"("com.android.billingclient:billing-ktx:7.1.1")
    "amazonImplementation"("com.amazon.device:amazon-appstore-sdk:3.0.9")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.32.2")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.32.2")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test:core:1.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
