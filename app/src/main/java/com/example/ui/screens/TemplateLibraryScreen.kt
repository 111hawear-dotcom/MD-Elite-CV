package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TemplateConfigEntity
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CvTemplate
import com.example.model.CvTemplateLibrary
import com.example.model.TemplateCategory
import com.example.model.TemplateLayoutStyle
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.PureWhite

@Composable
fun TemplateLibraryScreen(
    strings: AppStrings,
    uiLanguage: AppLanguage,
    selectedTemplateId: String,
    isPremiumUser: Boolean,
    monetizationEnabled: Boolean,
    templateConfigs: Map<String, TemplateConfigEntity>,
    onSelectTemplate: (String) -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(TemplateCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val visibleTemplates = remember(selectedCategory, searchQuery, templateConfigs, uiLanguage) {
        CvTemplateLibrary.allTemplates.filter { tmpl ->
            val cfg = templateConfigs[tmpl.id]
            val enabled = cfg?.isEnabled ?: true
            val catMatch = selectedCategory == TemplateCategory.ALL || tmpl.category == selectedCategory
            val qMatch = searchQuery.isBlank() ||
                tmpl.localizedName(uiLanguage).contains(searchQuery, ignoreCase = true) ||
                tmpl.localizedSubtitle(uiLanguage).contains(searchQuery, ignoreCase = true) ||
                tmpl.nameEn.contains(searchQuery, ignoreCase = true)
            enabled && catMatch && qMatch
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.chooseTemplates, style = MaterialTheme.typography.headlineMedium)
                    if (monetizationEnabled && !isPremiumUser) {
                        Surface(
                            onClick = onUpgradeClick,
                            shape = RoundedCornerShape(50),
                            color = GoldPrimary
                        ) {
                            Text(
                                text = strings.unlockWithPremium,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyMidnight,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchTemplatesHint) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TemplateCategory.entries) { category ->
                        val active = category == selectedCategory
                        FilterChip(
                            selected = active,
                            onClick = { selectedCategory = category },
                            label = { Text(strings.categoryName(category)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = NavyMidnight
                            )
                        )
                    }
                }
            }

            items(visibleTemplates.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { template ->
                        val cfg = templateConfigs[template.id]
                        val effectivePremium = monetizationEnabled && (cfg?.isPremium ?: template.isPremium)
                        val isLocked = effectivePremium && !isPremiumUser
                        TemplatePreviewCard(
                            template = template,
                            strings = strings,
                            uiLanguage = uiLanguage,
                            isSelected = template.id == selectedTemplateId,
                            isPremiumTier = effectivePremium,
                            isLocked = isLocked,
                            onClick = { onSelectTemplate(template.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun TemplatePreviewCard(
    template: CvTemplate,
    strings: AppStrings,
    uiLanguage: AppLanguage,
    isSelected: Boolean,
    isPremiumTier: Boolean,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuxuryCard(
        modifier = modifier.testTag("template_card_${template.id}"),
        borderColor = if (isSelected) GoldBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Miniature A4 architectural mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(template.paperBgHex))
            ) {
                TemplateMiniatureArt(template)

                // Tier badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isPremiumTier) GoldPrimary else Color(0xFF10B981),
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (isLocked) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = NavyMidnight, modifier = Modifier.size(11.dp))
                        }
                        Text(
                            text = if (isPremiumTier) strings.premiumBadge else strings.freeBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isPremiumTier) NavyMidnight else PureWhite
                        )
                    }
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp).size(22.dp)
                    )
                }
            }

            Text(
                text = template.localizedName(uiLanguage),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = template.localizedSubtitle(uiLanguage),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isLocked) MaterialTheme.colorScheme.surface else GoldPrimary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isLocked) strings.upgradeToPremium else strings.useThisTemplate,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = GoldBright,
                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun TemplateMiniatureArt(template: CvTemplate) {
    val primary = Color(template.primaryHex)
    val accent = Color(template.accentHex)
    val sidebar = Color(template.sidebarBgHex)
    val mutedLine = Color(0xFFCBD5E1)

    when (template.layoutStyle) {
        TemplateLayoutStyle.SIDEBAR_LEFT -> Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(0.35f).fillMaxHeight().background(sidebar).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(accent))
                repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(PureWhite.copy(alpha = 0.35f))) }
            }
            Column(Modifier.weight(0.65f).fillMaxHeight().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth(0.75f).height(8.dp).background(primary))
                Box(Modifier.fillMaxWidth(0.5f).height(4.dp).background(accent))
                Spacer(Modifier.height(4.dp))
                repeat(5) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
            }
        }
        TemplateLayoutStyle.SIDEBAR_RIGHT -> Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(0.65f).fillMaxHeight().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth(0.75f).height(8.dp).background(primary))
                Box(Modifier.fillMaxWidth(0.5f).height(4.dp).background(accent))
                Spacer(Modifier.height(4.dp))
                repeat(5) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
            }
            Column(Modifier.weight(0.35f).fillMaxHeight().background(sidebar).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(accent))
                repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(PureWhite.copy(alpha = 0.35f))) }
            }
        }
        TemplateLayoutStyle.BANNER_EXECUTIVE -> Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(42.dp).background(primary).padding(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(22.dp).clip(CircleShape).background(accent))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.width(70.dp).height(6.dp).background(PureWhite))
                        Box(Modifier.width(48.dp).height(4.dp).background(accent))
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(accent))
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.width(44.dp).height(4.dp).background(primary))
                repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
            }
        }
        TemplateLayoutStyle.SPLIT_HEADER_DUO -> Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(42.dp)) {
                Row(
                    Modifier.weight(0.6f).fillMaxHeight().background(primary).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(Modifier.size(20.dp).clip(CircleShape).background(accent))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.width(46.dp).height(5.dp).background(PureWhite))
                        Box(Modifier.width(32.dp).height(3.dp).background(accent))
                    }
                }
                Column(
                    Modifier.weight(0.4f).fillMaxHeight().background(sidebar).padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(Modifier.fillMaxWidth().height(3.dp).background(accent))
                    Box(Modifier.fillMaxWidth(0.8f).height(3.dp).background(PureWhite.copy(alpha = 0.45f)))
                    Box(Modifier.fillMaxWidth(0.65f).height(3.dp).background(PureWhite.copy(alpha = 0.45f)))
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(accent))
            Row(Modifier.fillMaxSize().padding(9.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(accent.copy(alpha = 0.45f))) }
                }
            }
        }
        TemplateLayoutStyle.LEFT_ACCENT_STRIPE -> Row(Modifier.fillMaxSize()) {
            Box(Modifier.width(8.dp).fillMaxHeight().background(primary)) {
                Box(Modifier.width(2.5.dp).fillMaxHeight().align(Alignment.CenterEnd).background(accent))
            }
            Column(Modifier.weight(1f).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(20.dp).clip(RoundedCornerShape(5.dp)).background(primary))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.width(68.dp).height(6.dp).background(primary))
                        Box(Modifier.width(44.dp).height(4.dp).background(accent))
                    }
                }
                Box(Modifier.fillMaxWidth().height(1.5.dp).background(accent))
                repeat(5) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
            }
        }
        TemplateLayoutStyle.PORTFOLIO_CARD_GRID -> Column(Modifier.fillMaxSize().padding(9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(18.dp).clip(CircleShape).background(primary))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.width(66.dp).height(6.dp).background(primary))
                    Box(Modifier.width(40.dp).height(3.5.dp).background(accent))
                }
            }
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(accent.copy(alpha = 0.14f)).padding(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(Modifier.fillMaxWidth(0.6f).height(4.dp).background(primary))
                    repeat(3) { Box(Modifier.fillMaxWidth().height(3.dp).background(mutedLine)) }
                }
                Column(
                    Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(primary.copy(alpha = 0.08f)).padding(5.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(Modifier.fillMaxWidth(0.6f).height(4.dp).background(accent))
                    repeat(3) { Box(Modifier.fillMaxWidth().height(3.dp).background(mutedLine)) }
                }
            }
        }
        TemplateLayoutStyle.TIMELINE_MODERN -> Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.width(74.dp).height(7.dp).background(primary))
            Box(Modifier.width(48.dp).height(4.dp).background(accent))
            Spacer(Modifier.height(2.dp))
            repeat(4) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                    Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine))
                }
            }
        }
        TemplateLayoutStyle.CLASSIC_ACADEMIC -> Column(
            Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(Modifier.width(70.dp).height(7.dp).background(primary))
            Box(Modifier.width(46.dp).height(3.5.dp).background(accent))
            Box(Modifier.fillMaxWidth().height(1.5.dp).background(primary))
            Box(Modifier.fillMaxWidth().height(0.8.dp).background(accent))
            Spacer(Modifier.height(2.dp))
            repeat(4) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
        }
        TemplateLayoutStyle.MINIMAL_GRID -> Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.width(78.dp).height(7.dp).background(primary))
            Box(Modifier.width(52.dp).height(3.5.dp).background(accent))
            Box(Modifier.fillMaxWidth().height(1.dp).background(primary.copy(alpha = 0.3f)))
            repeat(5) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
        }
        TemplateLayoutStyle.TWO_COLUMN_CLEAN -> Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(20.dp).clip(RoundedCornerShape(4.dp)).background(primary))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.width(72.dp).height(7.dp).background(primary))
                    Box(Modifier.width(46.dp).height(4.dp).background(accent))
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(accent))
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(5) { Box(Modifier.fillMaxWidth().height(4.dp).background(mutedLine)) }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(5) { Box(Modifier.fillMaxWidth().height(4.dp).background(sidebar.copy(alpha = 0.7f))) }
                }
            }
        }
    }
}

