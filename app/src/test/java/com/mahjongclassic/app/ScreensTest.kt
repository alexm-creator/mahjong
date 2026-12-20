package com.mahjongclassic.app

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.lifecycle.ViewModelProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.mahjongclassic.engine.Rules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Drives the real activity through every screen and a full level, saving a picture of each.
 * Run `./gradlew :app:recordRoborazziDebug` to write them to app/build/outputs/roborazzi/.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreensTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private val vm get() = ViewModelProvider(rule.activity)[AppViewModel::class.java]

    private fun shot(name: String) {
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(1_000)
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    private fun onUi(block: () -> Unit) {
        rule.runOnUiThread(block)
        rule.waitForIdle()
    }

    @Test
    fun screensRenderAndALevelCanBeWon() {
        shot("1_home")
        onUi { vm.tab(Screen.LEVELS) }
        shot("2_levels")
        onUi { vm.open(Screen.SETTINGS) }
        shot("3_settings")
        onUi { vm.open(Screen.HOWTO) }
        shot("4_howto")
        onUi { vm.tab(Screen.PROFILE) }
        shot("5_profile")

        onUi { vm.startLevel(1) }
        assertEquals(Screen.GAME, vm.screen)
        shot("6_game")

        // Select one free tile so the picture shows the selection, then play the level out.
        val first = vm.game!!.state.tiles.first { !it.gone && vm.game!!.state.isFree(it.id) }
        onUi { vm.tap(first.id) }
        shot("7_selected")
        onUi { vm.tap(first.id) }

        var guard = 0
        while (vm.game!!.win == null && guard++ < 200) {
            val s = vm.game!!.state
            val pair = Rules.freeGroups(s.tiles).firstOrNull()
            if (pair == null) {
                onUi { vm.shuffle() }
                continue
            }
            onUi { vm.tap(pair[0]) }
            onUi { vm.tap(pair[1]) }
        }
        assertNotNull("level should be won", vm.game!!.win)
        assertTrue(vm.progress.unlocked >= 2)
        shot("8_win")
    }
}
