package com.mahjongclassic.app

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mahjongclassic.app.audio.Feedback
import com.mahjongclassic.app.data.Progress
import com.mahjongclassic.app.data.SavedGame
import com.mahjongclassic.app.data.Settings
import com.mahjongclassic.app.data.Store
import com.mahjongclassic.engine.Campaign
import com.mahjongclassic.engine.GameState
import com.mahjongclassic.engine.Layout
import com.mahjongclassic.engine.Layouts
import com.mahjongclassic.engine.TapEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

enum class Screen { HOME, LEVELS, GAME, SETTINGS, HOWTO, PROFILE }

data class WinInfo(
    val stars: Int,
    val seconds: Int,
    val score: Int,
    val newBest: Boolean,
    val coins: Int,
    val daily: Boolean,
)

data class ActiveGame(
    val level: Int,
    /** The date of a daily challenge, or null for a campaign level. */
    val daily: String?,
    val layout: Layout,
    val seed: Long,
    val state: GameState,
    val seconds: Int = 0,
    val paused: Boolean = false,
    val win: WinInfo? = null,
) {
    val title: String get() = if (daily != null) "Испытание дня" else "Уровень $level"
    val subtitle: String
        get() = if (daily != null) layout.name else "${layout.name} · ${Campaign.CHAPTERS[Campaign.chapterOf(level)].name}"
}

