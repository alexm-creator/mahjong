package com.mahjongclassic.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahjongclassic.app.ui.theme.Fonts
import com.mahjongclassic.app.ui.theme.Palette

enum class TileLook { NORMAL, SELECTED, HINT, BLOCKED }

/** Tile body width and height in units of [unit]; the drawn tile is a little larger because of its edge. */
const val TILE_W = 2.6f
const val TILE_H = 3.4f
const val TILE_EDGE_X = 0.18f
const val TILE_EDGE_Y = 0.24f

/**
 * One mahjong tile: a dark edge, a bone layer and the face, all measured in
 * [unit] (the design's em), so the same tile works in menus and on the board.
 */
@Composable
fun TileView(face: String, unit: Dp, modifier: Modifier = Modifier, look: TileLook = TileLook.NORMAL) {
    val w = unit * TILE_W
    val h = unit * TILE_H
    val shape = RoundedCornerShape(unit * 0.36f)
    val (bg, edge) = when (look) {
        TileLook.NORMAL -> Palette.Bone to Palette.BoneEdge
        TileLook.SELECTED -> Color(0xFFFFDF8E) to Color(0xFFE0A92E)
        TileLook.HINT -> Color(0xFFC9EDD6) to Color(0xFF3E9C68)
        TileLook.BLOCKED -> Color(0xFFD8D0BC) to Color(0xFFC6BBA2)
    }
    Box(modifier.size(w + unit * TILE_EDGE_X, h + unit * TILE_EDGE_Y)) {
        Box(
            Modifier.offset(unit * TILE_EDGE_X, unit * TILE_EDGE_Y).size(w, h)
                .shadow(unit * 0.3f, shape).background(Palette.SideDark, shape),
        )
        Box(Modifier.offset(unit * 0.09f, unit * 0.12f).size(w, h).background(Palette.Side, shape))
        Box(
            Modifier.size(w, h).background(bg, shape).border(unit * 0.05f, edge, shape),
            contentAlignment = Alignment.Center,
        ) { FaceContent(face, unit) }
    }
}

private val CN = listOf("", "一", "二", "三", "四", "五", "六", "七", "八", "九")

@Composable
private fun glyphStyle(unit: Dp, scale: Float, color: Color): TextStyle {
    val size = with(LocalDensity.current) { (unit * scale).toSp() }
    return TextStyle(fontFamily = Fonts.Tile, fontWeight = FontWeight.Black, fontSize = size, lineHeight = size, color = color)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FaceContent(face: String, unit: Dp) {
    val suit = face[0]
    val n = face.drop(1).toIntOrNull() ?: 0
    when (suit) {
        'd' -> {
            val big = n == 1
            val sz = if (big) 1.35f else if (n <= 4) 0.62f else 0.5f
            val cols = if (n == 1) 1 else if (n == 2 || n == 4) 2 else 3
            Pips(cols, sz, unit) {
                repeat(n) { i ->
                    val red = big || (n == 5 && i == 2) || (n == 9 && i in 3..5) || (n == 3 && i == 1)
                    val c = if (red) Palette.Cinnabar else Palette.DotBlue
                    // A ring with a solid centre.
                    Box(
                        Modifier.size(unit * sz).background(c, CircleShape).padding(unit * sz * 0.18f)
                            .background(Palette.Bone, CircleShape).padding(unit * sz * 0.12f).background(c, CircleShape),
                    )
                }
            }
        }
        'b' -> {
            val h = if (n == 1) 2f else if (n <= 3) 1.1f else if (n <= 6) 0.9f else 0.66f
            val cols = if (n <= 3) n else if (n == 4) 2 else 3
            Pips(cols, 0.24f, unit) {
                repeat(n) { i ->
                    val red = n == 1 || (n == 5 && i == 2) || (n == 9 && i % 3 == 1) || (n == 7 && i == 0)
                    Box(
                        Modifier.size(unit * if (n == 1) 0.34f else 0.24f, unit * h)
                            .background(if (red) Palette.Cinnabar else Palette.Bamboo, RoundedCornerShape(unit * 0.12f)),
                    )
                }
            }
        }
        'c' -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(unit * 0.08f)) {
            Text(CN[n], style = glyphStyle(unit, 1.02f, Palette.Ink))
            Text("萬", style = glyphStyle(unit, 1.02f, Palette.Cinnabar))
        }
        'w' -> Text(
            mapOf('E' to "東", 'S' to "南", 'W' to "西", 'N' to "北")[face[1]] ?: "",
            style = glyphStyle(unit, 1.7f, Palette.Ink),
        )
        'r' -> when (face[1]) {
            'W' -> Box(
                Modifier.size(unit * 1.55f, unit * 2.3f)
                    .border(unit * 0.14f, Palette.DotBlue, RoundedCornerShape(unit * 0.22f))
                    .padding(unit * 0.24f)
                    .border(unit * 0.08f, Palette.DotBlue, RoundedCornerShape(unit * 0.1f)),
            )
            'G' -> Text("發", style = glyphStyle(unit, 1.7f, Palette.Bamboo))
            else -> Text("中", style = glyphStyle(unit, 1.7f, Palette.Cinnabar))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Pips(cols: Int, pip: Float, unit: Dp, content: @Composable () -> Unit) {
    val gap = unit * 0.14f
    FlowRow(
        modifier = Modifier.width(unit * (cols * pip) + gap * (cols - 1) + unit * 0.01f),
        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically),
        maxItemsInEachRow = cols,
    ) { content() }
}
