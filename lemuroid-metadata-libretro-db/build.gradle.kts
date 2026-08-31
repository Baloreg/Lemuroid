plugins {
    id("com.android.library")
    id("com.android.legacy-kapt")
}

dependencies {
    implementation(project(":retrograde-util"))
    implementation(project(":retrograde-app-shared"))

    implementation(Deps.Libs.Androidx.Room.RUNTIME)
    implementation(Deps.Libs.Androidx.Room.KTX)
    implementation(Deps.Libs.Dagger.CORE)
    implementation(Deps.Libs.KOTLINX_COROUTINES_ANDROID)

    kapt(Deps.Libs.Androidx.Room.COMPILER)
    kapt(Deps.Libs.Dagger.COMPILER)
}

android {
    resourcePrefix("libretrodb_")
    namespace = "com.swordfish.lemuroid.metadata.libretrodb"
}
