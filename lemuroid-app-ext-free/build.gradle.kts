plugins {
    id("com.android.library")
    id("com.android.legacy-kapt")
}

android {
    namespace = "com.swordfish.lemuroid.ext"
}

dependencies {
    implementation(project(":retrograde-util"))
    implementation(project(":retrograde-app-shared"))

    implementation(Deps.Libs.RETROFIT_2)
    implementation(Deps.Libs.KOTLINX_COROUTINES_ANDROID)
}
