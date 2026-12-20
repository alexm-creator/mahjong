package com.mahjongclassic.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahjongclassic.app.ui.components.ToastHost
import com.mahjongclassic.app.ui.screens.GameScreen
import com.mahjongclassic.app.ui.screens.HomeScreen
import com.mahjongclassic.app.ui.screens.HowToScreen
import com.mahjongclassic.app.ui.screens.LevelsScreen
import com.mahjongclassic.app.ui.screens.ProfileScreen
import com.mahjongclassic.app.ui.screens.SettingsScreen
import com.mahjongclassic.app.ui.theme.Felts
import com.mahjongclassic.app.ui.theme.MahjongTheme

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent { MahjongApp(vm) { finish() } }
    }

    override fun onStop() {
        super.onStop()
        vm.onAppStopped()
    }
}

@Composable
fun MahjongApp(vm: AppViewModel, exit: () -> Unit) {
    val felt = Felts.byId(vm.settings.felt)
    MahjongTheme(felt) {
        BackHandler { if (!vm.back()) exit() }
        Box(Modifier.fillMaxSize().background(felt.bg)) {
            Crossfade(vm.screen, label = "screen") { screen ->
                when (screen) {
                    Screen.HOME -> HomeScreen(vm)
                    Screen.LEVELS -> LevelsScreen(vm)
                    Screen.GAME -> GameScreen(vm)
                    Screen.SETTINGS -> SettingsScreen(vm)
                    Screen.HOWTO -> HowToScreen(vm)
                    Screen.PROFILE -> ProfileScreen(vm)
                }
            }
            // The game screen shows messages over its board; other screens use this one.
            if (vm.screen != Screen.GAME) {
                ToastHost(vm.toast, vm::clearToast, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 104.dp))
            }
        }
    }
}
