package com.mahjongclassic.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.mahjongclassic.app.ActiveGame
import com.mahjongclassic.app.AppViewModel
import com.mahjongclassic.app.Screen
import com.mahjongclassic.app.WinInfo
import com.mahjongclassic.app.ui.components.AppBar
import com.mahjongclassic.app.ui.components.Coin
import com.mahjongclassic.app.ui.components.IconCircle
import com.mahjongclassic.app.ui.components.TILE_H
import com.mahjongclassic.app.ui.components.TILE_W
import com.mahjongclassic.app.ui.components.TileLook
import com.mahjongclassic.app.ui.components.TileView
import com.mahjongclassic.app.ui.components.ToastHost
import com.mahjongclassic.app.ui.components.display
import com.mahjongclassic.app.ui.components.pressable
import com.mahjongclassic.app.ui.components.ui
import com.mahjongclassic.app.ui.theme.LocalFelt
import com.mahjongclassic.app.ui.theme.Palette
import com.mahjongclassic.engine.Campaign
import com.mahjongclassic.engine.Faces
import com.mahjongclassic.engine.Rules

/** How far each layer is shifted up and left, in tile units. */
private const val LAYER_X = 0.35f
private const val LAYER_Y = 0.41f

@Composable
fun GameScreen(vm: AppViewModel) {
    val g = vm.game ?: return
    val felt = LocalFelt.current
    val s = g.state

    LaunchedEffect(vm.settings.music, g.paused, g.win) { vm.feedback.music(vm.settings.music && !g.paused && g.win == null) }
    DisposableEffect(Unit) { onDispose { vm.feedback.music(false) } }

    Box(Modifier.fillMaxSize().background(felt.bg)) {
        Column(Modifier.fillMaxSize()) {
            AppBar(g.title, g.subtitle, onBack = { vm.back() }) {
                IconCircle(Icons.Filled.Refresh, "Новая раздача") { vm.restart() }
                IconCircle(Icons.Filled.Pause, "Пауза", filled = true) { vm.setPaused(true) }
            }

            Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (vm.settings.showTimer) Stat("Время", clock(g.seconds), Palette.Ivory)
                Stat("Очки", "%,d".format(java.util.Locale.forLanguageTag("ru"), s.score), Palette.Gold)
                Stat("Осталось", s.left.toString(), Palette.Ivory)
            }

            Box(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)
                    .background(felt.board, RoundedCornerShape(28.dp))
                    .border(1.dp, felt.tonal, RoundedCornerShape(28.dp)),
            ) {
                Column(Modifier.fillMaxSize()) {
                    Board(vm, g, Modifier.weight(1f).fillMaxWidth())
                    val moves = s.moves
                    Text(
                        when {
                            s.won -> "Поле очищено!"
                            moves > 0 -> "Доступно пар: $moves"
                            else -> "Ходов нет — перемешайте"
                        },
                        style = ui(14.sp, 700, if (moves > 0 || s.won) felt.muted else Palette.Orange).copy(textAlign = TextAlign.Center),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 14.dp),
                    )
                }
                ToastHost(vm.toast, vm::clearToast, Modifier.align(Alignment.BottomCenter).padding(bottom = 48.dp))
            }

            Row(
                Modifier.navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ActionButton("Отмена", Icons.AutoMirrored.Filled.Undo, badge = null) { vm.undo() }
                ActionButton("Подсказка", Icons.Filled.Lightbulb, badge = s.hints, cost = AppViewModel.HINT_COST, gold = true) { vm.hint() }
                ActionButton("Перемешать", Icons.Filled.Shuffle, badge = s.shuffles, cost = AppViewModel.SHUFFLE_COST) { vm.shuffle() }
            }
        }

        when {
            g.win != null -> WinDialog(vm, g, g.win)
            g.paused -> MessageDialog(
                "Пауза", "Таймер остановлен. Фишки ждут вас.",
                primary = "Продолжить" to { vm.setPaused(false) },
                secondary = "В меню" to { vm.back() },
            )
            s.moves == 0 && s.shuffles == 0 && vm.progress.coins < AppViewModel.SHUFFLE_COST -> MessageDialog(
                "Ходов нет", "Перемешивания закончились. Начните раздачу заново.",
                primary = "Новая раздача" to { vm.restart() },
                secondary = "В меню" to { vm.back() },
            )
        }
    }
}

private fun clock(sec: Int) = "%02d:%02d".format(sec / 60, sec % 60)

@Composable
private fun RowScope.Stat(label: String, value: String, color: Color) {
    Column(
        Modifier.weight(1f).background(LocalFelt.current.card, RoundedCornerShape(16.dp)).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = ui(12.sp, 600, LocalFelt.current.muted))
        Text(value, style = ui(20.sp, 800, color))
    }
}

