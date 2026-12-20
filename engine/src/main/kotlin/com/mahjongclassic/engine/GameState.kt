package com.mahjongclassic.engine

enum class TapEvent { SELECTED, DESELECTED, MATCHED, BLOCKED, IGNORED }

/** The whole state of one game. Every move returns a new state. */
data class GameState(
    val tiles: List<Tile>,
    val selected: Int? = null,
    val history: List<Pair<Int, Int>> = emptyList(),
    val score: Int = 0,
    val hintPair: Pair<Int, Int>? = null,
    val hints: Int = START_HINTS,
    val shuffles: Int = START_SHUFFLES,
) {
    val left: Int get() = tiles.count { !it.gone }
    val won: Boolean get() = tiles.all { it.gone }
    val moves: Int get() = if (won) 0 else Rules.countMoves(tiles)

    fun isFree(id: Int): Boolean = Rules.isFree(tiles[id].pos, Rules.liveSet(tiles))

    fun tap(id: Int): Pair<GameState, TapEvent> {
        val t = tiles.getOrNull(id) ?: return this to TapEvent.IGNORED
        if (t.gone || won) return this to TapEvent.IGNORED
        if (!isFree(id)) return this to TapEvent.BLOCKED
        if (selected == id) return copy(selected = null) to TapEvent.DESELECTED
        val other = selected?.let { tiles[it] }
        if (other != null && other.face == t.face) {
            val next = tiles.map { if (it.id == id || it.id == other.id) it.copy(gone = true) else it }
            val cleared = next.all { it.gone }
            return copy(
                tiles = next, selected = null, hintPair = null,
                history = history + (other.id to id),
                score = score + PAIR_POINTS + if (cleared) CLEAR_BONUS else 0,
            ) to TapEvent.MATCHED
        }
        return copy(selected = id) to TapEvent.SELECTED
    }

    fun undo(): GameState? {
        val last = history.lastOrNull() ?: return null
        return copy(
            tiles = tiles.map { if (it.id == last.first || it.id == last.second) it.copy(gone = false) else it },
            history = history.dropLast(1), selected = null, hintPair = null,
            score = (score - PAIR_POINTS).coerceAtLeast(0),
        )
    }

    /** Marks a free pair; spends a hint unless [free] is true. Null when there is no pair. */
    fun hint(free: Boolean = false): GameState? {
        val g = Rules.freeGroups(tiles).firstOrNull() ?: return null
        return copy(hintPair = g[0] to g[1], selected = null, hints = if (free) hints else hints - 1)
    }

    fun shuffle(seed: Long, free: Boolean = false): GameState? {
        val next = Rules.reshuffle(tiles, seed) ?: return null
        return copy(tiles = next, selected = null, hintPair = null, shuffles = if (free) shuffles else shuffles - 1)
    }

    companion object {
        const val START_HINTS = 3
        const val START_SHUFFLES = 2
        const val PAIR_POINTS = 40
        const val CLEAR_BONUS = 500

        fun new(layout: Layout, seed: Long) = GameState(Rules.newDeal(layout, seed))
    }
}
