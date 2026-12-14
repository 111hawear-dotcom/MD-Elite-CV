package com.example.data.ai

import com.example.i18n.Localization
import com.example.model.AppLanguage
import com.example.model.CvProfile
import com.example.model.CvQualityReport
import com.example.model.ExperienceItem
import com.example.model.SkillItem
import kotlinx.coroutines.delay

/**
 * Placeholder implementation used when Firebase setup is declined.
 * Never fabricates qualifications or personal achievements; organizes and cleans
 * only the user's real entered data while clearly flagging placeholder status.
 */
class PlaceholderAiRepository : AiRepository {

    private fun noticeFor(lang: AppLanguage): String =
        Localization.getStrings(lang).aiNoticeBody

    override suspend fun polishFullCv(profile: CvProfile): AiResult<CvProfile> {
        delay(350)
        val lang = profile.cvLanguage
        val cleanedSummary = if (profile.summary.isBlank()) {
            buildSummaryFromRealData(profile)
        } else {
            cleanTypography(profile.summary)
        }
        val cleanedExperience = profile.experience.map { exp ->
            exp.copy(
                jobTitle = cleanSingleLine(exp.jobTitle),
                company = cleanSingleLine(exp.company),
                description = formatBulletLines(exp.description)
            )
        }
        val cleanedEducation = profile.education.map { edu ->
            edu.copy(
                degree = cleanSingleLine(edu.degree),
                institution = cleanSingleLine(edu.institution),
                fieldOfStudy = cleanSingleLine(edu.fieldOfStudy)
            )
        }
        val cleanedSkills = profile.skills
            .filter { it.name.isNotBlank() }
            .distinctBy { it.name.trim().lowercase() }
            .map { it.copy(name = cleanSingleLine(it.name)) }

        val updated = profile.copy(
            fullName = cleanSingleLine(profile.fullName),
            professionalTitle = cleanSingleLine(profile.professionalTitle),
            summary = cleanedSummary,
            experience = cleanedExperience,
            education = cleanedEducation,
            skills = cleanedSkills
        )
        val score = computeReport(updated).overallScore
        return AiResult(
            data = updated.copy(atsScore = score),
            isPlaceholder = true,
            notice = noticeFor(lang)
        )
    }

    override suspend fun generateSummary(profile: CvProfile): AiResult<String> {
        delay(250)
        val generated = buildSummaryFromRealData(profile)
        return AiResult(
            data = generated,
            isPlaceholder = true,
            notice = noticeFor(profile.cvLanguage)
        )
    }

    override suspend fun fixGrammarAndTone(text: String, language: AppLanguage): AiResult<String> {
        delay(200)
        val cleaned = cleanTypography(text)
        return AiResult(
            data = cleaned,
            isPlaceholder = true,
            notice = noticeFor(language)
        )
    }

    override suspend fun improveExperience(
        item: ExperienceItem,
        professionalTitle: String,
        language: AppLanguage
    ): AiResult<String> {
        delay(220)
        val base = item.description.ifBlank {
            when (language) {
                AppLanguage.KURDISH -> "جێبەجێکردنی ئەرکە سەرەکییەکان وەک ${item.jobTitle.ifBlank { professionalTitle }} لە ${item.company.ifBlank { "دامەزراوەکە" }}."
                AppLanguage.ARABIC -> "تنفيذ المهام والمسؤوليات الأساسية بصفتي ${item.jobTitle.ifBlank { professionalTitle }} في ${item.company.ifBlank { "المؤسسة" }}."
                AppLanguage.ENGLISH -> "Delivered core responsibilities as ${item.jobTitle.ifBlank { professionalTitle }} at ${item.company.ifBlank { "the organization" }}."
            }
        }
        return AiResult(
            data = formatBulletLines(base),
            isPlaceholder = true,
            notice = noticeFor(language)
        )
    }

