import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Signing for release builds comes from Gradle properties passed on the command line
// (-Pshowcase.storeFile=… etc.), so no key material lives in the repository.
val releaseStore = providers.gradleProperty("showcase.storeFile").orNull

android {
    namespace = "com.serigalan.kompakt.showcase"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.serigalan.kompakt.showcase"
        minSdk = 29
        targetSdk = 36
        versionCode = 10
        versionName = "0.6.0"
    }

    signingConfigs {
        if (releaseStore != null) {
            create("release") {
                storeFile = file(releaseStore)
                storePassword = providers.gradleProperty("showcase.storePassword").get()
                keyAlias = providers.gradleProperty("showcase.keyAlias").get()
                keyPassword = providers.gradleProperty("showcase.keyPassword").get()
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":kit"))

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test)
}
