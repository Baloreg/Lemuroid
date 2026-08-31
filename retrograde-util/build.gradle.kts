plugins {
    id("com.android.library")
    id("com.android.legacy-kapt")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.swordfish.lemuroid.common"

    buildFeatures {
        compose = true
    }
}

dependencies {
    api(Deps.Libs.TIMBER)

    implementation(platform(Deps.Libs.Androidx.Compose.COMPOSE_BOM))
    implementation(Deps.Libs.Androidx.Compose.RUNTIME)
    implementation(Deps.Libs.Androidx.Compose.UNIT)
    implementation(Deps.Libs.Androidx.Compose.UI)

    implementation(Deps.Libs.Androidx.Appcompat.APPCOMPAT)
    implementation(Deps.Libs.Androidx.Appcompat.RECYCLER_VIEW)
    implementation(Deps.Libs.Androidx.Room.RUNTIME)
    implementation(Deps.Libs.Androidx.DOCUMENTFILE)
    implementation(Deps.Libs.Androidx.Preferences.PREFERENCES_KTX)
    implementation(Deps.Libs.Androidx.Lifecycle.RUNTIME)
    implementation(Deps.Libs.KOTLINX_COROUTINES_ANDROID)
    implementation(Deps.Libs.OK_HTTP_3)

    implementation(Deps.Libs.Androidx.Paging.COMMON)
    implementation(Deps.Libs.Androidx.Paging.RUNTIME)
}
