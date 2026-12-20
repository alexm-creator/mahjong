package com.mahjongclassic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mahjongclassic.app.AppViewModel
import com.mahjongclassic.app.Screen
import com.mahjongclassic.app.ui.components.BottomNav
import com.mahjongclassic.app.ui.components.Chip
import com.mahjongclassic.app.ui.components.Coin
import com.mahjongclassic.app.ui.components.IconCircle
import com.mahjongclassic.app.ui.components.TileView
import com.mahjongclassic.app.ui.components.TonalButton
import com.mahjongclassic.app.ui.components.display
import com.mahjongclassic.app.ui.components.pressable
import com.mahjongclassic.app.ui.components.ui
import com.mahjongclassic.app.ui.theme.LocalFelt
import com.mahjongclassic.app.ui.theme.Palette
import com.mahjongclassic.engine.Layouts
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(vm: AppViewModel) {
    val felt = LocalFelt.current
    val saved = vm.saved
    val continueLine = when {
        saved?.daily != null -> "Испытание дня · ${saved.layout.name}"
        saved != null -> "Уровень ${saved.level} · ${saved.layout.name}"
        else -> "Уровень ${vm.currentLevel} · ${Layouts.forLevel(vm.currentLevel).name}"
    }
    Column(Modifier.fillMaxSize().background(felt.bg)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).statusBarsPadding().padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip {
                    Icon(Icons.Filled.LocalFireDepartment, null, tint = Palette.Orange, modifier = Modifier.size(18.dp))
                    Text("${vm.streak} ${days(vm.streak)} подряд", style = ui(14.sp, 700, Palette.Ivory))
                }
                Chip {
                    Coin()
                    Text("%,d".format(Locale.forLanguageTag("ru"), vm.progress.coins), style = ui(14.sp, 700, Palette.Ivory))
                }
                Spacer(Modifier.weight(1f))
                IconCircle(Icons.Filled.Tune, "Настройки", filled = true) { vm.open(Screen.SETTINGS) }
            }

            // Three tiles fanned out, the red dragon in front.
            Row(
                Modifier.fillMaxWidth().height(180.dp),
                horizontalArrangement = Arrangement.spacedBy((-22).dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom,
            ) {
                TileView("d5", 34.dp, Modifier.zIndex(0f).offset(y = (-4).dp).rotate(-14f))
                TileView("rR", 40.dp, Modifier.zIndex(2f).offset(y = (-18).dp))
                TileView("rG", 34.dp, Modifier.zIndex(1f).offset(y = (-4).dp).rotate(14f))
            }

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Mahjong", style = display(50.sp, Palette.Ivory))
                Text("CLASSIC", style = ui(14.sp, 800, Palette.Gold).copy(letterSpacing = 7.sp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ContinueButton(continueLine) { vm.continueGame() }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TonalButton("Новая игра", Icons.Filled.Add, Modifier.weight(1f)) { vm.startLevel(vm.currentLevel) }
                    TonalButton("Уровни", Icons.Filled.GridView, Modifier.weight(1f)) { vm.open(Screen.LEVELS) }
                }
            }

            DailyCard(vm)
        }
        BottomNav(Screen.HOME) { s -> if (s == Screen.GAME) vm.startDaily() else vm.tab(s) }
    }
}

private fun days(n: Int) = when {
    n % 10 == 1 && n % 100 != 11 -> "день"
    n % 10 in 2..4 && n % 100 !in 12..14 -> "дня"
    else -> "дней"
}

@Composable
private fun ContinueButton(line: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(82.dp).background(Palette.GoldDark, RoundedCornerShape(41.dp)).pressable(onClick = onClick)) {
        Row(
            Modifier.fillMaxWidth().height(76.dp).background(Palette.Gold, RoundedCornerShape(38.dp)).padding(start = 24.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Продолжить", style = ui(22.sp, 800, Palette.Ink))
                Text(line, style = ui(14.sp, 600, Color(0xFF4A3A12)))
            }
            Box(Modifier.size(52.dp).background(Palette.Ink, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.PlayArrow, null, tint = Palette.Gold)
            }
        }
    }
}

@Composable
private fun DailyCard(vm: AppViewModel) {
    val felt = LocalFelt.current
    val today = LocalDate.now()
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val dateLine = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("ru")).replaceFirstChar { it.uppercase() } +
        ", ${today.dayOfMonth} " + today.month.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("ru"))
    Column(Modifier.fillMaxWidth().background(felt.card, RoundedCornerShape(24.dp)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(dateLine, style = ui(13.sp, 600, felt.muted))
                Text("Испытание дня", style = display(22.sp, Palette.Ivory))
            }
            val done = today.toString() in vm.progress.dailyDone
            Box(
                Modifier.height(44.dp).background(Palette.Ivory, RoundedCornerShape(22.dp)).pressable { vm.startDaily() }.padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) { Text(if (done) "Ещё раз" else "Играть", style = ui(15.sp, 800, felt.bg)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            val labels = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
            labels.forEachIndexed { i, label ->
                val day = monday.plusDays(i.toLong())
                val done = day.toString() in vm.progress.dailyDone
                val isToday = day == today
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        Modifier.size(36.dp).background(if (done) Palette.Gold else Color.Transparent, CircleShape)
                            .border(2.dp, if (done) Palette.Gold else if (isToday) Palette.Ivory else felt.line, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { if (done) Icon(Icons.Filled.Check, null, tint = Palette.Ink, modifier = Modifier.size(18.dp)) }
                    Text(label, style = ui(12.sp, 700, if (isToday) Palette.Ivory else felt.muted))
                }
            }
        }
    }
}
