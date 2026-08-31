/* ktlint-disable no-multi-spaces max-line-length */
object Deps {
    object Android {
        const val TARGET_SDK_VERSION  = 36
        const val COMPILE_SDK_VERSION = 37
        const val MIN_SDK_VERSION     = 24
        const val BUILD_TOOLS_VERSION = "37.0.0"
    }

    object Versions {
        const val DAGGER          = "2.60.1"
        const val GMS             = "18.5.0"
        const val KOTLIN          = "2.2.10"
        const val OK_HTTP         = "4.12.0"
        const val RETROFIT        = "2.11.0"
        const val WORK            = "2.10.0"
        const val NAVIGATION      = "2.10.0"
        const val LIFECYCLE       = "2.11.0"
        const val LEANBACK        = "1.2.0-alpha04"
        const val GOOGLE_API_CLIENT = "1.32.1"
        const val PAGING          = "3.3.2"
        const val ROOM            = "2.8.4"
        const val SERIALIZATION   = "1.7.3"
        const val FRAGMENT        = "1.8.5"
        const val ANDROIDX_ACTIVITY = "1.10.0"
        const val LIBRETRODROID   = "0.13.2"
        const val COMPOSE_BOM     = "2026.08.00"
        const val KOTLIN_EXTENSION = "1.5.15"
        const val PADKIT          = "1.0.0-beta1"
        const val MLKIT_TRANSLATE = "17.0.3"

        // Make sure this is compatible with current bom versions:
        // https://developer.android.com/jetpack/compose/bom/bom-mapping
        const val ACCOMPANIST     = "0.34.0"
    }

    object Libs {
        object Androidx {
            object Appcompat {
                const val APPCOMPAT = "androidx.appcompat:appcompat:1.7.0"
                const val RECYCLER_VIEW = "androidx.recyclerview:recyclerview:1.3.2"
                const val CONSTRAINT_LAYOUT = "androidx.constraintlayout:constraintlayout:2.2.0"
            }
            object Leanback {
                const val LEANBACK = "androidx.leanback:leanback:${Versions.LEANBACK}"
                const val LEANBACK_PREFERENCE = "androidx.leanback:leanback-preference:${Versions.LEANBACK}"
                const val LEANBACK_PAGING = "androidx.leanback:leanback-paging:1.1.0-alpha07"
                const val TV_PROVIDER = "androidx.tvprovider:tvprovider:1.0.0"
            }
            object Ktx {
                const val CORE = "androidx.core:core-ktx:1.15.0"
                const val CORE_KTX = "androidx.core:core-ktx:1.15.0"
                const val COLLECTION = "androidx.collection:collection-ktx:1.4.5"
            }
            object Lifecycle {
                const val COMMON_JAVA8 = "androidx.lifecycle:lifecycle-common-java8:${Versions.LIFECYCLE}"
                const val PROCESSOR = "androidx.lifecycle:lifecycle-compiler:${Versions.LIFECYCLE}"
                const val RUNTIME = "androidx.lifecycle:lifecycle-runtime-ktx:${Versions.LIFECYCLE}"
                const val REACTIVE_STREAMS = "android.arch.lifecycle:reactivestreams:1.1.1"
                const val VIEW_MODEL_COMPOSE = "androidx.lifecycle:lifecycle-viewmodel-compose:${Versions.LIFECYCLE}"
            }
            object Preferences {
                const val PREFERENCES_KTX = "androidx.preference:preference-ktx:1.1.1"
            }
            object Paging {
                const val COMMON = "androidx.paging:paging-common:${Versions.PAGING}"
                const val RUNTIME = "androidx.paging:paging-runtime:${Versions.PAGING}"
                const val COMPOSE = "androidx.paging:paging-compose:${Versions.PAGING}"
            }
            object Navigation {
                const val NAVIGATION_FRAGMENT = "androidx.navigation:navigation-fragment-ktx:${Versions.NAVIGATION}"
                const val NAVIGATION_UI = "androidx.navigation:navigation-ui-ktx:${Versions.NAVIGATION}"
                const val COMPOSE = "androidx.navigation:navigation-compose:${Versions.NAVIGATION}"
            }
            object Room {
                const val COMMON = "androidx.room:room-common:${Versions.ROOM}"
                const val COMPILER = "androidx.room:room-compiler:${Versions.ROOM}"
                const val RUNTIME = "androidx.room:room-runtime:${Versions.ROOM}"
                const val PAGING = "androidx.room:room-paging:${Versions.ROOM}"
                const val KTX = "androidx.room:room-ktx:${Versions.ROOM}"
            }
            object Fragment {
                const val FRAGMENT = "androidx.fragment:fragment:${Versions.FRAGMENT}"
                const val KTX = "androidx.fragment:fragment-ktx:${Versions.FRAGMENT}"
            }
            const val DOCUMENTFILE = "androidx.documentfile:documentfile:1.0.1"
            object Activity {
                const val ACTIVITY = "androidx.activity:activity:${Versions.ANDROIDX_ACTIVITY}"
                const val ACTIVITY_KTX = "androidx.activity:activity-ktx:${Versions.ANDROIDX_ACTIVITY}"
                const val COMPOSE = "androidx.activity:activity-compose:${Versions.ANDROIDX_ACTIVITY}"
            }
            object Compose {
                const val COMPOSE_BOM = "androidx.compose:compose-bom:${Versions.COMPOSE_BOM}"
                const val MATERIAL3 = "androidx.compose.material3:material3"
                const val EXTENDED_ICONS = "androidx.compose.material:material-icons-extended"
                const val TOOLING = "androidx.compose.ui:ui-tooling"
                const val TOOLING_PREVIEW = "androidx.compose.ui:ui-tooling-preview"
                const val GEOMETRY = "androidx.compose.ui:ui-geometry"
                const val RUNTIME = "androidx.compose.runtime:runtime"
                const val CONSTRAINT_LAYOUT = "androidx.constraintlayout:constraintlayout-compose:1.1.0"
                const val UNIT = "androidx.compose.ui:ui-unit-android"
                const val UI = "androidx.compose.ui:ui"

