package name.lechners.chessomnia.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class AppLanguageTest {

    @Test
    fun followsTheDeviceByDefault() {
        assertEquals(AppLanguage.AUTO, Settings().language)
        assertEquals(AppLanguage.AUTO, AppLanguage.of(null))
        assertEquals(AppLanguage.AUTO, AppLanguage.of("KLINGON"))
    }

    @Test
    fun everyLanguageSurvivesStorage() {
        AppLanguage.entries.forEach { assertEquals(it, AppLanguage.of(it.name)) }
    }

    /** English lives in plain `values`; everything else needs its own directory, and vice versa. */
    @Test
    fun offersExactlyTheTranslationsThatExist() {
        val res = listOf(File("src/main/res"), File("app/src/main/res")).first { it.isDirectory }
        val translated = res.listFiles()!!
            .filter { File(it, "strings.xml").isFile && it.name.startsWith("values-") }
            .map { it.name.removePrefix("values-") }
        val offered = AppLanguage.entries.mapNotNull { it.tag }
        assertTrue("en" in offered)
        assertEquals((translated + "en").sorted(), offered.sorted())
    }
}
