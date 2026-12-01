package com.example.data.local

import com.example.domain.model.BoosterType
import com.example.domain.model.CityCatalog
import com.example.domain.model.MissionCatalog
import com.example.domain.model.MissionCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class GameRepository(
    private val db: AppDatabase,
    private val prefs: PlayerPreferences,
) {
    private val stageDao = db.stageProgressDao()
    private val recordDao = db.gameRecordDao()
    private val missionDao = db.missionProgressDao()
    private val achievementDao = db.achievementDao()

    val profileFlow: Flow<PlayerProfileState> = prefs.profileFlow
    val stagesFlow: Flow<List<StageProgressEntity>> = stageDao.observeAllStages()
    val topRecordsFlow: Flow<List<GameRecordEntity>> = recordDao.observeTopRecords()
    val recentRecordsFlow: Flow<List<GameRecordEntity>> = recordDao.observeRecentRecords()
    val achievementsFlow: Flow<List<AchievementEntity>> = achievementDao.observeAchievements()

    fun currentDayKey(): Long =
        TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    fun currentWeekKey(): Long = currentDayKey() / 7L

    fun observeTodayMissions(): Flow<List<MissionProgressEntity>> =
        missionDao.observeMissionsForDay(currentDayKey())

    suspend fun ensureInitialized() {
        val initialStages = CityCatalog.STAGES.map { stage ->
            StageProgressEntity(
                stageNumber = stage.stageNumber,
                unlocked = stage.stageNumber == 1,
                completed = false,
                stars = 0,
                bestScore = 0,
            )
        }
        stageDao.insertMissingStages(initialStages)

        for (ach in MissionCatalog.ACHIEVEMENTS) {
            if (achievementDao.getAchievement(ach.id) == null) {
                achievementDao.upsertAchievement(AchievementEntity(ach.id))
            }
        }
        prefs.refreshHeartsIfNeeded()
        missionDao.clearOldDays(currentDayKey())
    }

    suspend fun recordPlacementStats(
        blocksPlaced: Int,
        linesCleared: Int,
        comboTriggered: Boolean,
        lettersRevealed: Int,
        pointsEarned: Int,
        currentBestClassicOrRunScore: Int,
        isClassicMode: Boolean,
    ) {
        val combos = if (comboTriggered) 1 else 0
        prefs.incrementPlayStats(
            blocksPlaced = blocksPlaced,
            linesCleared = linesCleared,
            combos = combos,
            lettersRevealed = lettersRevealed,
            scoreGainForWeekly = pointsEarned,
            currentWeekKey = currentWeekKey(),
        )
        if (isClassicMode) {
            prefs.updateClassicBestIfHigher(currentBestClassicOrRunScore)
        }

        val dayKey = currentDayKey()
        val activeMissions = MissionCatalog.dailyBatchForDay(dayKey)
        for (mission in activeMissions) {
            val delta = when (mission.category) {
                MissionCategory.PLACE_BLOCKS -> blocksPlaced
                MissionCategory.CLEAR_LINES -> linesCleared
                MissionCategory.COMBO_COUNT -> combos
                MissionCategory.SCORE_POINTS -> pointsEarned
                MissionCategory.DISCOVER_LETTERS -> lettersRevealed
                else -> 0
            }
            if (delta > 0) {
                incrementMissionProgress(mission.id, dayKey, delta, mission.targetCount)
            }
        }

        syncCumulativeAchievements()
    }

    suspend fun recordBoosterUsed() {
        val dayKey = currentDayKey()
        val activeMissions = MissionCatalog.dailyBatchForDay(dayKey)
        for (mission in activeMissions) {
            if (mission.category == MissionCategory.USE_BOOSTERS) {
                incrementMissionProgress(mission.id, dayKey, 1, mission.targetCount)
            }
        }
        syncCumulativeAchievements()
    }

    suspend fun completeAdventureStage(
        stageNumber: Int,
        score: Int,
        stars: Int,
        rewardCoins: Int,
    ) {
        val existing = stageDao.getStage(stageNumber)
        val bestScore = maxOf(existing?.bestScore ?: 0, score)
        val bestStars = maxOf(existing?.stars ?: 0, stars)
        stageDao.upsertStage(
            StageProgressEntity(
                stageNumber = stageNumber,
                unlocked = true,
                completed = true,
                stars = bestStars,
                bestScore = bestScore,
            )
        )
        val nextStageNumber = stageNumber + 1
        if (nextStageNumber <= CityCatalog.STAGES.size) {
            val nextExisting = stageDao.getStage(nextStageNumber)
            if (nextExisting == null || !nextExisting.unlocked) {
                stageDao.upsertStage(
                    StageProgressEntity(
                        stageNumber = nextStageNumber,
                        unlocked = true,
                        completed = nextExisting?.completed ?: false,
                        stars = nextExisting?.stars ?: 0,
                        bestScore = nextExisting?.bestScore ?: 0,
                    )
                )
            }
        }
        prefs.addCoins(rewardCoins)

        val stage = CityCatalog.stageForNumber(stageNumber)
        recordDao.insertRecord(
            GameRecordEntity(
                mode = "ماجراجویی",
                labelFa = "مرحله ${stageNumber} • ${stage.city.nameFa}",
                score = score,
                linesCleared = stars,
                maxCombo = 0,
            )
        )

        val dayKey = currentDayKey()
        for (mission in MissionCatalog.dailyBatchForDay(dayKey)) {
            if (mission.category == MissionCategory.COMPLETE_STAGES) {
                incrementMissionProgress(mission.id, dayKey, 1, mission.targetCount)
            }
        }
        syncCumulativeAchievements()
    }

    suspend fun finishClassicGame(
        score: Int,
        linesCleared: Int,
        maxCombo: Int,
    ) {
        prefs.recordClassicFinish(score)
        if (score > 0) {
            recordDao.insertRecord(
                GameRecordEntity(
                    mode = "کلاسیک",
                    labelFa = "رکورد کلاسیک",
                    score = score,
                    linesCleared = linesCleared,
                    maxCombo = maxCombo,
                )
            )
        }
        val dayKey = currentDayKey()
        for (mission in MissionCatalog.dailyBatchForDay(dayKey)) {
            if (mission.category == MissionCategory.PLAY_CLASSIC) {
                incrementMissionProgress(mission.id, dayKey, 1, mission.targetCount)
            }
        }
        syncCumulativeAchievements()
    }

    suspend fun claimMissionReward(missionId: String): Int {
        val dayKey = currentDayKey()
        val def = MissionCatalog.DAILY_MISSIONS.firstOrNull { it.id == missionId } ?: return 0
        val current = missionDao.getMission(missionId, dayKey) ?: return 0
        if (current.claimed || current.progress < def.targetCount) return 0
        missionDao.upsertMission(current.copy(claimed = true))
        prefs.addCoins(def.rewardCoins)
        return def.rewardCoins
    }

    suspend fun claimAchievementReward(achievementId: String): Int {
        val def = MissionCatalog.ACHIEVEMENTS.firstOrNull { it.id == achievementId } ?: return 0
        val current = achievementDao.getAchievement(achievementId) ?: return 0
        if (!current.unlocked || current.rewardClaimed) return 0
        achievementDao.upsertAchievement(current.copy(rewardClaimed = true))
        prefs.addCoins(def.rewardCoins)
        return def.rewardCoins
    }

    private suspend fun incrementMissionProgress(
        missionId: String,
        dayKey: Long,
        delta: Int,
        target: Int,
    ) {
        val existing = missionDao.getMission(missionId, dayKey)
            ?: MissionProgressEntity(missionId, dayKey, 0, false)
        val next = (existing.progress + delta).coerceAtMost(target)
        missionDao.upsertMission(existing.copy(progress = next))
    }

    private suspend fun syncCumulativeAchievements() {
        val profile = prefs.profileFlow.first()
        val stagesCompleted = stagesFlow.first().count { it.completed }
        val mapping = mapOf(
            "ach_first_block" to profile.totalBlocksPlaced,
            "ach_100_blocks" to profile.totalBlocksPlaced,
            "ach_500_blocks" to profile.totalBlocksPlaced,
            "ach_first_city" to stagesCompleted,
            "ach_10_cities" to stagesCompleted,
            "ach_25_cities" to stagesCompleted,
            "ach_50_cities" to stagesCompleted,
            "ach_100_cities" to stagesCompleted,
            "ach_classic_1000" to profile.classicBestScore,
            "ach_classic_3000" to profile.classicBestScore,
            "ach_classic_6000" to profile.classicBestScore,
            "ach_combo_5" to profile.totalCombos,
            "ach_lines_50" to profile.totalLinesCleared,
            "ach_letters_30" to profile.totalLettersRevealed,
            "ach_booster_5" to profile.totalBoostersUsed,
        )
        for (ach in MissionCatalog.ACHIEVEMENTS) {
            val value = mapping[ach.id] ?: 0
            val existing = achievementDao.getAchievement(ach.id) ?: AchievementEntity(ach.id)
            val unlocked = existing.unlocked || value >= ach.targetCount
            achievementDao.upsertAchievement(
                existing.copy(
                    progress = value.coerceAtMost(ach.targetCount),
                    unlocked = unlocked,
                )
            )
        }
    }

    suspend fun addCoins(amount: Int) = prefs.addCoins(amount)
    suspend fun spendCoins(amount: Int): Boolean = prefs.spendCoins(amount)
    suspend fun addBooster(type: BoosterType, count: Int) = prefs.addBooster(type, count)
    suspend fun consumeBooster(type: BoosterType): Boolean = prefs.consumeBooster(type)
    suspend fun consumeHeart(): Boolean = prefs.consumeHeart()
    suspend fun addHearts(count: Int) = prefs.addHearts(count)
    suspend fun refillHeartsFull() = prefs.refillHeartsFull()
    suspend fun refreshHeartsIfNeeded() = prefs.refreshHeartsIfNeeded()
    suspend fun saveClassicBoardJson(json: String) = prefs.saveClassicBoardJson(json)
    suspend fun markDailyLoginClaimed(dayKey: Long, nextStreak: Int) = prefs.markDailyLoginClaimed(dayKey, nextStreak)
    suspend fun markFreeWheelUsed(dayKey: Long) = prefs.markFreeWheelUsed(dayKey)
    suspend fun markDailyChallengeCompleted(dayKey: Long) = prefs.markDailyChallengeCompleted(dayKey)
    suspend fun markWeeklyRewardClaimed(weekKey: Long) = prefs.markWeeklyRewardClaimed(weekKey)
    suspend fun markEventCompleted(eventId: String) = prefs.markEventCompleted(eventId)
    suspend fun updateProfile(name: String, avatarIndex: Int) = prefs.updateProfile(name, avatarIndex)
    suspend fun setSfxEnabled(enabled: Boolean) = prefs.setSfxEnabled(enabled)
    suspend fun setMusicEnabled(enabled: Boolean) = prefs.setMusicEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = prefs.setHapticsEnabled(enabled)
    suspend fun setSfxVolume(volume: Float) = prefs.setSfxVolume(volume)
    suspend fun setMusicVolume(volume: Float) = prefs.setMusicVolume(volume)
    suspend fun setDarkThemeEnabled(enabled: Boolean) = prefs.setDarkThemeEnabled(enabled)
    suspend fun setTutorialSeen(seen: Boolean) = prefs.setTutorialSeen(seen)
}
