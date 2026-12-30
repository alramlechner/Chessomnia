package name.lechners.chessomnia.ui.settings

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import name.lechners.chessomnia.rules.Piece
import name.lechners.chessomnia.rules.PieceType
import name.lechners.chessomnia.rules.Side
import name.lechners.chessomnia.ui.board.PieceAssets
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import name.lechners.chessomnia.R
import name.lechners.chessomnia.data.AppLanguage
import name.lechners.chessomnia.data.Settings
import name.lechners.chessomnia.ui.report.BugReportButton

@Composable
fun SettingsScreen(
    settings: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    buildBugReport: (String) -> String,
    onLicenses: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.settings_back)) }
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        Spacer(Modifier.height(20.dp))

        Section(R.string.settings_language) {
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppLanguage.entries.forEach { language ->
                    FilterChip(
                        selected = language == settings.language,
                        onClick = { onChange { it.copy(language = language) } },
                        label = {
                            Text(language.label ?: stringResource(R.string.settings_language_auto), maxLines = 1)
                        },
                    )
                }
            }
        }

        Section(R.string.settings_section_clock) {
            SwitchRow(
                R.string.settings_clock_title,
                R.string.settings_clock_desc,
                settings.clockEnabled,
            ) { on -> onChange { it.copy(clockEnabled = on) } }
        }

        Section(R.string.settings_section_hints) {
            SwitchRow(
                R.string.settings_hints_title,
                R.string.settings_hints_desc,
                settings.showHints,
            ) { on -> onChange { it.copy(showHints = on) } }

            SwitchRow(
                R.string.settings_coords_title,
                R.string.settings_coords_desc,
                settings.showCoordinates,
            ) { on -> onChange { it.copy(showCoordinates = on) } }

            SwitchRow(
                R.string.settings_allow_takeback_title,
                R.string.settings_allow_takeback_desc,
                settings.allowTakeback,
            ) { on -> onChange { it.copy(allowTakeback = on) } }
        }

        Section(R.string.settings_section_pieces) {
            SwitchRow(
                R.string.settings_cat_pieces_title,
                R.string.settings_cat_pieces_desc,
                settings.catPieces,
            ) { on -> onChange { it.copy(catPieces = on) } }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                for (type in listOf(
                    PieceType.KING, PieceType.QUEEN, PieceType.ROOK,
                    PieceType.BISHOP, PieceType.KNIGHT, PieceType.PAWN,
                )) {
                    Image(
                        painter = painterResource(
                            PieceAssets.drawableOf(Piece.of(Side.WHITE, type), settings.catPieces),
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                    )
                }
            }
        }

        Section(R.string.settings_section_screen) {
            SwitchRow(
                R.string.settings_keep_screen_on_title,
                R.string.settings_keep_screen_on_desc,
                settings.keepScreenOn,
            ) { on -> onChange { it.copy(keepScreenOn = on) } }
        }

        Section(R.string.settings_section_bugreport) {
            Text(
                stringResource(R.string.settings_bugreport_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            BugReportButton(buildReport = buildBugReport)
        }

        Section(R.string.settings_section_about) {
            Text(
                stringResource(R.string.settings_about_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                stringResource(R.string.settings_about_credits),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onLicenses, contentPadding = PaddingValues(0.dp)) {
                Text(stringResource(R.string.settings_about_licenses))
            }
            SourceCodeButton()
        }

        Spacer(Modifier.height(24.dp))
    }
}

/**
 * Opens the project page in whatever browser the device has.
 *
 * The app itself still holds no INTERNET permission and makes no request of its
 * own — handing a URL to another app is the browser's business, not ours. That
 * is also why this needs no `<queries>` entry: apps handling a web intent are
 * visible by default under Android 11's package visibility rules.
 *
 * A device genuinely without any browser is rare but possible (a locked-down
 * tablet), so the missing-handler case is caught rather than left to crash.
 */
@Composable
private fun SourceCodeButton() {
    val context = LocalContext.current
    val url = stringResource(R.string.url_source)
    val noBrowser = stringResource(R.string.settings_about_no_browser)

    TextButton(
        onClick = {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, noBrowser, Toast.LENGTH_SHORT).show()
            }
        },
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(stringResource(R.string.settings_about_source))
    }
}

@Composable
private fun Section(@StringRes title: Int, content: @Composable ColumnScope.() -> Unit) {
    Text(
        stringResource(title),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 18.dp, bottom = 8.dp),
    )
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun SwitchRow(
    @StringRes title: Int,
    @StringRes subtitle: Int,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
            Text(
                stringResource(subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked && enabled, onCheckedChange = onChange, enabled = enabled)
    }
}
