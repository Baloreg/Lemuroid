package com.swordfish.lemuroid.app.tv.gamemenu

import android.os.Bundle
import android.view.View
import androidx.leanback.preference.LeanbackPreferenceFragmentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import androidx.core.content.res.ResourcesCompat
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.cheevos.CheevosTranslator
import com.swordfish.lemuroid.app.shared.coreoptions.CoreOptionsPreferenceHelper
import com.swordfish.lemuroid.app.shared.coreoptions.CignuroidCoreOption
import com.swordfish.lemuroid.app.shared.gamemenu.GameMenuHelper
import com.swordfish.lemuroid.app.shared.input.InputDeviceManager
import com.swordfish.lemuroid.common.coroutines.launchOnState
import com.swordfish.lemuroid.common.coroutines.safeCollect
import com.swordfish.lemuroid.lib.library.SystemCoreConfig
import com.swordfish.lemuroid.lib.library.db.entity.Game
import com.swordfish.lemuroid.lib.preferences.SharedPreferencesHelper
import com.swordfish.lemuroid.lib.saves.StatesManager
import com.swordfish.lemuroid.lib.saves.StatesPreviewManager
import com.swordfish.libretrodroid.Achievement
import com.swordfish.libretrodroid.LibretroDroid
import kotlinx.coroutines.launch

