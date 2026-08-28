package com.swordfish.lemuroid.app.tv.settings

import android.text.InputType
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceScreen
import androidx.preference.SwitchPreference
import com.swordfish.lemuroid.R

object TVCheevosPreferences {
    fun addCheevosPreferences(preferenceScreen: PreferenceScreen) {
        val context = preferenceScreen.context
        val enabledKey = context.getString(R.string.pref_key_cheevos_enabled)

        val enablePref = SwitchPreference(context).apply {
            key = enabledKey
            title = context.getString(R.string.settings_cheevos_enable)
            setDefaultValue(false)
        }
        preferenceScreen.addPreference(enablePref)

        val usernamePref = EditTextPreference(context).apply {
            key = context.getString(R.string.pref_key_cheevos_username)
            title = context.getString(R.string.settings_cheevos_username)
            summaryProvider = EditTextPreference.SimpleSummaryProvider.getInstance()
        }
        preferenceScreen.addPreference(usernamePref)

        val passwordPref = EditTextPreference(context).apply {
            key = context.getString(R.string.pref_key_cheevos_password)
            title = context.getString(R.string.settings_cheevos_password)
            summaryProvider = Preference.SummaryProvider<EditTextPreference> {
                if (it.text.isNullOrEmpty()) {
                    context.getString(R.string.settings_cheevos_password_empty)
                } else {
                    "••••••••"
                }
            }
            setOnBindEditTextListener { editText ->
                editText.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
        }
        preferenceScreen.addPreference(passwordPref)

        val translationPref = SwitchPreference(context).apply {
            key = context.getString(R.string.pref_key_cheevos_translation_enabled)
            title = context.getString(R.string.settings_cheevos_translation)
            summary = context.getString(R.string.settings_cheevos_translation_description)
            setDefaultValue(false)
            dependency = enabledKey
        }
        preferenceScreen.addPreference(translationPref)

        // Set dependencies after all preferences are added to the screen
        usernamePref.dependency = enabledKey
        passwordPref.dependency = enabledKey
    }
}