    override suspend fun suggestSkills(
        professionalTitle: String,
        existingSkills: List<SkillItem>,
        language: AppLanguage
    ): AiResult<List<String>> {
        delay(200)
        val titleLower = professionalTitle.lowercase()
        val existingSet = existingSkills.map { it.name.trim().lowercase() }.toSet()

        val suggestions = when {
            listOf("software", "developer", "engineer", "it", "android", "web", "برمجة", "پەرەپێدەر", "ئەندازیار").any { it in titleLower } ->
                when (language) {
                    AppLanguage.KURDISH -> listOf("ئەندازیاری سۆفتوێر", "شیکاری سیستەم", "بەڕێوەبردنی داتابەیس", "Git و کۆنتڕۆڵی وەشان", "چارەسەرکردنی کێشە تەکنیکییەکان", "کارکردنی تیمی Agile")
                    AppLanguage.ARABIC -> listOf("هندسة البرمجيات", "تصميم الأنظمة", "إدارة قواعد البيانات", "التحكم بالإصدارات Git", "حل المشكلات التقنية", "منهجية Agile")
                    AppLanguage.ENGLISH -> listOf("System Architecture", "API Integration", "Database Design", "Git & CI/CD", "Automated Testing", "Agile Collaboration")
                }
            listOf("teacher", "lecturer", "educator", "professor", "مامۆستا", "معلم", "أستاذ").any { it in titleLower } ->
                when (language) {
                    AppLanguage.KURDISH -> listOf("پلاندانانی وانە", "بەڕێوەبردنی پۆل", "هەڵسەنگاندنی خوێندکار", "تەکنەلۆژیای پەروەردەیی", "ئامادەکردنی مەنهەج", "ڕاهێنان و ڕێنمایی")
                    AppLanguage.ARABIC -> listOf("تخطيط المناهج", "إدارة الصف", "تقييم الطلبة", "التعليم الرقمي", "الإرشاد الأكاديمي", "مهارات العرض والتدريس")
                    AppLanguage.ENGLISH -> listOf("Curriculum Design", "Classroom Leadership", "Student Assessment", "Educational Technology", "Academic Mentoring", "Research Supervision")
                }
            listOf("doctor", "physician", "medical", "nurse", "pharmacist", "پزیشک", "طبيب").any { it in titleLower } ->
                when (language) {
                    AppLanguage.KURDISH -> listOf("دەستنیشانکردنی کلینیکی", "چاودێری نەخۆش", "سەلامەتی پزیشکی", "تۆماری تەندروستی ئەلیکترۆنی", "توێژینەوەی کلینیکی", "پەیوەندی لەگەڵ نەخۆش")
                    AppLanguage.ARABIC -> listOf("التشخيص السريري", "رعاية المرضى", "بروتوكولات السلامة الطبية", "السجلات الصحية الإلكترونية", "البحث السريري", "التواصل الطبي")
                    AppLanguage.ENGLISH -> listOf("Clinical Assessment", "Patient Care", "Evidence-Based Medicine", "Electronic Health Records", "Clinical Governance", "Multidisciplinary Care")
                }
            else ->
                when (language) {
                    AppLanguage.KURDISH -> listOf("بەڕێوەبردنی پڕۆژە", "پەیوەندییە پیشەییەکان", "شیکردنەوەی ستراتیژی", "ئامادەکردنی ڕاپۆرت", "کارکردن بە تیم", "ڕێکخستنی کات")
                    AppLanguage.ARABIC -> listOf("إدارة المشاريع", "التواصل المؤسسي", "التحليل الاستراتيجي", "إعداد التقارير", "العمل الجماعي", "إدارة الوقت")
                    AppLanguage.ENGLISH -> listOf("Project Management", "Strategic Planning", "Executive Communication", "Data Analysis", "Cross-Functional Leadership", "Problem Solving")
                }
        }.filterNot { it.lowercase() in existingSet }

        return AiResult(
            data = suggestions,
            isPlaceholder = true,
            notice = noticeFor(language)
        )
    }

