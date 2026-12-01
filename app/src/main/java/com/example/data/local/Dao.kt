package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StageProgressDao {
    @Query("SELECT * FROM stage_progress ORDER BY stageNumber ASC")
    fun observeAllStages(): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE stageNumber = :stageNumber LIMIT 1")
    suspend fun getStage(stageNumber: Int): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStage(stage: StageProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissingStages(stages: List<StageProgressEntity>)
}

@Dao
interface GameRecordDao {
    @Query("SELECT * FROM game_records ORDER BY score DESC, timestampMillis DESC LIMIT 50")
    fun observeTopRecords(): Flow<List<GameRecordEntity>>

    @Query("SELECT * FROM game_records ORDER BY timestampMillis DESC LIMIT 30")
    fun observeRecentRecords(): Flow<List<GameRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: GameRecordEntity)
}

@Dao
interface MissionProgressDao {
    @Query("SELECT * FROM mission_progress WHERE dayKey = :dayKey")
    fun observeMissionsForDay(dayKey: Long): Flow<List<MissionProgressEntity>>

    @Query("SELECT * FROM mission_progress WHERE missionId = :missionId AND dayKey = :dayKey LIMIT 1")
    suspend fun getMission(missionId: String, dayKey: Long): MissionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMission(mission: MissionProgressEntity)

    @Query("DELETE FROM mission_progress WHERE dayKey < :dayKey")
    suspend fun clearOldDays(dayKey: Long)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE achievementId = :id LIMIT 1")
    suspend fun getAchievement(id: String): AchievementEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAchievement(item: AchievementEntity)
}
