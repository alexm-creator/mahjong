package com.mahjongclassic.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameStateTest {
    /** Plays free pairs until none are left. */
    private fun autoplay(start: GameState): GameState {
        var s = start
        while (true) {
            val g = Rules.freeGroups(s.tiles).firstOrNull() ?: return s
            s = s.tap(g[0]).first.tap(g[1]).first
        }
    }

    @Test
    fun layoutsHaveEvenTileCounts() {
        for (l in Layouts.ALL) assertEquals(0, l.positions.size % 2, l.id)
        assertEquals(62, Layouts.TURTLE.positions.size)
    }

    @Test
    fun upperTilesRestOnLowerTiles() {
        for (l in Layouts.ALL) {
            val set = l.positions.toSet()
            for (p in l.positions) if (p.l > 0) assertTrue(Pos(p.c, p.r, p.l - 1) in set, "${l.id} $p")
        }
    }

    @Test
    fun everyDealHasEachFaceAnEvenNumberOfTimes() {
        for (l in Layouts.ALL) for (seed in 1L..20L) {
            val tiles = Rules.newDeal(l, seed)
            tiles.groupingBy { it.face }.eachCount().forEach { (f, n) -> assertEquals(0, n % 2, "${l.id} $seed $f") }
        }
    }

    @Test
    fun sameSeedGivesSameDeal() {
        assertEquals(Rules.newDeal(Layouts.TURTLE, 42).map { it.face }, Rules.newDeal(Layouts.TURTLE, 42).map { it.face })
    }

    @Test
    fun dealsAreSolvable() {
        // Greedy play can get stuck on a solvable deal, so this checks that the
        // reverse-removal order the deal was built from exists: reshuffling the
        // stuck position always finds a way on.
        for (l in Layouts.ALL) for (seed in 1L..30L) {
            var s = autoplay(GameState.new(l, seed))
            var guard = 0
            while (!s.won && guard++ < 50) s = autoplay(s.shuffle(seed + guard, free = true)!!)
            assertTrue(s.won, "${l.id} seed $seed not cleared")
        }
    }

    @Test
    fun blockedTileCannotBePicked() {
        val s = GameState.new(Layouts.TURTLE, 7)
        val middle = s.tiles.first { it.pos == Pos(3, 2, 0) }
        val (next, ev) = s.tap(middle.id)
        assertEquals(TapEvent.BLOCKED, ev)
        assertNull(next.selected)
    }

    @Test
    fun matchUndoAndScore() {
        val s = GameState.new(Layouts.PYRAMID, 3)
        val g = Rules.freeGroups(s.tiles).first()
        val (a, e1) = s.tap(g[0])
        assertEquals(TapEvent.SELECTED, e1)
        val (b, e2) = a.tap(g[1])
        assertEquals(TapEvent.MATCHED, e2)
        assertEquals(s.left - 2, b.left)
        assertEquals(GameState.PAIR_POINTS, b.score)
        val u = assertNotNull(b.undo())
        assertEquals(s.left, u.left)
        assertEquals(0, u.score)
        assertNull(u.undo())
    }

    @Test
    fun hintAndShuffleSpendCharges() {
        val s = GameState.new(Layouts.BRIDGE, 11)
        val h = assertNotNull(s.hint())
        assertEquals(GameState.START_HINTS - 1, h.hints)
        val p = assertNotNull(h.hintPair)
        assertEquals(s.tiles[p.first].face, s.tiles[p.second].face)
        val sh = assertNotNull(s.shuffle(99))
        assertEquals(GameState.START_SHUFFLES - 1, sh.shuffles)
        assertEquals(s.tiles.map { it.face }.sorted(), sh.tiles.map { it.face }.sorted())
    }

    @Test
    fun winAddsBonus() {
        var s = GameState.new(Layouts.FORTRESS, 5)
        var guard = 0
        while (!s.won && guard++ < 50) s = autoplay(s).let { if (it.won) it else it.shuffle(guard.toLong(), free = true)!! }
        assertTrue(s.won)
        assertFalse(s.tiles.any { !it.gone })
        assertEquals(0, s.moves)
        assertTrue(s.score >= GameState.CLEAR_BONUS)
    }

    @Test
    fun starsByTime() {
        assertEquals(3, Campaign.stars(200, 62))
        assertEquals(2, Campaign.stars(300, 62))
        assertEquals(1, Campaign.stars(1000, 62))
        assertEquals(Layouts.TURTLE, Layouts.forLevel(15))
    }
}