@Composable
private fun RowScope.ActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, badge: Int?, cost: Int = 0, gold: Boolean = false, onClick: () -> Unit) {
    val felt = LocalFelt.current
    val shape = RoundedCornerShape(22.dp)
    val fg = if (gold) Palette.Ink else Palette.Ivory
    Box(
        Modifier.weight(1f).height(if (gold) 81.dp else 76.dp)
            .then(if (gold) Modifier.background(Palette.GoldDark, shape).padding(bottom = 5.dp) else Modifier)
            .background(if (gold) Palette.Gold else felt.tonal, shape)
            .pressable(onClick = onClick),
    ) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, tint = fg, modifier = Modifier.size(24.dp))
            Text(label, style = ui(14.sp, if (gold) 800 else 700, fg))
        }
        if (badge != null) {
            val bg = if (gold) Palette.Cinnabar else felt.bg
            Row(
                Modifier.align(Alignment.TopEnd).padding(top = 8.dp, end = 10.dp).height(22.dp)
                    .background(if (badge > 0) bg else Palette.Ink, RoundedCornerShape(11.dp)).padding(horizontal = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (badge > 0) {
                    Text("$badge", style = ui(12.sp, 800, Color.White))
                } else {
                    Coin(10.dp)
                    Text("$cost", style = ui(12.sp, 800, Palette.Gold))
                }
            }
        }
    }
}

