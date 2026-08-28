package com.swordfish.lemuroid.app.mobile.feature.settings.cheevos

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.utils.android.settings.CignuroidCardSettingsGroup
import com.swordfish.lemuroid.app.utils.android.settings.CignuroidSettingsMenuLink
import com.swordfish.lemuroid.app.utils.android.settings.CignuroidSettingsPage
import com.swordfish.lemuroid.app.utils.android.settings.CignuroidSettingsSwitch
import com.swordfish.lemuroid.app.utils.android.settings.CignuroidSettingsTextField
import com.swordfish.lemuroid.app.utils.android.settings.booleanPreferenceState
import com.swordfish.lemuroid.app.utils.android.settings.stringPreferenceState

@Composable
fun CheevosSettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: CheevosSettingsViewModel,
) {
    val cheevosEnabled = booleanPreferenceState(R.string.pref_key_cheevos_enabled, false)
    val translationEnabled = booleanPreferenceState(R.string.pref_key_cheevos_translation_enabled, false)
    val passwordState = stringPreferenceState(R.string.pref_key_cheevos_password, "")
    val loginStatus = viewModel.loginStatus.collectAsState().value

    val uriHandler = LocalUriHandler.current

    CignuroidSettingsPage(modifier = modifier.fillMaxSize()) {
        CignuroidCardSettingsGroup {
            CignuroidSettingsSwitch(
                state = cheevosEnabled,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_enable)) },
                subtitle = { Text(text = stringResource(id = R.string.settings_description_cheevos)) },
                onCheckedChange = { 
                    cheevosEnabled.value = it
                    if (it) {
                        translationEnabled.value = true
                        viewModel.onEnableTranslation()
                    }
                }
            )
            val usernameState = stringPreferenceState(R.string.pref_key_cheevos_username, "")
            CignuroidSettingsTextField(
                enabled = cheevosEnabled.value,
                state = usernameState,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_username)) },
                subtitle = {
                    if (usernameState.value.isEmpty()) {
                        Text(
                            text = stringResource(id = R.string.settings_cheevos_username_empty),
                            color = if (cheevosEnabled.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        )
                    } else {
                        Text(text = usernameState.value)
                    }
                },
                onValueSaved = { viewModel.verifyLogin() }
            )
            CignuroidSettingsTextField(
                enabled = cheevosEnabled.value,
                state = passwordState,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_password)) },
                subtitle = {
                    if (passwordState.value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_cheevos_password_empty),
                            color = if (cheevosEnabled.value) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                        )
                    } else {
                        Text(text = "••••••••")
                    }
                },
                isPassword = true,
                onValueSaved = { viewModel.verifyLogin() }
            )

            // Feedback del login
            if (cheevosEnabled.value && loginStatus != CheevosSettingsViewModel.LoginStatus.Idle) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (loginStatus) {
                        is CheevosSettingsViewModel.LoginStatus.Checking -> {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Verifica credenziali...", style = MaterialTheme.typography.bodySmall)
                        }
                        is CheevosSettingsViewModel.LoginStatus.Success -> {
                            Icon(
                                Icons.Default.CheckCircle, 
                                contentDescription = null, 
                                tint = Color(0xFF3EE366),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Accesso verificato!", color = Color(0xFF3EE366), style = MaterialTheme.typography.bodySmall)
                        }
                        is CheevosSettingsViewModel.LoginStatus.Error -> {
                            Icon(
                                Icons.Default.Error, 
                                contentDescription = null, 
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = loginStatus.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        else -> {}
                    }
                }
            }

            CignuroidSettingsMenuLink(
                enabled = cheevosEnabled.value,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_create_account)) },
                onClick = { uriHandler.openUri("https://retroachievements.org/createaccount.php") }
            )
        }

        CignuroidCardSettingsGroup(
            title = { Text(text = stringResource(id = R.string.settings_cheevos_translation)) }
        ) {
            CignuroidSettingsSwitch(
                enabled = cheevosEnabled.value,
                state = translationEnabled,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_translation)) },
                subtitle = { Text(text = stringResource(R.string.settings_cheevos_translation_description)) },
                onCheckedChange = { 
                    translationEnabled.value = it
                    if (it) viewModel.onEnableTranslation() 
                }
            )

            val geminiApiKey = stringPreferenceState(R.string.pref_key_cheevos_gemini_api_key, "")
            CignuroidSettingsTextField(
                enabled = cheevosEnabled.value && translationEnabled.value,
                state = geminiApiKey,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_gemini_api_key)) },
                subtitle = {
                    if (geminiApiKey.value.isEmpty()) {
                        Text(
                            text = stringResource(id = R.string.settings_cheevos_gemini_api_key_description),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text(text = "••••••••••••••••")
                    }
                },
                isPassword = true,
                onValueSaved = { }
            )

            val cacheClearMessage = viewModel.cacheClearMessage.collectAsState().value
            CignuroidSettingsMenuLink(
                enabled = cheevosEnabled.value && translationEnabled.value,
                title = { Text(text = stringResource(id = R.string.settings_cheevos_clear_cache)) },
                subtitle = {
                    if (cacheClearMessage == "SUCCESS") {
                        Text(
                            text = stringResource(id = R.string.settings_cheevos_clear_cache_success),
                            color = Color(0xFF3EE366)
                        )
                    } else {
                        Text(text = stringResource(id = R.string.settings_cheevos_clear_cache_description))
                    }
                },
                onClick = { viewModel.clearTranslationCache() }
            )
        }
    }
}

