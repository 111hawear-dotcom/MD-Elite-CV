package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AppPreferences
import com.example.data.local.CvRepository
import com.example.data.local.PreferencesManager
import com.example.data.local.TemplateConfigEntity
import com.example.data.local.UserAccountEntity
import com.example.export.DocxCvExporter
import com.example.export.PdfCvExporter
import com.example.i18n.Localization
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.example.model.CvProfile
import com.example.model.CvQualityReport
import com.example.model.CvTemplateLibrary
import com.example.model.ExperienceItem
import com.example.model.SkillItem
import com.example.model.SubscriptionTier
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

sealed interface AppScreen {
    data object Dashboard : AppScreen
    data object MyCvs : AppScreen
    data object Templates : AppScreen
    data object AiStudio : AppScreen
    data object Account : AppScreen
    data object Editor : AppScreen
    data object PreviewExport : AppScreen
    data object Subscription : AppScreen
    data object AboutUs : AppScreen
    data object AdminDashboard : AppScreen
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: CvRepository = CvRepository(application),
    private val prefsManager: PreferencesManager = PreferencesManager(application),
    private val aiRepository: AiRepository = PlaceholderAiRepository(),
    private val pdfExporter: PdfCvExporter = PdfCvExporter(application),
    private val docxExporter: DocxCvExporter = DocxCvExporter(application)
) : AndroidViewModel(application) {

    val preferences: StateFlow<AppPreferences> = prefsManager.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferences())

    val savedCvs: StateFlow<List<CvProfile>> = preferences
        .flatMapLatest { prefs -> repository.observeCvsForUser(prefs.activeUserId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeAccount: StateFlow<UserAccountEntity?> = preferences
        .flatMapLatest { prefs -> repository.observeAccount(prefs.activeUserId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allAccounts: StateFlow<List<UserAccountEntity>> = repository.observeAllAccounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val templateConfigs: StateFlow<Map<String, TemplateConfigEntity>> = repository.observeTemplateConfigs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    private val _isOwnerSessionVerified = MutableStateFlow(false)
    val isOwnerSessionVerified: StateFlow<Boolean> = _isOwnerSessionVerified.asStateFlow()

    val isPremiumUser: StateFlow<Boolean> = combine(
        activeAccount,
        preferences,
        _isOwnerSessionVerified
    ) { acc, prefs, ownerVerified ->
        val isActiveUserPremium = acc?.tier == SubscriptionTier.PREMIUM.name && (
            acc.uid == "founder_admin" ||
                prefs.premiumExpiresAtMillis == 0L ||
                prefs.premiumExpiresAtMillis > System.currentTimeMillis()
            )
        !prefs.monetizationEnabled ||
            isActiveUserPremium ||
            (ownerVerified && (acc?.role == "ADMIN" || prefs.isAdminModeUnlocked))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _backStack = MutableStateFlow<List<AppScreen>>(listOf(AppScreen.Dashboard))
    val currentScreen: StateFlow<AppScreen> = combine(_backStack) { arr ->
        arr.first().lastOrNull() ?: AppScreen.Dashboard
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppScreen.Dashboard)

    val canNavigateBack: StateFlow<Boolean> = combine(_backStack) { arr ->
        arr.first().size > 1
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    private val _draftCv = MutableStateFlow(CvProfile())
    val draftCv: StateFlow<CvProfile> = _draftCv.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _qualityReport = MutableStateFlow<CvQualityReport?>(null)
    val qualityReport: StateFlow<CvQualityReport?> = _qualityReport.asStateFlow()

    private val _suggestedSkills = MutableStateFlow<List<String>>(emptyList())
    val suggestedSkills: StateFlow<List<String>> = _suggestedSkills.asStateFlow()

    private val _aiChatMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiChatMessages: StateFlow<List<AiChatMessage>> = _aiChatMessages.asStateFlow()

    private val _lastExportedFile = MutableStateFlow<Pair<File, String>?>(null)
    val lastExportedFile: StateFlow<Pair<File, String>?> = _lastExportedFile.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun navigateTo(screen: AppScreen, resetRootTab: Boolean = false) {
        val current = _backStack.value
        if (resetRootTab) {
            _backStack.value = listOf(screen)
        } else if (current.lastOrNull() != screen) {
            _backStack.value = current + screen
        }
    }

    fun navigateBack() {
        val current = _backStack.value
        if (current.size > 1) {
            _backStack.value = current.dropLast(1)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsManager.setAppLanguage(language) }
    }

    fun setDefaultCvLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsManager.setDefaultCvLanguage(language) }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { prefsManager.setDarkTheme(isDark) }
    }

    fun setAdminMode(unlocked: Boolean) {
        if (unlocked && preferences.value.ownerPinEnabled && !_isOwnerSessionVerified.value) {
            navigateTo(AppScreen.AdminDashboard)
            return
        }
        viewModelScope.launch { prefsManager.setAdminUnlocked(unlocked) }
    }

    fun setAtsThreshold(threshold: Int) {
        viewModelScope.launch { prefsManager.setAtsThreshold(threshold) }
    }

    fun setMonetizationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setMonetizationEnabled(enabled)
            val strings = Localization.getStrings(preferences.value.appLanguage)
            _toastMessage.value = if (enabled) strings.monetizationActiveLabel else strings.freeAlwaysActiveLabel
        }
    }

    fun updateSubscriptionPriceLabel(priceLabel: String) {
        viewModelScope.launch {
            prefsManager.setSubscriptionPriceLabel(priceLabel)
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).done
        }
    }

    fun updateOwnerPinConfig(enabled: Boolean, newPassword: String) {
        viewModelScope.launch {
            prefsManager.setOwnerPasswordConfig(enabled, newPassword.takeIf { it.isNotBlank() })
            if (!enabled) _isOwnerSessionVerified.value = true
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).done
        }
    }

    fun verifyOwnerPin(enteredPassword: String): Boolean {
        val expectedHash = preferences.value.ownerPasswordHash
        val enteredHash = com.example.data.local.hashOwnerPassword(enteredPassword.trim())
        val ok = enteredHash == expectedHash
        if (ok) {
            _isOwnerSessionVerified.value = true
            viewModelScope.launch {
                prefsManager.setActiveUserId("founder_admin")
                prefsManager.setAdminUnlocked(true)
            }
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).ownerRoomUnlockedToast
        } else {
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).ownerPinIncorrectError
        }
        return ok
    }

    fun lockOwnerRoom() {
        _isOwnerSessionVerified.value = false
        viewModelScope.launch {
            prefsManager.setAdminUnlocked(false)
            prefsManager.setActiveUserId("local_user")
        }
        navigateTo(AppScreen.Dashboard, resetRootTab = true)
    }

    fun switchAccount(uid: String) {
        if (uid == "founder_admin" && preferences.value.ownerPinEnabled && !_isOwnerSessionVerified.value) {
            navigateTo(AppScreen.AdminDashboard)
            return
        }
        viewModelScope.launch { prefsManager.setActiveUserId(uid) }
    }

    fun updateActiveAccountProfile(name: String, email: String) {
        val uid = preferences.value.activeUserId
        viewModelScope.launch {
            repository.updateAccountProfile(uid, name.trim(), email.trim())
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).done
        }
    }

    fun upgradeActiveAccountToPremium() {
        val uid = preferences.value.activeUserId
        viewModelScope.launch {
            repository.updateAccountTier(uid, SubscriptionTier.PREMIUM)
            prefsManager.setPremiumExpiresAtMillis(
                System.currentTimeMillis() + com.example.data.local.ONE_YEAR_UNLOCK_MILLIS
            )
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).alreadyPremiumLabel
        }
    }

    fun toggleUserTier(uid: String, currentTier: String) {
        viewModelScope.launch {
            val next = if (currentTier == SubscriptionTier.PREMIUM.name) SubscriptionTier.FREE else SubscriptionTier.PREMIUM
            repository.updateAccountTier(uid, next)
            if (uid != "founder_admin") {
                prefsManager.setPremiumExpiresAtMillis(
                    if (next == SubscriptionTier.PREMIUM) {
                        System.currentTimeMillis() + com.example.data.local.ONE_YEAR_UNLOCK_MILLIS
                    } else {
                        0L
                    }
                )
            }
        }
    }

    fun toggleTemplateConfig(templateId: String, isPremium: Boolean, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateTemplateConfig(TemplateConfigEntity(templateId, isPremium, isEnabled))
        }
    }

    fun startNewCv(initialTemplateId: String? = null) {
        val prefs = preferences.value
        val strings = Localization.getStrings(prefs.appLanguage)
        viewModelScope.launch {
            val count = repository.countUserCvs(prefs.activeUserId)
            if (!isPremiumUser.value && count >= 2) {
                _toastMessage.value = strings.freeCvLimitReached
                navigateTo(AppScreen.Subscription)
                return@launch
            }
            val freeTemplateId = CvTemplateLibrary.allTemplates.firstOrNull { !it.isPremium }?.id ?: "executive_gold"
            val chosenTemplate = initialTemplateId ?: freeTemplateId
            _draftCv.value = CvProfile(
                id = UUID.randomUUID().toString(),
                ownerUserId = prefs.activeUserId,
                cvLanguage = prefs.defaultCvLanguage,
                templateId = chosenTemplate
            )
            navigateTo(AppScreen.Editor)
        }
    }

    fun openCvForEdit(profile: CvProfile) {
        _draftCv.value = profile
        navigateTo(AppScreen.Editor)
    }

    fun openCvForPreview(profile: CvProfile) {
        _draftCv.value = profile
        navigateTo(AppScreen.PreviewExport)
    }

    fun updateDraft(transform: (CvProfile) -> CvProfile) {
        _draftCv.value = transform(_draftCv.value)
    }

    fun selectTemplateForDraft(templateId: String) {
        val tmpl = CvTemplateLibrary.findById(templateId)
        val cfg = templateConfigs.value[templateId]
        val isLocked = (cfg?.isPremium ?: tmpl.isPremium) && !isPremiumUser.value
        if (isLocked) {
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).lockedTemplateNotice
            navigateTo(AppScreen.Subscription)
        } else {
            _draftCv.value = _draftCv.value.copy(templateId = templateId)
            if (currentScreen.value == AppScreen.Templates) {
                if (_draftCv.value.fullName.isBlank()) {
                    startNewCv(templateId)
                } else {
                    saveDraftAndPreview()
                }
            }
        }
    }

    fun importPhoto(uri: Uri) {
        viewModelScope.launch {
            val path = repository.importUserPhoto(uri)
            if (path != null) {
                _draftCv.value = _draftCv.value.copy(photoPath = path, showPhoto = true)
            }
        }
    }

    fun saveDraft(onSaved: (() -> Unit)? = null) {
        val strings = Localization.getStrings(preferences.value.appLanguage)
        val current = _draftCv.value
        if (current.fullName.isBlank()) {
            _toastMessage.value = strings.nameRequiredError
            return
        }
        viewModelScope.launch {
            val report = aiRepository.analyzeQualityAndAts(current).data
            val saved = repository.saveCv(
                current.copy(
                    ownerUserId = preferences.value.activeUserId,
                    atsScore = report.overallScore
                )
            )
            _draftCv.value = saved
            _qualityReport.value = report
            _toastMessage.value = strings.cvSavedSuccess
            onSaved?.invoke()
        }
    }

    fun saveDraftAndPreview() {
        saveDraft {
            navigateTo(AppScreen.PreviewExport)
        }
    }

    fun generateAndPolishDraft() {
        val strings = Localization.getStrings(preferences.value.appLanguage)
        val current = _draftCv.value
        if (current.fullName.isBlank()) {
            _toastMessage.value = strings.nameRequiredError
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = aiRepository.polishFullCv(current)
            val saved = repository.saveCv(result.data.copy(ownerUserId = preferences.value.activeUserId))
            _draftCv.value = saved
            _qualityReport.value = aiRepository.analyzeQualityAndAts(saved).data
            _isBusy.value = false
            navigateTo(AppScreen.PreviewExport)
        }
    }

    fun duplicateCv(profile: CvProfile) {
        val strings = Localization.getStrings(preferences.value.appLanguage)
        viewModelScope.launch {
            if (!isPremiumUser.value && savedCvs.value.size >= 2) {
                _toastMessage.value = strings.freeCvLimitReached
                navigateTo(AppScreen.Subscription)
                return@launch
            }
            repository.duplicateCv(profile)
            _toastMessage.value = strings.cvSavedSuccess
        }
    }

    fun deleteCv(cvId: String) {
        val strings = Localization.getStrings(preferences.value.appLanguage)
        viewModelScope.launch {
            repository.deleteCv(cvId)
            _toastMessage.value = strings.cvDeletedSuccess
        }
    }

    // --- AI Actions ---
    fun aiPolishSummaryForDraft() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.generateSummary(_draftCv.value)
            _draftCv.value = _draftCv.value.copy(summary = res.data)
            _isBusy.value = false
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).appliedToCvToast
        }
    }

    fun aiFixGrammarInSummary() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.fixGrammarAndTone(_draftCv.value.summary, _draftCv.value.cvLanguage)
            _draftCv.value = _draftCv.value.copy(summary = res.data)
            _isBusy.value = false
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).appliedToCvToast
        }
    }

    fun aiImproveExperienceItem(item: ExperienceItem) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.improveExperience(item, _draftCv.value.professionalTitle, _draftCv.value.cvLanguage)
            _draftCv.value = _draftCv.value.copy(
                experience = _draftCv.value.experience.map {
                    if (it.id == item.id) it.copy(description = res.data) else it
                }
            )
            _isBusy.value = false
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).appliedToCvToast
        }
    }

    fun aiSuggestSkillsForDraft() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.suggestSkills(
                _draftCv.value.professionalTitle,
                _draftCv.value.skills,
                _draftCv.value.cvLanguage
            )
            _suggestedSkills.value = res.data
            _isBusy.value = false
        }
    }

    fun addSuggestedSkill(skillName: String) {
        val current = _draftCv.value.skills
        if (current.none { it.name.equals(skillName, ignoreCase = true) }) {
            _draftCv.value = _draftCv.value.copy(
                skills = current + SkillItem(name = skillName, level = 4)
            )
        }
        _suggestedSkills.value = _suggestedSkills.value.filterNot { it == skillName }
    }

    fun aiCustomizeDraftForTargetJob(jobDesc: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.customizeForTargetJob(_draftCv.value, jobDesc)
            _draftCv.value = res.data
            _qualityReport.value = aiRepository.analyzeQualityAndAts(res.data).data
            _isBusy.value = false
            _toastMessage.value = Localization.getStrings(preferences.value.appLanguage).appliedToCvToast
        }
    }

    fun aiAnalyzeQuality() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.analyzeQualityAndAts(_draftCv.value)
            _qualityReport.value = res.data
            _isBusy.value = false
        }
    }

    fun sendAiChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val lang = preferences.value.appLanguage
        _aiChatMessages.value = _aiChatMessages.value + AiChatMessage(isUser = true, text = trimmed)
        viewModelScope.launch {
            _isBusy.value = true
            val res = aiRepository.chat(trimmed, _draftCv.value, lang)
            _aiChatMessages.value = _aiChatMessages.value + AiChatMessage(isUser = false, text = res.data)
            _isBusy.value = false
        }
    }

    // --- Export Actions ---
    fun exportPdf(atsCleanMode: Boolean, onReady: (File, String) -> Unit) {
        val strings = Localization.getStrings(preferences.value.appLanguage)
        viewModelScope.launch {
            _isBusy.value = true
            val result = pdfExporter.exportToPdf(_draftCv.value, atsCleanMode)
            _isBusy.value = false
            result.onSuccess { file ->
                _lastExportedFile.value = file to "application/pdf"
                _toastMessage.value = "${strings.exportSuccessPrefix}${file.name}"
                onReady(file, "application/pdf")
            }.onFailure { err ->
                _toastMessage.value = "${strings.exportErrorPrefix}${err.localizedMessage}"
            }
        }
    }

    fun exportDocx(onReady: (File, String) -> Unit) {
        val strings = Localization.getStrings(preferences.value.appLanguage)
        if (!isPremiumUser.value) {
            _toastMessage.value = strings.lockedTemplateNotice
            navigateTo(AppScreen.Subscription)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val mime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            val result = docxExporter.exportToDocx(_draftCv.value)
            _isBusy.value = false
            result.onSuccess { file ->
                _lastExportedFile.value = file to mime
                _toastMessage.value = "${strings.exportSuccessPrefix}${file.name}"
                onReady(file, mime)
            }.onFailure { err ->
                _toastMessage.value = "${strings.exportErrorPrefix}${err.localizedMessage}"
            }
        }
    }
}