class TVGameMenuFragment(
    private val statesManager: StatesManager,
    private val statesPreviewManager: StatesPreviewManager,
    private val inputDeviceManager: InputDeviceManager,
    private val game: Game,
    private val systemCoreConfig: SystemCoreConfig,
    private val coreOptions: Array<CignuroidCoreOption>,
    private val advancedCoreOptions: Array<CignuroidCoreOption>,
    private val numDisks: Int,
    private val currentDisk: Int,
    private val audioEnabled: Boolean,
    private val fastForwardEnabled: Boolean,
    private val fastForwardSupported: Boolean,
    private val translator: CheevosTranslator,
    private val settingsManager: SettingsManager
) : LeanbackPreferenceFragmentCompat() {
    
    private var showTranslated = true

    override fun onCreatePreferences(
        savedInstanceState: Bundle?,
        rootKey: String?,
    ) {
        preferenceManager.preferenceDataStore =
            SharedPreferencesHelper.getSharedPreferencesDataStore(requireContext())
        setPreferencesFromResource(R.xml.tv_game_settings, rootKey)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)

        GameMenuHelper.setupAudioOption(preferenceScreen, audioEnabled)
        GameMenuHelper.setupFastForwardOption(preferenceScreen, fastForwardEnabled, fastForwardSupported)
        GameMenuHelper.setupSaveOption(preferenceScreen, systemCoreConfig)

        if (numDisks > 1) {
            GameMenuHelper.setupChangeDiskOption(activity, preferenceScreen, currentDisk, numDisks)
        }

        launchOnState(Lifecycle.State.CREATED) {
            initializeLoadAndSave()
        }

        launchOnState(Lifecycle.State.CREATED) {
            initializeControllers()
        }

        setupAchievements()
    }

    private fun setupAchievements() {
        val achievementsScreen = findPreference<PreferenceScreen>("pref_game_section_achievements")
        if (achievementsScreen == null) return

        val isLoaded = try { LibretroDroid.cheevosIsGameLoaded() } catch (e: Throwable) { false }
        if (!isLoaded) {
            achievementsScreen.isVisible = false
            return
        }
        
        achievementsScreen.removeAll()
        val loadingPref = Preference(requireContext()).apply {
            title = "Caricamento obiettivi..."
            isSelectable = false
        }
        achievementsScreen.addPreference(loadingPref)

        lifecycleScope.launch {
            val translateEnabled = settingsManager.cheevosTranslationEnabled()
            if (translateEnabled) {
                translator.prepare()
            }

            val originalArr: Array<Achievement>? = try {
                LibretroDroid.cheevosGetAchievements()
            } catch (e: Throwable) {
                null
            }

            achievementsScreen.removeAll()

            if (originalArr != null && originalArr.isNotEmpty()) {
                val inputs = originalArr.map { ach ->
                    CheevosTranslator.AchievementInput(ach.id.toLong(), ach.title ?: "", ach.description ?: "")
                }
                val translatedList = if (translateEnabled && showTranslated) {
                    translator.translateBatch(inputs, game.title)
                } else null

                // Opzione per cambiare lingua su TV (simulata come prima voce)
                if (translateEnabled) {
                    val togglePref = Preference(requireContext()).apply {
                        title = if (showTranslated) "🇮🇹 Traduzione Attiva (Premi per Originale)" else "🇬🇧 Testo Originale (Premi per Tradurre)"
                        summary = "Cambia la lingua degli obiettivi"
                        onPreferenceClickListener = Preference.OnPreferenceClickListener {
                            showTranslated = !showTranslated
                            setupAchievements()
                            true
                        }
                    }
                    achievementsScreen.addPreference(togglePref)
                }

                for ((index, ach) in originalArr.withIndex()) {
                    val tTitle = translatedList?.getOrNull(index)?.title ?: ach.title ?: ""
                    val tDesc = translatedList?.getOrNull(index)?.description ?: ach.description ?: ""
                    
                    val pref = Preference(requireContext()).apply {
                        title = tTitle
                        summary = "${ach.points} pts - $tDesc"
                        isSelectable = false
                        if (ach.state == 2) {
                            icon = ResourcesCompat.getDrawable(resources, R.drawable.ic_trophy, null)
                        }
                    }
                    achievementsScreen.addPreference(pref)
                }
            } else {
                val emptyPref = Preference(requireContext()).apply {
                    title = "Nessun obiettivo trovato"
                    isSelectable = false
                }
                achievementsScreen.addPreference(emptyPref)
            }
        }
    }

    private suspend fun initializeControllers() {
        inputDeviceManager.getGamePadsObservable()
            .safeCollect { setupCoreOptions(it.size) }
    }

    private fun setupCoreOptions(connectedGamePads: Int) {
        val coreOptionsScreen =
            findPreference<PreferenceScreen>(GameMenuHelper.SECTION_CORE_OPTIONS)
                ?: return

        coreOptionsScreen.removeAll()

        CoreOptionsPreferenceHelper.addPreferences(
            coreOptionsScreen,
            game.systemId,
            coreOptions.toList(),
            advancedCoreOptions.toList(),
        )

        CoreOptionsPreferenceHelper.addControllers(
            coreOptionsScreen,
            game.systemId,
            systemCoreConfig.coreID,
            connectedGamePads,
            systemCoreConfig.controllerConfigs,
        )
    }

    private suspend fun initializeLoadAndSave() {
        val saveScreen = findPreference<PreferenceScreen>(GameMenuHelper.SECTION_SAVE_GAME)
        val loadScreen = findPreference<PreferenceScreen>(GameMenuHelper.SECTION_LOAD_GAME)

        saveScreen?.isEnabled = systemCoreConfig.statesSupported
        loadScreen?.isEnabled = systemCoreConfig.statesSupported

        val slotsInfo = statesManager.getSavedSlotsInfo(game, systemCoreConfig.coreID)

        slotsInfo.forEachIndexed { index, saveInfo ->
            val bitmap =
                GameMenuHelper.getSaveStateBitmap(
                    requireContext(),
                    statesPreviewManager,
                    saveInfo,
                    game,
                    systemCoreConfig.coreID,
                    index,
                )

            if (saveScreen != null) {
                GameMenuHelper.addSavePreference(saveScreen, index, saveInfo, bitmap)
            }

            if (loadScreen != null) {
                GameMenuHelper.addLoadPreference(loadScreen, index, saveInfo, bitmap)
            }
        }
    }

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        if (GameMenuHelper.onPreferenceTreeClicked(activity, preference)) {
            return true
        }
        return super.onPreferenceTreeClick(preference)
    }

    @dagger.Module
    class Module
}
