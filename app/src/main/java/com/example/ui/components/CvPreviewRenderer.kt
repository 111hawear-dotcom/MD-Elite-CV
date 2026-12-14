package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.i18n.CvDocumentStrings
import com.example.i18n.Localization
import com.example.model.CvProfile
import com.example.model.CvTemplate
import com.example.model.CvTemplateLibrary
import com.example.model.HeaderAccentStyle
import com.example.model.PhotoShape
import com.example.model.TemplateLayoutStyle
import com.example.ui.theme.ArabicKurdishFontFamily
import com.example.ui.theme.BodySansFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverLight
import java.io.File

/**
 * Live interactive A4 CV Preview respecting the CV document's own language (RTL/LTR)
 * and selected template's colors, typography, layout style, accent style, and optional photo.
 */
@Composable
fun CvDocumentPreviewCard(
    profile: CvProfile,
    atsCleanMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val template = CvTemplateLibrary.findById(profile.templateId)
    val labels = Localization.getCvDocumentStrings(profile.cvLanguage)
    val docLayoutDir = if (profile.cvLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val docFontFamily: FontFamily = when {
        profile.cvLanguage.isRtl -> ArabicKurdishFontFamily
        template.useSerifHeader && !atsCleanMode -> DisplaySerifFontFamily
        else -> BodySansFontFamily
    }
    val bodyFont: FontFamily = if (profile.cvLanguage.isRtl) ArabicKurdishFontFamily else BodySansFontFamily

    val primaryColor = if (atsCleanMode) Color(0xFF0F172A) else Color(template.primaryHex)
    val accentColor = if (atsCleanMode) Color(0xFF334155) else Color(template.accentHex)
    val paperBg = if (atsCleanMode) PureWhite else Color(template.paperBgHex)
    val bodyTextColor = Color(template.bodyTextHex)
    val mutedTextColor = Color(template.mutedTextHex)
    val effectiveAccentStyle = if (atsCleanMode) HeaderAccentStyle.GOLD_RULE else template.accentStyle

    CompositionLocalProvider(LocalLayoutDirection provides docLayoutDir) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = paperBg,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
        ) {
            when {
                !atsCleanMode && (
                    template.layoutStyle == TemplateLayoutStyle.SIDEBAR_LEFT ||
                        template.layoutStyle == TemplateLayoutStyle.SIDEBAR_RIGHT
                    ) -> SidebarCvLayout(
                    profile = profile,
                    template = template,
                    labels = labels,
                    headerFont = docFontFamily,
                    bodyFont = bodyFont,
                    primaryColor = primaryColor,
                    accentColor = accentColor,
                    bodyTextColor = bodyTextColor,
                    mutedTextColor = mutedTextColor,
                    accentStyle = effectiveAccentStyle,
                    sidebarOnRight = template.layoutStyle == TemplateLayoutStyle.SIDEBAR_RIGHT
                )

                !atsCleanMode && template.layoutStyle == TemplateLayoutStyle.SPLIT_HEADER_DUO ->
                    SplitHeaderDuoLayout(
                        profile = profile,
                        template = template,
                        labels = labels,
                        headerFont = docFontFamily,
                        bodyFont = bodyFont,
                        primaryColor = primaryColor,
                        accentColor = accentColor,
                        bodyTextColor = bodyTextColor,
                        mutedTextColor = mutedTextColor,
                        accentStyle = effectiveAccentStyle
                    )

                !atsCleanMode && template.layoutStyle == TemplateLayoutStyle.LEFT_ACCENT_STRIPE ->
                    LeftAccentStripeLayout(
                        profile = profile,
                        labels = labels,
                        headerFont = docFontFamily,
                        bodyFont = bodyFont,
                        primaryColor = primaryColor,
                        accentColor = accentColor,
                        bodyTextColor = bodyTextColor,
                        mutedTextColor = mutedTextColor,
                        accentStyle = effectiveAccentStyle
                    )

                else -> StandardOrBannerCvLayout(
                    profile = profile,
                    template = template,
                    labels = labels,
                    headerFont = docFontFamily,
                    bodyFont = bodyFont,
                    primaryColor = primaryColor,
                    accentColor = accentColor,
                    bodyTextColor = bodyTextColor,
                    mutedTextColor = mutedTextColor,
                    accentStyle = effectiveAccentStyle,
                    atsCleanMode = atsCleanMode
                )
            }
        }
    }
}

