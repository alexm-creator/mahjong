package com.mahjongclassic.app.data

import android.content.Context
import com.mahjongclassic.engine.GameState
import com.mahjongclassic.engine.Layout
import com.mahjongclassic.engine.Layouts
import com.mahjongclassic.engine.Rules
import org.json.JSONArray
import org.json.JSONObject

data class Settings(
    val sound: Boolean = true,
    val music: Boolean = false,
    val vibration: Boolean = true,
    val dimBlocked: Boolean = true,
    val showTimer: Boolean = true,
    val felt: String = "jade",
    val largeTiles: Boolean = false,
)

data class Progress(
    val unlocked: Int = 1,
    val stars: Map<Int, Int> = emptyMap(),
    val best: Map<Int, Int> = emptyMap(),
    val coins: Int = 0,
    /** Dates (yyyy-MM-dd) when the daily challenge was cleared. */
    val dailyDone: Set<String> = emptySet(),
    val played: Int = 0,
    val won: Int = 0,
) {
    val totalStars: Int get() = stars.values.sum()
}

/** The game in progress, saved so «Продолжить» can bring it back. */
data class SavedGame(
    val level: Int,
    val daily: String?,
    val layout: Layout,
    val seed: Long,
    val state: GameState,
    val seconds: Int,
)

/** Keeps settings, progress and the current game in SharedPreferences. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("mahjong", Context.MODE_PRIVATE)

    fun loadSettings(): Settings {
        val j = json("settings") ?: return Settings()
        val d = Settings()
        return Settings(
            sound = j.optBoolean("sound", d.sound),
            music = j.optBoolean("music", d.music),
            vibration = j.optBoolean("vibration", d.vibration),
            dimBlocked = j.optBoolean("dimBlocked", d.dimBlocked),
            showTimer = j.optBoolean("showTimer", d.showTimer),
            felt = j.optString("felt", d.felt),
            largeTiles = j.optBoolean("largeTiles", d.largeTiles),
        )
    }

    fun saveSettings(s: Settings) = put(
        "settings",
        JSONObject()
            .put("sound", s.sound).put("music", s.music).put("vibration", s.vibration)
            .put("dimBlocked", s.dimBlocked).put("showTimer", s.showTimer)
            .put("felt", s.felt).put("largeTiles", s.largeTiles),
    )

    fun loadProgress(): Progress {
        val j = json("progress") ?: return Progress()
        return Progress(
            unlocked = j.optInt("unlocked", 1),
            stars = intMap(j.optJSONObject("stars")),
            best = intMap(j.optJSONObject("best")),
            coins = j.optInt("coins", 0),
            dailyDone = j.optJSONArray("dailyDone")?.let { a -> (0 until a.length()).mapTo(HashSet()) { a.getString(it) } } ?: emptySet(),
            played = j.optInt("played", 0),
            won = j.optInt("won", 0),
        )
    }

    fun saveProgress(p: Progress) = put(
        "progress",
        JSONObject()
            .put("unlocked", p.unlocked)
            .put("stars", JSONObject(p.stars.mapKeys { it.key.toString() }))
            .put("best", JSONObject(p.best.mapKeys { it.key.toString() }))
            .put("coins", p.coins)
            .put("dailyDone", JSONArray(p.dailyDone.toList()))
            .put("played", p.played).put("won", p.won),
    )

    fun loadGame(): SavedGame? = runCatching {
        val j = json("game") ?: return null
        val layout = Layouts.byId(j.getString("layout"))
        val seed = j.getLong("seed")
        val base = Rules.newDeal(layout, seed)
        val faces = j.getJSONArray("faces")
        val gone = j.getJSONArray("gone")
        val tiles = base.mapIndexed { i, t -> t.copy(face = faces.getString(i), gone = gone.getBoolean(i)) }
        val hist = j.getJSONArray("history")
        val history = (0 until hist.length()).map { hist.getJSONArray(it).let { p -> p.getInt(0) to p.getInt(1) } }
        SavedGame(
            level = j.getInt("level"),
            daily = j.optString("daily").ifEmpty { null },
            layout = layout,
            seed = seed,
            state = GameState(tiles, history = history, score = j.getInt("score"), hints = j.getInt("hints"), shuffles = j.getInt("shuffles")),
            seconds = j.getInt("seconds"),
        )
    }.getOrNull()

    fun saveGame(g: SavedGame) = put(
        "game",
        JSONObject()
            .put("level", g.level).put("daily", g.daily ?: "")
            .put("layout", g.layout.id).put("seed", g.seed)
            .put("faces", JSONArray(g.state.tiles.map { it.face }))
            .put("gone", JSONArray(g.state.tiles.map { it.gone }))
            .put("history", JSONArray(g.state.history.map { JSONArray(listOf(it.first, it.second)) }))
            .put("score", g.state.score).put("hints", g.state.hints).put("shuffles", g.state.shuffles)
            .put("seconds", g.seconds),
    )

    fun clearGame() = prefs.edit().remove("game").apply()

    fun resetProgress() = prefs.edit().remove("progress").remove("game").apply()

    private fun json(key: String): JSONObject? = prefs.getString(key, null)?.let { runCatching { JSONObject(it) }.getOrNull() }

    private fun put(key: String, value: JSONObject) = prefs.edit().putString(key, value.toString()).apply()

    private fun intMap(o: JSONObject?): Map<Int, Int> =
        o?.keys()?.asSequence()?.associate { it.toInt() to o.getInt(it) } ?: emptyMap()
}
