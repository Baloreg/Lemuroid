package com.swordfish.lemuroid.app.shared.startup

import android.content.Context
import androidx.startup.Initializer
import com.swordfish.lemuroid.app.LemuroidApplication
import com.swordfish.lemuroid.app.shared.game.GameProcessLock
import com.swordfish.libretrodroid.LibretroDroid
import timber.log.Timber

class GameProcessInitializer : Initializer<Unit> {
    override fun create(context: Context) {
        Timber.i("Requested initialization of game process tasks")
        GameProcessLock.acquire(context.applicationContext)

        val application = context.applicationContext as LemuroidApplication
        LibretroDroid.setCheevosNetworkClient(application.applicationComponent.cheevosNetworkClient())
    }

    override fun dependencies(): List<Class<out Initializer<*>>> {
        return listOf(DebugInitializer::class.java)
    }
}
