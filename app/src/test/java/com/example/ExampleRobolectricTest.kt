package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.PlaceholderAiRepository
import com.example.export.DocxCvExporter
import com.example.i18n.Localization
import com.example.model.AppLanguage
import com.example.model.CvJsonMapper
import com.example.model.CvProfile
import com.example.model.CvTemplateLibrary
import com.example.model.EducationItem
import com.example.model.ExperienceItem
import com.example.model.SkillItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.zip.ZipFile

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name and ownership strings are valid`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("MD Elite CV", appName)

        AppLanguage.entries.forEach { lang ->
            val strings = Localization.getStrings(lang)
            assertEquals("MD ELITE CV", strings.brandTitle)
            assertTrue(strings.founderLine.isNotBlank())
            assertTrue(strings.createNewCv.isNotBlank())
        }
        assertTrue(AppLanguage.KURDISH.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)
    }

    @Test
    fun `template library provides 100 distinct trilingual templates across all categories and layouts`() {
        val all = CvTemplateLibrary.allTemplates
        assertEquals("Expected exactly 100 templates, found ${all.size}", 100, all.size)
        assertEquals("Template IDs must be unique", 100, all.map { it.id }.distinct().size)

        all.forEach { t ->
            assertTrue("Missing nameEn for ${t.id}", t.nameEn.isNotBlank())
            assertTrue("Missing nameKu for ${t.id}", t.nameKu.isNotBlank())
            assertTrue("Missing nameAr for ${t.id}", t.nameAr.isNotBlank())
            assertTrue("Missing subtitleEn for ${t.id}", t.subtitleEn.isNotBlank())
            assertTrue("Missing subtitleKu for ${t.id}", t.subtitleKu.isNotBlank())
            assertTrue("Missing subtitleAr for ${t.id}", t.subtitleAr.isNotBlank())
        }

        com.example.model.TemplateCategory.entries
            .filter { it != com.example.model.TemplateCategory.ALL }
            .forEach { category ->
                val inCat = all.filter { it.category == category }
                assertTrue("Category $category should have >= 7 templates, got ${inCat.size}", inCat.size >= 7)
                assertTrue("Category $category should have at least 1 Free template", inCat.any { !it.isPremium })
            }

        assertEquals(
            "All 10 layout styles should be represented",
            com.example.model.TemplateLayoutStyle.entries.size,
            all.map { it.layoutStyle }.distinct().size
        )
        assertEquals(
            "All 5 header accent styles should be represented",
            com.example.model.HeaderAccentStyle.entries.size,
            all.map { it.accentStyle }.distinct().size
        )

        assertTrue(Localization.getStrings(AppLanguage.ENGLISH).searchTemplatesHint.contains("100"))
        assertTrue(Localization.getStrings(AppLanguage.KURDISH).searchTemplatesHint.contains("١٠٠"))
        assertTrue(Localization.getStrings(AppLanguage.ARABIC).searchTemplatesHint.contains("100"))
    }

    @Test
    fun `cv json mapper round trips full profile`() {
        val sample = CvProfile(
            id = "cv_1",
            cvLanguage = AppLanguage.KURDISH,
            templateId = "executive_gold",
            fullName = "ئاراس کەریم",
            professionalTitle = "ئەندازیاری سۆفتوێر",
            phone = "+9647501234567",
            email = "aras@example.com",
            location = "Erbil",
            summary = "پوختەی کارامەیی",
            experience = listOf(ExperienceItem(jobTitle = "Developer", company = "Tech Co", period = "2022-2026")),
            education = listOf(EducationItem(degree = "BSc", institution = "Salahaddin University")),
            skills = listOf(SkillItem(name = "Kotlin", level = 5))
        )
        val json = CvJsonMapper.toJson(sample)
        val restored = CvJsonMapper.fromJson(json)
        assertEquals(sample.fullName, restored.fullName)
        assertEquals(AppLanguage.KURDISH, restored.cvLanguage)
        assertEquals(1, restored.experience.size)
        assertEquals(1, restored.education.size)
        assertEquals("Kotlin", restored.skills.first().name)
    }

    @Test
    fun `placeholder ai repository flags placeholder notice and scores real profile`() = runTest {
        val ai = PlaceholderAiRepository()
        val sample = CvProfile(
            fullName = "Sara Ahmed",
            professionalTitle = "Software Engineer",
            email = "sara@example.com",
            phone = "+9647700000000",
            summary = "Experienced mobile engineer delivering scalable Android applications.",
            skills = listOf(SkillItem(name = "Kotlin"), SkillItem(name = "Compose"), SkillItem(name = "Room"), SkillItem(name = "Git")),
            experience = listOf(ExperienceItem(jobTitle = "Android Developer", company = "Acme"))
        )
        val result = ai.analyzeQualityAndAts(sample)
        assertTrue(result.isPlaceholder)
        assertTrue(result.notice.contains("Firebase"))
        assertTrue(result.data.overallScore in 50..100)
    }

    @Test
    fun `docx exporter generates valid RTL kurdish document`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sample = CvProfile(
            cvLanguage = AppLanguage.KURDISH,
            templateId = "executive_gold",
            fullName = "هێمن عەلی",
            professionalTitle = "مامۆستای زانکۆ",
            email = "hemin@example.com",
            summary = "مامۆستا و توێژەر\u0001 لە بواری زانستە کۆمپیوتەرییەکان.",
            skills = listOf(SkillItem(name = "وانەوتنەوە"), SkillItem(name = "توێژینەوە"))
        )

        val docxResult = DocxCvExporter(context).exportToDocx(sample)
        assertTrue(docxResult.isSuccess)
        val docxFile = docxResult.getOrThrow()
        assertTrue(docxFile.exists() && docxFile.length() > 500)
        assertTrue("Filename should preserve Kurdish letters", docxFile.name.contains("هێمن"))
        assertTrue("Filename should end with .docx", docxFile.name.endsWith(".docx"))

        ZipFile(docxFile).use { zip ->
            val docXml = zip.getInputStream(zip.getEntry("word/document.xml")).bufferedReader().readText()
            assertTrue("DOCX must include RTL bidi tag for Kurdish", docXml.contains("<w:bidi/>"))
            assertTrue("DOCX must contain candidate name", docXml.contains("هێمن عەلی"))
            assertFalse("Illegal XML control char must be stripped", docXml.contains('\u0001'))
        }
    }

    @Test
    fun `app defaults to free always unlocked mode and supports password-gated owner room monetization`() = kotlinx.coroutines.runBlocking {
        val defaults = com.example.data.local.AppPreferences()
        assertFalse("Monetization must default to OFF so everything is free", defaults.monetizationEnabled)
        assertTrue("Owner password lock defaults to ON", defaults.ownerPinEnabled)
        assertEquals("$10 / 1 Year", defaults.subscriptionPriceLabel)
        assertEquals(
            com.example.data.local.hashOwnerPassword("123456OOpp"),
            defaults.ownerPasswordHash
        )

        AppLanguage.entries.forEach { lang ->
            val s = Localization.getStrings(lang)
            assertTrue(s.allUnlockedPlanLabel.isNotBlank())
            assertTrue(s.freeAlwaysBannerTitle.isNotBlank())
            assertTrue(s.monetizationControlTitle.isNotBlank())
            assertTrue(s.enterOwnerPinTitle.isNotBlank())
            assertTrue(s.ownerRoomTitle.isNotBlank())
            assertTrue(s.ownerRoomSubtitle.isNotBlank())
            assertTrue(s.ownerRoomUnlockedToast.isNotBlank())
            assertTrue(s.makeItMoneyBtn.isNotBlank())
            assertTrue(s.switchToFreeBtn.isNotBlank())
            assertTrue(s.lockOwnerRoomBtn.isNotBlank())
            assertTrue(s.newOwnerPasswordHint.isNotBlank())
            assertTrue(s.annualPassValidUntilLabel.isNotBlank())
            assertTrue(s.savePdfDirectly.isNotBlank())
            assertTrue(s.saveDocDirectly.isNotBlank())
            assertTrue(s.savedToDownloadsPrefix.isNotBlank())
            assertTrue(s.openFileLabel.isNotBlank())
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsManager = com.example.data.local.PreferencesManager(context)
        prefsManager.setMonetizationEnabled(true)
        prefsManager.setSubscriptionPriceLabel("$10 / 1 Year")
        prefsManager.setOwnerPasswordConfig(enabled = true, newPlainPassword = "CustomPass99")

        val updated = prefsManager.preferencesFlow.first()
        assertTrue(updated.monetizationEnabled)
        assertEquals("$10 / 1 Year", updated.subscriptionPriceLabel)
        assertTrue(updated.ownerPinEnabled)
        assertEquals(com.example.data.local.hashOwnerPassword("CustomPass99"), updated.ownerPasswordHash)

        // Restore default Free Always mode and default owner password
        prefsManager.setMonetizationEnabled(false)
        prefsManager.setPremiumExpiresAtMillis(0L)
        prefsManager.setOwnerPasswordConfig(enabled = true, newPlainPassword = "123456OOpp")
        val vm = com.example.viewmodel.MainViewModel(
            application = context as android.app.Application,
            prefsManager = prefsManager
        )

        suspend fun idleUntil(predicate: suspend () -> Boolean) {
            val deadline = System.currentTimeMillis() + 5000L
            while (System.currentTimeMillis() < deadline) {
                org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
                if (predicate()) return
                kotlinx.coroutines.delay(25)
            }
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
        }

        idleUntil { vm.preferences.value.ownerPasswordHash == com.example.data.local.hashOwnerPassword("123456OOpp") }
        assertTrue("All features should start unlocked by default", vm.isPremiumUser.value)
        assertFalse("Owner session must start locked", vm.isOwnerSessionVerified.value)
        assertFalse("Wrong password must be rejected", vm.verifyOwnerPin("wrongpass"))
        assertFalse("Owner session remains locked after wrong password", vm.isOwnerSessionVerified.value)
        assertTrue("Owner password must unlock Owner Room", vm.verifyOwnerPin("123456OOpp"))
        assertTrue("Owner session must be verified after unlocking", vm.isOwnerSessionVerified.value)

        idleUntil {
            val p = prefsManager.preferencesFlow.first()
            p.activeUserId == "founder_admin" && p.isAdminModeUnlocked
        }
        assertEquals("founder_admin", prefsManager.preferencesFlow.first().activeUserId)

        // Toggle monetization ("Make It Money") and lock Owner Room
        vm.setMonetizationEnabled(true)
        idleUntil { prefsManager.preferencesFlow.first().monetizationEnabled }
        assertTrue(prefsManager.preferencesFlow.first().monetizationEnabled)

        vm.lockOwnerRoom()
        assertFalse("Owner session must lock on exit", vm.isOwnerSessionVerified.value)
        idleUntil {
            val p = prefsManager.preferencesFlow.first()
            p.activeUserId == "local_user" && !p.isAdminModeUnlocked
        }
        assertEquals("local_user", prefsManager.preferencesFlow.first().activeUserId)

        // Simulate user purchasing the $10 / 1 Year unlock
        val beforeUpgrade = System.currentTimeMillis()
        vm.upgradeActiveAccountToPremium()
        idleUntil { prefsManager.preferencesFlow.first().premiumExpiresAtMillis > beforeUpgrade }
        val expiresAt = prefsManager.preferencesFlow.first().premiumExpiresAtMillis
        val minExpected = beforeUpgrade + (364L * 24L * 60L * 60L * 1000L)
        assertTrue("1-year pass should unlock for at least 364 days", expiresAt >= minExpected)
    }
}

