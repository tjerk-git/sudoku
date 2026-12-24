package com.tjerk.sudoku

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        Poems.load(assets.open("poems.txt").bufferedReader().readLines())
        setContent {
            SudokuTheme { Surface(Modifier.fillMaxSize()) { App() } }
        }
    }
}

@Composable
private fun App() {
    val context = LocalContext.current
    val store = remember { Store(context) }
    var level by rememberSaveable { mutableStateOf<Level?>(null) }
    var number by rememberSaveable { mutableStateOf<Int?>(null) }
    val l = level
    val n = number
    when {
        l == null -> HomeScreen(store, onPick = { level = it }) { lastLevel, lastNumber ->
            level = lastLevel
            number = lastNumber
        }
        n == null -> {
            BackHandler { level = null }
            LevelScreen(store, l, onBack = { level = null }) { number = it }
        }
        else -> {
            BackHandler { number = null }
            key(l, n) {
                GameScreen(store, l, n, onBack = { number = null }, onNext = { number = n + 1 })
            }
        }
    }
}
