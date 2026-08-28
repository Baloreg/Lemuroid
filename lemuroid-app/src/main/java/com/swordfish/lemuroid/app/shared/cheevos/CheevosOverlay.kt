package com.swordfish.lemuroid.app.shared.cheevos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.swordfish.lemuroid.R
import com.swordfish.libretrodroid.CheevosEvent
import kotlinx.coroutines.delay

@Composable
fun CheevosOverlay(
    modifier: Modifier = Modifier,
    notificationManager: CheevosNotificationManager
) {
    val eventState = notificationManager.events.collectAsState(initial = null)
    var currentEvent by remember { mutableStateOf<CignuroidCheevosEvent?>(null) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(eventState.value) {
        val event = eventState.value
        if (event != null) {
            if (event.type == CheevosEvent.TYPE_ACHIEVEMENT_TRIGGERED ||
                event.type == CheevosEvent.TYPE_GAME_LOADED ||
                event.type == CheevosEvent.TYPE_LOGIN_FAILED) {
                
                currentEvent = event
                visible = true
                delay(5000)
                visible = false
                delay(500)
                currentEvent = null
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 32.dp)
        ) {
            val e = currentEvent
            if (e != null) {
                AchievementPopup(e)
            }
        }
    }
}

@Composable
private fun AchievementPopup(event: CignuroidCheevosEvent) {
    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.85f))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (event.badgeUrl.isNotEmpty()) {
            AsyncImage(
                model = event.badgeUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        
        Column {
            val titleText = when(event.type) {
                CheevosEvent.TYPE_ACHIEVEMENT_TRIGGERED -> stringResource(R.string.cheevos_popup_achievement_unlocked)
                CheevosEvent.TYPE_GAME_LOADED -> stringResource(R.string.cheevos_popup_game_loaded)
                CheevosEvent.TYPE_LOGIN_SUCCESS -> stringResource(R.string.cheevos_popup_login_success)
                CheevosEvent.TYPE_LOGIN_FAILED -> stringResource(R.string.cheevos_popup_login_failed)
                else -> stringResource(R.string.settings_title_cheevos)
            }
            
            Text(
                text = titleText,
                color = Color(0xFFFFD700),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = event.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            if (event.description.isNotEmpty()) {
                // Se è un GAME_LOADED, la descrizione contiene "Unlocked X of Y"
                // Proviamo a tradurlo al volo se ha il formato corretto, altrimenti lo mostriamo così com'è.
                val desc = if (event.type == CheevosEvent.TYPE_GAME_LOADED && event.description.startsWith("Unlocked")) {
                    val parts = event.description.split(" ")
                    if (parts.size >= 5) {
                        stringResource(R.string.cheevos_game_summary_format, parts[1], parts[3])
                    } else {
                        event.description
                    }
                } else if (event.description == "No achievements for this game") {
                    stringResource(R.string.cheevos_no_achievements)
                } else {
                    event.description
                }

                Text(
                    text = desc,
                    color = Color.LightGray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

