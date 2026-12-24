package com.tjerk.sudoku

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** One celebration: the finished cells ripple outwards from [origin]. */
private data class Burst(val id: Int, val cells: Set<Int>, val origin: Int)

@Composable
fun GameScreen(store: Store, level: Level, number: Int, onBack: () -> Unit, onNext: () -> Unit) {
    var game by remember { mutableStateOf(store.load(level, number)) }
    var selected by rememberSaveable { mutableIntStateOf(-1) }
    var pencil by rememberSaveable { mutableStateOf(false) }
    var burst by remember { mutableStateOf<Burst?>(null) }
    var showDone by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        store.touch(level, number)
        if (game == null) game = withContext(Dispatchers.Default) { Game.start(Sudoku.generate(level, number)) }
    }

    fun update(change: (Game) -> Game) {
        val before = game ?: return
        if (selected < 0 || before.solved) return
        val after = change(before)
        if (after == before) return
        game = after
        store.save(level, number, after)
        // A solved board celebrates as a whole.
        val cells = if (after.solved) (0 until 81).toSet() else Game.newlyCompleted(before, after).flatten().toSet()
        if (cells.isNotEmpty()) {
            burst = Burst((burst?.id ?: 0) + 1, cells, selected)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Let the ripple play before the "Done." panel comes up.
    LaunchedEffect(game?.solved) {
        if (game?.solved == true) {
            if (burst != null) delay(1500)
            showDone = true
        } else showDone = false
    }

    // Dark status bar icons on the paper, pale ones again on the blue screens.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val bars = (view.context as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.isAppearanceLightStatusBars = true
        bars?.isAppearanceLightNavigationBars = true
        onDispose {
            bars?.isAppearanceLightStatusBars = false
            bars?.isAppearanceLightNavigationBars = false
        }
    }

    Box(Modifier.fillMaxSize().background(Swiss.Paper)) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 16.dp)) {
            BackLabel("${level.title}  ·  No. $number", onBack, Swiss.Ink.copy(alpha = 0.6f))
            PoemTitle(Poems.of(level, number), 20, Swiss.Ink)
            val g = game
            if (g == null) {
                Text("Making the puzzle…", style = MaterialTheme.typography.bodyLarge, color = Swiss.Ink.copy(alpha = 0.6f), modifier = Modifier.padding(top = 24.dp))
                return@Column
            }
            Spacer(Modifier.weight(1f))
            Board(g, selected, burst) { selected = it }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tool("Pencil", pencil, Modifier.weight(1f)) { pencil = !pencil }
                Tool("Erase", false, Modifier.weight(1f)) { update { it.erase(selected) } }
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                for (n in 1..9) {
                    Box(
                        Modifier.weight(1f).height(64.dp).clickable {
                            update { if (pencil) it.pencil(selected, n) else it.place(selected, n) }
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Small and light while pencilling, so you see which you are doing.
                        Text(
                            "$n",
                            style = swissStyle(if (pencil) 24 else 40, if (pencil) FontWeight.Normal else FontWeight.Bold),
                            color = if (g.values.count { it == n } >= 9) Swiss.Ink.copy(alpha = 0.25f) else Swiss.Ink,
                        )
                    }
                }
            }
        }

        AnimatedVisibility(showDone, enter = slideInVertically(tween(700, easing = FastOutSlowInEasing)) { it }) {
            Column(
                Modifier.fillMaxSize().background(Swiss.Text).clickable(enabled = false) {}.safeDrawingPadding().padding(24.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Done.", style = MaterialTheme.typography.displayLarge, color = Swiss.OnFill)
                PoemTitle(Poems.of(level, number), 20, Swiss.OnFill, Modifier.padding(top = 16.dp))
                Text("${level.title} no. $number", style = MaterialTheme.typography.bodyLarge, color = Swiss.OnFill.copy(alpha = 0.7f), modifier = Modifier.padding(top = 12.dp))
                Spacer(Modifier.height(48.dp))
                if (number < PUZZLES) PanelButton("Next puzzle", onNext)
                Spacer(Modifier.height(8.dp))
                PanelButton("All ${level.title.lowercase()} puzzles", onBack)
                Spacer(Modifier.height(8.dp))
                PanelButton("Play again") {
                    val fresh = game?.let { Game.start(it.puzzle) } ?: return@PanelButton
                    burst = null
                    selected = -1
                    game = fresh
                    store.save(level, number, fresh)
                }
            }
        }
    }
}

@Composable
private fun PanelButton(text: String, onClick: () -> Unit) {
    Text(
        text,
        style = MaterialTheme.typography.headlineMedium,
        color = Swiss.Text,
        modifier = Modifier.fillMaxWidth().background(Swiss.OnFill).clickable(onClick = onClick).padding(24.dp),
    )
}

@Composable
private fun Tool(text: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .background(if (on) Swiss.Ink else Swiss.Paper)
            .border(2.dp, Swiss.Ink)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Text(
            if (on) "$text on" else text,
            style = MaterialTheme.typography.titleLarge,
            color = if (on) Swiss.Paper else Swiss.Ink,
        )
    }
}

