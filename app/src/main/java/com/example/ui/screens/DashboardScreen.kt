package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CvProfile
import com.example.model.CvTemplateLibrary
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LanguageSwitcherPill
import com.example.ui.components.LuxuryCard
import com.example.ui.components.MdMonogramLogo
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMidnight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverLight
import com.example.viewmodel.AppScreen

@Composable
fun DashboardScreen(
    strings: AppStrings,
    currentLanguage: AppLanguage,
    savedCvs: List<CvProfile>,
    isPremium: Boolean,
    monetizationEnabled: Boolean,
    enabledTemplateCount: Int,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCreateNewCv: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onEditCv: (CvProfile) -> Unit,
    onPreviewCv: (CvProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Brand Header + Instant Language Switcher
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        MdMonogramLogo(size = 46.dp)
                        Column {
                            Text(
                                text = strings.brandTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = GoldBright
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.founderLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    LanguageSwitcherPill(
                        currentLanguage = currentLanguage,
                        onSelect = onSelectLanguage
                    )
                }
            }

            // Hero Luxury Banner Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = strings.brandTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            NavyMidnight.copy(alpha = 0.72f),
                                            NavyDeep.copy(alpha = 0.92f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                onClick = { onNavigate(AppScreen.AboutUs) },
                                shape = RoundedCornerShape(18.dp),
                                color = NavyMidnight.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth().testTag("dashboard_founder_spotlight")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    com.example.ui.components.FounderPortraitFrame(
                                        contentDescription = strings.founderLine,
                                        size = 86.dp,
                                        cornerRadius = 18.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GoldPrimary.copy(alpha = 0.18f),
                                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
                                        ) {
                                            Text(
                                                text = strings.founderLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = GoldBright,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = strings.founderNameOnly,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${strings.brandTitle} • ${strings.brandSubtitle}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SilverLight,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = strings.aboutUs,
                                        tint = GoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = strings.heroHeadline,
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite
                            )
                            Text(
                                text = strings.heroDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverLight
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                GoldPrimaryButton(
                                    text = strings.createNewCv,
                                    onClick = onCreateNewCv,
                                    modifier = Modifier.weight(1f),
                                    testTag = "hero_create_cv_button"
                                )
                                Surface(
                                    onClick = { onNavigate(AppScreen.Templates) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = NavyDeep.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                                    modifier = Modifier.height(52.dp).testTag("hero_templates_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        Text(
                                            text = strings.chooseTemplates,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldBright
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Metrics Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        value = "${savedCvs.size}",
                        label = strings.savedCvsCount,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.MyCvs) }
                    )
                    MetricTile(
                        value = "$enabledTemplateCount",
                        label = strings.templatesCountLabel,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.Templates) }
                    )
                    MetricTile(
                        value = when {
                            !monetizationEnabled -> strings.allUnlockedPlanLabel
                            isPremium -> strings.premiumPlan
                            else -> strings.freePlan
                        },
                        label = strings.currentPlanLabel,
                        accent = if (!monetizationEnabled || isPremium) GoldBright else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.Subscription) }
                    )
                }
            }

            // Executive Hub Actions (2-column cards)
            item {
                Text(
                    text = strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                val actions = listOf(
                    Triple(strings.createNewCv, Icons.Filled.AddCircle, { onCreateNewCv() }),
                    Triple(strings.myCvs, Icons.Filled.FolderCopy, { onNavigate(AppScreen.MyCvs) }),
                    Triple(strings.chooseTemplates, Icons.Filled.Palette, { onNavigate(AppScreen.Templates) }),
                    Triple(strings.aiCvAssistant, Icons.Filled.AutoAwesome, { onNavigate(AppScreen.AiStudio) }),
                    Triple(strings.subscriptionTitle, Icons.Filled.WorkspacePremium, { onNavigate(AppScreen.Subscription) }),
                    Triple(strings.languageSettings, Icons.Filled.Language, { onNavigate(AppScreen.Account) }),
                    Triple(strings.aboutUs, Icons.Filled.Info, { onNavigate(AppScreen.AboutUs) }),
                    Triple(strings.ownerRoomTitle, Icons.Filled.AdminPanelSettings, { onNavigate(AppScreen.AdminDashboard) })
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    actions.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (label, icon, action) ->
                                QuickActionCard(
                                    label = label,
                                    icon = icon,
                                    onClick = action,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Recent CVs Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.recentCvs,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (savedCvs.isNotEmpty()) {
                        Surface(
                            onClick = { onNavigate(AppScreen.MyCvs) },
                            color = Color.Transparent
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp)
                            ) {
                                Text(strings.myCvs, style = MaterialTheme.typography.labelLarge, color = GoldPrimary)
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            if (savedCvs.isEmpty()) {
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Description,
                                contentDescription = strings.noCvsTitle,
                                tint = GoldPrimary,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = strings.noCvsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.noCvsSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            GoldPrimaryButton(
                                text = strings.startFirstCv,
                                onClick = onCreateNewCv,
                                testTag = "empty_start_cv_button"
                            )
                        }
                    }
                }
            } else {
                items(savedCvs.take(4), key = { it.id }) { cv ->
                    val templateName = CvTemplateLibrary.findById(cv.templateId).localizedName(currentLanguage)
                    LuxuryCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onPreviewCv(cv) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = cv.fullName.ifBlank { strings.brandTitle },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = listOf(cv.professionalTitle, templateName, cv.cvLanguage.shortBadge)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { onEditCv(cv) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = strings.editCv, tint = GoldPrimary)
                                }
                                IconButton(onClick = { onPreviewCv(cv) }) {
                                    Icon(Icons.Filled.Download, contentDescription = strings.downloadCv, tint = GoldBright)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    accent: Color = GoldBright,
    onClick: () -> Unit
) {
    LuxuryCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuxuryCard(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = GoldPrimary.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = label, tint = GoldPrimary, modifier = Modifier.size(20.dp))
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
