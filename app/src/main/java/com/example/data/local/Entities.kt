package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stage_progress")
data class StageProgressEntity(
    @PrimaryKey val stageNumber: Int,
    val unlocked: Boolean = false,
    val completed: Boolean = false,
    val stars: Int = 0,
    val bestScore: Int = 0,
)

@Entity(tableName = "game_records")
data class GameRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mode: String,
    val labelFa: String,
    val score: Int,
    val linesCleared: Int,
    val maxCombo: Int,
    val timestampMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val dayKey: Long,
    val progress: Int = 0,
    val claimed: Boolean = false,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val achievementId: String,
    val progress: Int = 0,
    val unlocked: Boolean = false,
    val rewardClaimed: Boolean = false,
)
