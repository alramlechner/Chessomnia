package name.lechners.chessomnia.data

/**
 * The language of the app's own texts. [AUTO] follows the device, as the app always did.
 *
 * @param tag BCP 47 tag, null for "whatever the device says"
 * @param label the language's own name, deliberately not translated: whoever ended up in
 *   the wrong language has to be able to recognise the way back
 */
enum class AppLanguage(val tag: String?, val label: String?) {
    AUTO(null, null),
    ENGLISH("en", "English"),
    GERMAN("de", "Deutsch"),
    SPANISH("es", "Español"),
    ;

    companion object {
        /** An unknown or missing name falls back to [AUTO]. */
        fun of(name: String?): AppLanguage = entries.firstOrNull { it.name == name } ?: AUTO
    }
}
