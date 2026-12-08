package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PixelSnakeDatabase
import com.example.data.RoomScoreRepository
import com.example.data.ScoreRepository
import com.example.game.ScreenRoute
import com.example.game.SnakeGameViewModel
import com.example.ui.screens.ConsoleGameScreen
import com.example.ui.screens.HighScoresScreen
import com.example.ui.theme.PixelSnakeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT
            )
        )

        val database = PixelSnakeDatabase.getInstance(applicationContext)
        val repository = RoomScoreRepository(database.scoreDao())

        setContent {
            PixelSnakeApp(repository = repository)
        }
    }
}

@Composable
fun PixelSnakeApp(
    repository: ScoreRepository
) {
    val viewModel: SnakeGameViewModel = viewModel(
        factory = SnakeGameViewModel.factory(repository)
    )
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val highScoresState by viewModel.highScoresState.collectAsStateWithLifecycle()

    PixelSnakeTheme {
        Crossfade(
            targetState = currentScreen,
            animationSpec = tween(durationMillis = 220),
            label = "console_screen_crossfade"
        ) { screen ->
            when (screen) {
                ScreenRoute.CONSOLE -> {
                    ConsoleGameScreen(
                        gameState = gameState,
                        feedbackEvents = viewModel.feedbackEvents,
                        onDirectionPress = viewModel::onDirectionPress,
                        onStartOrPausePress = viewModel::onStartOrPausePress,
                        onRestartPress = viewModel::onRestartPress,
                        onModeTogglePress = viewModel::onModeTogglePress,
                        onConfirmModeSwitch = viewModel::confirmModeSwitch,
                        onDismissModeSwitch = viewModel::dismissModeSwitch,
                        onOpenScores = viewModel::openScores,
                        onAutoPause = viewModel::pauseIfPlaying
                    )
                }

                ScreenRoute.SCORES -> {
                    HighScoresScreen(
                        uiState = highScoresState,
                        onFilterSelected = viewModel::setScoreFilter,
                        onSortSelected = viewModel::setScoreSort,
                        onRequestClear = viewModel::requestClearScores,
                        onDismissClear = viewModel::dismissClearScores,
                        onConfirmClear = viewModel::confirmClearScores,
                        onBack = viewModel::closeScores
                    )
                }
            }
        }
    }
}
