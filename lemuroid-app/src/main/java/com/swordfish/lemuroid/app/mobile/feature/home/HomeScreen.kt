package com.swordfish.lemuroid.app.mobile.feature.home

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import com.swordfish.lemuroid.R
import com.swordfish.lemuroid.app.mobile.shared.compose.ui.CignuroidGameCard
import com.swordfish.lemuroid.app.utils.android.ComposableLifecycle
import com.swordfish.lemuroid.common.displayDetailsSettingsScreen
import com.swordfish.lemuroid.lib.library.db.entity.Game

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel,
    onGameClick: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
    onOpenCoreSelection: () -> Unit,
) {
    val context = LocalContext.current
    val applicationContext = context.applicationContext

    ComposableLifecycle { _, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> {
                viewModel.updatePermissions(applicationContext)
            }
            else -> { }
        }
    }

    val permissionsLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { isGranted: Boolean ->
            if (!isGranted) {
                context.displayDetailsSettingsScreen()
            }
        }

    val state = viewModel.getViewStates().collectAsState(HomeViewModel.UIState())
    val allGames = viewModel.allGames.collectAsLazyPagingItems()

    HomeScreen(
        modifier,
        state.value,
        allGames = allGames,
        onGameClick,
        onGameLongClick,
        onGameFavoriteToggle,
        onOpenCoreSelection,
        {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                return@HomeScreen
            }

            permissionsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        },
        onEnableMicrophoneClicked = { permissionsLauncher.launch(Manifest.permission.RECORD_AUDIO) },
        onSetDirectoryClicked = { viewModel.changeLocalStorageFolder(context) },
    )
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier,
    state: HomeViewModel.UIState,
    allGames: androidx.paging.compose.LazyPagingItems<Game>,
    onGameClicked: (Game) -> Unit,
    onGameLongClick: (Game) -> Unit,
    onGameFavoriteToggle: (Game, Boolean) -> Unit,
    onOpenCoreSelection: () -> Unit,
    onEnableNotificationsClicked: () -> Unit,
    onEnableMicrophoneClicked: () -> Unit,
    onSetDirectoryClicked: () -> Unit,
) {
    val enterAnim = remember {
        fadeIn(animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)) +
            expandVertically(
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                expandFrom = Alignment.Top,
            )
    }
    val exitAnim = remember {
        fadeOut(animationSpec = tween(durationMillis = 120, easing = FastOutLinearInEasing)) +
            shrinkVertically(
                animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                shrinkTowards = Alignment.Top,
            )
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 120.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, key = "notifications_group") {
            Column(
                modifier = Modifier.animateContentSize(animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Running Game
                val runningGame = state.runningGame
                val lastRunningGame = remember { mutableStateOf<Game?>(value = null) }
                runningGame?.let {
                    lastRunningGame.value = it
                }

                AnimatedVisibility(
                    visible = runningGame != null,
                    enter = enterAnim,
                    exit = exitAnim,
                ) {
                    lastRunningGame.value?.let { game ->
                        HomeNotification(
                            titleId = R.string.game_running_notification_title_alternative,
                            messageId = R.string.game_running_notification_message,
                            actionId = R.string.game_context_menu_resume,
                            onAction = { onGameClicked(game) },
                        )
                    }
                }

                // Notifica Permessi
                AnimatedVisibility(
                    visible = state.showNoNotificationPermissionCard,
                    enter = enterAnim,
                    exit = exitAnim,
                ) {
                    HomeNotification(
                        titleId = R.string.home_notification_title,
                        messageId = R.string.home_notification_message,
                        actionId = R.string.home_notification_action,
                        onAction = onEnableNotificationsClicked,
                    )
                }

                // Notifica Cartella ROM
                AnimatedVisibility(
                    visible = state.showNoGamesCard,
                    enter = enterAnim,
                    exit = exitAnim,
                ) {
                    HomeNotification(
                        titleId = R.string.home_empty_title,
                        messageId = R.string.home_empty_message,
                        actionId = R.string.home_empty_action,
                        onAction = onSetDirectoryClicked,
                        enabled = !state.indexInProgress,
                    )
                }

                // Notifica Microfono
                AnimatedVisibility(
                    visible = state.showNoMicrophonePermissionCard,
                    enter = enterAnim,
                    exit = exitAnim,
                ) {
                    HomeNotification(
                        titleId = R.string.home_microphone_title,
                        messageId = R.string.home_microphone_message,
                        actionId = R.string.home_microphone_action,
                        onAction = onEnableMicrophoneClicked,
                    )
                }

                // Notifica DeSmuME
                AnimatedVisibility(
                    visible = state.showDesmumeDeprecatedCard,
                    enter = enterAnim,
                    exit = exitAnim,
                ) {
                    HomeNotification(
                        titleId = R.string.home_notification_desmume_deprecated_title,
                        messageId = R.string.home_notification_desmume_deprecated_message,
                        actionId = R.string.home_notification_desmume_deprecated_action,
                        onAction = onOpenCoreSelection,
                    )
                }
            }
        }

        if (state.favoritesGames.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(id = R.string.favorites),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            items(state.favoritesGames.size, key = { "fav_${state.favoritesGames[it].id}" }) { index ->
                CignuroidGameCard(
                    game = state.favoritesGames[index],
                    onClick = { onGameClicked(state.favoritesGames[index]) },
                    onLongClick = { onGameLongClick(state.favoritesGames[index]) },
                    onFavoriteToggle = { isFavorite -> onGameFavoriteToggle(state.favoritesGames[index], isFavorite) },
                )
            }
        }

        if (state.recentGames.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(id = R.string.recent),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            items(state.recentGames.size, key = { "recent_${state.recentGames[it].id}" }) { index ->
                CignuroidGameCard(
                    game = state.recentGames[index],
                    onClick = { onGameClicked(state.recentGames[index]) },
                    onLongClick = { onGameLongClick(state.recentGames[index]) },
                    onFavoriteToggle = { isFavorite -> onGameFavoriteToggle(state.recentGames[index], isFavorite) },
                )
            }
        }

        if (allGames.itemCount > 0) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(id = R.string.title_games),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            items(allGames.itemCount, key = { "all_${allGames[it]?.id ?: it}" }) { index ->
                val game = allGames[index] ?: return@items
                CignuroidGameCard(
                    game = game,
                    onClick = { onGameClicked(game) },
                    onLongClick = { onGameLongClick(game) },
                    onFavoriteToggle = { isFavorite -> onGameFavoriteToggle(game, isFavorite) },
                )
            }
        }
    }
}

@Composable
private fun HomeNotification(
    modifier: Modifier = Modifier,
    titleId: Int,
    messageId: Int,
    actionId: Int,
    enabled: Boolean = true,
    onAction: () -> Unit = { },
) {
    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(titleId),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(messageId),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(
                modifier = Modifier.align(Alignment.End),
                onClick = onAction,
                enabled = enabled,
            ) {
                Text(
                    text = stringResource(id = actionId),
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
