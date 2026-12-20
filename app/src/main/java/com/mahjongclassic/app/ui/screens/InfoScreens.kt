package com.mahjongclassic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mahjongclassic.app.AppViewModel
import com.mahjongclassic.app.Screen
import com.mahjongclassic.app.ui.components.AppBar
import com.mahjongclassic.app.ui.components.BottomNav
import com.mahjongclassic.app.ui.components.PrimaryButton
import com.mahjongclassic.app.ui.components.TileLook
import com.mahjongclassic.app.ui.components.TileView
import com.mahjongclassic.app.ui.components.ui
import com.mahjongclassic.app.ui.theme.LocalFelt
import com.mahjongclassic.app.ui.theme.Palette
import com.mahjongclassic.engine.Campaign

@Composable
fun HowToScreen(vm: AppViewModel) {
    val felt = LocalFelt.current
    Column(Modifier.fillMaxSize().background(felt.bg)) {
        AppBar("Как играть", onBack = { vm.back() })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Цель — убрать с поля все фишки, снимая их одинаковыми парами.",
                style = ui(15.sp, 400, felt.muted), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
            Step(1, "Найдите пару") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TileView("rR", 17.dp, look = TileLook.SELECTED)
                        Text("=", style = ui(22.sp, 800, Palette.Gold))
                        TileView("rR", 17.dp, look = TileLook.SELECTED)
                    }
                    Text("Нажмите на фишку, затем на такую же. Обе исчезнут.", style = ui(14.sp, 400, Palette.Ivory), modifier = Modifier.weight(1f))
                }
            }
            Step(2, "Берите только свободные") {
                Text(
                    "Фишка свободна, если на ней ничего не лежит и открыт хотя бы один бок — левый или правый.",
                    style = ui(14.sp, 400, Palette.Ivory),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.Bottom) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-3).dp)) {
                            TileView("d3", 15.dp, Modifier.zIndex(0f))
                            TileView("b4", 15.dp, Modifier.zIndex(1f), look = TileLook.BLOCKED)
                            TileView("c7", 15.dp, Modifier.zIndex(2f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for ((t, ok) in listOf("да" to true, "нет" to false, "да" to true)) {
                                Text(t, style = ui(12.sp, 800, if (ok) Palette.Success else Palette.Fail), modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Box(Modifier.padding(horizontal = 22.dp).width(1.dp).height(80.dp).background(felt.line))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.size(62.dp, 74.dp)) {
                            TileView("wE", 15.dp, Modifier.offset(16.dp, 18.dp), look = TileLook.BLOCKED)
                            TileView("rG", 15.dp)
                        }
                        Text("нижняя закрыта", style = ui(12.sp, 800, felt.muted))
                    }
                }
            }
            Step(3, "Если застряли") {
                Helper(Icons.AutoMirrored.Filled.Undo, "Отмена", " вернёт последнюю снятую пару.")
                Helper(Icons.Filled.Lightbulb, "Подсказка", " подсветит доступную пару.", gold = true)
                Helper(Icons.Filled.Shuffle, "Перемешать", " разложит оставшиеся фишки так, чтобы партию можно было пройти.")
            }
        }
        Box(Modifier.navigationBarsPadding().padding(16.dp)) {
            PrimaryButton("Понятно, играть") { vm.continueGame() }
        }
    }
}

@Composable
private fun Step(n: Int, title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(LocalFelt.current.card, RoundedCornerShape(24.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(32.dp).background(Palette.Gold, CircleShape), contentAlignment = Alignment.Center) {
                Text("$n", style = ui(16.sp, 800, Palette.Ink))
            }
            Text(title, style = ui(18.sp, 800, Palette.Ivory))
        }
        content()
    }
}

@Composable
private fun Helper(icon: ImageVector, bold: String, rest: String, gold: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.size(40.dp).background(if (gold) Palette.Gold else LocalFelt.current.tonal, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = if (gold) Palette.Ink else Palette.Ivory, modifier = Modifier.size(20.dp)) }
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) { append(bold) }
                append(rest)
            },
            style = ui(14.sp, 400, Palette.Ivory),
        )
    }
}

@Composable
fun ProfileScreen(vm: AppViewModel) {
    val felt = LocalFelt.current
    val p = vm.progress
    val cleared = p.stars.count { it.value > 0 }
    Column(Modifier.fillMaxSize().background(felt.bg)) {
        AppBar("Профиль")
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val cells = listOf(
                "$cleared из ${Campaign.LEVEL_COUNT}" to "Уровней пройдено",
                "${p.totalStars}" to "Звёзд собрано",
                "${p.coins}" to "Монет",
                "${vm.streak}" to "Дней подряд",
                "${p.won}" to "Побед",
                "${p.played}" to "Партий сыграно",
            )
            cells.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (value, label) ->
                        Column(
                            Modifier.weight(1f).background(felt.card, RoundedCornerShape(20.dp)).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(value, style = ui(26.sp, 800, Palette.Ivory))
                            Text(label, style = ui(13.sp, 400, felt.muted))
                        }
                    }
                }
            }
        }
        BottomNav(Screen.PROFILE) { s -> if (s == Screen.GAME) vm.startDaily() else vm.tab(s) }
    }
}
