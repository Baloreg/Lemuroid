package com.swordfish.lemuroid.app.utils.settings

import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import com.alorma.compose.settings.storage.base.SettingValueState

@Composable
fun rememberSafePreferenceStringsSetSettingState(
    key: String,
    defaultValue: Set<String>,
    preferences: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(LocalContext.current),
): SafeStringsSetPreferenceSettingValueState {
    val state = remember {
        SafeStringsSetPreferenceSettingValueState(preferences, key, defaultValue)
    }

    DisposableEffect(key, preferences) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, changedKey ->
            if (key == changedKey) {
                state.onExternalChange(prefs.safeGetStringSet(key, defaultValue) ?: defaultValue)
            }
        }
        preferences.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            preferences.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    return state
}

class SafeStringsSetPreferenceSettingValueState(
    private val preferences: SharedPreferences,
    val key: String,
    private val defaultValue: Set<String>,
) : SettingValueState<Set<String>> {
    private var _value by mutableStateOf(preferences.safeGetStringSet(key, defaultValue)!!)

    override var value: Set<String>
        set(index) {
            if (_value != index) {
                _value = index
                preferences.edit { putStringSet(key, _value) }
            }
        }
        get() = _value.toSet()

    fun onExternalChange(newValue: Set<String>) {
        _value = newValue
    }

    override fun reset() {
        value = defaultValue
    }
}
