plugins {
    id("com.android.application")
    id("com.android.legacy-kapt")
    id("androidx.navigation.safeargs.kotlin")
    id("kotlinx-serialization")
    id("androidx.baselineprofile")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    defaultConfig {
        versionCode = 257
        versionName = "1.17.2" // Always remember to update Cores Tag!
        applicationId = "com.swordfish.cignuroid"

        ndk {
            abiFilters += setOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }
    flavorDimensions += listOf("opensource", "cores")

    if (usePlayDynamicFeatures()) {
        println("Building Google Play version. Bundling dynamic features.")
        dynamicFeatures.addAll(
            setOf(
                ":lemuroid_core_desmume",
                ":lemuroid_core_dosbox_pure",
                ":lemuroid_core_fbneo",
                ":lemuroid_core_fceumm",
                ":lemuroid_core_gambatte",
                ":lemuroid_core_genesis_plus_gx",
                ":lemuroid_core_handy",
                ":lemuroid_core_mame2003_plus",
                ":lemuroid_core_mednafen_ngp",
                ":lemuroid_core_mednafen_pce_fast",
                ":lemuroid_core_mednafen_wswan",
                ":lemuroid_core_melonds",
                ":lemuroid_core_mgba",
                ":lemuroid_core_mupen64plus_next_gles3",
                ":lemuroid_core_pcsx_rearmed",
                ":lemuroid_core_ppsspp",
                ":lemuroid_core_prosystem",
                ":lemuroid_core_snes9x",
                ":lemuroid_core_stella",
                ":lemuroid_core_citra",
            ),
        )
    }

    // Since some dependencies are closed source we make a completely free as in free speech variant.

    productFlavors {

        create("free") {
            dimension = "opensource"
        }

        create("play") {
            dimension = "opensource"
        }

        // Include cores in the final apk
        create("bundle") {
            dimension = "cores"
        }

        // Download cores on demand (from GooglePlay or GitHub)
        create("dynamic") {
            dimension = "cores"
        }
    }

    packaging {
        jniLibs {
            // Stripping created some issues with some libretro cores such as ppsspp
            keepDebugSymbols += setOf("*/*/*_libretro_android.so")
            useLegacyPackaging = false
        }
        resources {
            excludes += setOf("META-INF/DEPENDENCIES", "META-INF/library_release.kotlin_module")
        }
    }

    signingConfigs {
        val debugConfig = maybeCreate("debug").apply {
            storeFile = file("$rootDir/debug.keystore")
        }

        maybeCreate("release").apply {
            val keystore = file("$rootDir/release.jks")
            if (keystore.exists()) {
                storeFile = keystore
                keyAlias = "cignuroid"
                storePassword = "cignuroid"
                keyPassword = "cignuroid"
            } else {
                // Fallback to debug credentials if release key is missing
                storeFile = debugConfig.storeFile
                keyAlias = "androiddebugkey"
                storePassword = "android"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "FULL"
            }
            signingConfig = signingConfigs["release"]
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            resValue("string", "lemuroid_name", "Cignuroid")
        }
        getByName("debug") {
            applicationIdSuffix = ".debug.v2"
            versionNameSuffix = "-DEBUG-V2"
            resValue("string", "lemuroid_name", "CignuroidDebug")
        }
    }

    lint {
        disable += setOf("MissingTranslation", "ExtraTranslation", "EnsureInitializerMetadata")
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }

    namespace = "com.swordfish.lemuroid"
}

dependencies {
    implementation(project(":retrograde-util"))
    implementation(project(":retrograde-app-shared"))
    implementation(project(":lemuroid-metadata-libretro-db"))
    implementation(project(":lemuroid-touchinput"))

    // "baselineProfile"(project(":baselineprofile"))
    implementation(Deps.Libs.Androidx.PROFILE_INSTALLER)

    "bundleImplementation"(project(":bundled-cores"))

    "freeImplementation"(project(":lemuroid-app-ext-free"))
    "playImplementation"(project(":lemuroid-app-ext-play"))

    implementation(Deps.Libs.Androidx.Navigation.NAVIGATION_FRAGMENT)
    implementation(Deps.Libs.Androidx.Navigation.NAVIGATION_UI)
    implementation(Deps.Libs.Androidx.Navigation.COMPOSE)
    implementation(Deps.Libs.MATERIAL)
    implementation(Deps.Libs.Coil.COIL)
    implementation(Deps.Libs.Coil.COIL_COMPOSE)
    implementation(Deps.Libs.Androidx.Appcompat.CONSTRAINT_LAYOUT)
    implementation("androidx.activity:activity:1.13.0")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation(Deps.Libs.Androidx.Appcompat.APPCOMPAT)
    implementation(Deps.Libs.Androidx.Preferences.PREFERENCES_KTX)
    implementation(Deps.Libs.Arch.Work.RUNTIME)
    implementation(Deps.Libs.Arch.Work.RUNTIME_KTX)
    implementation(Deps.Libs.Androidx.Lifecycle.COMMON_JAVA8)
    implementation(Deps.Libs.Androidx.Lifecycle.REACTIVE_STREAMS)

    kapt(Deps.Libs.Androidx.Lifecycle.PROCESSOR)

    implementation(Deps.Libs.Androidx.Leanback.LEANBACK)
    implementation(Deps.Libs.Androidx.Leanback.LEANBACK_PREFERENCE)
    implementation(Deps.Libs.Androidx.Leanback.LEANBACK_PAGING)

    implementation(Deps.Libs.Androidx.Appcompat.RECYCLER_VIEW)
    implementation(Deps.Libs.Androidx.Paging.COMMON)
    implementation(Deps.Libs.Androidx.Paging.RUNTIME)
    implementation(Deps.Libs.Androidx.Room.COMMON)
    implementation(Deps.Libs.Androidx.Room.RUNTIME)
    implementation(Deps.Libs.Androidx.Room.KTX)
    implementation(Deps.Libs.Dagger.Android.CORE)
    implementation(Deps.Libs.Dagger.Android.SUPPORT)
    implementation(Deps.Libs.Dagger.CORE)
    implementation(Deps.Libs.KOTLINX_COROUTINES_ANDROID)
    implementation(Deps.Libs.OK_HTTP_3)
    implementation(Deps.Libs.OKIO)
    implementation(Deps.Libs.RETROFIT_2)
    implementation(Deps.Libs.FLOW_PREFERENCES)
    implementation(Deps.Libs.GUAVA)
    implementation(Deps.Libs.Androidx.DOCUMENTFILE)
    implementation(Deps.Libs.Androidx.Leanback.TV_PROVIDER)
    implementation(Deps.Libs.HARMONY)
    implementation(Deps.Libs.STARTUP)
    implementation("com.google.mlkit:translate:17.0.3")
    implementation("com.google.android.gms:play-services-base:18.10.1")
    implementation("com.google.android.gms:play-services-tasks:18.4.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.11.0")
    implementation(Deps.Libs.Kotlin.SERIALIZATION)
    implementation(Deps.Libs.Kotlin.SERIALIZATION_JSON)

    implementation(platform(Deps.Libs.Androidx.Compose.COMPOSE_BOM))
    implementation(Deps.Libs.Androidx.Compose.MATERIAL3)
    implementation(Deps.Libs.Androidx.Compose.CONSTRAINT_LAYOUT)
    debugImplementation(Deps.Libs.Androidx.Compose.TOOLING)
    implementation(Deps.Libs.Androidx.Compose.TOOLING_PREVIEW)
    implementation(Deps.Libs.Androidx.Compose.EXTENDED_ICONS)
    implementation(Deps.Libs.Androidx.Compose.Accompanist.SYSTEM_UI_CONTROLLER)
    implementation(Deps.Libs.Androidx.Compose.Accompanist.NAVIGATION_MATERIAL)
    implementation(Deps.Libs.Androidx.Compose.Accompanist.DRAWABLE_PAINTER)
    implementation(Deps.Libs.Androidx.Paging.COMPOSE)
    implementation(Deps.Libs.Androidx.Lifecycle.VIEW_MODEL_COMPOSE)
    implementation(Deps.Libs.COMPOSE_HTML_TEXT)

    implementation(Deps.Libs.ComposeSettings.UI_TILES)
    implementation(Deps.Libs.ComposeSettings.UI_TILES_EXTENDED)
    implementation(Deps.Libs.ComposeSettings.DISK_STORAGE)
    implementation(Deps.Libs.ComposeSettings.MEMORY_STORAGE)

    implementation(Deps.Libs.LIBRETRODROID_DEP)

    // Uncomment this when using a local aar file.
    // implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))

    kapt(Deps.Libs.Dagger.Android.PROCESSOR)
    kapt(Deps.Libs.Dagger.COMPILER)
}

fun usePlayDynamicFeatures(): Boolean {
    val task = gradle.startParameter.taskRequests.toString()
    return task.contains("Play") && task.contains("Dynamic")
}
