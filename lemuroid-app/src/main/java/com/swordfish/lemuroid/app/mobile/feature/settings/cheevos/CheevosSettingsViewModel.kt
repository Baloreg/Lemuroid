package com.swordfish.lemuroid.app.mobile.feature.settings.cheevos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.cheevos.CheevosTranslator
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber

class CheevosSettingsViewModel(
    private val settingsManager: SettingsManager,
    private val translator: CheevosTranslator,
    private val retrogradeDatabase: RetrogradeDatabase
) : ViewModel() {

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking

    private val _loginStatus = MutableStateFlow<LoginStatus>(LoginStatus.Idle)
    val loginStatus: StateFlow<LoginStatus> = _loginStatus

    private val _cacheClearMessage = MutableStateFlow<String?>(null)
    val cacheClearMessage: StateFlow<String?> = _cacheClearMessage

    val isDownloading = translator.isDownloading
    val isTranslationReady = translator.isReady

    private val okHttpClient = OkHttpClient()
    private val json = Json { ignoreUnknownKeys = true }

    sealed class LoginStatus {
        object Idle : LoginStatus()
        object Checking : LoginStatus()
        object Success : LoginStatus()
        data class Error(val message: String) : LoginStatus()
    }

    init {
        viewModelScope.launch {
            translator.prepare()
            if (settingsManager.cheevosEnabled()) {
                verifyLogin()
            }
        }
    }

    fun onEnableTranslation() {
        viewModelScope.launch {
            translator.prepare()
        }
    }

    fun clearTranslationCache() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    retrogradeDatabase.achievementTranslationDao().deleteAll()
                    _cacheClearMessage.value = "SUCCESS"
                } catch (e: Exception) {
                    Timber.tag("Cheevos").e(e, "Error clearing translation cache")
                    _cacheClearMessage.value = "ERROR"
                }
            }
        }
    }

    fun resetCacheClearMessage() {
        _cacheClearMessage.value = null
    }

    fun verifyLogin() {
        viewModelScope.launch {
            val username = settingsManager.cheevosUsername()
            val password = settingsManager.cheevosPassword()

            if (username.isEmpty() || password.isEmpty()) {
                _loginStatus.value = LoginStatus.Idle
                return@launch
            }

            _loginStatus.value = LoginStatus.Checking
            
            val result = withContext(Dispatchers.IO) {
                try {
                    val url = "https://retroachievements.org/dorequest.php".toHttpUrl().newBuilder()
                        .addQueryParameter("r", "login")
                        .addQueryParameter("u", username)
                        .addQueryParameter("p", password)
                        .build()
                    
                    val request = Request.Builder()
                        .url(url)
                        .header("User-Agent", "Cignuroid/1.17.0")
                        .build()
                    okHttpClient.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body?.string()
                            if (body != null) {
                                val jsonResponse = json.parseToJsonElement(body) as JsonObject
                                val success = jsonResponse["Success"]?.jsonPrimitive?.boolean ?: false
                                if (success) {
                                    LoginStatus.Success
                                } else {
                                    val error = jsonResponse["Error"]?.jsonPrimitive?.content ?: "Errore sconosciuto"
                                    LoginStatus.Error(error)
                                }
                            } else {
                                LoginStatus.Error("Risposta vuota dal server")
                            }
                        } else {
                            LoginStatus.Error("Errore del server: ${response.code}")
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "RetroAchievements login verification failed")
                    LoginStatus.Error("Impossibile connettersi a RetroAchievements")
                }
            }
            _loginStatus.value = result
        }
    }

    class Factory(
        private val settingsManager: SettingsManager,
        private val translator: CheevosTranslator,
        private val retrogradeDatabase: RetrogradeDatabase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CheevosSettingsViewModel(settingsManager, translator, retrogradeDatabase) as T
        }
    }
}

