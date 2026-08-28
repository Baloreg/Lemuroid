package com.swordfish.lemuroid.app.shared.cheevos

import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.libretrodroid.Achievement
import com.swordfish.libretrodroid.CheevosEvent
import com.swordfish.libretrodroid.CheevosEventListener
import com.swordfish.libretrodroid.LibretroDroid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

class CheevosEventListenerImpl @Inject constructor(
    private val notificationManager: CheevosNotificationManager,
    private val translator: CheevosTranslator,
    private val settingsManager: SettingsManager
) : CheevosEventListener {
    private val scope = CoroutineScope(Dispatchers.IO)
    private var currentGameTitle: String? = null

    override fun onCheevosEvent(event: CheevosEvent) {
        scope.launch {
            if (event.type == CheevosEvent.TYPE_LOGIN_SUCCESS) {
                return@launch
            }

            val translateEnabled = settingsManager.cheevosTranslationEnabled()
            if (translateEnabled) {
                translator.prepare()
            }

            var translatedTitle = event.title ?: ""
            var translatedDescription = event.description ?: ""

            if (event.type == CheevosEvent.TYPE_GAME_LOADED) {
                currentGameTitle = event.title
                if (translateEnabled) {
                    // Pre-fetch and pre-translate all achievements for this game in the background
                    preFetchAchievements(event.title)
                }
            } else if (event.type == CheevosEvent.TYPE_ACHIEVEMENT_TRIGGERED && translateEnabled) {
                if (translatedTitle.isNotEmpty() || translatedDescription.isNotEmpty()) {
                    try {
                        val input = CheevosTranslator.AchievementInput(0L, translatedTitle, translatedDescription)
                        val results = translator.translateBatch(listOf(input), currentGameTitle)
                        val res = results.firstOrNull()
                        if (res != null) {
                            translatedTitle = res.title
                            translatedDescription = res.description
                        }
                    } catch (e: Exception) {
                        Timber.tag("Cheevos").w(e, "Error translating achievement trigger popup")
                        translatedTitle = translator.translate(translatedTitle)
                        translatedDescription = translator.translate(translatedDescription)
                    }
                }
            }

            val lemuroidEvent = CignuroidCheevosEvent(
                type = event.type,
                title = translatedTitle,
                description = translatedDescription,
                badgeUrl = event.badgeUrl ?: "",
                points = event.points
            )
            notificationManager.postEvent(lemuroidEvent)
        }

        when (event.type) {
            CheevosEvent.TYPE_ACHIEVEMENT_TRIGGERED -> {
                Timber.tag("Cheevos").i("Achievement unlocked: ${event.title} (${event.points} pts)")
            }
            CheevosEvent.TYPE_LOGIN_SUCCESS -> {
                Timber.tag("Cheevos").i("Login successful")
            }
            CheevosEvent.TYPE_LOGIN_FAILED -> {
                Timber.tag("Cheevos").e("Login failed: ${event.description}")
            }
            CheevosEvent.TYPE_GAME_LOADED -> {
                Timber.tag("Cheevos").i("Game loaded: ${event.title} - ${event.description}")
            }
            CheevosEvent.TYPE_SERVER_ERROR -> {
                Timber.tag("Cheevos").e("Server error: ${event.description}")
            }
        }
    }

    private suspend fun preFetchAchievements(gameTitle: String?) {
        try {
            val achievements = LibretroDroid.cheevosGetAchievements()
            val list = mutableListOf<CheevosTranslator.AchievementInput>()
            if (achievements is Array<*>) {
                for (i in achievements.indices) {
                    val ach = achievements[i]
                    if (ach is Achievement) {
                        val isWarning = ach.id <= 0 || (ach.points == 0 && ach.title?.contains("Warning", ignoreCase = true) == true)
                        if (!isWarning) {
                            list.add(
                                CheevosTranslator.AchievementInput(
                                    id = ach.id.toLong(),
                                    title = ach.title ?: "",
                                    description = ach.description ?: ""
                                )
                            )
                        }
                    }
                }
            }

            if (list.isNotEmpty()) {
                Timber.tag("Cheevos").d("Pre-translating ${list.size} achievements for game: $gameTitle")
                translator.translateBatch(list, gameTitle)
            }
        } catch (e: Throwable) {
            Timber.tag("Cheevos").w(e, "Pre-fetching achievements failed")
        }
    }
}

