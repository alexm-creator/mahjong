package com.mahjongclassic.engine

/** A cell on the board: column, row and layer (0 = bottom). */
data class Pos(val c: Int, val r: Int, val l: Int)

data class Tile(val id: Int, val pos: Pos, val face: String, val gone: Boolean = false)

/** Small deterministic generator (mulberry32), so a seed always gives the same deal. */
class Rng(seed: Long) {
    private var a: Int = seed.toInt()

    fun next(): Double {
        a += 0x6D2B79F5
        var t = a
        t = (t xor (t ushr 15)) * (t or 1)
        t = t xor (t + (t xor (t ushr 7)) * (t or 61))
        return ((t xor (t ushr 14)).toLong() and 0xFFFFFFFFL) / 4294967296.0
    }

    fun nextInt(n: Int): Int = (next() * n).toInt().coerceAtMost(n - 1)

    fun <T> shuffled(list: List<T>): MutableList<T> {
        val a = list.toMutableList()
        for (i in a.size - 1 downTo 1) {
            val j = nextInt(i + 1)
            val x = a[i]; a[i] = a[j]; a[j] = x
        }
        return a
    }
}

object Faces {
    /** 34 faces: dots, bamboo, characters 1–9, four winds, three dragons. */
    val ALL: List<String> = buildList {
        for (s in listOf("d", "b", "c")) for (n in 1..9) add("$s$n")
        addAll(listOf("wE", "wS", "wW", "wN", "rR", "rG", "rW"))
    }

    fun name(face: String): String = when (face[0]) {
        'd' -> "Точки ${face.substring(1)}"
        'b' -> "Бамбук ${face.substring(1)}"
        'c' -> "Знаки ${face.substring(1)}"
        else -> mapOf(
            "wE" to "Ветер восток", "wS" to "Ветер юг", "wW" to "Ветер запад", "wN" to "Ветер север",
            "rR" to "Красный дракон", "rG" to "Зелёный дракон", "rW" to "Белый дракон",
        )[face] ?: face
    }
}

object Rules {
    fun liveSet(tiles: List<Tile>): Set<Pos> = tiles.filterNot { it.gone }.mapTo(HashSet()) { it.pos }

    /** Free: nothing lies on top, and the left or the right neighbour is missing. */
    fun isFree(p: Pos, live: Set<Pos>): Boolean {
        if (Pos(p.c, p.r, p.l + 1) in live) return false
        return Pos(p.c - 1, p.r, p.l) !in live || Pos(p.c + 1, p.r, p.l) !in live
    }

    /**
     * Gives faces to positions by removing random free pairs one after another.
     * That removal order is a solution, so every deal can be cleared.
     */
    fun assignFaces(positions: List<Pos>, facePairs: List<String>, rng: Rng): Map<Pos, String>? {
        repeat(300) {
            val live = positions.toMutableSet()
            val rest = positions.toMutableList()
            val faces = rng.shuffled(facePairs)
            val out = HashMap<Pos, String>()
            var ok = true
            while (rest.isNotEmpty()) {
                val free = rest.filter { isFree(it, live) }.toMutableList()
                if (free.size < 2) { ok = false; break }
                val a = free.removeAt(rng.nextInt(free.size))
                val b = free[rng.nextInt(free.size)]
                val f = faces.removeAt(faces.size - 1)
                for (p in listOf(a, b)) { out[p] = f; live.remove(p); rest.remove(p) }
            }
            if (ok) return out
        }
        return null
    }

    fun newDeal(layout: Layout, seed: Long): List<Tile> {
        val rng = Rng(seed)
        val faces = rng.shuffled(Faces.ALL)
        val pairs = List(layout.positions.size / 2) { faces[it % faces.size] }
        val map = assignFaces(layout.positions, pairs, rng) ?: error("No deal for ${layout.id}")
        return layout.positions.mapIndexed { i, p -> Tile(i, p, map.getValue(p)) }
    }

    /** Ids of free tiles grouped by face; only groups that can make a pair. */
    fun freeGroups(tiles: List<Tile>): List<List<Int>> {
        val live = liveSet(tiles)
        return tiles.filter { !it.gone && isFree(it.pos, live) }
            .groupBy({ it.face }, { it.id })
            .values.filter { it.size > 1 }
    }

    fun countMoves(tiles: List<Tile>): Int = freeGroups(tiles).sumOf { it.size * (it.size - 1) / 2 }

    /** New faces for the tiles still on the board, again always solvable. */
    fun reshuffle(tiles: List<Tile>, seed: Long): List<Tile>? {
        val rest = tiles.filterNot { it.gone }
        val pairs = rest.groupingBy { it.face }.eachCount().flatMap { (f, n) -> List(n / 2) { f } }
        val map = assignFaces(rest.map { it.pos }, pairs, Rng(seed)) ?: return null
        return tiles.map { if (it.gone) it else it.copy(face = map.getValue(it.pos)) }
    }
}
