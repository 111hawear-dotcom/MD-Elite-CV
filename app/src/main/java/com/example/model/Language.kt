package com.example.model

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val shortBadge: String,
    val isRtl: Boolean
) {
    KURDISH("ku", "کوردی (سۆرانی)", "کوردی", true),
    ENGLISH("en", "English", "EN", false),
    ARABIC("ar", "العربية", "عربي", true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}
