package com.swordfish.lemuroid.app.mobile.shared.compose.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.utils.android.settings.stringPreferenceState

@Composable
fun AppTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    useSurface: Boolean = true,
    content: @Composable () -> Unit,
) {
    val themeState = stringPreferenceState(R.string.pref_key_app_theme, "green")
    val theme = themeState.value

    val colors =
        when (theme) {
            "green", "default" -> GreenColorScheme
            "blue" -> BlueColorScheme
            "amoled" -> AmoledColorScheme
            "red" -> RedColorScheme
            "orange" -> OrangeColorScheme
            "purple" -> PurpleColorScheme
            "pink" -> PinkColorScheme
            else -> GreenColorScheme // Predefinito: Verde Material
        }

    MaterialTheme(colorScheme = colors) {
        if (useSurface) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                content()
            }
        } else {
            content()
        }
    }
}
