package name.lechners.chessomnia

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import name.lechners.chessomnia.data.AppLanguage
import name.lechners.chessomnia.data.ChessomniaPrefs
import name.lechners.chessomnia.data.OpponentConfig
import name.lechners.chessomnia.rules.Side
import name.lechners.chessomnia.ui.about.LicensesScreen
import name.lechners.chessomnia.ui.game.GameScreen
import name.lechners.chessomnia.ui.game.GameViewModel
import name.lechners.chessomnia.ui.home.HomeScreen
import name.lechners.chessomnia.ui.settings.SettingsScreen
import name.lechners.chessomnia.ui.theme.ChessomniaTheme
import java.util.Locale

private enum class Screen { HOME, GAME, SETTINGS, LICENSES }

class MainActivity : ComponentActivity() {

    private val app: ChessomniaApp get() = application as ChessomniaApp
    private val gameViewModel: GameViewModel by viewModels { GameViewModel.Factory(app.prefs, app.appInfo) }

    /** The language this instance was created with; a different choice needs a new one. */
    private var appliedLanguage = AppLanguage.AUTO

    /**
     * Puts the chosen language over the device's. Own preference rather than Android's
     * per-app languages, because those only exist from Android 13 and minSdk is 30.
     *
     * Only the locale is set in the override: a full copy of the configuration would also
     * freeze orientation and size, which this activity handles without being recreated.
     * fontScale has to be 0 ("undefined") for the same reason.
     */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        appliedLanguage = ChessomniaPrefs.readLanguage(newBase)
        appliedLanguage.tag?.let { tag ->
            applyOverrideConfiguration(
                Configuration().apply {
                    fontScale = 0f
                    setLocale(Locale.forLanguageTag(tag))
                }
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // targetSdk 36 enforces edge-to-edge; without safeDrawingPadding content
        // slides underneath the status and navigation bars.
        //
        // The app does NOT pin an orientation. From targetSdk 36 Android ignores
        // screenOrientation on displays of 600dp and wider - that is, on tablets, the
        // target device. The layout was built for both orientations anyway: the board
        // square in the middle, the panels along the two edges where somebody sits.
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ChessomniaTheme {
                val settings by app.prefs.settings.collectAsState()
                val gameState by gameViewModel.ui.collectAsState()
                var screen by rememberSaveable { mutableStateOf(Screen.HOME) }

                LaunchedEffect(settings.language) {
                    if (settings.language != appliedLanguage) recreate()
                }

                if (screen == Screen.GAME && settings.keepScreenOn) {
                    DisposableEffect(Unit) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        onDispose { window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
                    }
                }

                // Back leads one step up the screens instead of out of the app.
                // Without this the app has exactly one back behaviour - quit - which is
                // not what anyone expects from a settings or game screen.
                BackHandler(enabled = screen != Screen.HOME) {
                    screen = if (screen == Screen.LICENSES) Screen.SETTINGS else Screen.HOME
                }

                androidx.compose.runtime.CompositionLocalProvider(
                    name.lechners.chessomnia.ui.board.PieceAssets.LocalCatPieces provides settings.catPieces,
                ) {
                Surface(Modifier.fillMaxSize()) {
                    when (screen) {
                        // Switching to the menu does NOT end the game - the ViewModel
                        // holds it, and it is persisted on top of that.
                        Screen.HOME -> HomeScreen(
                            versionName = app.appInfo.versionName,
                            hasResumableGame = gameViewModel.hasResumableGame,
                            moveCount = gameState.moveCount,
                            settings = settings,
                            onResumeGame = { screen = Screen.GAME },
                            onNewGame = { gameViewModel.newGame(null); screen = Screen.GAME },
                            onPlayDevice = { level, humanSide ->
                                // The person at the table sits at the lower edge, so the
                                // board is turned to their colour rather than leaving them
                                // to play upside down.
                                app.prefs.update {
                                    it.copy(
                                        opponentLevel = level,
                                        opponentHumanPlaysWhite = humanSide == Side.WHITE,
                                        boardBottomSide = humanSide,
                                    )
                                }
                                gameViewModel.newGame(
                                    OpponentConfig(level, enginePlays = humanSide.opposite)
                                )
                                screen = Screen.GAME
                            },
                            onSettings = { screen = Screen.SETTINGS },
                            buildBugReport = gameViewModel::buildBugReport,
                            modifier = Modifier.safeDrawingPadding(),
                        )

                        Screen.GAME -> GameScreen(
                            vm = gameViewModel,
                            onExit = {
                                name.lechners.chessomnia.ui.report.ReportAttachments
                                    .rememberGameFrame(this@MainActivity)
                                screen = Screen.HOME
                            },
                            modifier = Modifier.safeDrawingPadding(),
                        )

                        Screen.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onChange = { transform -> app.prefs.update(transform) },
                            buildBugReport = gameViewModel::buildBugReport,
                            onLicenses = { screen = Screen.LICENSES },
                            onBack = { screen = Screen.HOME },
                            modifier = Modifier.safeDrawingPadding(),
                        )

                        Screen.LICENSES -> LicensesScreen(
                            onBack = { screen = Screen.SETTINGS },
                            modifier = Modifier.safeDrawingPadding(),
                        )
                    }
                }
                }
            }
        }
    }
}
