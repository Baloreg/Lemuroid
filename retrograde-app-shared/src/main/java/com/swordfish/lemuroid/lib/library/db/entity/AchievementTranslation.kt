package com.swordfish.lemuroid.lib.library.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "achievement_translations",
    indices = [
        Index(value = ["achievementId"], unique = true),
    ]
)
data class AchievementTranslation(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val achievementId: Long,
    val translatedTitle: String,
    val translatedDescription: String
)
