package com.example.data.local

import android.content.Context
import android.net.Uri
import com.example.model.CvJsonMapper
import com.example.model.CvProfile
import com.example.model.CvTemplateLibrary
import com.example.model.SubscriptionTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class CvRepository(
    private val context: Context,
    private val db: AppDatabase = AppDatabase.getInstance(context)
) {
    private val cvDao = db.cvDao()
    private val accountDao = db.userAccountDao()
    private val templateConfigDao = db.templateConfigDao()

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            if (accountDao.getAccount("local_user") == null) {
                accountDao.upsertAccount(
                    UserAccountEntity(
                        uid = "local_user",
                        displayName = "Standard Member",
                        email = "member@mdelitecv.com",
                        tier = SubscriptionTier.FREE.name,
                        role = "USER",
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
            if (accountDao.getAccount("founder_admin") == null) {
                accountDao.upsertAccount(
                    UserAccountEntity(
                        uid = "founder_admin",
                        displayName = "Mohammed Dawood Ali",
                        email = "founder@mdelitecv.com",
                        tier = SubscriptionTier.PREMIUM.name,
                        role = "ADMIN",
                        createdAtMillis = System.currentTimeMillis() + 1L
                    )
                )
            }
            val defaults = CvTemplateLibrary.allTemplates.map { t ->
                TemplateConfigEntity(
                    templateId = t.id,
                    isPremium = t.isPremium,
                    isEnabled = true
                )
            }
            templateConfigDao.insertAllIgnore(defaults)
        }
    }

    fun observeCvsForUser(userId: String): Flow<List<CvProfile>> =
        cvDao.observeCvsByUser(userId).map { list ->
            list.mapNotNull { entity ->
                runCatching { CvJsonMapper.fromJson(entity.payloadJson) }.getOrNull()
            }
        }

    fun observeAllAccounts(): Flow<List<UserAccountEntity>> = accountDao.observeAllAccounts()

    fun observeAccount(uid: String): Flow<UserAccountEntity?> = accountDao.observeAccount(uid)

    fun observeTemplateConfigs(): Flow<Map<String, TemplateConfigEntity>> =
        templateConfigDao.observeConfigs().map { list -> list.associateBy { it.templateId } }

    suspend fun saveCv(profile: CvProfile): CvProfile {
        val updated = profile.copy(updatedAtMillis = System.currentTimeMillis())
        val entity = CvEntity(
            id = updated.id,
            ownerUserId = updated.ownerUserId,
            fullName = updated.fullName,
            professionalTitle = updated.professionalTitle,
            cvLanguageCode = updated.cvLanguage.code,
            templateId = updated.templateId,
            payloadJson = CvJsonMapper.toJson(updated),
            atsScore = updated.atsScore,
            updatedAtMillis = updated.updatedAtMillis
        )
        cvDao.upsertCv(entity)
        return updated
    }

    suspend fun deleteCv(cvId: String) {
        cvDao.deleteCvById(cvId)
    }

    suspend fun duplicateCv(original: CvProfile): CvProfile {
        val copy = original.copy(
            id = UUID.randomUUID().toString(),
            fullName = "${original.fullName} (Copy)",
            updatedAtMillis = System.currentTimeMillis()
        )
        return saveCv(copy)
    }

    suspend fun countUserCvs(userId: String): Int = cvDao.countUserCvs(userId)

    suspend fun updateAccountProfile(uid: String, name: String, email: String) {
        accountDao.updateProfile(uid, name, email)
    }

    suspend fun updateAccountTier(uid: String, tier: SubscriptionTier) {
        accountDao.updateTier(uid, tier.name)
    }

    suspend fun updateTemplateConfig(config: TemplateConfigEntity) {
        templateConfigDao.upsertConfig(config)
    }

    suspend fun importUserPhoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "cv_photos").apply { mkdirs() }
            val target = File(dir, "photo_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                }
            }
            target.absolutePath
        }.getOrNull()
    }
}
