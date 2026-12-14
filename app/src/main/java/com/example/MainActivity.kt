package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.Localization
import com.example.model.CvTemplateLibrary
import com.example.ui.components.LanguageSwitcherPill
import com.example.ui.components.MdMonogramLogo
import com.example.ui.components.OwnerIntroSplash
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AccountSettingsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.CvEditorScreen
import com.example.ui.screens.CvPreviewExportScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MyCvsScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TemplateLibraryScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MdEliteCvTheme
import com.example.ui.theme.NavyMidnight
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MdEliteCvApp()
        }
    }
}

private data class NavTabItem(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MdEliteCvApp(
    viewModel: MainViewModel = viewModel()
) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val savedCvs by viewModel.savedCvs.collectAsStateWithLifecycle()
    val activeAccount by viewModel.activeAccount.collectAsStateWithLifecycle()
    val allAccounts by viewModel.allAccounts.collectAsStateWithLifecycle()
    val templateConfigs by viewModel.templateConfigs.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremiumUser.collectAsStateWithLifecycle()
    val isOwnerVerified by viewModel.isOwnerSessionVerified.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val canNavigateBack by viewModel.canNavigateBack.collectAsStateWithLifecycle()
    val draftCv by viewModel.draftCv.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val qualityReport by viewModel.qualityReport.collectAsStateWithLifecycle()
    val suggestedSkills by viewModel.suggestedSkills.collectAsStateWithLifecycle()
    val chatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val lastExportedFile by viewModel.lastExportedFile.collectAsStateWithLifecycle()

    val strings = remember(prefs.appLanguage) { Localization.getStrings(prefs.appLanguage) }
    val layoutDirection = if (prefs.appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    var showOwnerSplash by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(showOwnerSplash) {
        if (showOwnerSplash) {
            kotlinx.coroutines.delay(1150L)
            showOwnerSplash = false
        }
    }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    BackHandler(enabled = canNavigateBack) {
        viewModel.navigateBack()
    }

    val navTabs = listOf(
        NavTabItem(AppScreen.Dashboard, strings.homeTab, Icons.Filled.Dashboard, "nav_dashboard"),
        NavTabItem(AppScreen.MyCvs, strings.cvsTab, Icons.Filled.FolderCopy, "nav_my_cvs"),
        NavTabItem(AppScreen.Templates, strings.templatesTab, Icons.Filled.Palette, "nav_templates"),
        NavTabItem(AppScreen.AiStudio, strings.aiTab, Icons.Filled.AutoAwesome, "nav_ai_studio"),
        NavTabItem(AppScreen.Account, strings.accountTab, Icons.Filled.Person, "nav_account")
    )

    val isTopLevelTab = navTabs.any { it.screen == currentScreen }
    val enabledTemplatesCount = CvTemplateLibrary.allTemplates.count { templateConfigs[it.id]?.isEnabled ?: true }

    MdEliteCvTheme(
        darkTheme = prefs.isDarkTheme,
        isRtlLanguage = prefs.appLanguage.isRtl
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Box(modifier = Modifier.fillMaxSize()) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 680.dp

                    Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    topBar = {
                        if (!isTopLevelTab) {
                            val title = when (currentScreen) {
                                AppScreen.Editor -> strings.editCv
                                AppScreen.PreviewExport -> strings.previewAndExport
                                AppScreen.Subscription -> strings.subscriptionTitle
                                AppScreen.AboutUs -> strings.aboutUs
                                AppScreen.AdminDashboard -> strings.ownerRoomTitle
                                else -> strings.brandTitle
                            }
                            TopAppBar(
                                title = {
                                    Text(
                                        text = title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = GoldBright
                                    )
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { viewModel.navigateBack() },
                                        modifier = Modifier.testTag("top_bar_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = strings.back,
                                            tint = GoldPrimary
                                        )
                                    }
                                },
                                actions = {
                                    LanguageSwitcherPill(
                                        currentLanguage = prefs.appLanguage,
                                        onSelect = { viewModel.setAppLanguage(it) },
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        }
                    },
                    bottomBar = {
                        if (!useNavigationRail && isTopLevelTab) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                navTabs.forEach { tab ->
                                    val selected = currentScreen == tab.screen
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.screen, resetRootTab = true) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        modifier = Modifier.testTag(tab.tag),
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NavyMidnight,
                                            selectedTextColor = GoldBright,
                                            indicatorColor = GoldPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavigationRail && isTopLevelTab) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                header = {
                                    MdMonogramLogo(size = 40.dp, modifier = Modifier.padding(vertical = 10.dp))
                                },
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                navTabs.forEach { tab ->
                                    val selected = currentScreen == tab.screen
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(tab.screen, resetRootTab = true) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label, maxLines = 1) },
                                        modifier = Modifier.testTag(tab.tag),
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = NavyMidnight,
                                            selectedTextColor = GoldBright,
                                            indicatorColor = GoldPrimary
                                        )
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            when (currentScreen) {
                                AppScreen.Dashboard -> DashboardScreen(
                                    strings = strings,
                                    currentLanguage = prefs.appLanguage,
                                    savedCvs = savedCvs,
                                    isPremium = isPremium,
                                    monetizationEnabled = prefs.monetizationEnabled,
                                    enabledTemplateCount = enabledTemplatesCount,
                                    onSelectLanguage = { viewModel.setAppLanguage(it) },
                                    onCreateNewCv = { viewModel.startNewCv() },
                                    onNavigate = { viewModel.navigateTo(it) },
                                    onEditCv = { viewModel.openCvForEdit(it) },
                                    onPreviewCv = { viewModel.openCvForPreview(it) }
                                )

                                AppScreen.MyCvs -> MyCvsScreen(
                                    strings = strings,
                                    uiLanguage = prefs.appLanguage,
                                    cvs = savedCvs,
                                    onCreateNew = { viewModel.startNewCv() },
                                    onEdit = { viewModel.openCvForEdit(it) },
                                    onPreview = { viewModel.openCvForPreview(it) },
                                    onDuplicate = { viewModel.duplicateCv(it) },
                                    onDelete = { viewModel.deleteCv(it) }
                                )

                                AppScreen.Templates -> TemplateLibraryScreen(
                                    strings = strings,
                                    uiLanguage = prefs.appLanguage,
                                    selectedTemplateId = draftCv.templateId,
                                    isPremiumUser = isPremium,
                                    monetizationEnabled = prefs.monetizationEnabled,
                                    templateConfigs = templateConfigs,
                                    onSelectTemplate = { viewModel.selectTemplateForDraft(it) },
                                    onUpgradeClick = { viewModel.navigateTo(AppScreen.Subscription) }
                                )

                                AppScreen.AiStudio -> AiAssistantScreen(
                                    strings = strings,
                                    draft = draftCv,
                                    savedCvs = savedCvs,
                                    qualityReport = qualityReport,
                                    suggestedSkills = suggestedSkills,
                                    chatMessages = chatMessages,
                                    isBusy = isBusy,
                                    onSelectActiveCv = { cv ->
                                        viewModel.updateDraft { cv }
                                        viewModel.aiAnalyzeQuality()
                                    },
                                    onAnalyzeQuality = { viewModel.aiAnalyzeQuality() },
                                    onPolishFullCv = { viewModel.generateAndPolishDraft() },
                                    onImproveSummary = { viewModel.aiPolishSummaryForDraft() },
                                    onCustomizeForJob = { viewModel.aiCustomizeDraftForTargetJob(it) },
                                    onSuggestSkills = { viewModel.aiSuggestSkillsForDraft() },
                                    onAddSkill = { viewModel.addSuggestedSkill(it) },
                                    onSendChat = { viewModel.sendAiChatMessage(it) }
                                )

                                AppScreen.Account -> AccountSettingsScreen(
                                    strings = strings,
                                    preferences = prefs,
                                    isOwnerVerified = isOwnerVerified,
                                    activeAccount = activeAccount,
                                    allAccounts = allAccounts,
                                    onSelectAppLanguage = { viewModel.setAppLanguage(it) },
                                    onSelectDefaultCvLanguage = { viewModel.setDefaultCvLanguage(it) },
                                    onToggleDarkTheme = { viewModel.setDarkTheme(it) },
                                    onToggleAdminMode = { viewModel.setAdminMode(it) },
                                    onSwitchAccount = { viewModel.switchAccount(it) },
                                    onSaveProfile = { n, e -> viewModel.updateActiveAccountProfile(n, e) },
                                    onOpenAdminDashboard = { viewModel.navigateTo(AppScreen.AdminDashboard) },
                                    onOpenAboutUs = { viewModel.navigateTo(AppScreen.AboutUs) }
                                )

                                AppScreen.Editor -> CvEditorScreen(
                                    strings = strings,
                                    draft = draftCv,
                                    suggestedSkills = suggestedSkills,
                                    isBusy = isBusy,
                                    onUpdateDraft = { viewModel.updateDraft(it) },
                                    onPickPhoto = { viewModel.importPhoto(it) },
                                    onAiPolishSummary = { viewModel.aiPolishSummaryForDraft() },
                                    onAiFixGrammar = { viewModel.aiFixGrammarInSummary() },
                                    onAiImproveExperience = { viewModel.aiImproveExperienceItem(it) },
                                    onAiSuggestSkills = { viewModel.aiSuggestSkillsForDraft() },
                                    onAddSuggestedSkill = { viewModel.addSuggestedSkill(it) },
                                    onSaveOnly = { viewModel.saveDraft() },
                                    onPreviewOnly = { viewModel.saveDraftAndPreview() },
                                    onGenerateMyCv = { viewModel.generateAndPolishDraft() }
                                )

                                AppScreen.PreviewExport -> CvPreviewExportScreen(
                                    strings = strings,
                                    uiLanguage = prefs.appLanguage,
                                    draft = draftCv,
                                    isPremiumUser = isPremium,
                                    monetizationEnabled = prefs.monetizationEnabled,
                                    isBusy = isBusy,
                                    lastExportedFile = lastExportedFile,
                                    onChangeCvLanguage = { lang -> viewModel.updateDraft { it.copy(cvLanguage = lang) } },
                                    onSelectTemplate = { viewModel.selectTemplateForDraft(it) },
                                    onEditCv = { viewModel.navigateTo(AppScreen.Editor) },
                                    onExportPdf = { ats, onReady -> viewModel.exportPdf(ats, onReady) },
                                    onExportDocx = { onReady -> viewModel.exportDocx(onReady) }
                                )

                                AppScreen.Subscription -> SubscriptionScreen(
                                    strings = strings,
                                    isPremium = isPremium,
                                    monetizationEnabled = prefs.monetizationEnabled,
                                    priceLabel = prefs.subscriptionPriceLabel,
                                    premiumExpiresAtMillis = prefs.premiumExpiresAtMillis,
                                    onUpgradeConfirmed = { viewModel.upgradeActiveAccountToPremium() }
                                )

                                AppScreen.AboutUs -> AboutUsScreen(strings = strings)

                                AppScreen.AdminDashboard -> AdminDashboardScreen(
                                    strings = strings,
                                    uiLanguage = prefs.appLanguage,
                                    preferences = prefs,
                                    isOwnerVerified = isOwnerVerified,
                                    allAccounts = allAccounts,
                                    templateConfigs = templateConfigs,
                                    onVerifyOwnerPin = { viewModel.verifyOwnerPin(it) },
                                    onLockOwnerRoom = { viewModel.lockOwnerRoom() },
                                    onToggleMonetization = { viewModel.setMonetizationEnabled(it) },
                                    onSaveSubscriptionPrice = { viewModel.updateSubscriptionPriceLabel(it) },
                                    onSaveOwnerPinConfig = { enabled, pin -> viewModel.updateOwnerPinConfig(enabled, pin) },
                                    onToggleUserTier = { uid, tier -> viewModel.toggleUserTier(uid, tier) },
                                    onToggleTemplateConfig = { id, p, e -> viewModel.toggleTemplateConfig(id, p, e) },
                                    onUpdateAtsThreshold = { viewModel.setAtsThreshold(it) }
                                )
                            }
                        }
                    }
                }
                }

                AnimatedVisibility(
                    visible = showOwnerSplash,
                    exit = fadeOut(animationSpec = tween(260)) + scaleOut(
                        targetScale = 1.04f,
                        animationSpec = tween(260)
                    )
                ) {
                    OwnerIntroSplash(
                        strings = strings,
                        onDismiss = { showOwnerSplash = false }
                    )
                }
            }
        }
    }
}
