import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.services)
}

val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun normalizeBaseUrl(url: String): String =
    if (url.endsWith("/")) url else "$url/"

/** Priority: local.properties api.base.url → gradle.properties API_BASE_URL → Render default */
fun resolveApiBaseUrl(): String {
    val fromLocal = localProperties.getProperty("api.base.url")?.trim()
    if (!fromLocal.isNullOrEmpty()) {
        return normalizeBaseUrl(fromLocal)
    }
    val fromGradle = project.findProperty("API_BASE_URL")?.toString()?.trim()
    if (!fromGradle.isNullOrEmpty()) {
        return normalizeBaseUrl(fromGradle)
    }
    return "https://gamaangana-backend.onrender.com/"
}

val apiBaseUrl: String = resolveApiBaseUrl()

android {
    namespace = "com.gamaangana"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.gamaangana"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "BASE_URL", "\"$apiBaseUrl\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.swiperefreshlayout)

    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.runtime)

    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.okhttp.dnsoverhttps)
    implementation(libs.gson)

    implementation(libs.coroutines.android)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    implementation(libs.glide)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Local Mac backend only — skipped when api.base.url is https:// Render
tasks.register("adbReverseDev") {
    group = "android"
    description = "adb reverse tcp:3000 tcp:3000 for USB device + local backend"
    doLast {
        if (apiBaseUrl.startsWith("http://127.0.0.1") || apiBaseUrl.startsWith("http://localhost")) {
            val adb = android.sdkDirectory.resolve("platform-tools/adb")
            exec {
                commandLine(adb.absolutePath, "reverse", "tcp:3000", "tcp:3000")
                isIgnoreExitValue = true
            }
            logger.lifecycle("adb reverse enabled for $apiBaseUrl")
        }
    }
}

tasks.matching { it.name in listOf("installDebug", "assembleDebug") }.configureEach {
    dependsOn("adbReverseDev")
}
