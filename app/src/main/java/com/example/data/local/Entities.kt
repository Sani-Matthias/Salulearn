package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val completion: Float = 0f,
    val points: Int = 0,
    val streak: Int = 0,
    val badgesJson: String = "[]",
    val hearts: Int = 5,
    val coins: Int = 0,
    val lastActive: String? = null,
    val completedLessonsJson: String = "[]",
    val claimedMissionsJson: String = "[]",
    val lastHeartRegenAtMillis: Long? = null,
    val inventoryJson: String = "[]",
    val equippedFrame: String? = null,
    val equippedTheme: String? = null
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val userId: String,
    val email: String,
    val displayName: String,
    val avatarUri: String? = null,
    val isPro: Boolean = false,
    val experienceLevel: String = "none",
    val learningPath: String = "standard",
    val onboardingCompleted: Boolean = false,
    val signupSource: String? = null,
    val pushPermissionStatus: String = "unasked",
    val pushPromptLessonCount: Int = 0,
    val isLoggedIn: Boolean = false
)

@Entity(tableName = "league_entries")
data class LeagueEntryEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val weeklyXp: Int,
    val isCurrentUser: Boolean = false
)

@Entity(tableName = "league_meta")
data class LeagueMetaEntity(
    @PrimaryKey val id: Int = 1,
    val tierKey: String = "bronze",
    val seasonEndMillis: Long = System.currentTimeMillis() + 5L * 86_400_000L
)