    override suspend fun customizeForTargetJob(
        profile: CvProfile,
        jobDescription: String
    ): AiResult<CvProfile> {
        delay(250)
        val lang = profile.cvLanguage
        val keywords = extractKeywords(jobDescription)
        val baseSummary = profile.summary.ifBlank { buildSummaryFromRealData(profile) }
        val tailoredSummary = if (keywords.isNotEmpty()) {
            val kwLine = keywords.take(4).joinToString(", ")
            when (lang) {
                AppLanguage.KURDISH -> "$baseSummary\n• خاڵە هاوبەشەکان لەگەڵ کارە داواکراوەکە: $kwLine."
                AppLanguage.ARABIC -> "$baseSummary\n• مجالات التركيز المرتبطة بالوظيفة: $kwLine."
                AppLanguage.ENGLISH -> "$baseSummary\n• Aligned core focus areas: $kwLine."
            }
        } else {
            baseSummary
        }
        val updated = profile.copy(
            summary = tailoredSummary,
            targetJobDescription = jobDescription
        )
        return AiResult(
            data = updated.copy(atsScore = computeReport(updated).overallScore),
            isPlaceholder = true,
            notice = noticeFor(lang)
        )
    }

    override suspend fun analyzeQualityAndAts(profile: CvProfile): AiResult<CvQualityReport> {
        delay(220)
        return AiResult(
            data = computeReport(profile),
            isPlaceholder = true,
            notice = noticeFor(profile.cvLanguage)
        )
    }

    override suspend fun chat(
        question: String,
        profile: CvProfile?,
        uiLanguage: AppLanguage
    ): AiResult<String> {
        delay(250)
        val report = profile?.let { computeReport(it) }
        val reply = when (uiLanguage) {
            AppLanguage.KURDISH -> buildString {
                append("[وڵامی نموونەیی — پێویستی بە Firebase هەیە]\n\n")
                append("سەبارەت بە پرسیارەکەت (\"$question\"):\n")
                if (profile != null && report != null) {
                    append("• نمرەی ئێستای سیڤییەکەت (${profile.fullName.ifBlank { "بێ ناو" }}): ${report.overallScore}/100 (ATS: ${report.atsCompatibilityScore}/100).\n")
                    if (report.improvementTips.isNotEmpty()) {
                        append("• گرنگترین هەنگاوی داهاتوو: ${report.improvementTips.first()}\n")
                    }
                }
                append("• دڵنیابە لەوەی ناونیشانی پیشەیی، پوختەی کارامەیی و ئەزموونی کارەکانت بە ڕوونی و بە خاڵ نووسراون.")
            }
            AppLanguage.ARABIC -> buildString {
                append("[استجابة تجريبية منظمة — يتطلب تفعيل Firebase]\n\n")
                append("بخصوص سؤالك (\"$question\"):\n")
                if (profile != null && report != null) {
                    append("• تقييم سيرتك الحالية (${profile.fullName.ifBlank { "بدون اسم" }}): ${report.overallScore}/100 (توافق ATS: ${report.atsCompatibilityScore}/100).\n")
                    if (report.improvementTips.isNotEmpty()) {
                        append("• أهم خطوة للتحسين: ${report.improvementTips.first()}\n")
                    }
                }
                append("• استخدم أفعالاً مهنية واضحة، ورتّب الخبرات من الأحدث إلى الأقدم بدون مبالغة أو معلومات غير حقيقية.")
            }
            AppLanguage.ENGLISH -> buildString {
                append("[Structured Placeholder Response — Enable Firebase for Live Gemini AI]\n\n")
                append("Regarding \"$question\":\n")
                if (profile != null && report != null) {
                    append("• Current CV Score for ${profile.fullName.ifBlank { "your draft" }}: ${report.overallScore}/100 (ATS Match: ${report.atsCompatibilityScore}/100).\n")
                    if (report.improvementTips.isNotEmpty()) {
                        append("• Top priority improvement: ${report.improvementTips.first()}\n")
                    }
                }
                append("• Keep bullet points impact-oriented, verify dates and titles, and export an ATS-Clean A4 PDF when applying through online portals.")
            }
        }
        return AiResult(data = reply, isPlaceholder = true, notice = noticeFor(uiLanguage))
    }

