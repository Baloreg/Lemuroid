
plugins {
    id("com.android.library")
    id("com.android.legacy-kapt")
    id("kotlinx-serialization")
}

android {
}

dependencies {
    implementation(project(":retrograde-util"))
    implementation(project(":lemuroid-touchinput"))

    api(Deps.Libs.Androidx.Lifecycle.COMMON_JAVA8)

    implementation(Deps.Libs.Arch.Work.RUNTIME)
    implementation(Deps.Libs.Arch.Work.RUNTIME_KTX)
    implementation(Deps.Libs.Androidx.Appcompat.APPCOMPAT)
    implementation(Deps.Libs.Androidx.Leanback.LEANBACK_PREFERENCE)
    implementation(Deps.Libs.Androidx.Ktx.COLLECTION)
    implementation(Deps.Libs.Androidx.Ktx.CORE)
    implementation(Deps.Libs.Androidx.Ktx.CORE_KTX)
    implementation(Deps.Libs.Androidx.Fragment.FRAGMENT)
    implementation(Deps.Libs.Androidx.Fragment.KTX)
    implementation(Deps.Libs.Androidx.Activity.ACTIVITY)
    implementation(Deps.Libs.Androidx.Activity.ACTIVITY_KTX)
    implementation(Deps.Libs.Androidx.Ktx.CORE_KTX)
    implementation(Deps.Libs.Androidx.Paging.COMMON)
    implementation(Deps.Libs.Androidx.Paging.RUNTIME)
    implementation(Deps.Libs.Androidx.Room.COMMON)
    implementation(Deps.Libs.Androidx.Room.RUNTIME)
    implementation(Deps.Libs.Androidx.Room.KTX)
    implementation(Deps.Libs.Androidx.Room.PAGING)
    implementation(Deps.Libs.Androidx.DOCUMENTFILE)
    implementation(Deps.Libs.Dagger.Android.CORE)
    implementation(Deps.Libs.Dagger.Android.SUPPORT)
    implementation(Deps.Libs.OK_HTTP_3)
    implementation(Deps.Libs.OKIO)
    implementation(Deps.Libs.RETROFIT_2)
    implementation(Deps.Libs.Kotlin.SERIALIZATION)
    implementation(Deps.Libs.Kotlin.SERIALIZATION_JSON)
    implementation(Deps.Libs.HARMONY)
    implementation(Deps.Libs.MATERIAL)
    implementation(Deps.Libs.KOTLINX_COROUTINES_ANDROID)
    implementation(Deps.Libs.FLOW_PREFERENCES)

    kapt(Deps.Libs.Androidx.Room.COMPILER)
}

android {
    defaultConfig {
        javaCompileOptions {
            annotationProcessorOptions {
                argument("room.schemaLocation", "$projectDir/schemas")
            }
        }
    }
    namespace = "com.swordfish.lemuroid.lib"
}
