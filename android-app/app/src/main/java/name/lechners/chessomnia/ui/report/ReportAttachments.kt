package name.lechners.chessomnia.ui.report

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Screenshots for the bug report, and the ZIP they travel in.
 *
 * The report is filed from the menu or the settings, where the window shows the menu,
 * not the board. So the game screen is also captured at the moment the player leaves it
 * ([rememberGameFrame]) and rides along as `last_game_screen.png`. Nothing leaves the
 * device by itself; the ZIP goes to the share sheet like the plain-text report did.
 */
object ReportAttachments {

    private const val ZIP_NAME = "chessomnia-report.zip"

    private var lastGameFrame: ByteArray? = null

    fun activityOf(context: Context): Activity? {
        var c = context
        while (c is ContextWrapper && c !is Activity) c = c.baseContext
        return c as? Activity
    }

    /** Call on the main thread just before leaving the game screen. */
    fun rememberGameFrame(context: Context) {
        lastGameFrame = runCatching { windowPng(context) }.getOrNull() ?: lastGameFrame
    }

    /** Must run on the main thread; the dialog is a window of its own and is not in it. */
    private fun windowPng(context: Context): ByteArray? {
        val view = activityOf(context)?.window?.decorView ?: return null
        if (view.width <= 0 || view.height <= 0) return null
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        return ByteArrayOutputStream().also {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            bitmap.recycle()
        }.toByteArray()
    }

    /** Writes `report.txt`, `screenshot.png` and `last_game_screen.png` into a cache ZIP. */
    fun zipUri(context: Context, reportText: String): android.net.Uri {
        val current = runCatching { windowPng(context) }.getOrNull()
        val out = File(context.cacheDir, ZIP_NAME)
        ZipOutputStream(out.outputStream().buffered()).use { zip ->
            zip.putNextEntry(ZipEntry("report.txt"))
            zip.write(reportText.toByteArray())
            zip.closeEntry()
            if (current != null) {
                zip.putNextEntry(ZipEntry("screenshot.png"))
                zip.write(current)
                zip.closeEntry()
            }
            lastGameFrame?.let {
                zip.putNextEntry(ZipEntry("last_game_screen.png"))
                zip.write(it)
                zip.closeEntry()
            }
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", out)
    }
}
