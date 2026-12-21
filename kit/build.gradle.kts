import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// No plugin versions and no version catalog here: an app that includes this module builds it
// with its own Android and Kotlin plugins. Versions of the libraries the kit needs can be
// overridden with Gradle properties (kompaktKit.*), so an older app is not pushed to newer ones.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

fun setting(name: String, default: String): String = providers.gradleProperty("kompaktKit.$name").getOrElse(default)

android {
    namespace = "com.serigalan.kompakt.kit"
    compileSdk = setting("compileSdk", "37").toInt()
    resourcePrefix = "kit_"

    defaultConfig {
        minSdk = 29
        consumerProguardFiles("consumer-rules.pro")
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
    api(platform("androidx.compose:compose-bom:${setting("composeBom", "2026.09.00")}"))
    api("androidx.compose.ui:ui")
    api("androidx.compose.foundation:foundation")
    api("androidx.compose.material3:material3")
    api("androidx.activity:activity-compose:${setting("activityCompose", "1.13.0")}")
    api("com.mudita:MMD:${setting("mmd", "1.0.2")}")

    testImplementation("junit:junit:4.13.2")
}
