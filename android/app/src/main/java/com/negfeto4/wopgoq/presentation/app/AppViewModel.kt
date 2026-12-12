package com.negfeto4.wopgoq.presentation.app

import androidx.lifecycle.ViewModel
import com.negfeto4.wopgoq.core.navigation.Screen
import com.negfeto4.wopgoq.domain.model.BoardResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = mutableListOf<Screen>()
    private var round = 0

    fun navigate(target: Screen) {
        val current = _screen.value
        if (current !is Screen.Splash) backStack.add(current)
        _screen.value = target
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openBoard(boardIndex: Int) {
        round += 1
        val current = _screen.value
        if (current !is Screen.Splash) backStack.add(current)
        _screen.value = Screen.Game(boardIndex, round)
    }

    fun restartBoard(boardIndex: Int) {
        round += 1
        backStack.clear()
        backStack.add(Screen.Menu)
        _screen.value = Screen.Game(boardIndex, round)
    }

    fun showResult(result: BoardResult) {
        backStack.clear()
        backStack.add(Screen.Menu)
        _screen.value = Screen.GameOver(result)
    }

    fun back(): Boolean {
        val previous = backStack.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }
}
