package com.swordfish.lemuroid.app.utils.android.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.alorma.compose.settings.storage.base.SettingValueState
import com.swordfish.lemuroid.R

@Composable
fun CignuroidSettingsTextField(
    enabled: Boolean = true,
    state: SettingValueState<String>,
    title: @Composable () -> Unit,
    subtitle: (@Composable () -> Unit)? = null,
    isPassword: Boolean = false,
    onValueSaved: ((String) -> Unit)? = null,
) {
    var showDialog by remember { mutableStateOf(false) }

    CignuroidSettingsMenuLink(
        enabled = enabled,
        title = title,
        subtitle = subtitle ?: {
            if (state.value.isNotEmpty()) {
                Text(text = if (isPassword) "••••••••" else state.value)
            }
        },
        onClick = { showDialog = true },
    )

    if (showDialog) {
        var tempValue by remember { mutableStateOf(state.value) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = title,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            text = {
                Column {
                    TextField(
                        value = tempValue,
                        onValueChange = { tempValue = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                        keyboardOptions = if (isPassword) {
                            KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                autoCorrect = false
                            )
                        } else {
                            KeyboardOptions.Default
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    state.value = tempValue
                    onValueSaved?.invoke(tempValue)
                    showDialog = false
                }) {
                    Text(text = stringResource(id = R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(text = stringResource(id = R.string.cancel))
                }
            }
        )
    }
}
