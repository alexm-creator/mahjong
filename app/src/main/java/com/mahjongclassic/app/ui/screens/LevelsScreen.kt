package com.mahjongclassic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahjongclassic.app.AppViewModel
import com.mahjongclassic.app.Screen
import com.mahjongclassic.app.ui.components.AppBar
import com.mahjongclassic.app.ui.components.BottomNav
import com.mahjongclassic.app.ui.components.Chip
import com.mahjongclassic.app.ui.components.Stars
import com.mahjongclassic.app.ui.components.pressable
import com.mahjongclassic.app.ui.components.ui
import com.mahjongclassic.app.ui.theme.Fonts
import com.mahjongclassic.app.ui.theme.LocalFelt
import com.mahjongclassic.app.ui.theme.Palette
import com.mahjongclassic.engine.Campaign

@Composable
fun LevelsScreen(vm: AppViewModel) {
    val felt = LocalFelt.current
    val p = vm.progress
    val ch = Campaign.CHAPTERS[vm.levelsChapter]
    val levels = ch.first until ch.first + Campaign.LEVELS_PER_CHAPTER
    val cleared = levels.count { (p.stars[it] ?: 0) > 0 }
    Column(Modifier.fillMaxSize().background(felt.bg)) {
        AppBar("Уровни", onBack = { vm.back() }) {
            Chip {
                Icon(Icons.Filled.Star, null, tint = Palette.Gold, modifier = Modifier.size(18.dp))
                Text("${p.totalStars} / ${Campaign.LEVEL_COUNT * 3}", style = ui(14.sp, 700, Palette.Ivory))
            }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Campaign.CHAPTERS.forEachIndexed { i, c ->
                    val on = i == vm.levelsChapter
                    Box(
                        Modifier.height(40.dp).clip(RoundedCornerShape(20.dp))
                            .background(if (on) Palette.Ivory else Color.Transparent)
                            .border(1.dp, if (on) Palette.Ivory else felt.line, RoundedCornerShape(20.dp))
                            .pressable(role = Role.Tab) { vm.showChapter(i) }
                            .semantics { selected = on }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text(c.name, style = ui(14.sp, if (on) 800 else 700, if (on) felt.bg else Palette.Ivory)) }
                }
            }

            Row(
                Modifier.fillMaxWidth().background(felt.card, RoundedCornerShape(24.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(Modifier.size(56.dp).background(Palette.Bamboo, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    Text(ch.glyph, style = TextStyle(fontFamily = Fonts.Tile, fontWeight = FontWeight.Black, fontSize = 30.sp, color = Palette.Ivory))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row {
                        Text("Глава ${vm.levelsChapter + 1}", style = ui(16.sp, 800, Palette.Ivory), modifier = Modifier.weight(1f))
                        Text("$cleared из ${Campaign.LEVELS_PER_CHAPTER}", style = ui(13.sp, 700, felt.muted))
                    }
                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(felt.bg)) {
                        Box(
                            Modifier.fillMaxWidth(cleared / Campaign.LEVELS_PER_CHAPTER.toFloat()).height(8.dp)
                                .clip(RoundedCornerShape(4.dp)).background(Palette.Gold),
                        )
                    }
                    val next = Campaign.CHAPTERS.getOrNull(vm.levelsChapter + 1)
                    Text(
                        if (next != null) "Пройдите все уровни, чтобы открыть «${next.name}»" else "Последняя глава",
                        style = ui(13.sp, 400, felt.muted),
                    )
                }
            }

            levels.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { n -> LevelCell(n, vm, Modifier.weight(1f)) }
                }
            }
        }
        BottomNav(Screen.LEVELS) { s -> if (s == Screen.GAME) vm.startDaily() else vm.tab(s) }
    }
}

@Composable
private fun LevelCell(n: Int, vm: AppViewModel, modifier: Modifier) {
    val felt = LocalFelt.current
    val stars = vm.progress.stars[n] ?: 0
    val locked = n > vm.progress.unlocked
    val current = n == vm.currentLevel && stars == 0
    val shape = RoundedCornerShape(20.dp)
    val label = when {
        locked -> "Уровень $n, закрыт"
        current -> "Уровень $n, текущий"
        else -> "Уровень $n, звёзд: $stars"
    }
    Box(
        modifier.height(if (current) 93.dp else 88.dp)
            .then(if (current) Modifier.background(Palette.GoldDark, shape).padding(bottom = 5.dp) else Modifier)
            .background(if (current) Palette.Gold else if (locked) felt.deep else felt.card, shape)
            .border(2.dp, if (current) Palette.GoldLight else if (locked) felt.card else felt.tonal, shape)
            .pressable(enabled = !locked) { vm.startLevel(n) }
            .semantics(mergeDescendants = true) { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (locked) {
                Icon(Icons.Filled.Lock, null, tint = felt.dim, modifier = Modifier.size(22.dp))
                Text("$n", style = ui(13.sp, 700, felt.dim))
            } else {
                Text("$n", style = ui(26.sp, 800, if (current) Palette.Ink else Palette.Ivory))
                Stars(stars, 14.dp, off = if (current) Palette.Ink.copy(alpha = 0.28f) else felt.line)
            }
        }
    }
}
