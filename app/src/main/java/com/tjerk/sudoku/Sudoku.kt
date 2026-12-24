package com.tjerk.sudoku

import kotlin.random.Random

/** A grid is 81 cells, row by row; 0 means empty. */
data class Puzzle(val givens: List<Int>, val solution: List<Int>)

/** Easy falls to "only one digit fits here", medium also needs "only one spot for this digit", hard needs more. */
enum class Level(val title: String, val blanks: Int) {
    EASY("Easy", 38),
    MEDIUM("Medium", 50),
    HARD("Hard", 64),
}

object Sudoku {
    /** All rows, columns and boxes. */
    val units: List<List<Int>> =
        List(9) { r -> List(9) { r * 9 + it } } +
            List(9) { c -> List(9) { it * 9 + c } } +
            List(9) { b -> List(9) { (b / 3 * 3 + it / 3) * 9 + b % 3 * 3 + it % 3 } }

    val peers: List<IntArray> = List(81) { i ->
        units.filter { i in it }.flatten().distinct().filter { it != i }.toIntArray()
    }

    /** The same level and number always give the same puzzle. */
    fun generate(level: Level, number: Int): Puzzle {
        val random = Random(level.ordinal * 100_000 + number)
        while (true) {
            val puzzle = dig(level, random)
            if (level != Level.HARD || !solvableBySingles(puzzle.givens, hidden = true)) return puzzle
        }
    }

    private fun dig(level: Level, random: Random): Puzzle {
        val grid = IntArray(81)
        fill(grid, random)
        val solution = grid.toList()
        var removed = 0
        for (cell in (0 until 81).shuffled(random)) {
            if (removed == level.blanks) break
            val value = grid[cell]
            grid[cell] = 0
            val fair = when (level) {
                Level.EASY -> solvableBySingles(grid.toList(), hidden = false)
                Level.MEDIUM -> solvableBySingles(grid.toList(), hidden = true)
                Level.HARD -> countSolutions(grid.toList()) == 1
            }
            if (fair) removed++ else grid[cell] = value
        }
        return Puzzle(grid.toList(), solution)
    }

    fun solvableBySingles(givens: List<Int>, hidden: Boolean): Boolean {
        val grid = givens.toIntArray()
        while (true) {
            var moved = false
            for (i in 0 until 81) {
                if (grid[i] != 0) continue
                val only = candidates(grid, i).singleOrNull() ?: continue
                grid[i] = only
                moved = true
            }
            if (!moved && hidden) {
                for (unit in units) for (digit in 1..9) {
                    if (unit.any { grid[it] == digit }) continue
                    val spot = unit.singleOrNull { grid[it] == 0 && digit in candidates(grid, it) } ?: continue
                    grid[spot] = digit
                    moved = true
                }
            }
            if (!moved) return grid.none { it == 0 }
        }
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
