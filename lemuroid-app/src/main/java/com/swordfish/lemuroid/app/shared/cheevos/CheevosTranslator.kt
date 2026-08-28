package com.swordfish.lemuroid.app.shared.cheevos

import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.lib.injection.PerApp
import com.swordfish.lemuroid.lib.library.db.RetrogradeDatabase
import com.swordfish.lemuroid.lib.library.db.entity.AchievementTranslation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@PerApp
class CheevosTranslator @Inject constructor(
    private val retrogradeDatabase: RetrogradeDatabase,
    okHttpClient: OkHttpClient,
    private val settingsManager: SettingsManager,
    private val gamingGlossary: GamingGlossary
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val translationMutex = Mutex()

    private val _isReady = MutableStateFlow(true)
    val isReady: StateFlow<Boolean> = _isReady

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading

    private val fastHttpClient = okHttpClient.newBuilder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private var mlKitTranslator: com.google.mlkit.nl.translate.Translator? = null

    data class TranslationResult(
        val achievementId: Long,
        val title: String,
        val description: String,
        val source: String
    )

    @Serializable
    data class AchievementInput(
        val id: Long,
        val title: String,
        val description: String
    )

    fun prepare() {
        try {
            if (mlKitTranslator == null) {
                val options = TranslatorOptions.Builder()
                    .setSourceLanguage(TranslateLanguage.ENGLISH)
                    .setTargetLanguage(TranslateLanguage.ITALIAN)
                    .build()
                mlKitTranslator = Translation.getClient(options)
            }
        } catch (e: Throwable) {
            Timber.tag("Cheevos").w(e, "ML Kit prepare optional init")
        }
    }

    suspend fun translateBatch(inputs: List<AchievementInput>, gameTitle: String? = null): List<TranslationResult> {
        val targetLang = Locale.getDefault().language
        if (!targetLang.startsWith("it")) {
            return inputs.map { TranslationResult(it.id, it.title, it.description, "Original ($targetLang)") }
        }

        if (inputs.isEmpty()) return emptyList()

        val results = mutableMapOf<Long, TranslationResult>()
        val toTranslate = mutableListOf<AchievementInput>()
        val dao = retrogradeDatabase.achievementTranslationDao()

        // 1. Check Cache in SQLite Database
        withContext(Dispatchers.IO) {
            inputs.forEach { input ->
                val cached = try { dao.selectByAchievementId(input.id) } catch (_: Exception) { null }
                if (cached != null && cached.translatedTitle.isNotBlank()) {
                    results[input.id] = TranslationResult(
                        achievementId = input.id,
                        title = cached.translatedTitle,
                        description = cached.translatedDescription,
                        source = "Cache"
                    )
                } else {
                    toTranslate.add(input)
                }
            }
        }

        if (toTranslate.isEmpty()) {
            return inputs.map { results[it.id]!! }
        }

        // 2. Determine translation strategy
        val userApiKey = withContext(Dispatchers.IO) { settingsManager.cheevosGeminiApiKey().trim() }
        val newTranslationsToSave = mutableListOf<AchievementTranslation>()

        if (userApiKey.isNotBlank()) {
            // Tier 1: User-provided Google AI Studio Gemini API Key
            val chunks = toTranslate.chunked(15)
            val failedForGemini = mutableListOf<AchievementInput>()

            for (chunk in chunks) {
                val geminiResult = translateWithGemini(userApiKey, chunk, gameTitle)
                if (geminiResult != null && geminiResult.size == chunk.size) {
                    geminiResult.forEach { res ->
                        val finalTitle = gamingGlossary.apply(res.title, gameTitle)
                        val finalDesc = gamingGlossary.apply(res.description, gameTitle)
                        results[res.id] = TranslationResult(res.id, finalTitle, finalDesc, "Gemini IA")
                        newTranslationsToSave.add(
                            AchievementTranslation(
                                achievementId = res.id,
                                translatedTitle = finalTitle,
                                translatedDescription = finalDesc
                            )
                        )
                    }
                } else {
                    failedForGemini.addAll(chunk)
                }
            }

            // Fallback remaining items to Google Translate
            if (failedForGemini.isNotEmpty()) {
                val gtxResults = translateWithGoogleTranslate(failedForGemini, gameTitle)
                gtxResults.forEach { res ->
                    results[res.achievementId] = res
                    newTranslationsToSave.add(
                        AchievementTranslation(
                            achievementId = res.achievementId,
                            translatedTitle = res.title,
                            translatedDescription = res.description
                        )
                    )
                }
            }
        } else {
            // Tier 2: Free Out-of-the-Box Google Translate Batch Engine
            val gtxResults = translateWithGoogleTranslate(toTranslate, gameTitle)
            gtxResults.forEach { res ->
                results[res.achievementId] = res
                newTranslationsToSave.add(
                    AchievementTranslation(
                        achievementId = res.achievementId,
                        translatedTitle = res.title,
                        translatedDescription = res.description
                    )
                )
            }
        }

        // Save newly translated achievements to Cache DB
        if (newTranslationsToSave.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                try {
                    dao.insertAll(newTranslationsToSave)
                } catch (e: Exception) {
                    Timber.tag("Cheevos").e(e, "Failed to save translations to DB cache")
                }
            }
        }

        return inputs.map { results[it.id] ?: TranslationResult(it.id, it.title, it.description, "Originale") }
    }

    /**
     * Translates a single text or looks up in cache. Used for real-time popups and TV menus.
     */
    suspend fun translateText(text: String, gameTitle: String? = null): String {
        if (text.isBlank()) return text
        val targetLang = Locale.getDefault().language
        if (!targetLang.startsWith("it")) return text

        // Check if plain text can be resolved via glossary first
        val glossaried = gamingGlossary.apply(text, gameTitle)
        if (glossaried != text) {
            return glossaried
        }

        // Quick single translation
        val singleInput = AchievementInput(0L, text, "")
        val translated = translateWithGoogleTranslate(listOf(singleInput), gameTitle).firstOrNull()
        return translated?.title ?: glossaried
    }

    fun translate(text: String): String {
        if (text.isBlank()) return text
        // Fast synchronous glossary conversion for instant UI rendering
        return gamingGlossary.apply(text, null)
    }

    private suspend fun translateWithGoogleTranslate(
        inputs: List<AchievementInput>,
        gameTitle: String?
    ): List<TranslationResult> {
        val results = mutableListOf<TranslationResult>()
        val chunks = inputs.chunked(10)

        for (chunk in chunks) {
            val chunkResults = translateGtxChunk(chunk, gameTitle)
            results.addAll(chunkResults)
        }

        return results
    }

    private suspend fun translateGtxChunk(
        chunk: List<AchievementInput>,
        gameTitle: String?
    ): List<TranslationResult> {
        val delimiter = "\n<<<ACHIEVEMENT_SPLIT>>>\n"
        val subDelimiter = "\n<<<ITEM_SPLIT>>>\n"

        // Build composite text: "Title 1\n<<<ITEM_SPLIT>>>\nDesc 1\n<<<ACHIEVEMENT_SPLIT>>>\nTitle 2..."
        val compositeText = chunk.joinToString(delimiter) {
            "${it.title}$subDelimiter${it.description}"
        }

        val translatedComposite = translationMutex.withLock {
            executeGtxRequest(compositeText)
        }

        if (translatedComposite != null) {
            val rawAchievements = translatedComposite.split(Regex("\\s*<<<ACHIEVEMENT_SPLIT>>>\\s*"))
            return chunk.mapIndexed { index, input ->
                val achBlock = rawAchievements.getOrNull(index)
                if (achBlock != null) {
                    val parts = achBlock.split(Regex("\\s*<<<ITEM_SPLIT>>>\\s*"))
                    val rawTitle = parts.getOrNull(0)?.trim() ?: input.title
                    val rawDesc = parts.getOrNull(1)?.trim() ?: (if (parts.size == 1 && input.description.isEmpty()) "" else input.description)
                    val finalTitle = gamingGlossary.apply(rawTitle, gameTitle)
                    val finalDesc = gamingGlossary.apply(rawDesc, gameTitle)
                    TranslationResult(input.id, finalTitle, finalDesc, "Google")
                } else {
                    fallbackTranslateItem(input, gameTitle)
                }
            }
        }

        // If GTX network failed, fallback each item
        return chunk.map { fallbackTranslateItem(it, gameTitle) }
    }

    private suspend fun executeGtxRequest(text: String, retryCount: Int = 1): String? {
        return withContext(Dispatchers.IO) {
            try {
                val formBody = FormBody.Builder()
                    .add("client", "gtx")
                    .add("sl", "en")
                    .add("tl", "it")
                    .add("dt", "t")
                    .add("q", text)
                    .build()

                val request = Request.Builder()
                    .url("https://translate.googleapis.com/translate_a/single")
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile; rv:128.0) Gecko/128.0 Firefox/128.0")
                    .post(formBody)
                    .build()

                fastHttpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string() ?: return@use null
                        parseGtxResponse(bodyString)
                    } else if (response.code == 429 && retryCount > 0) {
                        Timber.tag("Cheevos").w("Google Translate 429 rate limit hit, backing off...")
                        delay(1000)
                        executeGtxRequest(text, retryCount - 1)
                    } else {
                        Timber.tag("Cheevos").e("Google Translate error HTTP ${response.code}")
                        null
                    }
                }
            } catch (e: Exception) {
                Timber.tag("Cheevos").e(e, "Google Translate request failed")
                if (retryCount > 0) {
                    delay(500)
                    executeGtxRequest(text, retryCount - 1)
                } else {
                    null
                }
            }
        }
    }

    private fun parseGtxResponse(jsonStr: String): String? {
        return try {
            val rootArray = json.parseToJsonElement(jsonStr) as? JsonArray ?: return null
            val sentencesArray = rootArray.getOrNull(0) as? JsonArray ?: return null
            val sb = StringBuilder()
            for (elem in sentencesArray) {
                val sentenceTuple = elem as? JsonArray ?: continue
                val translatedPart = sentenceTuple.getOrNull(0)?.jsonPrimitive?.content
                if (translatedPart != null) {
                    sb.append(translatedPart)
                }
            }
            sb.toString()
        } catch (e: Exception) {
            Timber.tag("Cheevos").e(e, "Failed to parse GTX response")
            null
        }
    }

    private fun fallbackTranslateItem(input: AchievementInput, gameTitle: String?): TranslationResult {
        val title = gamingGlossary.apply(input.title, gameTitle)
        val desc = gamingGlossary.apply(input.description, gameTitle)
        return TranslationResult(input.id, title, desc, "Offline")
    }

    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    private suspend fun translateWithGemini(
        apiKey: String,
        chunk: List<AchievementInput>,
        gameTitle: String?
    ): List<AchievementInput>? {
        val models = listOf("gemini-2.0-flash", "gemini-1.5-flash")
        for (model in models) {
            val res = tryTranslateWithGeminiModel(model, apiKey, chunk, gameTitle)
            if (res != null) return res
        }
        return null
    }

    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    private suspend fun tryTranslateWithGeminiModel(
        modelName: String,
        apiKey: String,
        chunk: List<AchievementInput>,
        gameTitle: String?
    ): List<AchievementInput>? {
        try {
            val gameContext = if (!gameTitle.isNullOrBlank()) "for the retro video game '$gameTitle'" else "for retro video games"
            val prompt = """
                You are a professional video game localizer specializing in official Italian Nintendo/PlayStation/Sega translations.
                Translate the following achievement titles and descriptions $gameContext into natural, grammatically correct Italian.
                
                Rules:
                1. Preserve official Italian game terminology (e.g., 'Badge' -> 'Medaglia', 'Gym Leader' -> 'Capopalestra', 'Elite Four' -> 'Superquattro', 'Master Sword' -> 'Spada Suprema', 'Heart Container' -> 'Portacuore', 'Thunderbolt' -> 'Fulmine', 'Shiny' -> 'Cromatico').
                2. Ensure accurate gender agreement (e.g., 'Medaglia' is feminine: 'la Medaglia', 'della Medaglia').
                3. Keep character, town, or item proper names localized if official Italian translation exists, otherwise keep canonical.
                4. Maintain original tone, concise phrasing, and formatting.
                5. Return ONLY a valid JSON array of objects with keys 'id' (Long/Int), 'title' (String), and 'description' (String). No markdown formatting.
                
                Input:
                ${json.encodeToString(chunk)}
            """.trimIndent()

            val requestObj = GeminiRequest(listOf(Content(listOf(Part(prompt)))))
            val requestBody = json.encodeToString(requestObj).toRequestBody("application/json".toMediaType())

            val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Lemuroid/1.17")
                .post(requestBody)
                .build()

            return withContext(Dispatchers.IO) {
                try {
                    fastHttpClient.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            val body = response.body?.string() ?: return@use null
                            val geminiResp = json.decodeFromString<GeminiResponse>(body)
                            val text = geminiResp.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: return@use null
                            val cleaned = cleanJson(text)
                            try {
                                json.decodeFromString<List<AchievementInput>>(cleaned)
                            } catch (e: Exception) {
                                Timber.tag("Cheevos").e(e, "Failed to parse Gemini JSON: $cleaned")
                                null
                            }
                        } else {
                            Timber.tag("Cheevos").w("Gemini API error ($modelName): ${response.code} - ${response.message}")
                            null
                        }
                    }
                } catch (e: Exception) {
                    Timber.tag("Cheevos").e(e, "Gemini network call failed ($modelName)")
                    null
                }
            }
        } catch (e: Exception) {
            Timber.tag("Cheevos").e(e, "Error creating Gemini request")
        }
        return null
    }

    private fun cleanJson(raw: String): String {
        return raw.trim()
            .replace(Regex("^```(?:json)?\\s*", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s*```$", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    fun close() {
        try {
            mlKitTranslator?.close()
        } catch (_: Throwable) {}
    }
}

@Serializable
data class GeminiRequest(val contents: List<Content>)

@Serializable
data class Content(val parts: List<Part>)

@Serializable
data class Part(val text: String)

@Serializable
data class GeminiResponse(val candidates: List<Candidate>? = null)

@Serializable
data class Candidate(val content: Content? = null)