@Composable
private fun SidebarCvLayout(
    profile: CvProfile,
    template: CvTemplate,
    labels: CvDocumentStrings,
    headerFont: FontFamily,
    bodyFont: FontFamily,
    primaryColor: Color,
    accentColor: Color,
    bodyTextColor: Color,
    mutedTextColor: Color,
    accentStyle: HeaderAccentStyle,
    sidebarOnRight: Boolean
) {
    val sidebarBg = Color(template.sidebarBgHex)
    val sidebarIsDark = (template.sidebarBgHex and 0xFFFFFF) < 0x808080
    val sidebarText = if (sidebarIsDark) PureWhite else primaryColor
    val sidebarMuted = if (sidebarIsDark) SilverLight else mutedTextColor

    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        val sidebarContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .weight(0.36f)
                    .fillMaxHeight()
                    .background(sidebarBg)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CvPhotoBadge(profile = profile, accentColor = accentColor, size = 68.dp)
                Text(
                    text = labels.contactHeading,
                    fontFamily = headerFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = accentColor
                )
                listOf(profile.phone, profile.email, profile.location).filter { it.isNotBlank() }.forEach {
                    Text(it, fontFamily = bodyFont, fontSize = 9.sp, color = sidebarText)
                }

                if (profile.skills.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = labels.skillsHeading,
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accentColor
                    )
                    profile.skills.filter { it.name.isNotBlank() }.forEach { skill ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(skill.name, fontFamily = bodyFont, fontSize = 9.sp, color = sidebarText)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .background(sidebarMuted.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(skill.level / 5f)
                                        .fillMaxHeight()
                                        .background(accentColor, RoundedCornerShape(2.dp))
                                )
                            }
                        }
                    }
                }

                if (profile.languages.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = labels.languagesHeading,
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accentColor
                    )
                    profile.languages.filter { it.language.isNotBlank() }.forEach { l ->
                        Text(
                            text = if (l.proficiency.isNotBlank()) "${l.language} — ${l.proficiency}" else l.language,
                            fontFamily = bodyFont,
                            fontSize = 9.sp,
                            color = sidebarText
                        )
                    }
                }
            }
        }

        val mainContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .weight(0.64f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = profile.fullName.ifBlank { labels.untitledCandidate },
                    fontFamily = headerFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = primaryColor
                )
                if (profile.professionalTitle.isNotBlank()) {
                    Text(
                        text = profile.professionalTitle,
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = accentColor
                    )
                }
                Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(accentColor))

                CvMainBodySections(
                    profile = profile,
                    labels = labels,
                    headerFont = headerFont,
                    bodyFont = bodyFont,
                    primaryColor = primaryColor,
                    accentColor = accentColor,
                    bodyTextColor = bodyTextColor,
                    mutedTextColor = mutedTextColor,
                    accentStyle = accentStyle,
                    layoutStyle = template.layoutStyle,
                    includeSkillsAndLanguages = false
                )
            }
        }

        if (sidebarOnRight) {
            mainContent()
            sidebarContent()
        } else {
            sidebarContent()
            mainContent()
        }
    }
}

@Composable
private fun SplitHeaderDuoLayout(
    profile: CvProfile,
    template: CvTemplate,
    labels: CvDocumentStrings,
    headerFont: FontFamily,
    bodyFont: FontFamily,
    primaryColor: Color,
    accentColor: Color,
    bodyTextColor: Color,
    mutedTextColor: Color,
    accentStyle: HeaderAccentStyle
) {
    val splitBg = Color(template.sidebarBgHex)
    val splitIsDark = (template.sidebarBgHex and 0xFFFFFF) < 0x808080
    val splitText = if (splitIsDark) PureWhite else primaryColor

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Row(
                modifier = Modifier
                    .weight(0.62f)
                    .background(primaryColor)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CvPhotoBadge(profile = profile, accentColor = accentColor, size = 60.dp)
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = profile.fullName.ifBlank { labels.untitledCandidate },
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PureWhite
                    )
                    if (profile.professionalTitle.isNotBlank()) {
                        Text(
                            text = profile.professionalTitle,
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = accentColor
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
                    .background(splitBg)
                    .padding(14.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = labels.contactHeading,
                    fontFamily = headerFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = accentColor
                )
                Spacer(Modifier.height(4.dp))
                listOf(profile.phone, profile.email, profile.location).filter { it.isNotBlank() }.forEach { item ->
                    Text(item, fontFamily = bodyFont, fontSize = 8.8.sp, color = splitText)
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(accentColor))
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CvMainBodySections(
                profile = profile,
                labels = labels,
                headerFont = headerFont,
                bodyFont = bodyFont,
                primaryColor = primaryColor,
                accentColor = accentColor,
                bodyTextColor = bodyTextColor,
                mutedTextColor = mutedTextColor,
                accentStyle = accentStyle,
                layoutStyle = template.layoutStyle,
                includeSkillsAndLanguages = true
            )
        }
    }
}

