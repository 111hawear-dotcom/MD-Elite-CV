package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CvDao {
    @Query("SELECT * FROM cvs WHERE ownerUserId = :userId ORDER BY updatedAtMillis DESC")
    fun observeCvsByUser(userId: String): Flow<List<CvEntity>>

    @Query("SELECT * FROM cvs ORDER BY updatedAtMillis DESC")
    fun observeAllCvs(): Flow<List<CvEntity>>

    @Query("SELECT * FROM cvs WHERE id = :id LIMIT 1")
    suspend fun getCvById(id: String): CvEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCv(cv: CvEntity)

    @Query("DELETE FROM cvs WHERE id = :id")
    suspend fun deleteCvById(id: String)

    @Query("SELECT COUNT(*) FROM cvs WHERE ownerUserId = :userId")
    suspend fun countUserCvs(userId: String): Int
}

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts ORDER BY createdAtMillis ASC")
    fun observeAllAccounts(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE uid = :uid LIMIT 1")
    fun observeAccount(uid: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE uid = :uid LIMIT 1")
    suspend fun getAccount(uid: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: UserAccountEntity)

    @Query("UPDATE user_accounts SET tier = :tier WHERE uid = :uid")
    suspend fun updateTier(uid: String, tier: String)

    @Query("UPDATE user_accounts SET displayName = :name, email = :email WHERE uid = :uid")
    suspend fun updateProfile(uid: String, name: String, email: String)
}

@Dao
interface TemplateConfigDao {
    @Query("SELECT * FROM template_configs")
    fun observeConfigs(): Flow<List<TemplateConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: TemplateConfigEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(configs: List<TemplateConfigEntity>)
}
