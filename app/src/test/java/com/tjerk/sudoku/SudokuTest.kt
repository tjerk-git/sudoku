package com.tjerk.sudoku

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SudokuTest {
    @Test
    fun generatedPuzzleHasOneSolutionMatchingTheAnswer() {
        repeat(20) { seed ->
            val puzzle = Sudoku.generate(Random(seed))
            assertEquals(1, Sudoku.countSolutions(puzzle.givens))
            assertTrue(puzzle.givens.indices.all { puzzle.givens[it] == 0 || puzzle.givens[it] == puzzle.solution[it] })
            assertTrue(Sudoku.conflicts(puzzle.solution).isEmpty())
            assertTrue(puzzle.givens.count { it == 0 } >= 35)
        }
    }

    @Test
    fun conflictsMarksBothDuplicates() {
        val grid = List(81) { if (it == 0 || it == 8) 5 else 0 }
        assertEquals(setOf(0, 8), Sudoku.conflicts(grid))
    }
}
