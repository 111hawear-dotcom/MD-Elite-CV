package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cvs")
data class CvEntity(
    @PrimaryKey val id: String,
    val ownerUserId: String,
    val fullName: String,
    val professionalTitle: String,
    val cvLanguageCode: String,
    val templateId: String,
    val payloadJson: String,
    val atsScore: Int,
    val updatedAtMillis: Long
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val uid: String,
    val displayName: String,
    val email: String,
    val tier: String, // "FREE" or "PREMIUM"
    val role: String, // "USER" or "ADMIN"
    val createdAtMillis: Long
)

@Entity(tableName = "template_configs")
data class TemplateConfigEntity(
    @PrimaryKey val templateId: String,
    val isPremium: Boolean,
    val isEnabled: Boolean
)
