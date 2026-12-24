package com.tjerk.sudoku

/** A puzzle being played. [notes] holds the pencil marks: one bit per digit for every cell. */
data class Game(val puzzle: Puzzle, val values: List<Int>, val notes: List<Int>) {
    val solved get() = values == puzzle.solution

    /** How much of the blank cells is filled in. Counts clashes out, not wrong guesses, so it gives no hints. */
    val percent: Int
        get() {
            if (solved) return 100
            val blanks = (0 until 81).filter { !isGiven(it) }
            val clashes = Sudoku.conflicts(values)
            val filled = blanks.count { values[it] != 0 && it !in clashes }
            return (filled * 100 / blanks.size.coerceAtLeast(1)).coerceAtMost(99)
        }

    fun isGiven(cell: Int) = puzzle.givens[cell] != 0

    fun notesAt(cell: Int) = (1..9).filter { notes[cell] and (1 shl it) != 0 }

    /** Writes a digit in ink; the same digit again takes it out. */
    fun place(cell: Int, digit: Int): Game {
        if (isGiven(cell)) return this
        if (values[cell] == digit) return erase(cell)
        val newNotes = notes.toMutableList()
        newNotes[cell] = 0
        for (p in Sudoku.peers[cell]) newNotes[p] = newNotes[p] and (1 shl digit).inv()
        return copy(values = values.toMutableList().also { it[cell] = digit }, notes = newNotes)
    }

    fun pencil(cell: Int, digit: Int): Game {
        if (isGiven(cell) || values[cell] != 0) return this
        return copy(notes = notes.toMutableList().also { it[cell] = it[cell] xor (1 shl digit) })
    }

    fun erase(cell: Int): Game {
        if (isGiven(cell)) return this
        return copy(
            values = values.toMutableList().also { it[cell] = 0 },
            notes = notes.toMutableList().also { it[cell] = 0 },
        )
    }

    fun encode(): String =
        listOf(puzzle.givens, puzzle.solution, values, notes).joinToString(";") { it.joinToString(",") }

    companion object {
        fun start(puzzle: Puzzle) = Game(puzzle, puzzle.givens, List(81) { 0 })

        fun decode(text: String): Game {
            val (givens, solution, values, notes) = text.split(";").map { part -> part.split(",").map(String::toInt) }
            return Game(Puzzle(givens, solution), values, notes)
        }

        /** Rows, columns and boxes that hold all nine digits now and did not before. */
        fun newlyCompleted(before: Game, after: Game): List<List<Int>> {
            fun full(g: Game, unit: List<Int>) = unit.map { g.values[it] }.filter { it != 0 }.distinct().size == 9
            return Sudoku.units.filter { full(after, it) && !full(before, it) }
        }
    }
}