                object Accompanist {
                    const val SYSTEM_UI_CONTROLLER = "com.google.accompanist:accompanist-systemuicontroller:${Versions.ACCOMPANIST}"
                    const val NAVIGATION_MATERIAL = "com.google.accompanist:accompanist-navigation-material:${Versions.ACCOMPANIST}"
                    const val DRAWABLE_PAINTER = "com.google.accompanist:accompanist-drawablepainter:${Versions.ACCOMPANIST}"
                }
            }
            const val PROFILE_INSTALLER = "androidx.profileinstaller:profileinstaller:1.3.1"
        }
        object Mlkit {
            const val TRANSLATE = "com.google.mlkit:translate:${Versions.MLKIT_TRANSLATE}"
            const val COMMON = "com.google.mlkit:common:18.11.0"
        }
        object Gms {
            const val PLAY_SERVICES_BASE = "com.google.android.gms:play-services-base:18.5.0"
            const val PLAY_SERVICES_BASEMENT = "com.google.android.gms:play-services-basement:18.5.0"
        }
        object Arch {
            object Work {
                const val RUNTIME = "androidx.work:work-runtime:${Versions.WORK}"
                const val RUNTIME_KTX = "androidx.work:work-runtime-ktx:${Versions.WORK}"
            }
        }
        object Dagger {
            const val CORE = "com.google.dagger:dagger:${Versions.DAGGER}"
            const val COMPILER = "com.google.dagger:dagger-compiler:${Versions.DAGGER}"
            object Android {
                const val CORE = "com.google.dagger:dagger-android:${Versions.DAGGER}"
                const val PROCESSOR = "com.google.dagger:dagger-android-processor:${Versions.DAGGER}"
                const val SUPPORT = "com.google.dagger:dagger-android-support:${Versions.DAGGER}"
            }
        }
        object Kotlin {
            const val STDLIB = "stdlib"
            const val SERIALIZATION = "org.jetbrains.kotlinx:kotlinx-serialization-core:${Versions.SERIALIZATION}"
            const val SERIALIZATION_JSON = "org.jetbrains.kotlinx:kotlinx-serialization-json:${Versions.SERIALIZATION}"
        }
        object Play {
            const val REVIEW = "com.google.android.play:review:2.0.0"
            const val REVIEW_KTX = "com.google.android.play:review-ktx:2.0.0"
            const val FEATURE_DELIVERY = "com.google.android.play:feature-delivery:2.1.0"
            const val FEATURE_DELIVERY_KTX = "com.google.android.play:feature-delivery-ktx:2.1.0"
            const val PLAY_SERVICES = "com.google.android.gms:play-services-auth:17.0.0"
            const val COROUTINE = "org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.6.4"
        }
        object Gdrive {
            const val API_CLIENT            = "com.google.api-client:google-api-client:${Versions.GOOGLE_API_CLIENT}"
            const val API_CLIENT_ANDROID     = "com.google.api-client:google-api-client-android:${Versions.GOOGLE_API_CLIENT}"
            const val API_SERVICES_DRIVE     = "com.google.apis:google-api-services-drive:v3-rev20210725-${Versions.GOOGLE_API_CLIENT}"
        }
        object Coil {
            const val COIL = "io.coil-kt:coil:2.6.0"
            const val COIL_COMPOSE = "io.coil-kt:coil-compose:2.6.0"
        }

