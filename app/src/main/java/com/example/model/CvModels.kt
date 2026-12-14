package com.example.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class PhotoShape {
    CIRCLE,
    ROUNDED,
    CLASSIC_SQUARE
}

enum class SubscriptionTier {
    FREE,
    PREMIUM
}

data class EducationItem(
    val id: String = UUID.randomUUID().toString(),
    val degree: String = "",
    val institution: String = "",
    val fieldOfStudy: String = "",
    val period: String = "",
    val details: String = ""
)

data class ExperienceItem(
    val id: String = UUID.randomUUID().toString(),
    val jobTitle: String = "",
    val company: String = "",
    val location: String = "",
    val period: String = "",
    val isCurrent: Boolean = false,
    val description: String = ""
)

data class SkillItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val level: Int = 4 // 1..5
)

data class LanguageProficiency(
    val id: String = UUID.randomUUID().toString(),
    val language: String = "",
    val proficiency: String = ""
)

data class CertificateItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val issuer: String = "",
    val year: String = ""
)

data class AchievementItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String = ""
)

data class ProjectItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val roleOrTech: String = "",
    val description: String = ""
)

data class VolunteerItem(
    val id: String = UUID.randomUUID().toString(),
    val role: String = "",
    val organization: String = "",
    val period: String = "",
    val description: String = ""
)

data class ReferenceItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val titleAndOrg: String = "",
    val contact: String = ""
)

data class CvProfile(
    val id: String = UUID.randomUUID().toString(),
    val ownerUserId: String = "local_user",
    val cvLanguage: AppLanguage = AppLanguage.ENGLISH,
    val templateId: String = "executive_gold",
    val fullName: String = "",
    val professionalTitle: String = "",
    val photoPath: String? = null,
    val showPhoto: Boolean = true,
    val photoShape: PhotoShape = PhotoShape.CIRCLE,
    val phone: String = "",
    val email: String = "",
    val location: String = "",
    val summary: String = "",
    val education: List<EducationItem> = emptyList(),
    val experience: List<ExperienceItem> = emptyList(),
    val skills: List<SkillItem> = emptyList(),
    val languages: List<LanguageProficiency> = emptyList(),
    val certificates: List<CertificateItem> = emptyList(),
    val achievements: List<AchievementItem> = emptyList(),
    val projects: List<ProjectItem> = emptyList(),
    val volunteer: List<VolunteerItem> = emptyList(),
    val references: List<ReferenceItem> = emptyList(),
    val additionalInfo: String = "",
    val targetJobDescription: String = "",
    val atsScore: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class CvQualityReport(
    val overallScore: Int,
    val atsCompatibilityScore: Int,
    val completenessScore: Int,
    val strengthPoints: List<String>,
    val improvementTips: List<String>,
    val missingKeywords: List<String>,
    val isPlaceholderNotice: Boolean = true
)

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis()
)

