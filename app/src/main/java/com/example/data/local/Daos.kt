package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Query("SELECT * FROM user_progress WHERE id = 1")
    fun observeProgress(): Flow<UserProgressEntity?>

    @Query("SELECT * FROM user_progress WHERE id = 1")
    suspend fun getProgressOnce(): UserProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: UserProgressEntity)

    @Query("DELETE FROM user_progress")
    suspend fun clearProgress()
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(entity: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}

@Dao
interface LeagueDao {
    @Query("SELECT * FROM league_entries ORDER BY weeklyXp DESC, displayName ASC")
    fun observeEntries(): Flow<List<LeagueEntryEntity>>

    @Query("SELECT * FROM league_meta WHERE id = 1")
    fun observeMeta(): Flow<LeagueMetaEntity?>

    @Query("SELECT COUNT(*) FROM league_entries")
    suspend fun countEntries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllEntries(entries: List<LeagueEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntry(entry: LeagueEntryEntity)

    @Query("SELECT * FROM league_entries WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUserEntry(): LeagueEntryEntity?

    @Query("DELETE FROM league_entries WHERE isCurrentUser = 1")
    suspend fun deleteCurrentUserEntry()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeta(meta: LeagueMetaEntity)
}
