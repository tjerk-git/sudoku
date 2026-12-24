package com.tjerk.sudoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { Game() }
            }
        }
    }
}

private class GameState(val puzzle: Puzzle, val values: List<Int>)

private val gameSaver = listSaver<GameState, Int>(
    save = { it.puzzle.givens + it.puzzle.solution + it.values },
    restore = {
        GameState(Puzzle(it.subList(0, 81).toList(), it.subList(81, 162).toList()), it.subList(162, 243).toList())
    },
)

private fun newGame() = Sudoku.generate().let { GameState(it, it.givens) }

@Composable
private fun Game() {
    var game by rememberSaveable(stateSaver = gameSaver) { mutableStateOf(newGame()) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    val conflicts = remember(game) { Sudoku.conflicts(game.values) }
    val solved = game.values == game.puzzle.solution

    fun enter(value: Int) {
        if (selected < 0 || game.puzzle.givens[selected] != 0 || solved) return
        game = GameState(game.puzzle, game.values.toMutableList().also { it[selected] = value })
    }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
    ) {
        Text(if (solved) "Solved!" else "Sudoku", style = MaterialTheme.typography.headlineMedium)
        Board(game, selected, conflicts) { selected = it }
        Row(Modifier.fillMaxWidth()) {
            for (n in 1..9) {
                TextButton(
                    onClick = { enter(n) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(0.dp),
                ) { Text("$n", fontSize = 28.sp) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { enter(0) }) { Text("Erase") }
            Button(onClick = { game = newGame(); selected = -1 }) { Text("New game") }
        }
    }
}

@Composable
private fun Board(game: GameState, selected: Int, conflicts: Set<Int>, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .drawWithContent {
                drawContent()
                for (i in 0..3) {
                    val x = size.width * i / 3
                    val y = size.height * i / 3
                    drawLine(colors.onSurface, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                    drawLine(colors.onSurface, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
                }
            },
    ) {
        for (row in 0 until 9) {
            Row(Modifier.weight(1f)) {
                for (col in 0 until 9) {
                    val i = row * 9 + col
                    val value = game.values[i]
                    val given = game.puzzle.givens[i] != 0
                    val background = when {
                        i == selected -> colors.primaryContainer
                        i in conflicts -> colors.errorContainer
                        selected >= 0 && value != 0 && value == game.values[selected] -> colors.secondaryContainer
                        else -> colors.surface
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(background)
                            .border(0.5.dp, colors.outlineVariant)
                            .clickable { onSelect(i) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (value != 0) {
                            Text(
                                "$value",
                                fontSize = 22.sp,
                                fontWeight = if (given) FontWeight.Bold else FontWeight.Normal,
                                color = when {
                                    i in conflicts -> colors.error
                                    given -> colors.onSurface
                                    else -> colors.primary
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
