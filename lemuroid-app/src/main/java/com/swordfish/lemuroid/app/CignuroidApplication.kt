package com.swordfish.lemuroid.app

import android.annotation.SuppressLint
import android.content.Context
import androidx.startup.AppInitializer
import androidx.work.ListenableWorker
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.google.android.material.color.DynamicColors
import com.google.mlkit.common.sdkinternal.MlKitContext
import com.google.mlkit.common.internal.CommonComponentRegistrar
import com.google.mlkit.nl.translate.NaturalLanguageTranslateRegistrar
import com.swordfish.lemuroid.app.shared.covers.CoverUtils
import com.swordfish.lemuroid.app.shared.startup.GameProcessInitializer
import com.swordfish.lemuroid.app.shared.startup.MainProcessInitializer
import com.swordfish.lemuroid.app.utils.android.isMainProcess
import timber.log.Timber
import com.swordfish.lemuroid.ext.feature.context.ContextHandler
import com.swordfish.lemuroid.lib.injection.HasWorkerInjector
import dagger.android.AndroidInjector
import dagger.android.DispatchingAndroidInjector
import dagger.android.DaggerApplication
import javax.inject.Inject

class CignuroidApplication : DaggerApplication(), HasWorkerInjector, ImageLoaderFactory {
    @Inject
    lateinit var workerInjector: DispatchingAndroidInjector<Any>

    val applicationComponent: CignuroidApplicationComponent by lazy {
        DaggerCignuroidApplicationComponent.builder().create(this) as CignuroidApplicationComponent
    }

    @SuppressLint("CheckResult")
    override fun onCreate() {
        super.onCreate()
        Timber.tag("Cheevos").i("CignuroidApplication.onCreate in process: ${isMainProcess()}")

        // Inizializzazione manuale di ML Kit per supporto multi-processo
        try {
            // Importante: ML Kit necessita di essere inizializzato in ogni processo separatamente
            MlKitContext.initialize(this, listOf(
                CommonComponentRegistrar(),
                NaturalLanguageTranslateRegistrar()
            ))
            Timber.tag("Cheevos").i("ML Kit manually initialized in process: ${isMainProcess()}")
        } catch (e: Exception) {
            Timber.tag("Cheevos").w("ML Kit already initialized or failed: ${e.message}")
        }

        val initializeComponent =
            if (isMainProcess()) {
                MainProcessInitializer::class.java
            } else {
                GameProcessInitializer::class.java
            }

        AppInitializer.getInstance(this).initializeComponent(initializeComponent)

        DynamicColors.applyToActivitiesIfAvailable(this)
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        ContextHandler.attachBaseContext(base)
    }

    override fun applicationInjector(): AndroidInjector<out DaggerApplication> {
        return applicationComponent
    }

    override fun workerInjector(): AndroidInjector<ListenableWorker> = workerInjector as AndroidInjector<ListenableWorker>

    override fun newImageLoader(): ImageLoader {
        return CoverUtils.buildImageLoader(applicationContext)
    }
}
