package com.mahjongclassic.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahjongclassic.app.AppViewModel
import com.mahjongclassic.app.Screen
import com.mahjongclassic.app.ui.components.AppBar
import com.mahjongclassic.app.ui.components.SectionLabel
import com.mahjongclassic.app.ui.components.Switch
import com.mahjongclassic.app.ui.components.TileView
import com.mahjongclassic.app.ui.components.pressable
import com.mahjongclassic.app.ui.components.ui
import com.mahjongclassic.app.ui.theme.Felts
import com.mahjongclassic.app.ui.theme.LocalFelt
import com.mahjongclassic.app.ui.theme.Palette

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val felt = LocalFelt.current
    val s = vm.settings
    var confirmReset by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(felt.bg)) {
        AppBar("Настройки", onBack = { vm.back() })
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Section("Звук и отклик") {
                ToggleRow(Icons.AutoMirrored.Filled.VolumeUp, "Звуки", "Стук фишек и эффекты", s.sound) { vm.updateSettings { it.copy(sound = !it.sound) } }
                ToggleRow(Icons.Filled.MusicNote, "Музыка", "Спокойная мелодия в игре", s.music) { vm.updateSettings { it.copy(music = !it.music) } }
                ToggleRow(Icons.Filled.Vibration, "Вибрация", "Отклик при совпадении пары", s.vibration) { vm.updateSettings { it.copy(vibration = !it.vibration) } }
            }
            Section("Игра") {
                ToggleRow(Icons.Filled.Contrast, "Затемнять закрытые", "Сразу видно свободные фишки", s.dimBlocked) { vm.updateSettings { it.copy(dimBlocked = !it.dimBlocked) } }
                ToggleRow(Icons.Filled.Timer, "Показывать таймер", "Время влияет на звёзды", s.showTimer) { vm.updateSettings { it.copy(showTimer = !it.showTimer) } }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Оформление")
                Column(
                    Modifier.fillMaxWidth().background(felt.card, RoundedCornerShape(24.dp)).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Text("Цвет стола", style = ui(16.sp, 700, Palette.Ivory))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (f in Felts.ALL) {
                            val on = s.felt == f.id
                            Column(
                                Modifier.weight(1f).background(felt.nav, RoundedCornerShape(18.dp))
                                    .border(2.dp, if (on) Palette.Gold else Color.Transparent, RoundedCornerShape(18.dp))
                                    .pressable(role = Role.RadioButton) { vm.updateSettings { it.copy(felt = f.id) } }
                                    .semantics { stateDescription = if (on) "Выбран" else "Не выбран" }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    Modifier.size(48.dp).border(2.dp, Palette.Ivory.copy(alpha = 0.55f), CircleShape)
                                        .padding(4.dp).background(f.bg, CircleShape),
                                )
                                Text(f.name, style = ui(13.sp, 700, Palette.Ivory))
                            }
                        }
                    }
                    Text("Размер фишек", style = ui(16.sp, 700, Palette.Ivory))
                    Row(Modifier.background(felt.bg, RoundedCornerShape(24.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for ((large, name) in listOf(false to "Обычный", true to "Крупный")) {
                            val on = s.largeTiles == large
                            Row(
                                Modifier.weight(1f).height(64.dp)
                                    .background(if (on) Palette.Ivory else Color.Transparent, RoundedCornerShape(20.dp))
                                    .pressable(role = Role.RadioButton) { vm.updateSettings { it.copy(largeTiles = large) } }
                                    .semantics { stateDescription = if (on) "Выбран" else "Не выбран" },
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                TileView("rR", if (large) 15.dp else 12.dp)
                                Text(name, style = ui(15.sp, 800, if (on) felt.bg else Palette.Ivory))
                            }
                        }
                    }
                }
            }
            Section("Прочее") {
                LinkRow("Язык", "Русский") { vm.flash("Пока доступен только русский") }
                LinkRow("Как играть") { vm.open(Screen.HOWTO) }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).pressable { confirmReset = true }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Сбросить прогресс", style = ui(16.sp, 700, Palette.Ivory), modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.Refresh, null, tint = Palette.Orange)
                }
            }
            Text(
                "Mahjong Classic · версия 0.1.0",
                style = ui(12.sp, 400, felt.muted).copy(textAlign = TextAlign.Center),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Сбросить прогресс?") },
            text = { Text("Звёзды, монеты, открытые уровни и сохранённая партия будут удалены.") },
            confirmButton = { TextButton({ vm.resetProgress(); confirmReset = false }) { Text("Сбросить") } },
            dismissButton = { TextButton({ confirmReset = false }) { Text("Отмена") } },
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel(title)
        Column(Modifier.fillMaxWidth().background(LocalFelt.current.card, RoundedCornerShape(24.dp)).padding(vertical = 4.dp), content = content)
    }
}

@Composable
private fun ToggleRow(icon: ImageVector, title: String, sub: String, on: Boolean, onToggle: () -> Unit) {
    val felt = LocalFelt.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).pressable(role = Role.Switch, onClick = onToggle)
            .semantics(mergeDescendants = true) { stateDescription = if (on) "Включено" else "Выключено" }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(40.dp).background(felt.tonal, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Palette.Ivory, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = ui(16.sp, 700, Palette.Ivory))
            Text(sub, style = ui(13.sp, 400, felt.muted))
        }
        Switch(on)
    }
}

@Composable
private fun LinkRow(title: String, value: String? = null, onClick: () -> Unit) {
    val felt = LocalFelt.current
    Row(
        Modifier.fillMaxWidth().height(56.dp).pressable(onClick = onClick).padding(horizontal = 16.dp)
            .semantics(mergeDescendants = true) { contentDescription = listOfNotNull(title, value).joinToString(", ") },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(title, style = ui(16.sp, 700, Palette.Ivory), modifier = Modifier.weight(1f))
        if (value != null) Text(value, style = ui(14.sp, 400, felt.muted))
        Icon(Icons.Filled.ChevronRight, null, tint = felt.muted)
    }
}
