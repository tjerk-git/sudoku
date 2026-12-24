package com.tjerk.sudoku

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class PoemsTest {
    @Test
    fun everyPuzzleHasItsOwnPoemWithAPoet() {
        Poems.load(File("src/main/assets/poems.txt").readLines())
        val all = Level.entries.flatMap { level -> (1..200).map { Poems.of(level, it) } }
        assertEquals(600, all.map { it.text }.toSet().size)
        assertEquals(setOf(3), all.map { it.text.lines().size }.toSet())
        assertEquals(0, all.count { it.poet.isBlank() })
    }
}
