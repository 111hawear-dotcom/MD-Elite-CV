package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AppPreferences
import com.example.data.local.TemplateConfigEntity
import com.example.data.local.UserAccountEntity
import com.example.i18n.AppStrings
import com.example.model.AppLanguage
import com.example.model.CvTemplateLibrary
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.ui.components.FounderPortraitFrame
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NavyMidnight

@Composable
fun AccountSettingsScreen(
    strings: AppStrings,
    preferences: AppPreferences,
    isOwnerVerified: Boolean,
    activeAccount: UserAccountEntity?,
    allAccounts: List<UserAccountEntity>,
    onSelectAppLanguage: (AppLanguage) -> Unit,
    onSelectDefaultCvLanguage: (AppLanguage) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onSwitchAccount: (String) -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onOpenAboutUs: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nameInput by remember(activeAccount?.uid, activeAccount?.displayName) {
        mutableStateOf(activeAccount?.displayName.orEmpty())
    }
    var emailInput by remember(activeAccount?.uid, activeAccount?.email) {
        mutableStateOf(activeAccount?.email.orEmpty())
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Text(strings.accountSettings, style = MaterialTheme.typography.headlineMedium) }

            // Language Settings Card
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.languageSettings, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Text(strings.appLanguageLabel, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = preferences.appLanguage == lang,
                                    onClick = { onSelectAppLanguage(lang) },
                                    label = { Text(lang.nativeLabel) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = NavyMidnight
                                    )
                                )
                            }
                        }
                        Text(strings.cvLanguageLabel, style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = preferences.defaultCvLanguage == lang,
                                    onClick = { onSelectDefaultCvLanguage(lang) },
                                    label = { Text(lang.nativeLabel) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = NavyMidnight
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Profile Card
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.accountProfileTitle, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text(strings.accountNameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text(strings.accountEmailLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        GoldPrimaryButton(
                            text = strings.save,
                            onClick = { onSaveProfile(nameInput, emailInput) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Switch Local Account (only show founder_admin once Owner Room password is verified)
            val visibleAccounts = allAccounts.filter { acc ->
                acc.uid != "founder_admin" || isOwnerVerified || !preferences.ownerPinEnabled
            }
            if (visibleAccounts.size > 1 || isOwnerVerified) {
                item {
                    LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(strings.switchAccountTitle, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                            visibleAccounts.forEach { acc ->
                                FilterChip(
                                    selected = acc.uid == preferences.activeUserId,
                                    onClick = { onSwitchAccount(acc.uid) },
                                    label = { Text("${acc.displayName} (${acc.tier} • ${acc.role})") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Theme & Owner Room Entry
            item {
                LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(strings.darkThemeLabel, style = MaterialTheme.typography.bodyLarge)
                            Switch(checked = preferences.isDarkTheme, onCheckedChange = onToggleDarkTheme)
                        }
                        if (isOwnerVerified || !preferences.ownerPinEnabled) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(strings.adminModeLabel, style = MaterialTheme.typography.bodyLarge)
                                Switch(
                                    checked = preferences.isAdminModeUnlocked,
                                    onCheckedChange = onToggleAdminMode,
                                    modifier = Modifier.testTag("admin_mode_switch")
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            GoldPrimaryButton(
                                text = strings.ownerRoomTitle,
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier.weight(1f),
                                testTag = "open_admin_dashboard_button"
                            )
                            OutlinedButton(
                                onClick = onOpenAboutUs,
                                modifier = Modifier.weight(1f).height(52.dp).testTag("open_about_us_button")
                            ) {
                                Text(strings.aboutUs, maxLines = 1)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun AdminDashboardScreen(
    strings: AppStrings,
    uiLanguage: AppLanguage,
    preferences: AppPreferences,
    isOwnerVerified: Boolean,
    allAccounts: List<UserAccountEntity>,
    templateConfigs: Map<String, TemplateConfigEntity>,
    onVerifyOwnerPin: (String) -> Boolean,
    onLockOwnerRoom: () -> Unit,
    onToggleMonetization: (Boolean) -> Unit,
    onSaveSubscriptionPrice: (String) -> Unit,
    onSaveOwnerPinConfig: (enabled: Boolean, newPassword: String) -> Unit,
    onToggleUserTier: (uid: String, currentTier: String) -> Unit,
    onToggleTemplateConfig: (templateId: String, isPremium: Boolean, isEnabled: Boolean) -> Unit,
    onUpdateAtsThreshold: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordAttempt by remember { mutableStateOf("") }
    if (preferences.ownerPinEnabled && !isOwnerVerified) {
        Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            LuxuryCard(
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
                borderColor = GoldPrimary
            ) {
                Column(
                    Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FounderPortraitFrame(
                        contentDescription = strings.founderLine,
                        size = 86.dp,
                        cornerRadius = 18.dp
                    )
                    Text(strings.enterOwnerPinTitle, style = MaterialTheme.typography.titleLarge, color = GoldBright)
                    Text(strings.ownerRoomSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = passwordAttempt,
                        onValueChange = { passwordAttempt = it },
                        label = { Text(strings.ownerPinCodeLabel) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("owner_pin_unlock_input")
                    )
                    GoldPrimaryButton(
                        text = strings.unlockOwnerControls,
                        onClick = { onVerifyOwnerPin(passwordAttempt) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "owner_pin_unlock_button"
                    )
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var priceInput by remember(preferences.subscriptionPriceLabel) {
        mutableStateOf(preferences.subscriptionPriceLabel)
    }
    var newOwnerPasswordInput by remember { mutableStateOf("") }
    var pinLockEnabled by remember(preferences.ownerPinEnabled) {
        mutableStateOf(preferences.ownerPinEnabled)
    }
    val tabs = listOf(strings.adminUsersTab, strings.adminTemplatesTab, strings.adminSettingsTab)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
            // Founder Room Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FounderPortraitFrame(
                    contentDescription = strings.founderLine,
                    size = 52.dp,
                    cornerRadius = 14.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.ownerRoomTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = GoldBright
                    )
                    Text(
                        text = strings.ownerRoomSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = onLockOwnerRoom,
                    modifier = Modifier.testTag("lock_owner_room_button")
                ) {
                    Text(strings.lockOwnerRoomBtn, maxLines = 1)
                }
            }

            // Owner Revenue & Monetization Master Control Card ("Make It Money")
            LuxuryCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 10.dp),
                borderColor = if (preferences.monetizationEnabled) GoldBright else EmeraldSuccess
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.monetizationControlTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                            Text(
                                text = if (preferences.monetizationEnabled) {
                                    "${strings.monetizationActiveLabel} • ${preferences.subscriptionPriceLabel}"
                                } else {
                                    "${strings.freeAlwaysActiveLabel} (${preferences.subscriptionPriceLabel})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (preferences.monetizationEnabled) GoldPrimary else EmeraldSuccess
                            )
                        }
                        Switch(
                            checked = preferences.monetizationEnabled,
                            onCheckedChange = onToggleMonetization,
                            modifier = Modifier.testTag("owner_monetization_switch")
                        )
                    }
                    GoldPrimaryButton(
                        text = if (preferences.monetizationEnabled) strings.switchToFreeBtn else strings.makeItMoneyBtn,
                        onClick = { onToggleMonetization(!preferences.monetizationEnabled) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "make_it_money_button"
                    )
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        items(allAccounts, key = { it.uid }) { acc ->
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(acc.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                        Text("${acc.email} • ${acc.role} • ${acc.tier}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(onClick = { onToggleUserTier(acc.uid, acc.tier) }) {
                                        Text(strings.togglePremiumStatus)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        items(CvTemplateLibrary.allTemplates, key = { it.id }) { tmpl ->
                            val cfg = templateConfigs[tmpl.id]
                            val isPremium = cfg?.isPremium ?: tmpl.isPremium
                            val isEnabled = cfg?.isEnabled ?: true
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(tmpl.localizedName(uiLanguage), style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = if (isPremium) strings.premiumBadge else strings.freeBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { onToggleTemplateConfig(tmpl.id, !isPremium, isEnabled) }) {
                                            Text(strings.toggleTemplateTier)
                                        }
                                        Switch(
                                            checked = isEnabled,
                                            onCheckedChange = { enabled -> onToggleTemplateConfig(tmpl.id, isPremium, enabled) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(strings.monetizationControlTitle, style = MaterialTheme.typography.titleMedium, color = GoldBright)
                                    OutlinedTextField(
                                        value = priceInput,
                                        onValueChange = { priceInput = it },
                                        label = { Text(strings.subscriptionPriceLabel) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("owner_price_input")
                                    )
                                    OutlinedButton(
                                        onClick = { onSaveSubscriptionPrice(priceInput) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(strings.save)
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.ownerPinLockLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                        Switch(
                                            checked = pinLockEnabled,
                                            onCheckedChange = { checked ->
                                                pinLockEnabled = checked
                                                onSaveOwnerPinConfig(checked, newOwnerPasswordInput)
                                            },
                                            modifier = Modifier.testTag("owner_pin_lock_switch")
                                        )
                                    }
                                    OutlinedTextField(
                                        value = newOwnerPasswordInput,
                                        onValueChange = { newOwnerPasswordInput = it },
                                        label = { Text(strings.newOwnerPasswordHint) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("owner_pin_setting_input")
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            onSaveOwnerPinConfig(pinLockEnabled, newOwnerPasswordInput)
                                            newOwnerPasswordInput = ""
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(strings.save)
                                    }
                                }
                            }
                        }

                        item {
                            LuxuryCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("${strings.aiAtsScoreLabel} Threshold: ${preferences.atsMinThreshold}%", style = MaterialTheme.typography.titleSmall, color = GoldBright)
                                    Slider(
                                        value = preferences.atsMinThreshold.toFloat(),
                                        onValueChange = { onUpdateAtsThreshold(it.toInt()) },
                                        valueRange = 50f..95f
                                    )
                                    Text(strings.founderLine, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


