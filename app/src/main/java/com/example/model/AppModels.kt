package com.example.model

enum class CategoryId(val routeKey: String) {
    LERNPFAD("lernpfad"),
    NOTFALL("notfall"),
    SZENARIOS("szenarios"),
    SPEZIELLES("spezielles");

    companion object {
        fun fromKey(key: String): CategoryId =
            entries.find { it.routeKey == key } ?: LERNPFAD
    }
}

data class CategoryInfo(
    val id: CategoryId,
    val label: String,
    val description: String,
    val icon: String,
    val colorHex: Long,
    val colorDarkHex: Long,
    val tintHex: Long
)

enum class ShopItemType {
    FRAME,
    THEME
}

data class ShopItem(
    val id: String,
    val type: ShopItemType,
    val name: String,
    val description: String,
    val price: Int,
    val proOnly: Boolean = false,
    val preview: String
)

enum class ExperienceLevel(val key: String, val label: String, val desc: String, val emoji: String) {
    NONE("none", "Keine Erfahrung", "Ich fange bei Null an", "🌱"),
    NORMAL("normal", "Normal", "Ich kenne die Grundlagen", "🙂"),
    PRO("pro", "Erste-Hilfe-Profi", "Ich habe bereits Erfahrung", "🚑");

    companion object {
        fun fromKey(key: String?): ExperienceLevel =
            entries.find { it.key == key } ?: NONE
    }
}

enum class LearningPath(val key: String) {
    STANDARD("standard"),
    PERSONALIZED("personalized");

    companion object {
        fun fromKey(key: String?): LearningPath =
            entries.find { it.key == key } ?: STANDARD
    }
}

enum class PushPermissionStatus(val key: String) {
    UNASKED("unasked"),
    GRANTED("granted"),
    DISMISSED("dismissed"),
    LATER("later");

    companion object {
        fun fromKey(key: String?): PushPermissionStatus =
            entries.find { it.key == key } ?: UNASKED
    }
}

data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val icon: String
)

data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val avatarUri: String? = null,
    val isPro: Boolean = false,
    val experienceLevel: ExperienceLevel = ExperienceLevel.NONE,
    val learningPath: LearningPath = LearningPath.STANDARD,
    val onboardingCompleted: Boolean = false,
    val signupSource: String? = null,
    val pushPermissionStatus: PushPermissionStatus = PushPermissionStatus.UNASKED,
    val pushPromptLessonCount: Int = 0
)

data class ProgressState(
    val completion: Float = 0f,
    val points: Int = 0,
    val streak: Int = 0,
    val badges: Set<String> = emptySet(),
    val hearts: Int = MAX_HEARTS,
    val coins: Int = 0,
    val lastActive: String? = null,
    val completedLessons: List<String> = emptyList(),
    val claimedMissions: List<String> = emptyList(),
    val lastHeartRegenAtMillis: Long? = null,
    val inventory: List<String> = emptyList(),
    val equippedFrame: String? = null,
    val equippedTheme: String? = null
) {
    companion object {
        const val MAX_HEARTS = 5
        const val TOTAL_LESSONS = 30
        const val HEART_REGEN_MS = 3_600_000L
        const val HEART_REFILL_PRICE = 50
    }
}

enum class LigaTier(
    val key: String,
    val displayName: String,
    val emoji: String,
    val primaryHex: Long,
    val gradientStartHex: Long,
    val gradientEndHex: Long
) {
    BRONZE("bronze", "Bronze", "🥉", 0xFFCD7F32, 0xFFCD7F32, 0xFFA0522D),
    SILBER("silber", "Silber", "🥈", 0xFFA8A8A8, 0xFFC0C0C0, 0xFF888888),
    GOLD("gold", "Gold", "🥇", 0xFFFFD700, 0xFFFFD700, 0xFFFFA500),
    PLATIN("platin", "Platin", "💠", 0xFF00BFFF, 0xFF00BFFF, 0xFF007BFF),
    DIAMANT("diamant", "Diamant", "💎", 0xFF9B59B6, 0xFF9B59B6, 0xFF1CB0F6);

    fun nextTier(): LigaTier? = entries.getOrNull(ordinal + 1)
    fun prevTier(): LigaTier? = entries.getOrNull(ordinal - 1)
}

enum class ZoneType {
    PROMOTION,
    STAY,
    RELEGATION
}

data class LeaderboardEntry(
    val userId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val weeklyXp: Int,
    val position: Int,
    val isMe: Boolean = false
)

data class LeagueStatus(
    val tier: LigaTier = LigaTier.BRONZE,
    val weeklyXp: Int = 0,
    val seasonEndMillis: Long = System.currentTimeMillis() + 5L * 86_400_000L
)

data class BlogArticle(
    val id: String,
    val tag: String,
    val tagColorHex: Long,
    val date: String,
    val readTime: String,
    val title: String,
    val summary: String,
    val body: String
)
