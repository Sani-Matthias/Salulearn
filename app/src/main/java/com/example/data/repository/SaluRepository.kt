package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.LeagueDao
import com.example.data.local.LeagueEntryEntity
import com.example.data.local.LeagueMetaEntity
import com.example.data.local.ProfileDao
import com.example.data.local.ProgressDao
import com.example.data.local.SaluDatabase
import com.example.data.local.UserProfileEntity
import com.example.data.local.UserProgressEntity
import com.example.model.ExperienceLevel
import com.example.model.LeaderboardEntry
import com.example.model.LearningPath
import com.example.model.LeagueStatus
import com.example.model.LigaTier
import com.example.model.ProgressState
import com.example.model.PushPermissionStatus
import com.example.model.ShopItem
import com.example.model.ShopItemType
import com.example.model.UserProfile
import com.example.model.ZoneType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID

class SaluRepository(
    private val database: SaluDatabase,
    private val progressDao: ProgressDao,
    private val profileDao: ProfileDao,
    private val leagueDao: LeagueDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    // Every read-modify-write runs in a transaction so concurrent writers
    // (e.g. the 1s heart regen ticker) cannot overwrite a sign-out with stale data.
    private suspend fun <T> tx(block: suspend () -> T): T = database.withTransaction { block() }

    val progressFlow: Flow<ProgressState> = progressDao.observeProgress().map { entity ->
        entity?.toDomain() ?: ProgressState()
    }

    val profileFlow: Flow<UserProfile?> = profileDao.observeProfile().map { entity ->
        if (entity != null && entity.isLoggedIn) entity.toDomain() else null
    }

    val leaderboardFlow: Flow<List<LeaderboardEntry>> = leagueDao.observeEntries().map { list ->
        list.mapIndexed { idx, e ->
            LeaderboardEntry(
                userId = e.userId,
                displayName = e.displayName,
                avatarUrl = e.avatarUrl,
                weeklyXp = e.weeklyXp,
                position = idx + 1,
                isMe = e.isCurrentUser
            )
        }
    }

    val leagueStatusFlow: Flow<LeagueStatus> = combine(
        leagueDao.observeMeta(),
        leagueDao.observeEntries()
    ) { meta, entries ->
        val tier = LigaTier.entries.find { it.key == meta?.tierKey } ?: LigaTier.BRONZE
        val me = entries.find { it.isCurrentUser }
        LeagueStatus(
            tier = tier,
            weeklyXp = me?.weeklyXp ?: 0,
            seasonEndMillis = meta?.seasonEndMillis ?: (System.currentTimeMillis() + 5L * 86_400_000L)
        )
    }

    suspend fun ensureInitialized() {
        if (progressDao.getProgressOnce() == null) {
            progressDao.upsertProgress(ProgressState().toEntity())
        }
        if (leagueDao.countEntries() == 0) {
            leagueDao.insertAllEntries(defaultDemoCompetitors())
            leagueDao.upsertMeta(LeagueMetaEntity())
        }
        refreshStreakAndRegen()
    }

    suspend fun refreshStreakAndRegen(): Unit = tx {
        val current = progressDao.getProgressOnce()?.toDomain() ?: ProgressState()
        val (newStreak, isNewDay) = calculateStreak(current.lastActive, current.streak)
        val afterStreak = if (isNewDay) {
            current.copy(streak = newStreak, lastActive = LocalDate.now().toString())
        } else {
            current
        }
        val afterRegen = applyHeartRegen(afterStreak)
        if (afterRegen != current) {
            progressDao.upsertProgress(afterRegen.toEntity())
        }
    }

    suspend fun applyHeartRegenTick(): Unit = tx {
        val current = progressDao.getProgressOnce()?.toDomain() ?: return@tx
        val regenerated = applyHeartRegen(current)
        if (regenerated != current) {
            progressDao.upsertProgress(regenerated.toEntity())
        }
    }

    /** Persists a lost heart immediately (on every wrong answer), like loseHeart() in the web app. */
    /** Returns the remaining hearts, or null for Pro users (unlimited hearts). */
    suspend fun loseHeart(): Int? = tx {
        val current = applyHeartRegen(progressDao.getProgressOnce()?.toDomain() ?: ProgressState())
        val isPro = profileDao.getProfileOnce()?.takeIf { it.isLoggedIn }?.isPro == true
        if (isPro) return@tx null
        val hearts = (current.hearts - 1).coerceAtLeast(0)
        val lastRegen = if (hearts < ProgressState.MAX_HEARTS && current.lastHeartRegenAtMillis == null) {
            System.currentTimeMillis()
        } else {
            current.lastHeartRegenAtMillis
        }
        progressDao.upsertProgress(current.copy(hearts = hearts, lastHeartRegenAtMillis = lastRegen).toEntity())
        hearts
    }

    /** Refills all hearts for coins. Returns false if hearts are already full or coins are insufficient. */
    suspend fun buyHeartRefill(): Boolean = tx {
        val current = applyHeartRegen(progressDao.getProgressOnce()?.toDomain() ?: ProgressState())
        val price = ProgressState.HEART_REFILL_PRICE
        if (current.hearts >= ProgressState.MAX_HEARTS || current.coins < price) return@tx false
        progressDao.upsertProgress(
            current.copy(
                hearts = ProgressState.MAX_HEARTS,
                lastHeartRegenAtMillis = null,
                coins = current.coins - price
            ).toEntity()
        )
        true
    }

    suspend fun completeLesson(lessonId: String, xpReward: Int): Unit = tx {
        // Hearts were already deducted via loseHeart(); just apply pending regen.
        val current = applyHeartRegen(progressDao.getProgressOnce()?.toDomain() ?: ProgressState())
        if (current.completedLessons.contains(lessonId)) return@tx

        val isPro = profileDao.getProfileOnce()?.takeIf { it.isLoggedIn }?.isPro == true
        val completedLessons = current.completedLessons + lessonId
        val completion = completedLessons.size.toFloat() / ProgressState.TOTAL_LESSONS.toFloat()
        val gainedXp = if (isPro) (xpReward * 1.5f).toInt() else xpReward
        val points = current.points + gainedXp
        val hearts = current.hearts
        val coins = current.coins + (gainedXp / 5)
        val (streak, isNewDay) = calculateStreak(current.lastActive, current.streak)
        val today = LocalDate.now().toString()

        val updated = current.copy(
            completedLessons = completedLessons,
            completion = completion,
            points = points,
            coins = coins,
            streak = streak,
            lastActive = if (isNewDay) today else current.lastActive,
            badges = checkBadges(current.badges, points, streak, completedLessons.size, completion, hearts)
        )
        progressDao.upsertProgress(updated.toEntity())
        addLeagueXp(gainedXp)
    }

    suspend fun addTrainingXp(xp: Int): Unit = tx {
        if (xp <= 0) return@tx
        val current = progressDao.getProgressOnce()?.toDomain() ?: ProgressState()
        val isPro = profileDao.getProfileOnce()?.takeIf { it.isLoggedIn }?.isPro == true
        val gainedXp = if (isPro) (xp * 1.5f).toInt() else xp
        val points = current.points + gainedXp
        val coins = current.coins + (gainedXp / 5)
        val updated = current.copy(
            points = points,
            coins = coins,
            badges = checkBadges(current.badges, points, current.streak, current.completedLessons.size, current.completion, current.hearts)
        )
        progressDao.upsertProgress(updated.toEntity())
        addLeagueXp(gainedXp)
    }

    suspend fun purchaseItem(item: ShopItem): Boolean = tx {
        val current = progressDao.getProgressOnce()?.toDomain() ?: ProgressState()
        if (current.inventory.contains(item.id) || item.proOnly || current.coins < item.price) {
            return@tx false
        }
        val updated = current.copy(
            coins = current.coins - item.price,
            inventory = current.inventory + item.id
        )
        progressDao.upsertProgress(updated.toEntity())
        true
    }

    suspend fun equipItem(type: ShopItemType, itemId: String?): Unit = tx {
        val current = progressDao.getProgressOnce()?.toDomain() ?: ProgressState()
        val isPro = profileDao.getProfileOnce()?.takeIf { it.isLoggedIn }?.isPro == true
        val owned = itemId == null || current.inventory.contains(itemId) || (itemId == "frame_pro" && isPro)
        if (!owned) return@tx

        val updated = when (type) {
            ShopItemType.FRAME -> current.copy(equippedFrame = itemId)
            ShopItemType.THEME -> current.copy(equippedTheme = itemId)
        }
        progressDao.upsertProgress(updated.toEntity())
    }

    // ── Auth & Profile (Local Persistence + Account Flow) ─────────────────────

    suspend fun signUp(
        email: String,
        displayName: String,
        experienceLevel: ExperienceLevel,
        learningPath: LearningPath,
        signupSource: String?
    ) {
        val userId = "user_${UUID.randomUUID().toString().take(8)}"
        val profile = UserProfileEntity(
            id = 1,
            userId = userId,
            email = email.trim(),
            displayName = displayName.trim(),
            avatarUri = null,
            isPro = false,
            experienceLevel = experienceLevel.key,
            learningPath = learningPath.key,
            onboardingCompleted = true,
            signupSource = signupSource,
            pushPermissionStatus = PushPermissionStatus.UNASKED.key,
            pushPromptLessonCount = 0,
            isLoggedIn = true
        )
        profileDao.upsertProfile(profile)
        unlockFirstLoginBadge()
        syncCurrentUserToLeague(userId, displayName.trim(), null)
    }

    suspend fun signIn(email: String) {
        val existing = profileDao.getProfileOnce()
        val name = existing?.displayName?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@").replaceFirstChar { it.uppercase() }
        val userId = existing?.userId ?: "user_${UUID.randomUUID().toString().take(8)}"
        val entity = (existing ?: UserProfileEntity(
            userId = userId,
            email = email.trim(),
            displayName = name,
            onboardingCompleted = true
        )).copy(
            email = email.trim(),
            isLoggedIn = true
        )
        profileDao.upsertProfile(entity)
        unlockFirstLoginBadge()
        syncCurrentUserToLeague(entity.userId, entity.displayName, entity.avatarUri)
    }

    suspend fun signInWithGoogle() {
        val existing = profileDao.getProfileOnce()
        val userId = existing?.userId ?: "google_${UUID.randomUUID().toString().take(8)}"
        val entity = (existing ?: UserProfileEntity(
            userId = userId,
            email = "ersthelfer@gmail.com",
            displayName = "Ersthelfer",
            onboardingCompleted = false
        )).copy(isLoggedIn = true)
        profileDao.upsertProfile(entity)
        unlockFirstLoginBadge()
        syncCurrentUserToLeague(entity.userId, entity.displayName, entity.avatarUri)
    }

    suspend fun completeOnboardingForExistingUser(
        experienceLevel: ExperienceLevel,
        signupSource: String?
    ): Unit = tx {
        val existing = profileDao.getProfileOnce() ?: return@tx
        profileDao.upsertProfile(
            existing.copy(
                experienceLevel = experienceLevel.key,
                learningPath = LearningPath.STANDARD.key,
                onboardingCompleted = true,
                signupSource = signupSource
            )
        )
    }

    suspend fun updateDisplayName(newName: String): Unit = tx {
        val existing = profileDao.getProfileOnce() ?: return@tx
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return@tx
        profileDao.upsertProfile(existing.copy(displayName = trimmed))
        val entry = leagueDao.getCurrentUserEntry()
        if (entry != null) {
            leagueDao.upsertEntry(entry.copy(displayName = trimmed))
        }
    }

    suspend fun updateAvatarUri(uri: String): Unit = tx {
        val existing = profileDao.getProfileOnce() ?: return@tx
        profileDao.upsertProfile(existing.copy(avatarUri = uri))
        val entry = leagueDao.getCurrentUserEntry()
        if (entry != null) {
            leagueDao.upsertEntry(entry.copy(avatarUrl = uri))
        }
    }

    suspend fun updatePushStatus(status: PushPermissionStatus, lessonCount: Int): Unit = tx {
        val existing = profileDao.getProfileOnce() ?: return@tx
        profileDao.upsertProfile(
            existing.copy(
                pushPermissionStatus = status.key,
                pushPromptLessonCount = lessonCount
            )
        )
    }

    suspend fun signOut(): Unit = tx {
        val existing = profileDao.getProfileOnce()
        if (existing != null) {
            profileDao.upsertProfile(existing.copy(isLoggedIn = false))
        }
        leagueDao.deleteCurrentUserEntry()
        progressDao.upsertProgress(ProgressState().toEntity())
    }

    private suspend fun unlockFirstLoginBadge() {
        val current = progressDao.getProgressOnce()?.toDomain() ?: ProgressState()
        if (!current.badges.contains("first_login")) {
            progressDao.upsertProgress(
                current.copy(badges = current.badges + "first_login").toEntity()
            )
        }
    }

    private suspend fun syncCurrentUserToLeague(userId: String, displayName: String, avatarUri: String?) {
        val progress = progressDao.getProgressOnce()?.toDomain() ?: ProgressState()
        val existing = leagueDao.getCurrentUserEntry()
        leagueDao.deleteCurrentUserEntry()
        leagueDao.upsertEntry(
            LeagueEntryEntity(
                userId = userId,
                displayName = displayName,
                avatarUrl = avatarUri,
                weeklyXp = existing?.weeklyXp ?: progress.points,
                isCurrentUser = true
            )
        )
    }

    private suspend fun addLeagueXp(xp: Int) {
        if (xp <= 0) return
        val entry = leagueDao.getCurrentUserEntry() ?: return
        leagueDao.upsertEntry(entry.copy(weeklyXp = entry.weeklyXp + xp))
    }

    // ── Pure Calculations (ported 1:1 from progressService.ts & leagueService.ts) ──

    companion object {
        fun calculateStreak(lastActive: String?, currentStreak: Int): Pair<Int, Boolean> {
            val today = LocalDate.now()
            val todayStr = today.toString()
            if (lastActive.isNullOrBlank()) return 1 to true
            if (lastActive == todayStr) return currentStreak to false

            val lastDate = runCatching { LocalDate.parse(lastActive) }.getOrNull() ?: return 1 to true
            val diffDays = ChronoUnit.DAYS.between(lastDate, today)
            return when {
                diffDays == 1L -> (currentStreak + 1) to true
                diffDays > 1L -> 1 to true
                else -> currentStreak to false
            }
        }

        fun applyHeartRegen(state: ProgressState, nowMillis: Long = System.currentTimeMillis()): ProgressState {
            // Self-heal inconsistent states so regen can never get stuck:
            // full hearts -> no running timer; missing hearts -> timer must run.
            if (state.hearts >= ProgressState.MAX_HEARTS) {
                return if (state.lastHeartRegenAtMillis != null) state.copy(lastHeartRegenAtMillis = null) else state
            }
            val start = state.lastHeartRegenAtMillis
                ?: return state.copy(lastHeartRegenAtMillis = nowMillis)

            val elapsed = (nowMillis - start).coerceAtLeast(0L)
            val heartsToAdd = (elapsed / ProgressState.HEART_REGEN_MS).toInt()
            if (heartsToAdd <= 0) return state

            val hearts = (state.hearts + heartsToAdd).coerceAtMost(ProgressState.MAX_HEARTS)
            val nextStart = if (hearts >= ProgressState.MAX_HEARTS) {
                null
            } else {
                start + heartsToAdd * ProgressState.HEART_REGEN_MS
            }
            return state.copy(hearts = hearts, lastHeartRegenAtMillis = nextStart)
        }

        fun secondsUntilNextHeart(state: ProgressState, nowMillis: Long = System.currentTimeMillis()): Int? {
            val start = state.lastHeartRegenAtMillis ?: return null
            if (state.hearts >= ProgressState.MAX_HEARTS) return null
            val elapsed = (nowMillis - start).coerceAtLeast(0L)
            val remainderSecs = ((elapsed % ProgressState.HEART_REGEN_MS) / 1000L).toInt()
            return (3600 - remainderSecs).coerceAtLeast(0)
        }

        fun calculateLevel(points: Int): Int = when {
            points < 100 -> 1
            points < 300 -> 2
            points < 600 -> 3
            points < 1000 -> 4
            points < 1500 -> 5
            else -> (points / 300) + 1
        }

        fun getLeagueBadgeInfo(points: Int): Triple<String, String, Long> = when {
            points >= 2000 -> Triple("Diamant", "💎", 0xFF1CB0F6)
            points >= 1000 -> Triple("Gold", "🥇", 0xFFFFD700)
            points >= 500 -> Triple("Silber", "🥈", 0xFFC0C0C0)
            points >= 100 -> Triple("Bronze", "🥉", 0xFFCD7F32)
            else -> Triple("Anfänger", "🌱", 0xFF58CC02)
        }

        fun getZone(rank: Int): ZoneType = when {
            rank <= 10 -> ZoneType.PROMOTION
            rank <= 20 -> ZoneType.STAY
            else -> ZoneType.RELEGATION
        }

        fun formatTimeLeft(seasonEndMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
            val diff = seasonEndMillis - nowMillis
            if (diff <= 0) return "Abgelaufen"
            val days = diff / 86_400_000L
            val hours = (diff % 86_400_000L) / 3_600_000L
            val mins = (diff % 3_600_000L) / 60_000L
            return when {
                days > 0 -> "${days}T ${hours}h ${mins.toString().padStart(2, '0')}m"
                hours > 0 -> "${hours}h ${mins.toString().padStart(2, '0')}m"
                else -> "${mins}m"
            }
        }

        private fun checkBadges(
            existing: Set<String>,
            points: Int,
            streak: Int,
            completedCount: Int,
            completion: Float,
            hearts: Int
        ): Set<String> {
            val badges = existing.toMutableSet()
            if (completedCount >= 1) badges.add("first_mission")
            if (points >= 100) badges.add("xp_100")
            if (points >= 500) badges.add("xp_500")
            if (points >= 1000) badges.add("xp_1000")
            if (streak >= 3) badges.add("streak_3")
            if (streak >= 7) badges.add("streak_7")
            if (streak >= 30) badges.add("streak_30")
            if (completion >= 0.5f) badges.add("half_complete")
            if (completedCount >= 1 && hearts >= ProgressState.MAX_HEARTS) badges.add("full_hearts")
            return badges
        }

        private fun defaultDemoCompetitors(): List<LeagueEntryEntity> = listOf(
            LeagueEntryEntity("demo_1", "SaraS", null, 420, false),
            LeagueEntryEntity("demo_2", "MaxM", null, 385, false),
            LeagueEntryEntity("demo_3", "LisaK", null, 310, false),
            LeagueEntryEntity("demo_4", "TomH", null, 275, false),
            LeagueEntryEntity("demo_5", "AnnaB", null, 240, false),
            LeagueEntryEntity("demo_6", "KarlF", null, 210, false),
            LeagueEntryEntity("demo_7", "MiaW", null, 180, false),
            LeagueEntryEntity("demo_8", "BenJ", null, 150, false),
            LeagueEntryEntity("demo_9", "LeoP", null, 120, false),
            LeagueEntryEntity("demo_10", "EvaR", null, 90, false),
            LeagueEntryEntity("demo_11", "JanS", null, 75, false),
            LeagueEntryEntity("demo_12", "PetraM", null, 60, false),
            LeagueEntryEntity("demo_13", "OliK", null, 45, false),
            LeagueEntryEntity("demo_14", "MarcL", null, 30, false),
            LeagueEntryEntity("demo_15", "NinaF", null, 20, false)
        )
    }

    private fun UserProgressEntity.toDomain(): ProgressState = ProgressState(
        completion = completion,
        points = points,
        streak = streak,
        badges = decodeStringList(badgesJson).toSet(),
        hearts = hearts,
        coins = coins,
        lastActive = lastActive,
        completedLessons = decodeStringList(completedLessonsJson),
        claimedMissions = decodeStringList(claimedMissionsJson),
        lastHeartRegenAtMillis = lastHeartRegenAtMillis,
        inventory = decodeStringList(inventoryJson),
        equippedFrame = equippedFrame,
        equippedTheme = equippedTheme
    )

    private fun ProgressState.toEntity(): UserProgressEntity = UserProgressEntity(
        id = 1,
        completion = completion,
        points = points,
        streak = streak,
        badgesJson = json.encodeToString(badges.toList()),
        hearts = hearts,
        coins = coins,
        lastActive = lastActive,
        completedLessonsJson = json.encodeToString(completedLessons),
        claimedMissionsJson = json.encodeToString(claimedMissions),
        lastHeartRegenAtMillis = lastHeartRegenAtMillis,
        inventoryJson = json.encodeToString(inventory),
        equippedFrame = equippedFrame,
        equippedTheme = equippedTheme
    )

    private fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
        id = userId,
        email = email,
        displayName = displayName,
        avatarUri = avatarUri,
        isPro = isPro,
        experienceLevel = ExperienceLevel.fromKey(experienceLevel),
        learningPath = LearningPath.fromKey(learningPath),
        onboardingCompleted = onboardingCompleted,
        signupSource = signupSource,
        pushPermissionStatus = PushPermissionStatus.fromKey(pushPermissionStatus),
        pushPromptLessonCount = pushPromptLessonCount
    )

    private fun decodeStringList(raw: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(raw) }.getOrDefault(emptyList())
}
