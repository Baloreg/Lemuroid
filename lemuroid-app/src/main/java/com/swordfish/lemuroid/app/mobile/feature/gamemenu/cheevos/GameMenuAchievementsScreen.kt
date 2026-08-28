package com.swordfish.lemuroid.app.mobile.feature.gamemenu.cheevos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.cheevos.CheevosTranslator
import com.swordfish.libretrodroid.Achievement
import com.swordfish.libretrodroid.LibretroDroid

@Composable
fun GameMenuAchievementsScreen(
    translator: CheevosTranslator,
    settingsManager: SettingsManager,
    gameTitle: String? = null,
    isEnabled: Boolean = true
) {
    if (!isEnabled) {
        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_trophy),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "RetroAchievements non abilitato",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Puoi abilitarlo nelle impostazioni generali dell'app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                val context = androidx.compose.ui.platform.LocalContext.current
                Button(
                    onClick = {
                        try {
                            val intent = android.content.Intent(context, Class.forName("com.swordfish.lemuroid.app.mobile.feature.main.MainActivity")).apply {
                                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                addFlags(android.content.Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                                putExtra("EXTRA_NAVIGATE_TO", "settings/cheevos")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Fallback se la classe non viene trovata
                            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                            launchIntent?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(launchIntent)
                        }
                    }
                ) {
                    Text("Apri Impostazioni")
                }
            }
        }
        return
    }

    var originalAchievements by remember { mutableStateOf<List<Achievement>>(emptyList()) }
    var translatedAchievements by remember { mutableStateOf<List<Achievement>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showTranslated by remember { mutableStateOf(true) }
    var translationSource by remember { mutableStateOf("N/A") }

    LaunchedEffect(Unit) {
        isLoading = true
        val achievements = try {
            LibretroDroid.cheevosGetAchievements()
        } catch (e: Throwable) {
            null
        }
        
        val list = mutableListOf<Achievement>()
        if (achievements is Array<*>) {
            for (i in achievements.indices) {
                val ach = achievements[i]
                if (ach is Achievement) {
                    val isWarning = ach.id <= 0 || (ach.points == 0 && ach.title?.contains("Warning", ignoreCase = true) == true)
                    if (!isWarning) {
                        list.add(ach)
                    }
                }
            }
        }
        originalAchievements = list
        
        val translateEnabled = settingsManager.cheevosTranslationEnabled()
        if (translateEnabled && list.isNotEmpty()) {
            translator.prepare()
            
            val inputs = list.map { ach ->
                CheevosTranslator.AchievementInput(
                    ach.id.toLong(),
                    ach.title ?: "",
                    ach.description ?: ""
                )
            }
            
            val results = translator.translateBatch(inputs, gameTitle)
            
            translatedAchievements = list.mapIndexed { index, ach ->
                val res = results[index]
                Achievement(
                    ach.id,
                    res.title,
                    res.description,
                    ach.badgeUrl ?: "",
                    ach.points,
                    ach.state
                )
            }
            // Prendiamo la fonte più comune o significativa
            translationSource = results.map { it.source }.distinct().joinToString("/")
        } else {
            translatedAchievements = list
            translationSource = "Originale"
        }
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (originalAchievements.isNotEmpty() && !isLoading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fonte: $translationSource",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (showTranslated) "🇮🇹 Italiano" else "🇬🇧 English",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { showTranslated = !showTranslated }) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = "Cambia Lingua",
                            tint = if (showTranslated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Traduzione obiettivi in corso...", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                val displayList = if (showTranslated && translatedAchievements.isNotEmpty()) translatedAchievements else originalAchievements
                if (displayList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.cheevos_no_achievements),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(32.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(displayList) { achievement ->
                            AchievementItem(achievement)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementItem(achievement: Achievement) {
    val isUnlocked = achievement.state == 2
    val alpha = if (isUnlocked) 1.0f else 0.5f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = achievement.badgeUrl,
            contentDescription = null,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black),
            alpha = alpha,
            contentScale = ContentScale.Fit
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = achievement.title ?: "",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked) Color(0xFFFFD700) else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = achievement.description ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Text(
            text = "${achievement.points}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
