package com.tjerk.sudoku

data class Poem(val text: String, val poet: String)

/**
 * Every puzzle's title: three lines of public-domain poetry, taken from poetrydb.org.
 * assets/poems.txt holds one poem per line: three verse lines and the poet, split by "|".
 */
object Poems {
    private var all = emptyList<Poem>()

    fun load(lines: List<String>) {
        all = lines.map { line ->
            val parts = line.split("|")
            Poem(parts.dropLast(1).joinToString("\n"), parts.last())
        }
    }

    fun of(level: Level, number: Int) = all[level.ordinal * 200 + number - 1]
}