@Composable
private fun Board(game: Game, selected: Int, burst: Burst?, onSelect: (Int) -> Unit) {
    val conflicts = remember(game.values) { Sudoku.conflicts(game.values) }
    Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
        Column(
            Modifier.fillMaxSize().drawWithContent {
                drawContent()
                for (i in 0..9) {
                    val major = i % 3 == 0
                    val color = if (major) Swiss.Ink else Swiss.Ink.copy(alpha = 0.2f)
                    val width = if (major) 2.5.dp.toPx() else 1.dp.toPx()
                    val at = size.width * i / 9
                    drawLine(color, Offset(at, 0f), Offset(at, size.height), width)
                    drawLine(color, Offset(0f, at), Offset(size.width, at), width)
                }
            },
        ) {
            for (row in 0 until 9) {
                Row(Modifier.weight(1f)) {
                    for (col in 0 until 9) {
                        val i = row * 9 + col
                        Cell(game, i, selected, i in conflicts, burst, Modifier.weight(1f).fillMaxHeight()) { onSelect(i) }
                    }
                }
            }
        }
        Confetti(burst)
    }
}

@Composable
private fun Cell(
    game: Game,
    i: Int,
    selected: Int,
    conflict: Boolean,
    burst: Burst?,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val pop = remember { Animatable(0f) }
    LaunchedEffect(burst?.id) {
        pop.snapTo(0f)
        if (burst == null || i !in burst.cells) return@LaunchedEffect
        val distance = abs(i / 9 - burst.origin / 9) + abs(i % 9 - burst.origin % 9)
        delay(distance * 55L)
        pop.animateTo(1f, tween(650, easing = LinearEasing))
        pop.snapTo(0f)
    }
    val value = game.values[i]
    val isSelected = i == selected
    val same = selected >= 0 && value != 0 && value == game.values[selected]
    val background = when {
        isSelected -> Swiss.Background
        same -> Swiss.Background.copy(alpha = 0.22f)
        game.isGiven(i) -> Swiss.Ink.copy(alpha = 0.07f)
        else -> Swiss.Paper
    }
    // Rises from 0 to 1 and falls back during one pop.
    fun wave() = sin(pop.value * Math.PI).toFloat()
    Box(
        modifier
            .zIndex(if (pop.value > 0f) 1f else 0f)
            .background(background)
            .drawBehind {
                val w = wave()
                if (w > 0f) {
                    val side = size.width * w
                    drawRect(Swiss.Background, Offset((size.width - side) / 2, (size.height - side) / 2), Size(side, side))
                }
                if (conflict) {
                    drawRect(
                        if (isSelected) Swiss.Text else Swiss.Ink,
                        Offset(size.width * 0.18f, size.height * 0.82f),
                        Size(size.width * 0.64f, size.height * 0.09f),
                    )
                }
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (value != 0) {
            Text(
                "$value",
                style = swissStyle(26, if (game.isGiven(i)) FontWeight.Bold else FontWeight.Normal),
                color = if (isSelected) Swiss.Text else lerp(if (game.isGiven(i)) Swiss.Ink else Swiss.Background, Swiss.Text, wave()),
                modifier = Modifier.graphicsLayer {
                    val s = 1f + 0.6f * wave()
                    scaleX = s
                    scaleY = s
                    rotationZ = 360f * FastOutSlowInEasing.transform(pop.value)
                },
            )
        } else if (game.notes[i] != 0) {
            Column(Modifier.fillMaxSize().padding(1.dp)) {
                for (r in 0 until 3) Row(Modifier.weight(1f)) {
                    for (c in 0 until 3) Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        val digit = r * 3 + c + 1
                        if (digit in game.notesAt(i)) {
                            Text("$digit", style = swissStyle(12, FontWeight.Medium), color = if (isSelected) Swiss.Text else Swiss.Ink.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }
    }
}

/** Little squares that fly off from the cell that finished something. */
@Composable
private fun Confetti(burst: Burst?) {
    val t = remember { Animatable(1f) }
    LaunchedEffect(burst?.id) {
        if (burst == null) return@LaunchedEffect
        t.snapTo(0f)
        t.animateTo(1f, tween(1100, easing = LinearOutSlowInEasing))
    }
    if (burst == null) return
    val bits = remember(burst.id) {
        val random = Random(burst.id)
        List(36) { Triple(random.nextFloat() * 6.283f, 0.15f + random.nextFloat() * 0.55f, random.nextFloat()) }
    }
    Canvas(Modifier.fillMaxSize()) {
        if (t.value >= 1f) return@Canvas
        val start = Offset((burst.origin % 9 + 0.5f) * size.width / 9, (burst.origin / 9 + 0.5f) * size.height / 9)
        for ((angle, reach, spin) in bits) {
            val at = start + Offset(
                cos(angle) * reach * size.width * t.value,
                sin(angle) * reach * size.width * t.value + size.width * 0.35f * t.value * t.value,
            )
            val side = (6.dp.toPx() + spin * 8.dp.toPx()) * (1f - t.value * 0.6f)
            rotate(spin * 720f * t.value, at) {
                drawRect(
                    (if (spin > 0.5f) Swiss.Background else Swiss.Ink).copy(alpha = 1f - t.value),
                    at - Offset(side / 2, side / 2),
                    Size(side, side),
                )
            }
        }
    }
}
