package com.tjerk.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuTest {
    private fun check(level: Level) {
        for (number in 1..20) {
            val p = Sudoku.generate(level, number)
            assertEquals(1, Sudoku.countSolutions(p.givens))
            assertTrue(p.givens.indices.all { p.givens[it] == 0 || p.givens[it] == p.solution[it] })
            assertTrue(Sudoku.conflicts(p.solution).isEmpty())
            val naked = Sudoku.solvableBySingles(p.givens, hidden = false)
            val singles = Sudoku.solvableBySingles(p.givens, hidden = true)
            when (level) {
                Level.EASY -> assertTrue(naked)
                Level.MEDIUM -> assertTrue(singles)
                Level.HARD -> assertFalse(singles)
            }
        }
    }

    @Test fun easyNeedsOnlyNakedSingles() = check(Level.EASY)
    @Test fun mediumNeedsOnlySingles() = check(Level.MEDIUM)
    @Test fun hardNeedsMoreThanSingles() = check(Level.HARD)

    @Test
    fun sameNumberGivesSamePuzzle() {
        assertEquals(Sudoku.generate(Level.MEDIUM, 7), Sudoku.generate(Level.MEDIUM, 7))
    }

    @Test
    fun conflictsMarksBothDuplicates() {
        val grid = List(81) { if (it == 0 || it == 8) 5 else 0 }
        assertEquals(setOf(0, 8), Sudoku.conflicts(grid))
    }
}