data class Toast(val text: String, val id: Long = System.nanoTime())

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    val feedback = Feedback(app)

    var settings by mutableStateOf(store.loadSettings()); private set
    var progress by mutableStateOf(store.loadProgress()); private set
    var saved by mutableStateOf(store.loadGame()); private set
    var game by mutableStateOf<ActiveGame?>(null); private set
    var toast by mutableStateOf<Toast?>(null); private set
    /** Which chapter the levels screen shows. */
    var levelsChapter by mutableStateOf(Campaign.chapterOf(progress.unlocked)); private set

    private val stack = mutableStateListOf(Screen.HOME)
    val screen by derivedStateOf { stack.last() }

    val currentLevel: Int get() = progress.unlocked.coerceAtMost(Campaign.LEVEL_COUNT)
    val today: String get() = LocalDate.now().toString()

    init {
        applyFeedbackSettings()
        viewModelScope.launch {
            while (true) {
                delay(1000)
                val g = game ?: continue
                if (screen == Screen.GAME && !g.paused && g.win == null) {
                    game = g.copy(seconds = g.seconds + 1)
                    if (g.seconds % 5 == 0) persist()
                }
            }
        }
    }

    // Navigation

    fun open(s: Screen) {
        if (s == Screen.LEVELS) levelsChapter = Campaign.chapterOf(currentLevel)
        if (stack.last() != s) stack.add(s)
    }

    /** Bottom-bar tabs keep Home at the bottom of the stack. */
    fun tab(s: Screen) {
        if (s == Screen.LEVELS) levelsChapter = Campaign.chapterOf(currentLevel)
        stack.clear()
        stack.add(Screen.HOME)
        if (s != Screen.HOME) stack.add(s)
    }

    /** Returns false when there is nowhere to go back, so the system closes the app. */
    fun back(): Boolean {
        if (screen == Screen.GAME) leaveGame()
        if (stack.size <= 1) return false
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun showChapter(i: Int) { levelsChapter = i }

    // Settings and progress

    fun updateSettings(change: (Settings) -> Settings) {
        settings = change(settings)
        store.saveSettings(settings)
        applyFeedbackSettings()
    }

    private fun applyFeedbackSettings() {
        feedback.soundOn = settings.sound
        feedback.vibrationOn = settings.vibration
    }

    fun resetProgress() {
        store.resetProgress()
        progress = Progress()
        saved = null
        game = null
        flash("Прогресс сброшен")
    }

    /** Days in a row with the daily challenge cleared, counting today or, if not yet, yesterday. */
    val streak: Int
        get() {
            var d = LocalDate.now()
            if (d.toString() !in progress.dailyDone) d = d.minusDays(1)
            var n = 0
            while (d.toString() in progress.dailyDone) { n++; d = d.minusDays(1) }
            return n
        }

    fun flash(text: String) { toast = Toast(text) }
    fun clearToast(id: Long) { if (toast?.id == id) toast = null }

    // Starting and leaving games

    fun continueGame() {
        val s = saved
        if (s != null) {
            game = ActiveGame(s.level, s.daily, s.layout, s.seed, s.state, s.seconds)
            open(Screen.GAME)
        } else {
            startLevel(currentLevel)
        }
    }

    fun startLevel(level: Int) {
        if (level > progress.unlocked) return
        val layout = Layouts.forLevel(level)
        newGame(level, null, layout, Random.nextLong())
    }

    fun startDaily() {
        val date = LocalDate.now()
        val day = date.toEpochDay()
        val layout = Layouts.ALL[(day % Layouts.ALL.size).toInt()]
        val s = saved
        if (s != null && s.daily == date.toString()) { continueGame(); return }
        newGame(0, date.toString(), layout, day * 7919 + 13)
    }

    private fun newGame(level: Int, daily: String?, layout: Layout, seed: Long) {
        game = ActiveGame(level, daily, layout, seed, GameState.new(layout, seed))
        progress = progress.copy(played = progress.played + 1).also(store::saveProgress)
        persist()
        if (screen != Screen.GAME) open(Screen.GAME)
    }

    fun restart() {
        val g = game ?: return
        val seed = if (g.daily != null) g.seed else Random.nextLong()
        newGame(g.level, g.daily, g.layout, seed)
    }

    fun nextLevel() {
        val g = game ?: return
        if (g.daily != null || g.level >= Campaign.LEVEL_COUNT) { tab(Screen.HOME); game = null; return }
        startLevel(g.level + 1)
    }

    fun leaveGame() {
        persist()
        feedback.music(false)
    }

    fun onAppStopped() {
        game?.let { if (it.win == null) game = it.copy(paused = true) }
        persist()
        feedback.music(false)
    }

    private fun persist() {
        val g = game ?: return
        if (g.win != null) return
        val s = SavedGame(g.level, g.daily, g.layout, g.seed, g.state, g.seconds)
        store.saveGame(s)
        saved = s
    }

    // Moves

    fun tap(id: Int) {
        val g = game ?: return
        if (g.paused || g.win != null) return
        val (next, event) = g.state.tap(id)
        when (event) {
            TapEvent.BLOCKED -> { feedback.blocked(); flash("Эта фишка заблокирована") }
            TapEvent.SELECTED, TapEvent.DESELECTED -> feedback.tap()
            TapEvent.MATCHED -> feedback.match()
            TapEvent.IGNORED -> Unit
        }
        game = g.copy(state = next)
        if (event == TapEvent.MATCHED) {
            if (next.won) finish() else persist()
        }
    }

    fun undo() {
        val g = game ?: return
        val u = g.state.undo() ?: return flash("Нечего отменять")
        game = g.copy(state = u)
        persist()
    }

    fun hint() {
        val g = game ?: return
        val useCoins = g.state.hints <= 0
        if (useCoins && progress.coins < HINT_COST) return flash("Подсказки закончились")
        val h = g.state.hint(free = useCoins) ?: return flash("Пар нет — перемешайте")
        if (useCoins) spend(HINT_COST)
        game = g.copy(state = h)
        persist()
    }

    fun shuffle() {
        val g = game ?: return
        val useCoins = g.state.shuffles <= 0
        if (useCoins && progress.coins < SHUFFLE_COST) return flash("Перемешивания закончились")
        val s = g.state.shuffle(Random.nextLong(), free = useCoins) ?: return
        if (useCoins) spend(SHUFFLE_COST)
        game = g.copy(state = s)
        persist()
    }

    fun setPaused(paused: Boolean) {
        val g = game ?: return
        if (g.win == null) game = g.copy(paused = paused)
    }

    private fun spend(coins: Int) {
        progress = progress.copy(coins = progress.coins - coins).also(store::saveProgress)
    }

    private fun finish() {
        val g = game ?: return
        val stars = Campaign.stars(g.seconds, g.state.tiles.size)
        val p = progress
        val win: WinInfo
        progress = if (g.daily != null) {
            val reward = if (g.daily in p.dailyDone) 0 else DAILY_REWARD
            win = WinInfo(stars, g.seconds, g.state.score, false, reward, daily = true)
            p.copy(coins = p.coins + reward, dailyDone = p.dailyDone + g.daily, won = p.won + 1)
        } else {
            val firstClear = g.level >= p.unlocked
            val reward = 10 * stars + if (firstClear) 20 else 0
            val oldBest = p.best[g.level] ?: 0
            win = WinInfo(stars, g.seconds, g.state.score, g.state.score > oldBest, reward, daily = false)
            p.copy(
                unlocked = maxOf(p.unlocked, (g.level + 1).coerceAtMost(Campaign.LEVEL_COUNT)),
                stars = p.stars + (g.level to maxOf(stars, p.stars[g.level] ?: 0)),
                best = p.best + (g.level to maxOf(oldBest, g.state.score)),
                coins = p.coins + reward,
                won = p.won + 1,
            )
        }
        store.saveProgress(progress)
        store.clearGame()
        saved = null
        game = g.copy(win = win)
        feedback.win()
    }

    override fun onCleared() {
        feedback.release()
    }

    companion object {
        const val HINT_COST = 25
        const val SHUFFLE_COST = 30
        const val DAILY_REWARD = 30
    }
}
