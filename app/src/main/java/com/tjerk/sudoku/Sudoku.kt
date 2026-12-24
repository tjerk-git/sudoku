package com.tjerk.sudoku

import kotlin.random.Random

/** A grid is 81 cells, row by row; 0 means empty. */
data class Puzzle(val givens: List<Int>, val solution: List<Int>)

object Sudoku {
    private val peers: List<IntArray> = List(81) { i ->
        (0 until 81).filter { j ->
            j != i && (j / 9 == i / 9 || j % 9 == i % 9 ||
                (j / 27 == i / 27 && j % 9 / 3 == i % 9 / 3))
        }.toIntArray()
    }

    fun generate(random: Random = Random.Default, blanks: Int = 45): Puzzle {
        val grid = IntArray(81)
        fill(grid, random)
        val solution = grid.toList()
        var removed = 0
        for (cell in (0 until 81).shuffled(random)) {
            if (removed == blanks) break
            val value = grid[cell]
            grid[cell] = 0
            if (countSolutions(grid.toList()) == 1) removed++ else grid[cell] = value
        }
        return Puzzle(grid.toList(), solution)
    }

    /** Counts solutions, stopping at [limit]. */
    fun countSolutions(grid: List<Int>, limit: Int = 2): Int = count(grid.toIntArray(), limit)

    /** Cells whose value also appears in the same row, column or box. */
    fun conflicts(grid: List<Int>): Set<Int> =
        (0 until 81).filter { i -> grid[i] != 0 && peers[i].any { grid[it] == grid[i] } }.toSet()

    private fun candidates(grid: IntArray, cell: Int): List<Int> {
        var used = 0
        for (p in peers[cell]) used = used or (1 shl grid[p])
        return (1..9).filter { used and (1 shl it) == 0 }
    }

    private fun fill(grid: IntArray, random: Random): Boolean {
        val cell = grid.indexOf(0)
        if (cell < 0) return true
        for (value in candidates(grid, cell).shuffled(random)) {
            grid[cell] = value
            if (fill(grid, random)) return true
        }
        grid[cell] = 0
        return false
    }

    private fun count(grid: IntArray, limit: Int): Int {
        var best = -1
        var options: List<Int> = emptyList()
        for (i in 0 until 81) {
            if (grid[i] != 0) continue
            val c = candidates(grid, i)
            if (best < 0 || c.size < options.size) {
                best = i
                options = c
                if (c.size <= 1) break
            }
        }
        if (best < 0) return 1
        var found = 0
        for (value in options) {
            grid[best] = value
            found += count(grid, limit - found)
            if (found >= limit) break
        }
        grid[best] = 0
        return found
    }
}