@Composable
private fun Board(vm: AppViewModel, g: ActiveGame, modifier: Modifier) {
    val layout = g.layout
    val unitsW = layout.cols * TILE_W + layout.maxLayer * LAYER_X + 0.3f
    val unitsH = layout.rows * TILE_H + layout.maxLayer * LAYER_Y + 0.4f
    BoxWithConstraints(modifier.padding(12.dp)) {
        val boxW = maxWidth
        val boxH = maxHeight
        val fit = min(min(boxW / unitsW, boxH / unitsH), 28.dp)
        val unit = if (vm.settings.largeTiles) fit * 1.22f else fit
        val tiles = g.state.tiles
        val live = remember(tiles) { Rules.liveSet(tiles) }
        val hint = g.state.hintPair
        Box(
            Modifier.fillMaxSize().horizontalScroll(rememberScrollState()).verticalScroll(rememberScrollState()),
        ) {
            Box(
                Modifier.align(Alignment.Center)
                    .size(maxOf(unit * unitsW, boxW), maxOf(unit * unitsH, boxH)),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(unit * unitsW, unit * unitsH)) {
                    for (t in tiles.sortedWith(compareBy({ it.pos.l }, { it.pos.r }, { it.pos.c }))) {
                        androidx.compose.runtime.key(t.id) {
                            val free = !t.gone && Rules.isFree(t.pos, live)
                            val look = when {
                                g.state.selected == t.id -> TileLook.SELECTED
                                hint != null && (hint.first == t.id || hint.second == t.id) -> TileLook.HINT
                                !free && vm.settings.dimBlocked -> TileLook.BLOCKED
                                else -> TileLook.NORMAL
                            }
                            BoardTile(
                                face = t.face, gone = t.gone, look = look, unit = unit,
                                x = unit * (t.pos.c * TILE_W - t.pos.l * LAYER_X + layout.maxLayer * LAYER_X),
                                y = unit * (t.pos.r * TILE_H - t.pos.l * LAYER_Y + layout.maxLayer * LAYER_Y),
                                z = t.pos.l * 1000f + t.pos.r * 20f + t.pos.c,
                                label = Faces.name(t.face) + if (free) "" else ", заблокирована",
                            ) { vm.tap(t.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardTile(face: String, gone: Boolean, look: TileLook, unit: Dp, x: Dp, y: Dp, z: Float, label: String, onTap: () -> Unit) {
    val alpha by animateFloatAsState(if (gone) 0f else 1f, tween(200), label = "alpha")
    if (gone && alpha == 0f) return
    val lift by animateFloatAsState(if (look == TileLook.SELECTED) 1f else 0f, tween(120), label = "lift")
    val source = remember { MutableInteractionSource() }
    TileView(
        face, unit, look = look,
        modifier = Modifier.offset(x, y).zIndex(z)
            .graphicsLayer {
                this.alpha = alpha
                val s = 0.7f + 0.3f * alpha
                scaleX = s; scaleY = s
                translationY = -lift * unit.toPx() * 0.12f
            }
            .clickable(source, indication = null, enabled = !gone, role = Role.Button, onClick = onTap)
            .semantics { contentDescription = label },
    )
}

@Composable
private fun Scrim(content: @Composable () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier.fillMaxSize().background(Color(0xB3061814)).clickable(source, indication = null) {}.padding(24.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun DialogButtonDark(text: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(58.dp).background(LocalFelt.current.bg, RoundedCornerShape(29.dp)).pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text, style = ui(17.sp, 800, Palette.Ivory))
        }
    }
}

@Composable
private fun DialogButtonOutline(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg = LocalFelt.current.bg
    Box(
        modifier.height(52.dp).border(2.dp, bg, RoundedCornerShape(26.dp)).pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = ui(16.sp, 700, bg)) }
}

@Composable
private fun MessageDialog(title: String, text: String, primary: Pair<String, () -> Unit>, secondary: Pair<String, () -> Unit>) {
    Scrim {
        Column(
            Modifier.widthIn(max = 380.dp).fillMaxWidth().background(Palette.Ivory, RoundedCornerShape(28.dp)).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = display(30.sp, Palette.Ink))
            Text(text, style = ui(15.sp, 400, Palette.DialogGrey).copy(textAlign = TextAlign.Center))
            DialogButtonDark(primary.first, primary.second)
            DialogButtonOutline(secondary.first, Modifier.fillMaxWidth(), secondary.second)
        }
    }
}

@Composable
private fun WinDialog(vm: AppViewModel, g: ActiveGame, win: WinInfo) {
    val bg = LocalFelt.current.bg
    val lastLevel = g.daily == null && g.level >= Campaign.LEVEL_COUNT
    Scrim {
        Box(Modifier.widthIn(max = 380.dp).fillMaxWidth().padding(top = 56.dp)) {
            Column(
                Modifier.fillMaxWidth().background(Palette.Ivory, RoundedCornerShape(32.dp))
                    .padding(start = 24.dp, end = 24.dp, top = 84.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0 until 3) {
                        Icon(
                            Icons.Filled.Star, null,
                            tint = if (i < win.stars) Palette.Gold else Color(0xFFD8CDB0),
                            modifier = Modifier.size(if (i == 1) 52.dp else 40.dp),
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Поле очищено!", style = display(32.sp, Palette.Ink))
                    Text(
                        if (win.daily) "Испытание дня пройдено" else "Уровень ${g.level} пройден · ${g.layout.name}",
                        style = ui(15.sp, 400, Palette.DialogGrey),
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WinCell("Время", clock(win.seconds))
                    WinCell("Очки", "%,d".format(java.util.Locale.forLanguageTag("ru"), win.score))
                    if (win.newBest) WinCell("Рекорд", "Новый!", accent = true) else WinCell("Звёзды", "${win.stars} из 3")
                }
                if (win.coins > 0) {
                    Row(
                        Modifier.fillMaxWidth().border(1.dp, Color(0xFFC9BB98), RoundedCornerShape(18.dp)).padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Coin(28.dp)
                        Text("Награда", style = ui(15.sp, 700, Palette.Ink), modifier = Modifier.weight(1f))
                        Text("+${win.coins} монет", style = ui(17.sp, 800, Color(0xFF8A5F12)))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier.fillMaxWidth().height(60.dp).background(bg, RoundedCornerShape(30.dp)).pressable { vm.nextLevel() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (win.daily || lastLevel) "На главную" else "Следующий уровень", style = ui(18.sp, 800, Palette.Ivory))
                            Icon(Icons.Filled.ChevronRight, null, tint = Palette.Ivory)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DialogButtonOutline("Ещё раз", Modifier.weight(1f)) { vm.restart() }
                        DialogButtonOutline("В меню", Modifier.weight(1f)) { vm.tab(Screen.HOME) }
                    }
                }
            }
            Row(Modifier.align(Alignment.TopCenter).offset(y = (-64).dp), verticalAlignment = Alignment.Bottom) {
                TileView("rR", 34.dp, Modifier.rotate(-12f).offset(x = 7.dp, y = 8.dp))
                TileView("rR", 34.dp, Modifier.rotate(10f).offset(x = (-7).dp, y = 8.dp))
            }
        }
    }
}

@Composable
private fun RowScope.WinCell(label: String, value: String, accent: Boolean = false) {
    val bg = LocalFelt.current.bg
    Column(
        Modifier.weight(1f).background(if (accent) bg else Palette.DialogCell, RoundedCornerShape(18.dp)).padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = ui(12.sp, 700, if (accent) Palette.Gold else Color(0xFF5A625E)))
        Text(value, style = ui(20.sp, 800, if (accent) Palette.Ivory else Palette.Ink))
    }
}
