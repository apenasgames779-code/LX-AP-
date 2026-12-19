package com.example.i18n

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val bcp47Tag: String,
    val flagEmoji: String,
    val nativeName: String,
    val englishName: String,
    val portugueseName: String,
    val usesSystemFontFallback: Boolean = false
) {
    PT_BR("pt-BR", "pt-BR", "🇧🇷", "Português (Brasil)", "Portuguese (Brazil)", "Português (Brasil)", false),
    EN("en", "en", "🇺🇸", "English", "English", "Inglês", false),
    ES("es", "es", "🇪🇸", "Español", "Spanish", "Espanhol", false),
    FR("fr", "fr", "🇫🇷", "Français", "French", "Francês", false),
    DE("de", "de", "🇩🇪", "Deutsch", "German", "Alemão", false),
    JA("ja", "ja", "🇯🇵", "日本語", "Japanese", "Japonês", true),
    KO("ko", "ko", "🇰🇷", "한국어", "Korean", "Coreano", true),
    IT("it", "it", "🇮🇹", "Italiano", "Italian", "Italiano", false),
    RU("ru", "ru", "🇷🇺", "Русский", "Russian", "Russo", true),
    ZH_CN("zh-CN", "zh-CN", "🇨🇳", "简体中文", "Chinese (Simplified)", "Chinês simplificado", true);

    val javaLocale: Locale
        get() = when (this) {
            PT_BR -> Locale("pt", "BR")
            ZH_CN -> Locale.SIMPLIFIED_CHINESE
            else -> Locale(code)
        }

    fun matchesSearch(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return nativeName.lowercase().contains(q) ||
            englishName.lowercase().contains(q) ||
            portugueseName.lowercase().contains(q) ||
            code.lowercase().contains(q)
    }

    companion object {
        fun fromCode(code: String?): AppLanguage {
            if (code.isNullOrBlank()) return PT_BR
            val normalized = code.replace("_", "-").lowercase()
            return entries.firstOrNull { it.code.lowercase() == normalized }
                ?: entries.firstOrNull { normalized.startsWith(it.code.substringBefore("-").lowercase()) }
                ?: EN
        }

        fun detectSystemLanguage(systemLocale: Locale = Locale.getDefault()): AppLanguage {
            val lang = systemLocale.language.lowercase()
            val country = systemLocale.country.lowercase()
            return when {
                lang == "pt" -> PT_BR
                lang == "zh" -> ZH_CN
                lang == "ja" -> JA
                lang == "ko" -> KO
                lang == "es" -> ES
                lang == "fr" -> FR
                lang == "de" -> DE
                lang == "it" -> IT
                lang == "ru" -> RU
                lang == "en" -> EN
                country == "br" -> PT_BR
                else -> EN
            }
        }

        fun flagForSourceCode(sourceCode: String): String = when (sourceCode.lowercase()) {
            "pt-br", "pt" -> "🇧🇷"
            "en", "en-us", "en-gb" -> "🇺🇸"
            "es" -> "🇪🇸"
            "fr" -> "🇫🇷"
            "de" -> "🇩🇪"
            "ja" -> "🇯🇵"
            "ko" -> "🇰🇷"
            "it" -> "🇮🇹"
            "ru" -> "🇷🇺"
            "zh", "zh-cn" -> "🇨🇳"
            else -> "🌍"
        }

        fun shortLabelForSourceCode(sourceCode: String): String = when (sourceCode.lowercase()) {
            "pt-br" -> "PT-BR"
            "pt" -> "PT"
            "en", "en-us", "en-gb" -> "EN"
            "es" -> "ES"
            "fr" -> "FR"
            "de" -> "DE"
            "ja" -> "JA"
            "ko" -> "KO"
            "it" -> "IT"
            "ru" -> "RU"
            "zh", "zh-cn" -> "ZH"
            else -> sourceCode.uppercase()
        }

        fun isSameLanguageFamily(sourceCode: String, target: AppLanguage): Boolean {
            val src = sourceCode.substringBefore("-").lowercase()
            val tgt = target.code.substringBefore("-").lowercase()
            return src == tgt
        }
    }
}
