package com.swordfish.lemuroid.lib.library.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.swordfish.lemuroid.lib.library.db.entity.AchievementTranslation

@Dao
interface AchievementTranslationDao {
    @Query("SELECT * FROM achievement_translations WHERE achievementId = :achievementId")
    suspend fun selectByAchievementId(achievementId: Long): AchievementTranslation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(translation: AchievementTranslation)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(translations: List<AchievementTranslation>)

    @Query("DELETE FROM achievement_translations WHERE achievementId = :achievementId")
    suspend fun deleteByAchievementId(achievementId: Long)

    @Query("DELETE FROM achievement_translations")
    suspend fun deleteAll()
}

