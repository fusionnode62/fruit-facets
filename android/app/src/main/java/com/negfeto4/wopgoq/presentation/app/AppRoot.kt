package com.negfeto4.wopgoq.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.negfeto4.wopgoq.core.di.ServiceLocator
import com.negfeto4.wopgoq.core.navigation.Screen
import com.negfeto4.wopgoq.core.theme.LacquerBlack
import com.negfeto4.wopgoq.presentation.game.GameScreen
import com.negfeto4.wopgoq.presentation.gameover.GameOverScreen
import com.negfeto4.wopgoq.presentation.levels.LevelLadderPanel
import com.negfeto4.wopgoq.presentation.menu.MenuScreen
import com.negfeto4.wopgoq.presentation.rules.GameRulesPanel
import com.negfeto4.wopgoq.presentation.settings.SettingsPanel
import com.negfeto4.wopgoq.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.viewModelFactory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity

    BackHandler(enabled = screen !is Screen.Splash) {
        if (!appViewModel.back()) activity?.finish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LacquerBlack)
    ) {
        AnimatedContent(
            targetState = screen,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val enter = fadeIn(animationSpec = tween(220)) +
                    slideInVertically(
                        animationSpec = tween(220),
                        initialOffsetY = { height -> height / 12 }
                    )
                val exit = fadeOut(animationSpec = tween(180))
                enter togetherWith exit
            },
            label = "appRoot"
        ) { target ->
            when (target) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.openMenu() }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { boardIndex -> appViewModel.openBoard(boardIndex) },
                    onLevels = { appViewModel.navigate(Screen.Levels) },
                    onRules = { appViewModel.navigate(Screen.Rules) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                is Screen.Game -> GameScreen(
                    boardIndex = target.boardIndex,
                    round = target.round,
                    onFinished = { result -> appViewModel.showResult(result) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = target.result,
                    onNextBoard = { appViewModel.restartBoard(target.result.boardIndex + 1) },
                    onPlayAgain = { appViewModel.restartBoard(target.result.boardIndex) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Levels -> LevelLadderPanel(
                    onBoard = { boardIndex -> appViewModel.openBoard(boardIndex) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Rules -> GameRulesPanel(
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Settings -> SettingsPanel(
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
