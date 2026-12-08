import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

fun stringBuildConfig(value: String): String = "\"${value.replace("\\", "\\\\").replace("\"", "\\\"")}\""

val demoMode = providers.gradleProperty("ternakku.demo")
    .orElse(localProperties.getProperty("ternakku.demo", "true"))
val debugApiBaseUrl = providers.gradleProperty("ternakku.apiBaseUrl")
    .orElse(localProperties.getProperty("ternakku.apiBaseUrl", "http://127.0.0.1:3000/"))
val releaseApiBaseUrl = providers.gradleProperty("ternakku.releaseApiBaseUrl")
    .orElse(localProperties.getProperty("ternakku.releaseApiBaseUrl", ""))

android {
    namespace = "com.nusadataindonesia.ucp2_pam"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.nusadataindonesia.ucp2_pam"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("boolean", "DEMO_MODE", demoMode.get())
            buildConfigField("String", "API_BASE_URL", stringBuildConfig(debugApiBaseUrl.get()))
        }
        release {
            optimization {
                enable = false
            }
            buildConfigField("boolean", "DEMO_MODE", "false")
            buildConfigField("String", "API_BASE_URL", stringBuildConfig(releaseApiBaseUrl.get()))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.okhttp)
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