    private fun buildSummaryFromRealData(profile: CvProfile): String {
        val name = profile.fullName.trim().ifBlank { "" }
        val title = profile.professionalTitle.trim()
        val expCount = profile.experience.size
        val topEdu = profile.education.firstOrNull()
        val topSkills = profile.skills.map { it.name.trim() }.filter { it.isNotBlank() }.take(5)

        return when (profile.cvLanguage) {
            AppLanguage.KURDISH -> buildString {
                if (title.isNotBlank()) append("$title ")
                if (name.isNotBlank() && title.isBlank()) append("$name ")
                append("خاوەنی ئەزموونی کارامەیی و وردبینی لە جێبەجێکردنی ئەرکە پیشەییەکاندا")
                if (expCount > 0) append(" بە بوونی $expCount ئەزموونی کاری تۆمارکراو")
                if (topEdu != null && topEdu.degree.isNotBlank()) {
                    append("، هەڵگری بڕوانامەی ${topEdu.degree}")
                    if (topEdu.institution.isNotBlank()) append(" لە ${topEdu.institution}")
                }
                if (topSkills.isNotEmpty()) {
                    append(". شارەزا لە بوارەکانی: ${topSkills.joinToString("، ")}")
                }
                append(".")
            }.trim()

            AppLanguage.ARABIC -> buildString {
                if (title.isNotBlank()) append("$title ")
                else if (name.isNotBlank()) append("$name ")
                append("متخصص يسعى لتقديم قيمة مهنية عالية")
                if (expCount > 0) append(" مدعوماً بـ $expCount خبرات عملية موثقة")
                if (topEdu != null && topEdu.degree.isNotBlank()) {
                    append("، وحاصل على ${topEdu.degree}")
                    if (topEdu.institution.isNotBlank()) append(" من ${topEdu.institution}")
                }
                if (topSkills.isNotEmpty()) {
                    append(". يمتلك كفاءة في: ${topSkills.joinToString("، ")}")
                }
                append(".")
            }.trim()

            AppLanguage.ENGLISH -> buildString {
                val rolePart = if (title.isNotBlank()) title else "Dedicated professional"
                append("$rolePart with a strong commitment to excellence")
                if (expCount > 0) append(" and $expCount documented professional role(s)")
                if (topEdu != null && topEdu.degree.isNotBlank()) {
                    append(", holding a ${topEdu.degree}")
                    if (topEdu.institution.isNotBlank()) append(" from ${topEdu.institution}")
                }
                if (topSkills.isNotEmpty()) {
                    append(". Core strengths include ${topSkills.joinToString(", ")}")
                }
                append(".")
            }.trim()
        }
    }

