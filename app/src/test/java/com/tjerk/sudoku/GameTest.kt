package com.tjerk.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private val solution = List(81) { (it / 9 * 3 + it / 27 + it % 9) % 9 + 1 }
    private fun game(vararg blanks: Int) =
        Game.start(Puzzle(solution.mapIndexed { i, v -> if (i in blanks) 0 else v }, solution))

    @Test
    fun pencilTogglesANote() {
        val g = game(0).pencil(0, 4).pencil(0, 7)
        assertEquals(listOf(4, 7), g.notesAt(0))
        assertEquals(listOf(7), g.pencil(0, 4).notesAt(0))
    }

    @Test
    fun placingClearsOwnNotesAndThatDigitFromPeers() {
        val g = game(0, 1).pencil(0, 4).pencil(1, 1).pencil(1, 2).place(0, 1)
        assertEquals(emptyList<Int>(), g.notesAt(0))
        assertEquals(listOf(2), g.notesAt(1))
    }

    @Test
    fun givensCannotChange() {
        val g = game(0)
        assertEquals(g, g.place(1, 9).pencil(1, 9).erase(1))
    }

    @Test
    fun placingTheSameDigitAgainRemovesIt() {
        assertEquals(0, game(0).place(0, 1).place(0, 1).values[0])
    }

    @Test
    fun fillingTheLastCellCompletesRowColumnAndBox() {
        val before = game(0)
        val after = before.place(0, 1)
        assertEquals(3, Game.newlyCompleted(before, after).size)
        assertTrue(after.solved)
        assertEquals(0, Game.newlyCompleted(before, before.place(0, 2)).size)
    }

    @Test
    fun percentCountsFilledBlanksWithoutClashes() {
        val g = game(0, 1, 2, 3)
        assertEquals(0, g.percent)
        assertEquals(25, g.place(0, solution[0]).percent)
        assertEquals(0, g.place(0, solution[4]).percent)
        assertEquals(100, (0..3).fold(g) { it, i -> it.place(i, solution[i]) }.percent)
    }

    @Test
    fun savedGameReadsBack() {
        val g = game(0, 1).pencil(0, 4).place(1, 2)
        assertEquals(g, Game.decode(g.encode()))
    }
}