@Composable
private fun LeftAccentStripeLayout(
    profile: CvProfile,
    labels: CvDocumentStrings,
    headerFont: FontFamily,
    bodyFont: FontFamily,
    primaryColor: Color,
    accentColor: Color,
    bodyTextColor: Color,
    mutedTextColor: Color,
    accentStyle: HeaderAccentStyle
) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(
            modifier = Modifier
                .width(10.dp)
                .fillMaxHeight()
                .background(primaryColor)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .align(Alignment.CenterEnd)
                    .background(accentColor)
            )
        }
        Column(
            modifier = Modifier.weight(1f).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CvPhotoBadge(profile = profile, accentColor = accentColor, size = 62.dp)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = profile.fullName.ifBlank { labels.untitledCandidate },
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = primaryColor
                    )
                    if (profile.professionalTitle.isNotBlank()) {
                        Text(
                            text = profile.professionalTitle,
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = accentColor
                        )
                    }
                    val contact = listOf(profile.phone, profile.email, profile.location)
                        .filter { it.isNotBlank() }
                        .joinToString("  •  ")
                    if (contact.isNotBlank()) {
                        Text(contact, fontFamily = bodyFont, fontSize = 9.5.sp, color = mutedTextColor)
                    }
                }
            }
            Box(modifier = Modifier.fillMaxWidth().height(1.5.dp).background(accentColor.copy(alpha = 0.7f)))
            CvMainBodySections(
                profile = profile,
                labels = labels,
                headerFont = headerFont,
                bodyFont = bodyFont,
                primaryColor = primaryColor,
                accentColor = accentColor,
                bodyTextColor = bodyTextColor,
                mutedTextColor = mutedTextColor,
                accentStyle = accentStyle,
                layoutStyle = TemplateLayoutStyle.LEFT_ACCENT_STRIPE,
                includeSkillsAndLanguages = true
            )
        }
    }
}

@Composable
private fun StandardOrBannerCvLayout(
    profile: CvProfile,
    template: CvTemplate,
    labels: CvDocumentStrings,
    headerFont: FontFamily,
    bodyFont: FontFamily,
    primaryColor: Color,
    accentColor: Color,
    bodyTextColor: Color,
    mutedTextColor: Color,
    accentStyle: HeaderAccentStyle,
    atsCleanMode: Boolean
) {
    val hasBanner = !atsCleanMode && template.layoutStyle == TemplateLayoutStyle.BANNER_EXECUTIVE
    val isClassicCentered = !atsCleanMode && template.layoutStyle == TemplateLayoutStyle.CLASSIC_ACADEMIC

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (hasBanner) primaryColor else Color.Transparent)
                .padding(18.dp),
            horizontalAlignment = if (isClassicCentered) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isClassicCentered) {
                if (!atsCleanMode) {
                    CvPhotoBadge(profile = profile, accentColor = accentColor, size = 62.dp)
                }
                Text(
                    text = profile.fullName.ifBlank { labels.untitledCandidate },
                    fontFamily = headerFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = primaryColor,
                    textAlign = TextAlign.Center
                )
                if (profile.professionalTitle.isNotBlank()) {
                    Text(
                        text = profile.professionalTitle,
                        fontFamily = bodyFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )
                }
                val contact = listOf(profile.phone, profile.email, profile.location)
                    .filter { it.isNotBlank() }
                    .joinToString("  •  ")
                if (contact.isNotBlank()) {
                    Text(
                        text = contact,
                        fontFamily = bodyFont,
                        fontSize = 9.5.sp,
                        color = mutedTextColor,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!atsCleanMode) {
                        CvPhotoBadge(profile = profile, accentColor = accentColor, size = 64.dp)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = profile.fullName.ifBlank { labels.untitledCandidate },
                            fontFamily = headerFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = if (hasBanner) PureWhite else primaryColor
                        )
                        if (profile.professionalTitle.isNotBlank()) {
                            Text(
                                text = profile.professionalTitle,
                                fontFamily = bodyFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (hasBanner) GoldBright else accentColor
                            )
                        }
                        val contact = listOf(profile.phone, profile.email, profile.location)
                            .filter { it.isNotBlank() }
                            .joinToString("  •  ")
                        if (contact.isNotBlank()) {
                            Text(
                                text = contact,
                                fontFamily = bodyFont,
                                fontSize = 9.5.sp,
                                color = if (hasBanner) SilverLight else mutedTextColor
                            )
                        }
                    }
                }
            }
        }

        if (accentStyle == HeaderAccentStyle.DOUBLE_BORDER || isClassicCentered) {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(primaryColor))
            Spacer(Modifier.height(2.dp))
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(accentColor))
        } else {
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(accentColor))
        }

        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CvMainBodySections(
                profile = profile,
                labels = labels,
                headerFont = headerFont,
                bodyFont = bodyFont,
                primaryColor = primaryColor,
                accentColor = accentColor,
                bodyTextColor = bodyTextColor,
                mutedTextColor = mutedTextColor,
                accentStyle = accentStyle,
                layoutStyle = if (atsCleanMode) TemplateLayoutStyle.MINIMAL_GRID else template.layoutStyle,
                includeSkillsAndLanguages = true
            )
        }
    }
}