object CvJsonMapper {
    fun toJson(profile: CvProfile): String {
        val root = JSONObject()
        root.put("id", profile.id)
        root.put("ownerUserId", profile.ownerUserId)
        root.put("cvLanguage", profile.cvLanguage.code)
        root.put("templateId", profile.templateId)
        root.put("fullName", profile.fullName)
        root.put("professionalTitle", profile.professionalTitle)
        root.put("photoPath", profile.photoPath ?: "")
        root.put("showPhoto", profile.showPhoto)
        root.put("photoShape", profile.photoShape.name)
        root.put("phone", profile.phone)
        root.put("email", profile.email)
        root.put("location", profile.location)
        root.put("summary", profile.summary)
        root.put("additionalInfo", profile.additionalInfo)
        root.put("targetJobDescription", profile.targetJobDescription)
        root.put("atsScore", profile.atsScore)
        root.put("updatedAtMillis", profile.updatedAtMillis)

        root.put("education", JSONArray().apply {
            profile.education.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("degree", it.degree); put("institution", it.institution)
                    put("fieldOfStudy", it.fieldOfStudy); put("period", it.period); put("details", it.details)
                })
            }
        })
        root.put("experience", JSONArray().apply {
            profile.experience.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("jobTitle", it.jobTitle); put("company", it.company)
                    put("location", it.location); put("period", it.period)
                    put("isCurrent", it.isCurrent); put("description", it.description)
                })
            }
        })
        root.put("skills", JSONArray().apply {
            profile.skills.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("level", it.level)
                })
            }
        })
        root.put("languages", JSONArray().apply {
            profile.languages.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("language", it.language); put("proficiency", it.proficiency)
                })
            }
        })
        root.put("certificates", JSONArray().apply {
            profile.certificates.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("issuer", it.issuer); put("year", it.year)
                })
            }
        })
        root.put("achievements", JSONArray().apply {
            profile.achievements.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("description", it.description)
                })
            }
        })
        root.put("projects", JSONArray().apply {
            profile.projects.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("title", it.title); put("roleOrTech", it.roleOrTech); put("description", it.description)
                })
            }
        })
        root.put("volunteer", JSONArray().apply {
            profile.volunteer.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("role", it.role); put("organization", it.organization)
                    put("period", it.period); put("description", it.description)
                })
            }
        })
        root.put("references", JSONArray().apply {
            profile.references.forEach {
                put(JSONObject().apply {
                    put("id", it.id); put("name", it.name); put("titleAndOrg", it.titleAndOrg); put("contact", it.contact)
                })
            }
        })
        return root.toString()
    }

    fun fromJson(json: String): CvProfile {
        val root = JSONObject(json)
        val photoRaw = root.optString("photoPath", "")
        return CvProfile(
            id = root.optString("id", UUID.randomUUID().toString()),
            ownerUserId = root.optString("ownerUserId", "local_user"),
            cvLanguage = AppLanguage.fromCode(root.optString("cvLanguage", "en")),
            templateId = root.optString("templateId", "executive_gold"),
            fullName = root.optString("fullName", ""),
            professionalTitle = root.optString("professionalTitle", ""),
            photoPath = photoRaw.takeIf { it.isNotBlank() },
            showPhoto = root.optBoolean("showPhoto", true),
            photoShape = PhotoShape.entries.firstOrNull { it.name == root.optString("photoShape") } ?: PhotoShape.CIRCLE,
            phone = root.optString("phone", ""),
            email = root.optString("email", ""),
            location = root.optString("location", ""),
            summary = root.optString("summary", ""),
            additionalInfo = root.optString("additionalInfo", ""),
            targetJobDescription = root.optString("targetJobDescription", ""),
            atsScore = root.optInt("atsScore", 0),
            updatedAtMillis = root.optLong("updatedAtMillis", System.currentTimeMillis()),
            education = parseArray(root.optJSONArray("education")) { o ->
                EducationItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    degree = o.optString("degree", ""),
                    institution = o.optString("institution", ""),
                    fieldOfStudy = o.optString("fieldOfStudy", ""),
                    period = o.optString("period", ""),
                    details = o.optString("details", "")
                )
            },
            experience = parseArray(root.optJSONArray("experience")) { o ->
                ExperienceItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    jobTitle = o.optString("jobTitle", ""),
                    company = o.optString("company", ""),
                    location = o.optString("location", ""),
                    period = o.optString("period", ""),
                    isCurrent = o.optBoolean("isCurrent", false),
                    description = o.optString("description", "")
                )
            },
            skills = parseArray(root.optJSONArray("skills")) { o ->
                SkillItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    name = o.optString("name", ""),
                    level = o.optInt("level", 4).coerceIn(1, 5)
                )
            },
            languages = parseArray(root.optJSONArray("languages")) { o ->
                LanguageProficiency(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    language = o.optString("language", ""),
                    proficiency = o.optString("proficiency", "")
                )
            },
            certificates = parseArray(root.optJSONArray("certificates")) { o ->
                CertificateItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    title = o.optString("title", ""),
                    issuer = o.optString("issuer", ""),
                    year = o.optString("year", "")
                )
            },
            achievements = parseArray(root.optJSONArray("achievements")) { o ->
                AchievementItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    title = o.optString("title", ""),
                    description = o.optString("description", "")
                )
            },
            projects = parseArray(root.optJSONArray("projects")) { o ->
                ProjectItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    title = o.optString("title", ""),
                    roleOrTech = o.optString("roleOrTech", ""),
                    description = o.optString("description", "")
                )
            },
            volunteer = parseArray(root.optJSONArray("volunteer")) { o ->
                VolunteerItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    role = o.optString("role", ""),
                    organization = o.optString("organization", ""),
                    period = o.optString("period", ""),
                    description = o.optString("description", "")
                )
            },
            references = parseArray(root.optJSONArray("references")) { o ->
                ReferenceItem(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    name = o.optString("name", ""),
                    titleAndOrg = o.optString("titleAndOrg", ""),
                    contact = o.optString("contact", "")
                )
            }
        )
    }

    private inline fun <T> parseArray(arr: JSONArray?, mapper: (JSONObject) -> T): List<T> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            arr.optJSONObject(i)?.let(mapper)
        }
    }
}