        object ComposeSettings {
            const val UI_TILES = "com.github.alorma.compose-settings:ui-tiles:2.1.0"
            const val UI_TILES_EXTENDED = "com.github.alorma.compose-settings:ui-tiles-extended:2.1.0"
            const val DISK_STORAGE = "com.github.alorma:compose-settings-storage-disk:2.0.0"
            const val MEMORY_STORAGE = "com.github.alorma:compose-settings-storage-memory:2.0.0"
        }

        const val KOTLINX_COROUTINES_ANDROID = "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.4"
        const val OKIO                     = "com.squareup.okio:okio:2.10.0"
        const val OK_HTTP_3                  = "com.squareup.okhttp3:okhttp:${Versions.OK_HTTP}"
        const val RETROFIT_2                 = "com.squareup.retrofit2:retrofit:${Versions.RETROFIT}"
        const val FLOW_PREFERENCES          = "com.fredporciuncula:flow-preferences:1.8.0"
        const val TIMBER                   = "com.jakewharton.timber:timber:5.0.1"
        const val MATERIAL                 = "com.google.android.material:material:1.6.1"
        const val GUAVA                    = "com.google.guava:guava:30.1.1-android"
        const val HARMONY                  = "com.frybits.harmony:harmony:1.1.9"
        const val STARTUP                  = "androidx.startup:startup-runtime:1.1.1"
        const val MLKIT_TRANSLATE_DEP      = "com.google.mlkit:translate:${Versions.MLKIT_TRANSLATE}"
        const val COMPOSE_HTML_TEXT        = "de.charlex.compose.material3:material3-html-text:2.0.0-beta01"
        const val COLLECTIONS_IMMUTABLE    = "org.jetbrains.kotlinx:kotlinx-collections-immutable:0.3.8"
        const val PADKIT_DEP               = "io.github.swordfish90:padkit:${Versions.PADKIT}"
//        const val libretrodroid            = "com.github.Swordfish90:LibretroDroid:${Versions.LIBRETRODROID}"
        const val LIBRETRODROID_DEP            = "com.swordfish:libretrodroid:unspecified"
    }

    object Plugins {
        const val ANDROID = "com.android.tools.build:gradle:9.3.2"
        const val NAVIGATION_SAFE_ARGS = "androidx.navigation:navigation-safe-args-gradle-plugin:${Versions.NAVIGATION}"
        const val KOTLIN_GRADLE_PLUGIN = "org.jetbrains.kotlin:kotlin-gradle-plugin:${Versions.KOTLIN}"
    }
}
