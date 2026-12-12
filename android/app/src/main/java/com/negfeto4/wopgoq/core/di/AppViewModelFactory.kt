package com.negfeto4.wopgoq.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.negfeto4.wopgoq.data.sample.SampleData
import com.negfeto4.wopgoq.domain.repository.ProgressRepository
import com.negfeto4.wopgoq.domain.usecase.EvaluateLockUseCase
import com.negfeto4.wopgoq.domain.usecase.GenerateBoardUseCase
import com.negfeto4.wopgoq.domain.usecase.RollTurntableUseCase
import com.negfeto4.wopgoq.domain.usecase.ScoreBoardUseCase
import com.negfeto4.wopgoq.presentation.app.AppViewModel
import com.negfeto4.wopgoq.presentation.game.GameViewModel
import com.negfeto4.wopgoq.presentation.gameover.GameOverViewModel
import com.negfeto4.wopgoq.presentation.levels.LevelLadderViewModel
import com.negfeto4.wopgoq.presentation.menu.MenuViewModel
import com.negfeto4.wopgoq.presentation.settings.SettingsViewModel
import com.negfeto4.wopgoq.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progress)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progress = progress,
                generateBoard = GenerateBoardUseCase(SampleData.FALLBACK_BOARD),
                rollTurntable = RollTurntableUseCase(),
                evaluateLock = EvaluateLockUseCase(),
                scoreBoard = ScoreBoardUseCase()
            )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(progress)
            modelClass.isAssignableFrom(LevelLadderViewModel::class.java) ->
                LevelLadderViewModel(progress)
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(progress)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
