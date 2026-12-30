package name.lechners.chessomnia.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import name.lechners.chessomnia.engine.Level
import name.lechners.chessomnia.rules.Side

/**
 * Settings and the game in progress.
 *
 * SharedPreferences rather than DataStore, on purpose: this is read SYNCHRONOUSLY at
 * startup. The ViewModel can therefore restore the position in its constructor and the
 * very first frame already shows the game. DataStore is flow-based and would force an
 * empty board or a loading state for one frame, without gaining anything at this data
 * volume. `apply()` also writes off-thread, so saving after every move carries no ANR
 * risk.
 */
class ChessomniaPrefs(context: Context) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private val _settings: MutableStateFlow<Settings>
    val settings: StateFlow<Settings> get() = _settings.asStateFlow()

    init {
        migrate()
        _settings = MutableStateFlow(readSettings())
    }

    /**
     * One-off adjustments to settings that are already stored.
     *
     * Needed because a changed default has no effect for anyone who has touched the
     * settings before - for them the old value is already in the preferences.
     */
    private fun migrate() {
        val version = prefs.getInt(KEY_SETTINGS_VERSION, 1)
        if (version < 2) {
            // v2 once converted LOCKED to PORTRAIT. Moot since the orientation is no
            // longer a setting (v3) - the step stays as a placeholder so that the chain
            // and its version numbering remain gap-free.
        }
        if (version < 3) {
            // v3: the "screen orientation" setting is gone. From targetSdk 36 Android
            // ignores screenOrientation on displays of 600dp and wider anyway - that is,
            // on tablets, the target device. Clean up the orphaned key.
            prefs.edit().remove(KEY_ORIENTATION).apply()
        }
        if (version < 4) {
            // v4: "confirm takeback" became "allow takeback". The old value is NOT
            // carried over, because the two mean different things: switching a prompt
            // off is not the same as giving up the feature. Everyone therefore starts
            // with takebacks allowed, which is the old effective behaviour anyway - the
            // former switch was never read by anything.
            prefs.edit().remove(KEY_CONFIRM_TAKEBACK).apply()
        }
        prefs.edit().putInt(KEY_SETTINGS_VERSION, SETTINGS_VERSION).apply()
    }

    fun update(transform: (Settings) -> Settings) {
        val next = transform(_settings.value)
        writeSettings(next)
        _settings.value = next
    }

    // ── Settings ────────────────────────────────────────────────────────────────

    private fun readSettings() = Settings(
        clockEnabled = prefs.getBoolean(KEY_CLOCK_ENABLED, true),
        showHints = prefs.getBoolean(KEY_HINTS, true),
        showCoordinates = prefs.getBoolean(KEY_COORDS, true),
        boardBottomSide = if (prefs.getBoolean(KEY_BOTTOM_IS_WHITE, true)) Side.WHITE else Side.BLACK,
        allowTakeback = prefs.getBoolean(KEY_ALLOW_TAKEBACK, true),
        keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true),
        catPieces = prefs.getBoolean(KEY_CAT_PIECES, false),
        language = AppLanguage.of(prefs.getString(KEY_LANGUAGE, null)),
        // An unknown level falls back to the default rather than throwing: a level that a
        // later version renames must not make the app unable to start.
        opponentLevel = prefs.getString(KEY_OPPONENT_LEVEL, null)
            ?.let { name -> Level.entries.firstOrNull { it.name == name } }
            ?: Level.CASUAL,
        opponentHumanPlaysWhite = prefs.getBoolean(KEY_OPPONENT_HUMAN_WHITE, true),
    )

    private fun writeSettings(s: Settings) {
        prefs.edit()
            .putBoolean(KEY_CLOCK_ENABLED, s.clockEnabled)
            .putBoolean(KEY_HINTS, s.showHints)
            .putBoolean(KEY_COORDS, s.showCoordinates)
            .putBoolean(KEY_BOTTOM_IS_WHITE, s.boardBottomSide == Side.WHITE)
            .putBoolean(KEY_ALLOW_TAKEBACK, s.allowTakeback)
            .putBoolean(KEY_KEEP_SCREEN_ON, s.keepScreenOn)
            .putBoolean(KEY_CAT_PIECES, s.catPieces)
            .putString(KEY_LANGUAGE, s.language.name)
            .putString(KEY_OPPONENT_LEVEL, s.opponentLevel.name)
            .putBoolean(KEY_OPPONENT_HUMAN_WHITE, s.opponentHumanPlaysWhite)
            .apply()
    }

    // ── Game in progress ────────────────────────────────────────────────────────

    fun saveGame(snapshot: GameSnapshot?) {
        val editor = prefs.edit()
        if (snapshot == null) editor.remove(KEY_GAME)
        else editor.putString(KEY_GAME, json.encodeToString(GameSnapshot.serializer(), snapshot))
        editor.apply()
    }

    /** An unreadable save must not block startup - then there is simply no game. */
    fun loadGame(): GameSnapshot? {
        val raw = prefs.getString(KEY_GAME, null) ?: return null
        return runCatching { json.decodeFromString(GameSnapshot.serializer(), raw) }.getOrNull()
    }

    companion object {
        /** For attachBaseContext, which runs before anything else of the app is reachable. */
        fun readLanguage(context: Context): AppLanguage = AppLanguage.of(
            context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY_LANGUAGE, null)
        )

        private const val FILE = "chessomnia"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_CLOCK_ENABLED = "clock_enabled"
        private const val KEY_CAT_PIECES = "cat_pieces"
        private const val KEY_HINTS = "show_hints"
        private const val KEY_COORDS = "show_coordinates"
        private const val KEY_BOTTOM_IS_WHITE = "board_bottom_is_white"
        private const val KEY_ALLOW_TAKEBACK = "allow_takeback"

        /** Only still here for migration v4 (the cleanup). */
        private const val KEY_CONFIRM_TAKEBACK = "confirm_takeback"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
        /** Only still here for migration v3 (the cleanup). */
        private const val KEY_ORIENTATION = "screen_orientation"
        private const val KEY_OPPONENT_LEVEL = "opponent_level"
        private const val KEY_OPPONENT_HUMAN_WHITE = "opponent_human_white"
        private const val KEY_GAME = "current_game"
        private const val KEY_SETTINGS_VERSION = "settings_version"
        private const val SETTINGS_VERSION = 4
    }
}
