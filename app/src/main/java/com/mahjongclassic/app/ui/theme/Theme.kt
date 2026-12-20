package com.mahjongclassic.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.mahjongclassic.app.R

/** Colours that follow the table colour chosen in settings. */
data class Felt(
    val id: String,
    val name: String,
    val bg: Color,
    val board: Color,
    val card: Color,
    val tonal: Color,
    val nav: Color,
    val line: Color,
    val muted: Color,
    val deep: Color,
    val dim: Color,
)

object Felts {
    val JADE = Felt(
        "jade", "Нефрит", Color(0xFF0F3A31), Color(0xFF134638), Color(0xFF164B3F), Color(0xFF1D5A4B),
        Color(0xFF0A2C25), Color(0xFF2B6B58), Color(0xFFA9C2B8), Color(0xFF0C322A), Color(0xFF7F9C91),
    )
    val NIGHT = Felt(
        "night", "Ночь", Color(0xFF16233F), Color(0xFF1B2B4D), Color(0xFF1F3156), Color(0xFF2A3F6B),
        Color(0xFF101A30), Color(0xFF3A5285), Color(0xFFAFBCD6), Color(0xFF132039), Color(0xFF8593B0),
    )
    val CHERRY = Felt(
        "cherry", "Вишня", Color(0xFF3A1620), Color(0xFF451B27), Color(0xFF4D1F2C), Color(0xFF5E2A39),
        Color(0xFF2C1018), Color(0xFF7A3A4C), Color(0xFFD3B1B9), Color(0xFF321219), Color(0xFFA88690),
    )
    val ALL = listOf(JADE, NIGHT, CHERRY)

    fun byId(id: String) = ALL.firstOrNull { it.id == id } ?: JADE
}

/** Colours that are the same on every table. */
object Palette {
    val Gold = Color(0xFFE0B354)
    val GoldDark = Color(0xFFA57A24)
    val GoldLight = Color(0xFFF4D58A)
    val Ivory = Color(0xFFF4EEDF)
    val Ink = Color(0xFF1B1A14)
    val Cinnabar = Color(0xFFC8372D)
    val Bamboo = Color(0xFF1F7A4D)
    val DotBlue = Color(0xFF1E5AA8)
    val Orange = Color(0xFFF08A4B)
    val Bone = Color(0xFFFBF6EA)
    val BoneEdge = Color(0xFFE2D5B6)
    val Side = Color(0xFFD6C192)
    val SideDark = Color(0xFFA88C58)
    val DialogGrey = Color(0xFF4D5A55)
    val DialogCell = Color(0xFFE9E1CC)
    val Success = Color(0xFF8FD9AE)
    val Fail = Color(0xFFF5A27A)
}

object Fonts {
    val Display = FontFamily(Font(R.font.marcellus))

    @OptIn(ExperimentalTextApi::class)
    private fun manrope(w: Int) = Font(
        R.font.manrope,
        weight = FontWeight(w),
        variationSettings = FontVariation.Settings(FontVariation.weight(w)),
    )

    val Ui = FontFamily(manrope(400), manrope(600), manrope(700), manrope(800))

    /** Tile glyphs use the system serif, which on Android falls back to Noto Serif CJK. */
    val Tile = FontFamily.Serif
}

val LocalFelt = staticCompositionLocalOf { Felts.JADE }

@Composable
fun MahjongTheme(felt: Felt, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalFelt provides felt, content = content)
}
