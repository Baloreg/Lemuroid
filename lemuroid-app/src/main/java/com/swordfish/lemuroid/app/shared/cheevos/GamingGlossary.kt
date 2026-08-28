package com.swordfish.lemuroid.app.shared.cheevos

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import timber.log.Timber
import java.util.regex.Pattern

class GamingGlossary(private val context: Context) {
    private val categoryGlossaries = mutableMapOf<String, List<CompiledRule>>()
    private val json = Json { ignoreUnknownKeys = true }

    data class CompiledRule(
        val key: String,
        val pattern: Pattern,
        val replacement: String
    )

    init {
        loadGlossary()
    }

    private fun loadGlossary() {
        try {
            val content = context.assets.open("gaming_glossary.json").bufferedReader().use { it.readText() }
            val root = (json.parseToJsonElement(content) as? JsonObject) ?: return

            root.forEach { (categoryName, categoryObj) ->
                val rules = mutableListOf<CompiledRule>()
                (categoryObj as? JsonObject)?.forEach { (key, valueElem) ->
                    val replacement = valueElem.jsonPrimitive.content
                    val pattern = if (key.any { !it.isLetterOrDigit() }) {
                        Pattern.compile(Pattern.quote(key), Pattern.CASE_INSENSITIVE)
                    } else {
                        Pattern.compile("\\b" + Pattern.quote(key) + "\\b", Pattern.CASE_INSENSITIVE)
                    }
                    rules.add(CompiledRule(key, pattern, replacement))
                }
                // Sort by key length descending so longer phrases match first (e.g. "Zephyr Badge" before "Badge")
                categoryGlossaries[categoryName] = rules.sortedByDescending { it.key.length }
            }

            Timber.d("GamingGlossary loaded categories: ${categoryGlossaries.keys}")
        } catch (e: Exception) {
            Timber.e(e, "Failed to load gaming glossary")
        }
    }

    fun apply(text: String, gameTitle: String? = null): String {
        if (text.isBlank()) return text
        var result = text

        val activeCategories = getActiveCategories(gameTitle)

        // 1. Apply Franchise Specific Rules first
        activeCategories.forEach { cat ->
            categoryGlossaries[cat]?.forEach { rule ->
                val matcher = rule.pattern.matcher(result)
                if (matcher.find()) {
                    result = matcher.replaceAll(rule.replacement)
                }
            }
        }

        // 2. Apply Grammatical & Translation Fixes last
        categoryGlossaries["fixes"]?.forEach { rule ->
            val matcher = rule.pattern.matcher(result)
            if (matcher.find()) {
                result = matcher.replaceAll(rule.replacement)
            }
        }

        return result
    }

    fun getRelevantTerms(gameTitle: String?): Map<String, String> {
        val activeCategories = getActiveCategories(gameTitle)
        val terms = mutableMapOf<String, String>()
        activeCategories.forEach { cat ->
            categoryGlossaries[cat]?.forEach { rule ->
                terms[rule.key] = rule.replacement
            }
        }
        return terms
    }

    private fun getActiveCategories(gameTitle: String?): List<String> {
        val cats = mutableListOf<String>()
        val lower = (gameTitle ?: "").lowercase()

        if (lower.contains("pokemon") || lower.contains("pokémon")) {
            cats.add("pokemon")
        }
        if (lower.contains("zelda")) {
            cats.add("zelda")
        }
        if (lower.contains("mario") || lower.contains("luigi") || lower.contains("wario") || lower.contains("yoshi") || lower.contains("donkey kong") || lower.contains("dkc") || lower.contains("kart")) {
            cats.add("mario")
        }
        if (lower.contains("kirby")) {
            cats.add("kirby")
        }
        if (lower.contains("mega man") || lower.contains("megaman") || lower.contains("rockman")) {
            cats.add("megaman")
        }
        if (lower.contains("sonic")) {
            cats.add("sonic")
        }
        if (lower.contains("metroid")) {
            cats.add("metroid")
        }
        if (lower.contains("castlevania") || lower.contains("dracula") || lower.contains("belmont")) {
            cats.add("castlevania")
        }
        if (lower.contains("crash") || lower.contains("spyro")) {
            cats.add("crash_spyro")
        }
        if (lower.contains("resident evil") || lower.contains("biohazard") || lower.contains("silent hill")) {
            cats.add("resident_evil")
        }
        if (lower.contains("metal gear") || lower.contains("solid snake")) {
            cats.add("metal_gear")
        }
        if (lower.contains("street fighter") || lower.contains("tekken") || lower.contains("mortal kombat") || lower.contains("fatal fury") || lower.contains("king of fighters")) {
            cats.add("fighting")
        }
        if (lower.contains("final fantasy") || lower.contains("dragon quest") || lower.contains("chrono") || lower.contains("golden sun") || lower.contains("earthbound") || lower.contains("mother") || lower.contains("tales of") || lower.contains("mana") || lower.contains("phantasy star")) {
            cats.add("rpg")
        }
        if (lower.contains("bomberman") || lower.contains("rayman") || lower.contains("pac-man") || lower.contains("pacman") || lower.contains("metal slug") || lower.contains("contra")) {
            cats.add("arcade_retro")
        }

        // Always include general terms
        cats.add("general")
        return cats
    }
}


