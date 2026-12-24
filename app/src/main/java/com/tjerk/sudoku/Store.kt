package com.tjerk.sudoku

import android.content.Context

/** Every started puzzle and which ones are done, kept on the phone. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("sudoku", Context.MODE_PRIVATE)

    private fun key(level: Level, number: Int) = "${level.name}-$number"

    fun load(level: Level, number: Int): Game? = prefs.getString(key(level, number), null)?.let(Game::decode)

    /** The puzzle opened or changed most recently. */
    fun last(): Pair<Level, Int>? {
        val (level, number) = prefs.getString("last", null)?.split("-") ?: return null
        return Level.valueOf(level) to number.toInt()
    }

    fun touch(level: Level, number: Int) = prefs.edit().putString("last", key(level, number)).apply()

    fun done(level: Level): Set<Int> =
        prefs.getStringSet("done-${level.name}", emptySet())!!.map(String::toInt).toSet()

    /** Solving once marks it done for good, also after playing it again. */
    fun save(level: Level, number: Int, game: Game) {
        val edit = prefs.edit().putString(key(level, number), game.encode()).putString("last", key(level, number))
        if (game.solved) edit.putStringSet("done-${level.name}", (done(level) + number).map { "$it" }.toSet())
        edit.apply()
    }
}