    private fun computeReport(profile: CvProfile): CvQualityReport {
        val lang = profile.cvLanguage
        var completeness = 0
        val strengths = mutableListOf<String>()
        val tips = mutableListOf<String>()

        if (profile.fullName.isNotBlank()) completeness += 12 else tips += tip(lang, "Add your full legal/professional name.", "ناوی تەواوت زیاد بکە.", "أضف اسمك الكامل.")
        if (profile.professionalTitle.isNotBlank()) {
            completeness += 12
            strengths += tip(lang, "Clear professional headline defined.", "ناونیشانی پیشەیی ڕوون دیاریکراوە.", "تم تحديد المسمى الوظيفي بوضوح.")
        } else {
            tips += tip(lang, "Add a specific professional title.", "ناونیشانێکی پیشەیی دیاریکراو زیاد بکە.", "أضف مسمى وظيفياً محدداً.")
        }
        if (profile.email.isNotBlank() && profile.phone.isNotBlank()) completeness += 12
        else tips += tip(lang, "Include both phone and professional email.", "ژمارەی مۆبایل و ئیمەیڵی پیشەیی بنووسە.", "أضف رقم الهاتف والبريد الإلكتروني.")

        if (profile.summary.length >= 40) {
            completeness += 15
            strengths += tip(lang, "Informative professional summary present.", "پوختەی پیشەیی گونجاو ئامادەیە.", "يوجد ملخص مهني جيد.")
        } else {
            tips += tip(lang, "Write a 2–4 sentence professional summary.", "پوختەیەکی پیشەیی ٢ بۆ ٤ ڕستە بنووسە.", "اكتب ملخصاً مهنياً من ٢ إلى ٤ جمل.")
        }

        if (profile.experience.isNotEmpty()) {
            completeness += 18
            strengths += tip(lang, "${profile.experience.size} work experience entry/entries added.", "${profile.experience.size} ئەزموونی کار زیادکراوە.", "تمت إضافة ${profile.experience.size} خبرات عملية.")
        } else {
            tips += tip(lang, "Add work experience, internships, or projects.", "ئەزموونی کار یان پڕۆژە زیاد بکە.", "أضف الخبرة العملية أو المشاريع.")
        }

        if (profile.education.isNotEmpty()) completeness += 12
        else tips += tip(lang, "Add your educational background.", "زانیاری خوێندن و بڕوانامە زیاد بکە.", "أضف مؤهلاتك العلمية.")

        if (profile.skills.size >= 4) {
            completeness += 12
            strengths += tip(lang, "Strong skill set (${profile.skills.size} skills).", "کۆمەڵێک کارامەیی بەهێز (${profile.skills.size}).", "قائمة مهارات قوية (${profile.skills.size}).")
        } else {
            tips += tip(lang, "Add at least 4–6 relevant skills for ATS matching.", "لانی کەم ٤–٦ کارامەیی زیاد بکە بۆ ATS.", "أضف ٤–٦ مهارات أساسية على الأقل للتوافق مع ATS.")
        }

        if (profile.languages.isNotEmpty()) completeness += 7
        completeness = completeness.coerceIn(0, 100)

        val jobKeywords = extractKeywords(profile.targetJobDescription)
        val profileCorpus = buildString {
            append(profile.professionalTitle).append(' ')
            append(profile.summary).append(' ')
            profile.skills.forEach { append(it.name).append(' ') }
            profile.experience.forEach { append(it.jobTitle).append(' ').append(it.description).append(' ') }
        }.lowercase()

        val missing = jobKeywords.filterNot { it.lowercase() in profileCorpus }.take(6)
        val atsScore = when {
            jobKeywords.isNotEmpty() -> {
                val matched = jobKeywords.size - missing.size
                val matchRatio = (matched.toFloat() / jobKeywords.size.coerceAtLeast(1))
                ((completeness * 0.65f) + (matchRatio * 35f)).toInt().coerceIn(20, 99)
            }
            else -> (completeness * 0.92f).toInt().coerceIn(15, 96)
        }
        val overall = ((completeness + atsScore) / 2).coerceIn(10, 99)

        return CvQualityReport(
            overallScore = overall,
            atsCompatibilityScore = atsScore,
            completenessScore = completeness,
            strengthPoints = strengths,
            improvementTips = tips,
            missingKeywords = missing,
            isPlaceholderNotice = true
        )
    }

    private fun extractKeywords(jobDescription: String): List<String> {
        if (jobDescription.isBlank()) return emptyList()
        val stopWords = setOf("and", "the", "with", "for", "that", "this", "from", "have", "will", "your", "team", "work", "years", "experience", "role", "skills")
        return jobDescription.split(Regex("[^\\p{L}0-9+#]+"))
            .map { it.trim() }
            .filter { it.length >= 3 && it.lowercase() !in stopWords }
            .distinctBy { it.lowercase() }
            .take(8)
    }

    private fun cleanSingleLine(input: String): String =
        input.trim().replace(Regex("\\s+"), " ")

    private fun cleanTypography(input: String): String =
        input.trim()
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")

    private fun formatBulletLines(input: String): String {
        val lines = input.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return ""
        return lines.joinToString("\n") { line ->
            val cleaned = line.removePrefix("•").removePrefix("-").removePrefix("*").trim()
            "• $cleaned"
        }
    }

    private fun tip(lang: AppLanguage, en: String, ku: String, ar: String): String = when (lang) {
        AppLanguage.KURDISH -> ku
        AppLanguage.ENGLISH -> en
        AppLanguage.ARABIC -> ar
    }
}
