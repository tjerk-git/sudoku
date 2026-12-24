package com.tjerk.sudoku

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** How many numbered puzzles each level lists. */
const val PUZZLES = 200

@Composable
fun HomeScreen(store: Store, onPick: (Level) -> Unit, onContinue: (Level, Int) -> Unit) {
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom),
    ) {
        Text("Sudoku", style = MaterialTheme.typography.displayLarge)
        Text(
            "Life is puzzling enough. Just plain old sudokus, without ads.",
            style = MaterialTheme.typography.titleLarge,
            color = Swiss.Muted,
        )
        Spacer(Modifier.weight(1f))
        val last = remember { store.last() }
        if (last != null) {
            val (level, number) = last
            val game = remember { store.load(level, number) }
            val state = when {
                number in remember { store.done(level) } && game?.solved != false -> "done"
                else -> "${game?.percent ?: 0}%"
            }
            Column(
                Modifier.fillMaxWidth().border(3.dp, Swiss.Text).clickable { onContinue(level, number) }.padding(24.dp),
            ) {
                Text("Last played", style = MaterialTheme.typography.bodyLarge, color = Swiss.Muted)
                PoemTitle(Poems.of(level, number), 18, Swiss.Text, Modifier.padding(vertical = 8.dp))
                Text("${level.title} no. $number  ·  $state", style = MaterialTheme.typography.bodyLarge)
            }
        }
        for (level in Level.entries) {
            val done = remember { store.done(level).size }
            Row(
                Modifier.fillMaxWidth().background(Swiss.Text).clickable { onPick(level) }.padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(level.title, style = MaterialTheme.typography.headlineMedium, color = Swiss.OnFill)
                Text("$done done", style = MaterialTheme.typography.bodyLarge, color = Swiss.OnFill)
            }
        }
    }
}

/** Every puzzle of a level by its poem: done ones are filled, started ones are outlined. */
@Composable
fun LevelScreen(store: Store, level: Level, onBack: () -> Unit, onPick: (Int) -> Unit) {
    val done = remember { store.done(level) }
    val last = remember { store.last()?.takeIf { it.first == level }?.second }
    // Open the list at the puzzle you had last, or else at the first one still to do.
    val focus = remember { last ?: (1..PUZZLES).firstOrNull { it !in done } ?: 1 }
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (focus - 2).coerceAtLeast(0))
    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp)) {
        BackLabel("Back", onBack)
        Text(level.title, style = MaterialTheme.typography.displayMedium)
        Text(
            "${done.size} done",
            style = MaterialTheme.typography.bodyLarge,
            color = Swiss.Muted,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
        LazyColumn(state = list, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PUZZLES) { index ->
                val n = index + 1
                val isDone = n in done
                val game = remember(n) { store.load(level, n) }
                // A done puzzle only shows a percentage while you are playing it again.
                val percent = game?.takeIf { !it.solved }?.percent?.takeIf { n !in done || it > 0 }
                val ink = if (isDone) Swiss.OnFill else Swiss.Text
                val status = listOfNotNull(
                    "Last".takeIf { n == last },
                    "Done".takeIf { isDone },
                    percent?.let { "$it%" },
                ).joinToString("  ·  ")
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(if (isDone) Swiss.Text else Swiss.Background)
                        .border(if (game != null) 3.dp else 1.dp, if (game != null) Swiss.Text else Swiss.Text.copy(alpha = 0.3f))
                        .clickable { onPick(n) }
                        .padding(16.dp),
                ) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("No. $n", style = swissStyle(13, FontWeight.Bold), color = ink.copy(alpha = 0.7f))
                        Text(status, style = swissStyle(13, FontWeight.Bold), color = ink)
                    }
                    PoemTitle(Poems.of(level, n), 18, ink)
                }
            }
        }
    }
}

/** Three lines of verse, looser than the Swiss headings, with the poet under them. */
@Composable
fun PoemTitle(poem: Poem, size: Int, color: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            poem.text,
            style = swissStyle(size, FontWeight.Medium).copy(lineHeight = (size * 1.3f).sp, letterSpacing = 0.sp),
            color = color,
        )
        Text(poem.poet, style = swissStyle(13, FontWeight.Normal), color = color.copy(alpha = 0.7f), modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
fun BackLabel(text: String, onClick: () -> Unit, color: Color = Swiss.Muted) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = color,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 14.dp),
    )
}
