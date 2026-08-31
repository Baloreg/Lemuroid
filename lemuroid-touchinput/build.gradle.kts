plugins {
    id("com.android.library")
    id("com.android.legacy-kapt")
    id("kotlinx-serialization")
    id("kotlin-parcelize")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    kotlin {
        compilerOptions {
            freeCompilerArgs.add("-Xcontext-receivers")
        }
    }
    namespace = "com.swordfish.touchinput.controller"

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":retrograde-util"))

    implementation(platform(Deps.Libs.Androidx.Compose.COMPOSE_BOM))
    implementation(Deps.Libs.Androidx.Compose.GEOMETRY)
    implementation(Deps.Libs.Androidx.Compose.RUNTIME)
    implementation(Deps.Libs.Androidx.Compose.MATERIAL3)
    implementation(Deps.Libs.Androidx.Compose.EXTENDED_ICONS)

    implementation(Deps.Libs.Androidx.Appcompat.CONSTRAINT_LAYOUT)
    implementation(Deps.Libs.Androidx.Appcompat.APPCOMPAT)
    implementation(Deps.Libs.Androidx.Lifecycle.COMMON_JAVA8)
    implementation(Deps.Libs.MATERIAL)
    implementation(Deps.Libs.Androidx.Preferences.PREFERENCES_KTX)
    implementation(Deps.Libs.FLOW_PREFERENCES)
    implementation(Deps.Libs.Kotlin.SERIALIZATION)
    implementation(Deps.Libs.Kotlin.SERIALIZATION_JSON)

    api(Deps.Libs.PADKIT_DEP)
    api(Deps.Libs.COLLECTIONS_IMMUTABLE)

    implementation(kotlin(Deps.Libs.Kotlin.STDLIB))

    kapt(Deps.Libs.Androidx.Lifecycle.PROCESSOR)
}
