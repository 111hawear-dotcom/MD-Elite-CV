package com.example.data.ai

import com.example.model.AppLanguage
import com.example.model.CvProfile
import com.example.model.CvQualityReport
import com.example.model.ExperienceItem
import com.example.model.SkillItem

data class AiResult<T>(
    val data: T,
    val isPlaceholder: Boolean = true,
    val notice: String = ""
)

interface AiRepository {
    suspend fun polishFullCv(profile: CvProfile): AiResult<CvProfile>
    suspend fun generateSummary(profile: CvProfile): AiResult<String>
    suspend fun fixGrammarAndTone(text: String, language: AppLanguage): AiResult<String>
    suspend fun improveExperience(item: ExperienceItem, professionalTitle: String, language: AppLanguage): AiResult<String>
    suspend fun suggestSkills(professionalTitle: String, existingSkills: List<SkillItem>, language: AppLanguage): AiResult<List<String>>
    suspend fun customizeForTargetJob(profile: CvProfile, jobDescription: String): AiResult<CvProfile>
    suspend fun analyzeQualityAndAts(profile: CvProfile): AiResult<CvQualityReport>
    suspend fun chat(question: String, profile: CvProfile?, uiLanguage: AppLanguage): AiResult<String>
}
