package com.mahjongclassic.engine

/** A board shape on an 8×5 grid. An upper tile sits exactly over the tile below it. */
data class Layout(val id: String, val name: String, val positions: List<Pos>, val cols: Int, val rows: Int, val maxLayer: Int)

object Layouts {
    private fun parse(id: String, name: String, vararg layers: List<String>): Layout {
        val pos = buildList {
            layers.forEachIndexed { l, rows ->
                rows.forEachIndexed { r, row -> row.forEachIndexed { c, ch -> if (ch == '#') add(Pos(c, r, l)) } }
            }
        }
        require(pos.size % 2 == 0) { "Layout $id has an odd number of tiles" }
        return Layout(id, name, pos, cols = 8, rows = 5, maxLayer = layers.size - 1)
    }

    val TURTLE = parse(
        "turtle", "Черепаха",
        listOf(".######.", "########", "########", "########", ".######."),
        listOf("........", ".######.", ".######.", ".######.", "........"),
        listOf("........", "...##...", "...##...", "...##...", "........"),
        listOf("........", "........", "...##...", "........", "........"),
    )
    val PYRAMID = parse(
        "pyramid", "Пирамида",
        listOf("########", "########", "########", "########", "########"),
        listOf("........", ".######.", ".######.", ".######.", "........"),
        listOf("........", "........", "..####..", "........", "........"),
    )
    val FORTRESS = parse(
        "fortress", "Крепость",
        listOf("##....##", "########", "########", "########", "##....##"),
        listOf("##....##", ".#....#.", ".#.##.#.", ".#....#.", "##....##"),
        listOf("#......#", "........", "...##...", "........", "#......#"),
    )
    val BRIDGE = parse(
        "bridge", "Мост",
        listOf("########", "##....##", "########", "##....##", "########"),
        listOf(".######.", "........", ".######.", "........", ".######."),
        listOf("..####..", "........", "..####..", "........", "..####.."),
    )

    val ALL = listOf(TURTLE, PYRAMID, FORTRESS, BRIDGE)

    fun byId(id: String): Layout = ALL.firstOrNull { it.id == id } ?: TURTLE

    /** Level 15 is the turtle, as in the design; the shapes then repeat in order. */
    fun forLevel(level: Int): Layout = ALL[(level + 1) % ALL.size]
}

data class Chapter(val name: String, val glyph: String, val first: Int)

object Campaign {
    const val LEVELS_PER_CHAPTER = 20
    val CHAPTERS = listOf(
        Chapter("Нефритовый сад", "玉", 1),
        Chapter("Красный дворец", "宮", 21),
        Chapter("Лунные врата", "月", 41),
    )
    val LEVEL_COUNT = CHAPTERS.size * LEVELS_PER_CHAPTER

    fun chapterOf(level: Int): Int = ((level - 1) / LEVELS_PER_CHAPTER).coerceIn(0, CHAPTERS.lastIndex)

    /** Three stars within 4 s per tile, two within twice that, else one. */
    fun stars(seconds: Int, tileCount: Int): Int {
        val par = tileCount * 4
        return when {
            seconds <= par -> 3
            seconds <= par * 2 -> 2
            else -> 1
        }
    }
}
