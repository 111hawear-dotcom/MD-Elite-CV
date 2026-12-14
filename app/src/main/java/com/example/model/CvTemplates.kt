package com.example.model

import com.example.model.templates.academicAndEducatorTemplates
import com.example.model.templates.leadershipAndCorporateTemplates
import com.example.model.templates.modernCreativeAndTechTemplates

enum class TemplateCategory {
    ALL,
    EXECUTIVE,
    MODERN_PROFESSIONAL,
    CORPORATE,
    ACADEMIC,
    MINIMALIST,
    CREATIVE,
    GRADUATE,
    TEACHER,
    ENGINEER,
    MEDICAL,
    BUSINESS,
    IT,
    INTERNATIONAL
}

enum class TemplateLayoutStyle {
    SIDEBAR_LEFT,
    SIDEBAR_RIGHT,
    BANNER_EXECUTIVE,
    CLASSIC_ACADEMIC,
    TWO_COLUMN_CLEAN,
    MINIMAL_GRID,
    TIMELINE_MODERN,
    SPLIT_HEADER_DUO,
    LEFT_ACCENT_STRIPE,
    PORTFOLIO_CARD_GRID
}

enum class HeaderAccentStyle {
    GOLD_RULE,
    DOUBLE_BORDER,
    PILL_BADGE,
    SIDE_STRIPE,
    CREST_DIVIDER
}

data class CvTemplate(
    val id: String,
    val nameEn: String,
    val nameKu: String,
    val nameAr: String,
    val subtitleEn: String,
    val subtitleKu: String,
    val subtitleAr: String,
    val category: TemplateCategory,
    val layoutStyle: TemplateLayoutStyle,
    val accentStyle: HeaderAccentStyle = HeaderAccentStyle.GOLD_RULE,
    val isPremium: Boolean,
    val useSerifHeader: Boolean,
    val primaryHex: Long,
    val accentHex: Long,
    val sidebarBgHex: Long,
    val headerTextHex: Long,
    val bodyTextHex: Long = 0xFF1E293B,
    val mutedTextHex: Long = 0xFF64748B,
    val paperBgHex: Long = 0xFFFFFFFF
) {
    fun localizedName(lang: AppLanguage): String = when (lang) {
        AppLanguage.KURDISH -> nameKu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.ARABIC -> nameAr
    }

    fun localizedSubtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.KURDISH -> subtitleKu
        AppLanguage.ENGLISH -> subtitleEn
        AppLanguage.ARABIC -> subtitleAr
    }
}

object CvTemplateLibrary {
    val allTemplates: List<CvTemplate> by lazy {
        leadershipAndCorporateTemplates +
            academicAndEducatorTemplates +
            modernCreativeAndTechTemplates
    }

    fun findById(id: String): CvTemplate =
        allTemplates.firstOrNull { it.id == id } ?: allTemplates.first()
}
