package com.swordfish.lemuroid.app.shared.startup

import android.content.Context
import androidx.startup.Initializer
import com.swordfish.lemuroid.app.CignuroidApplication
import com.swordfish.lemuroid.app.shared.game.GameProcessLock
import com.swordfish.libretrodroid.LibretroDroid
import kotlinx.coroutines.runBlocking
import timber.log.Timber

class GameProcessInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.tag("Cheevos").i("GameProcessInitializer.create started")
        GameProcessLock.acquire(context.applicationContext)
        Timber.tag("Cheevos").i("GameProcessLock acquired")

        val application = context.applicationContext as CignuroidApplication
        Timber.tag("Cheevos").i("Application cast successful")
        val client = application.applicationComponent.cheevosNetworkClient()
        Timber.tag("Cheevos").i("Setting Cheevos Network Client: $client")
        LibretroDroid.setCheevosNetworkClient(client)
        Timber.tag("Cheevos").i("LibretroDroid.setCheevosNetworkClient called")

        val listener = application.applicationComponent.cheevosEventListener()
        Timber.tag("Cheevos").i("Setting Cheevos Event Listener: $listener")
        LibretroDroid.setCheevosEventListener(listener)
        Timber.tag("Cheevos").i("LibretroDroid.setCheevosEventListener called")

        val settingsManager = application.applicationComponent.settingsManager()
        runBlocking {
            if (settingsManager.cheevosEnabled()) {
                val username = settingsManager.cheevosUsername()
                val password = settingsManager.cheevosPassword()
                if (username.isNotEmpty() && password.isNotEmpty()) {
                    Timber.tag("Cheevos").i("Attempting LibretroDroid.cheevosLogin for $username...")
                    LibretroDroid.cheevosLogin(username, password)
                } else {
                    Timber.tag("Cheevos").w("Cheevos enabled but username or password missing")
                }
            } else {
                Timber.tag("Cheevos").i("Cheevos disabled in settings")
            }
        }
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(DebugInitializer::class.java)
    }
}