@Composable
private fun CvMainBodySections(
    profile: CvProfile,
    labels: CvDocumentStrings,
    headerFont: FontFamily,
    bodyFont: FontFamily,
    primaryColor: Color,
    accentColor: Color,
    bodyTextColor: Color,
    mutedTextColor: Color,
    accentStyle: HeaderAccentStyle,
    layoutStyle: TemplateLayoutStyle,
    includeSkillsAndLanguages: Boolean
) {
    val isTimeline = layoutStyle == TemplateLayoutStyle.TIMELINE_MODERN
    val isCardGrid = layoutStyle == TemplateLayoutStyle.PORTFOLIO_CARD_GRID

    if (profile.summary.isNotBlank()) {
        CvSectionBlock(labels.profileHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            Text(profile.summary, fontFamily = bodyFont, fontSize = 10.5.sp, lineHeight = 15.sp, color = bodyTextColor)
        }
    }
    if (profile.experience.isNotEmpty()) {
        CvSectionBlock(labels.experienceHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.experience.forEach { exp ->
                val periodStr = if (exp.isCurrent) "${exp.period} (${labels.presentLabel})".trim() else exp.period
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isTimeline) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 4.dp)) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(accentColor))
                            Box(Modifier.width(1.5.dp).height(26.dp).background(accentColor.copy(alpha = 0.45f)))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = listOf(exp.jobTitle, exp.company).filter { it.isNotBlank() }.joinToString(" — "),
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = primaryColor
                        )
                        val meta = listOf(exp.location, periodStr).filter { it.isNotBlank() }.joinToString("  •  ")
                        if (meta.isNotBlank()) {
                            Text(meta, fontFamily = bodyFont, fontSize = 9.5.sp, color = mutedTextColor)
                        }
                        if (exp.description.isNotBlank()) {
                            Text(exp.description, fontFamily = bodyFont, fontSize = 10.sp, lineHeight = 14.sp, color = bodyTextColor)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
    }
    if (profile.education.isNotEmpty()) {
        CvSectionBlock(labels.educationHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.education.forEach { edu ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isTimeline) {
                        Box(Modifier.padding(top = 4.dp).size(7.dp).clip(CircleShape).background(primaryColor))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = listOf(edu.degree, edu.fieldOfStudy).filter { it.isNotBlank() }.joinToString(" — "),
                            fontFamily = bodyFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = primaryColor
                        )
                        val inst = listOf(edu.institution, edu.period).filter { it.isNotBlank() }.joinToString(" • ")
                        if (inst.isNotBlank()) {
                            Text(inst, fontFamily = bodyFont, fontSize = 9.5.sp, color = mutedTextColor)
                        }
                        if (edu.details.isNotBlank()) {
                            Text(edu.details, fontFamily = bodyFont, fontSize = 9.5.sp, color = bodyTextColor)
                        }
                    }
                }
            }
        }
    }
    if (includeSkillsAndLanguages && profile.skills.isNotEmpty()) {
        CvSectionBlock(labels.skillsHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            Text(
                text = profile.skills.filter { it.name.isNotBlank() }.joinToString("   •   ") { it.name },
                fontFamily = bodyFont,
                fontSize = 10.sp,
                color = bodyTextColor
            )
        }
    }
    if (includeSkillsAndLanguages && profile.languages.isNotEmpty()) {
        CvSectionBlock(labels.languagesHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            Text(
                text = profile.languages.filter { it.language.isNotBlank() }
                    .joinToString("   •   ") { if (it.proficiency.isNotBlank()) "${it.language} (${it.proficiency})" else it.language },
                fontFamily = bodyFont,
                fontSize = 10.sp,
                color = bodyTextColor
            )
        }
    }
    if (profile.certificates.isNotEmpty()) {
        CvSectionBlock(labels.certificatesHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.certificates.forEach { c ->
                Text(
                    "• ${listOf(c.title, c.issuer, c.year).filter { it.isNotBlank() }.joinToString(" — ")}",
                    fontFamily = bodyFont, fontSize = 10.sp, color = bodyTextColor
                )
            }
        }
    }
    if (profile.projects.isNotEmpty()) {
        CvSectionBlock(labels.projectsHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.projects.forEach { p ->
                Text(
                    listOf(p.title, p.roleOrTech).filter { it.isNotBlank() }.joinToString(" — "),
                    fontFamily = bodyFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = primaryColor
                )
                if (p.description.isNotBlank()) {
                    Text(p.description, fontFamily = bodyFont, fontSize = 9.5.sp, color = bodyTextColor)
                }
            }
        }
    }
    if (profile.achievements.isNotEmpty()) {
        CvSectionBlock(labels.achievementsHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.achievements.forEach { a ->
                Text(
                    "• ${listOf(a.title, a.description).filter { it.isNotBlank() }.joinToString(": ")}",
                    fontFamily = bodyFont, fontSize = 10.sp, color = bodyTextColor
                )
            }
        }
    }
    if (profile.volunteer.isNotEmpty()) {
        CvSectionBlock(labels.volunteerHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.volunteer.forEach { v ->
                Text(
                    listOf(v.role, v.organization, v.period).filter { it.isNotBlank() }.joinToString(" — "),
                    fontFamily = bodyFont, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = primaryColor
                )
                if (v.description.isNotBlank()) {
                    Text(v.description, fontFamily = bodyFont, fontSize = 9.5.sp, color = bodyTextColor)
                }
            }
        }
    }
    if (profile.references.isNotEmpty()) {
        CvSectionBlock(labels.referencesHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            profile.references.forEach { r ->
                Text(
                    "• ${listOf(r.name, r.titleAndOrg, r.contact).filter { it.isNotBlank() }.joinToString(" • ")}",
                    fontFamily = bodyFont, fontSize = 10.sp, color = bodyTextColor
                )
            }
        }
    }
    if (profile.additionalInfo.isNotBlank()) {
        CvSectionBlock(labels.additionalInfoHeading, headerFont, primaryColor, accentColor, accentStyle, isCardGrid) {
            Text(profile.additionalInfo, fontFamily = bodyFont, fontSize = 10.sp, color = bodyTextColor)
        }
    }
}

