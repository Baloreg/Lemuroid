import com.android.build.gradle.BaseExtension

buildscript {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
    }
    dependencies {
        classpath(Deps.Plugins.ANDROID)
        classpath(Deps.Plugins.NAVIGATION_SAFE_ARGS)
        classpath(Deps.Plugins.KOTLIN_GRADLE_PLUGIN)
    }
}

plugins {
    id("org.jetbrains.kotlin.jvm") version Deps.Versions.KOTLIN
    id("com.github.ben-manes.versions") version "0.51.0"
    id("org.jetbrains.kotlin.plugin.serialization") version Deps.Versions.KOTLIN
    id("org.jlleitschuh.gradle.ktlint") version "12.1.0"
    id("com.android.test") version "9.3.2" apply false
    id("androidx.baselineprofile") version "1.4.1" apply false
    id("com.android.application") version "9.3.2" apply false
    id("com.android.legacy-kapt") version "9.3.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version Deps.Versions.KOTLIN apply false
}

allprojects {
    repositories {
        mavenLocal()
        google()
        mavenCentral()
        maven { setUrl("https://jitpack.io") }
    }

    configurations.all {
        resolutionStrategy.eachDependency {
            when (requested.group) {
                "org.jetbrains.kotlin" -> {
                    if (requested.name.startsWith("kotlin-stdlib-jre")) {
                        with(requested) {
                            useTarget("$group:${name.replace("jre", "jdk")}:$version")
                        }
                    }
                    useVersion(Deps.Versions.KOTLIN)
                }
            }
        }
    }
}

subprojects {
    afterEvaluate {
        if (hasProperty("android")) {
            // BaseExtension is common parent for application, library and test modules
            apply(plugin = "org.jlleitschuh.gradle.ktlint")

            extensions.configure(BaseExtension::class.java) {
                compileSdkVersion(Deps.Android.COMPILE_SDK_VERSION)
                buildToolsVersion(Deps.Android.BUILD_TOOLS_VERSION)
                defaultConfig {
                    minSdkVersion(Deps.Android.MIN_SDK_VERSION)
                    targetSdkVersion(Deps.Android.TARGET_SDK_VERSION)
                    multiDexEnabled = true
                }
                lintOptions {
                    isAbortOnError = true
                    disable("UnusedResources") // https://issuetracker.google.com/issues/63150366
                    disable("InvalidPackage")
                    disable("VectorPath")
                    disable("TrustAllX509TrustManager")
                }
                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }
            }
        }
    }

    configurations {
        all {
            exclude(group = "com.google.code.findbugs", module = "jsr305")
        }
    }
}

tasks {
    "clean"(Delete::class) {
        delete(buildDir)
    }
}
