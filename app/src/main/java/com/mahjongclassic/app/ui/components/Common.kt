package com.mahjongclassic.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mahjongclassic.app.Screen
import com.mahjongclassic.app.Toast
import com.mahjongclassic.app.ui.theme.Fonts
import com.mahjongclassic.app.ui.theme.LocalFelt
import com.mahjongclassic.app.ui.theme.Palette
import kotlinx.coroutines.delay

fun ui(size: TextUnit, weight: Int = 600, color: Color = Color.Unspecified) =
    TextStyle(fontFamily = Fonts.Ui, fontWeight = FontWeight(weight), fontSize = size, color = color)

fun display(size: TextUnit, color: Color = Color.Unspecified) =
    TextStyle(fontFamily = Fonts.Display, fontSize = size, lineHeight = size * 1.2f, color = color)

/** Clickable with a press feedback that does not depend on Material ripple colours. */
@Composable
fun Modifier.pressable(role: Role = Role.Button, enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    return this
        .offset(y = if (pressed) 3.dp else 0.dp)
        .clickable(source, indication = null, enabled = enabled, role = role, onClick = onClick)
}

@Composable
fun IconCircle(icon: ImageVector, label: String, filled: Boolean = false, onClick: () -> Unit) {
    Box(
        Modifier.size(48.dp).background(if (filled) LocalFelt.current.card else Color.Transparent, CircleShape)
            .pressable(onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = Palette.Ivory) }
}

@Composable
fun AppBar(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) IconCircle(Icons.AutoMirrored.Filled.ArrowBack, "Назад", onClick = onBack)
        Column(Modifier.weight(1f)) {
            if (subtitle == null) {
                Text(title, style = display(28.sp, Palette.Ivory))
            } else {
                Text(title, style = ui(20.sp, 800, Palette.Ivory))
                Text(subtitle, style = ui(13.sp, 600, LocalFelt.current.muted))
            }
        }
        actions()
    }
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, height: Dp = 60.dp, onClick: () -> Unit) {
    Box(
        modifier.fillMaxWidth().height(height)
            .shadow(0.dp, RoundedCornerShape(height / 2))
            .background(Palette.GoldDark, RoundedCornerShape(height / 2))
            .padding(bottom = 5.dp)
            .background(Palette.Gold, RoundedCornerShape(height / 2))
            .pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = ui(18.sp, 800, Palette.Ink)) }
}

@Composable
fun TonalButton(text: String, icon: ImageVector?, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier.height(56.dp).background(LocalFelt.current.tonal, RoundedCornerShape(28.dp)).pressable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = Palette.Ivory, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
        Text(text, style = ui(16.sp, 700, Palette.Ivory))
    }
}

@Composable
fun Chip(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.height(36.dp).background(LocalFelt.current.card, RoundedCornerShape(18.dp)).padding(start = 10.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

@Composable
fun Coin(size: Dp = 20.dp) {
    Box(Modifier.size(size).background(Color(0xFFB8892E), CircleShape).padding(size * 0.15f).background(Palette.Gold, CircleShape))
}

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), style = ui(13.sp, 800, Palette.Gold).copy(letterSpacing = 2.sp), modifier = Modifier.padding(start = 8.dp))
}

@Composable
fun Stars(count: Int, size: Dp, on: Color = Palette.Gold, off: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(3) { Icon(Icons.Filled.Star, null, tint = if (it < count) on else off, modifier = Modifier.size(size)) }
    }
}

/** Material-3-style bottom bar with a pill behind the current tab. */
@Composable
fun BottomNav(current: Screen, onTab: (Screen) -> Unit) {
    val felt = LocalFelt.current
    val items = listOf(
        Triple(Screen.HOME, Icons.Filled.Home, "Главная"),
        Triple(Screen.LEVELS, Icons.Filled.GridView, "Уровни"),
        Triple(Screen.GAME, Icons.Filled.CalendarMonth, "День"),
        Triple(Screen.PROFILE, Icons.Filled.Person, "Профиль"),
    )
    Row(Modifier.fillMaxWidth().background(felt.nav).navigationBarsPadding().padding(top = 12.dp, bottom = 16.dp)) {
        for ((s, icon, label) in items) {
            val active = s == current
            Column(
                Modifier.weight(1f).pressable(role = Role.Tab) { onTab(s) }.semantics { selected = active },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    Modifier.size(64.dp, 32.dp).background(if (active) felt.line else Color.Transparent, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, tint = if (active) Palette.Ivory else felt.muted, modifier = Modifier.size(22.dp)) }
                Text(label, style = ui(12.sp, if (active) 700 else 600, if (active) Palette.Ivory else felt.muted))
            }
        }
    }
}

/** An on/off switch drawn like the design: gold when on. */
@Composable
fun Switch(on: Boolean) {
    val felt = LocalFelt.current
    Box(
        Modifier.size(52.dp, 32.dp)
            .background(if (on) Palette.Gold else Color.Transparent, RoundedCornerShape(16.dp))
            .border(2.dp, if (on) Palette.Gold else felt.dim, RoundedCornerShape(16.dp))
            .padding(horizontal = 4.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(Modifier.size(if (on) 22.dp else 16.dp).background(if (on) Palette.Ink else felt.muted, CircleShape))
    }
}

/** A short message near the bottom of the screen that hides itself. */
@Composable
fun ToastHost(toast: Toast?, onDone: (Long) -> Unit, modifier: Modifier = Modifier) {
    LaunchedEffect(toast?.id) {
        val t = toast ?: return@LaunchedEffect
        delay(1600)
        onDone(t.id)
    }
    AnimatedVisibility(toast != null, modifier, enter = fadeIn(), exit = fadeOut()) {
        Text(
            toast?.text ?: "",
            style = ui(14.sp, 700, LocalFelt.current.bg).copy(textAlign = TextAlign.Center),
            modifier = Modifier.widthIn(max = 320.dp).shadow(8.dp, RoundedCornerShape(20.dp))
                .background(Palette.Ivory, RoundedCornerShape(20.dp)).padding(PaddingValues(horizontal = 18.dp, vertical = 10.dp))
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}