@Composable
private fun CvSectionBlock(
    title: String,
    headerFont: FontFamily,
    primaryColor: Color,
    accentColor: Color,
    accentStyle: HeaderAccentStyle,
    cardFramed: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    val containerModifier = if (cardFramed) {
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(accentColor.copy(alpha = 0.06f))
            .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
            .padding(10.dp)
    } else {
        Modifier.fillMaxWidth()
    }

    Column(modifier = containerModifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        when (accentStyle) {
            HeaderAccentStyle.PILL_BADGE -> {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = primaryColor.copy(alpha = 0.1f),
                    border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = title,
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = primaryColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
            HeaderAccentStyle.SIDE_STRIPE -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.width(3.dp).height(14.dp).background(accentColor))
                    Text(
                        text = title,
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = primaryColor
                    )
                }
            }
            HeaderAccentStyle.DOUBLE_BORDER -> {
                Text(
                    text = title,
                    fontFamily = headerFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = primaryColor
                )
                Box(Modifier.fillMaxWidth().height(1.2.dp).background(primaryColor))
                Box(Modifier.fillMaxWidth().height(0.6.dp).background(accentColor))
            }
            HeaderAccentStyle.CREST_DIVIDER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = headerFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = primaryColor
                    )
                    Box(Modifier.weight(1f).height(1.dp).background(accentColor.copy(alpha = 0.65f)))
                    Box(Modifier.size(5.dp).clip(CircleShape).background(accentColor))
                }
            }
            HeaderAccentStyle.GOLD_RULE -> {
                Text(
                    text = title,
                    fontFamily = headerFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = primaryColor
                )
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(accentColor.copy(alpha = 0.7f)))
            }
        }
        content()
    }
}

@Composable
private fun CvPhotoBadge(
    profile: CvProfile,
    accentColor: Color,
    size: Dp
) {
    if (!profile.showPhoto || profile.photoPath.isNullOrBlank()) return
    val file = File(profile.photoPath)
    if (!file.exists()) return
    val shape = when (profile.photoShape) {
        PhotoShape.CIRCLE -> CircleShape
        PhotoShape.ROUNDED -> RoundedCornerShape(12.dp)
        PhotoShape.CLASSIC_SQUARE -> RoundedCornerShape(4.dp)
    }
    AsyncImage(
        model = file,
        contentDescription = profile.fullName,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(2.dp, accentColor, shape)
    )
}
