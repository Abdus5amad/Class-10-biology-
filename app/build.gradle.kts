import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("jacoco")
}

// --- Automatic version management (CI overrides via -PversionCode / -PversionName or env vars) ---
val resolvedVersionCode: Int = (
    project.findProperty("versionCode")?.toString()
        ?: System.getenv("VERSION_CODE")
    )?.toIntOrNull()?.takeIf { it > 0 } ?: 1

val resolvedVersionName: String = (
    project.findProperty("versionName")?.toString()
        ?: System.getenv("VERSION_NAME")
    )?.takeIf { it.isNotBlank() } ?: "1.0.0"

// --- Signing config: prefer environment variables (CI), fall back to local keystore.properties ---
val envKeystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
val envKeystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
val envKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
val envKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")

val hasEnvSigning = !envKeystorePath.isNullOrBlank() &&
    !envKeystorePassword.isNullOrBlank() &&
    !envKeyAlias.isNullOrBlank() &&
    !envKeyPassword.isNullOrBlank()

val keystorePropsFile = rootProject.file("keystore.properties").takeIf { it.exists() }
    ?: File(System.getProperty("user.home"), ".gemini/antigravity/scratch/biosprint-signing/keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

val hasLocalSigning = keystoreProps.getProperty("storeFile")?.isNotBlank() == true &&
    keystoreProps.getProperty("storePassword")?.isNotBlank() == true &&
    keystoreProps.getProperty("keyAlias")?.isNotBlank() == true &&
    keystoreProps.getProperty("keyPassword")?.isNotBlank() == true

val isCi = System.getenv("CI")?.equals("true", ignoreCase = true) == true
val isReleaseBuildRequested = gradle.startParameter.taskNames.any {
    it.contains("Release", ignoreCase = true)
}

if (isCi && isReleaseBuildRequested && !hasEnvSigning) {
    throw GradleException(
        "Release signing credentials are missing in CI. " +
            "Set ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, and ANDROID_KEY_PASSWORD " +
            "in GitHub Actions Secrets."
    )
}

android {
    namespace = "com.biosprint.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.biosprint.app"
        minSdk = 24
        targetSdk = 35
        versionCode = resolvedVersionCode
        versionName = resolvedVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        val aiBackendUrl = (project.findProperty("aiBackendUrl")?.toString()
            ?: System.getenv("AI_BACKEND_URL")
            ?: "").trim().replace("\"", "")
        buildConfigField("String", "AI_BACKEND_URL", "\"$aiBackendUrl\"")
    }

    signingConfigs {
        if (hasEnvSigning) {
            val keystoreFile = file(envKeystorePath!!)
            if (!keystoreFile.exists()) {
                throw GradleException("ANDROID_KEYSTORE_PATH does not exist: ${keystoreFile.absolutePath}")
            }
            create("release") {
                storeFile = keystoreFile
                storePassword = envKeystorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        } else if (hasLocalSigning) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfigs.findByName("release")?.let {
                signingConfig = it
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
        htmlReport = true
        xmlReport = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    debugImplementation(libs.androidx.ui.tooling)
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val fileFilter = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*"
    )
    val debugTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
        exclude(fileFilter)
    }
    sourceDirectories.setFrom(files("src/main/java"))
    classDirectories.setFrom(files(debugTree))
    executionData.setFrom(
        fileTree(layout.buildDirectory.get()) {
            include("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
        }
    )
}
