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
    implementation(Deps.Libs.Play.FEATURE_DELIVERY)
    implementation(Deps.Libs.Play.FEATURE_DELIVERY_KTX)
    implementation(Deps.Libs.Play.REVIEW)
    implementation(Deps.Libs.Play.REVIEW_KTX)

    implementation(Deps.Libs.Gdrive.API_CLIENT)
    implementation(Deps.Libs.Gdrive.API_CLIENT_ANDROID)
    implementation(Deps.Libs.Gdrive.API_SERVICES_DRIVE)
    implementation(Deps.Libs.Play.PLAY_SERVICES)
    implementation(Deps.Libs.Play.COROUTINE)
    implementation(Deps.Libs.Androidx.Lifecycle.COMMON_JAVA8)
    kapt(Deps.Libs.Androidx.Lifecycle.PROCESSOR)

    implementation(Deps.Libs.Androidx.Leanback.LEANBACK)
    implementation(Deps.Libs.Androidx.Appcompat.CONSTRAINT_LAYOUT)
    implementation(Deps.Libs.MATERIAL)

    implementation(Deps.Libs.Dagger.CORE)

    implementation(Deps.Libs.KOTLINX_COROUTINES_ANDROID)
}
