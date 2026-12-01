package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.BoosterType
import com.example.domain.model.HEART_REGEN_MINUTES
import com.example.domain.model.MAX_HEARTS
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "blockshahr_prefs")

data class PlayerProfileState(
    val playerName: String = "کاشف بلوک‌شهر",
    val avatarIndex: Int = 0,
    val coins: Int = 200,
    val hearts: Int = MAX_HEARTS,
    val lastHeartRegenMillis: Long = 0L,
    val hammerCount: Int = 2,
    val shuffleCount: Int = 2,
    val revealLetterCount: Int = 2,
    val classicBestScore: Int = 0,
    val classicGamesPlayed: Int = 0,
    val totalBlocksPlaced: Int = 0,
    val totalLinesCleared: Int = 0,
    val totalCombos: Int = 0,
    val totalLettersRevealed: Int = 0,
    val totalBoostersUsed: Int = 0,
    val lastLoginClaimDay: Long = -1L,
    val loginStreakDay: Int = 0, // 0..6
    val lastFreeWheelDay: Long = -1L,
    val lastDailyChallengeDay: Long = -1L,
    val weeklyKey: Long = -1L,
    val weeklyScoreProgress: Int = 0,
    val weeklyRewardClaimed: Boolean = false,
    val completedEventIds: Set<String> = emptySet(),
    val savedClassicStateJson: String = "",
    val sfxEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val sfxVolume: Float = 0.85f,
    val musicVolume: Float = 0.45f,
    val darkThemeEnabled: Boolean = false,
    val tutorialSeen: Boolean = false,
) {
    fun boosterCount(type: BoosterType): Int = when (type) {
        BoosterType.REMOVE_BLOCK -> hammerCount
        BoosterType.SHUFFLE_PIECES -> shuffleCount
        BoosterType.REVEAL_LETTER -> revealLetterCount
    }
}

class PlayerPreferences(private val context: Context) {

    private object Keys {
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val AVATAR_INDEX = intPreferencesKey("avatar_index")
        val COINS = intPreferencesKey("coins")
        val HEARTS = intPreferencesKey("hearts")
        val LAST_HEART_REGEN = longPreferencesKey("last_heart_regen")
        val HAMMER_COUNT = intPreferencesKey("hammer_count")
        val SHUFFLE_COUNT = intPreferencesKey("shuffle_count")
        val REVEAL_LETTER_COUNT = intPreferencesKey("reveal_letter_count")
        val CLASSIC_BEST = intPreferencesKey("classic_best")
        val CLASSIC_GAMES = intPreferencesKey("classic_games")
        val TOTAL_BLOCKS = intPreferencesKey("total_blocks")
        val TOTAL_LINES = intPreferencesKey("total_lines")
        val TOTAL_COMBOS = intPreferencesKey("total_combos")
        val TOTAL_LETTERS = intPreferencesKey("total_letters")
        val TOTAL_BOOSTERS = intPreferencesKey("total_boosters")
        val LAST_LOGIN_DAY = longPreferencesKey("last_login_day")
        val LOGIN_STREAK = intPreferencesKey("login_streak")
        val LAST_WHEEL_DAY = longPreferencesKey("last_wheel_day")
        val LAST_DAILY_CHALLENGE_DAY = longPreferencesKey("last_daily_challenge_day")
        val WEEKLY_KEY = longPreferencesKey("weekly_key")
        val WEEKLY_PROGRESS = intPreferencesKey("weekly_progress")
        val WEEKLY_CLAIMED = booleanPreferencesKey("weekly_claimed")
        val COMPLETED_EVENTS = stringPreferencesKey("completed_events")
        val SAVED_CLASSIC_JSON = stringPreferencesKey("saved_classic_json")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SFX_VOLUME = floatPreferencesKey("sfx_volume")
        val MUSIC_VOLUME = floatPreferencesKey("music_volume")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val TUTORIAL_SEEN = booleanPreferencesKey("tutorial_seen")
    }

    val profileFlow: Flow<PlayerProfileState> = context.dataStore.data.map { prefs ->
        val rawEvents = prefs[Keys.COMPLETED_EVENTS].orEmpty()
        val eventSet = if (rawEvents.isBlank()) emptySet() else rawEvents.split(",").filter { it.isNotBlank() }.toSet()
        PlayerProfileState(
            playerName = prefs[Keys.PLAYER_NAME] ?: "کاشف بلوک‌شهر",
            avatarIndex = prefs[Keys.AVATAR_INDEX] ?: 0,
            coins = prefs[Keys.COINS] ?: 200,
            hearts = prefs[Keys.HEARTS] ?: MAX_HEARTS,
            lastHeartRegenMillis = prefs[Keys.LAST_HEART_REGEN] ?: 0L,
            hammerCount = prefs[Keys.HAMMER_COUNT] ?: 2,
            shuffleCount = prefs[Keys.SHUFFLE_COUNT] ?: 2,
            revealLetterCount = prefs[Keys.REVEAL_LETTER_COUNT] ?: 2,
            classicBestScore = prefs[Keys.CLASSIC_BEST] ?: 0,
            classicGamesPlayed = prefs[Keys.CLASSIC_GAMES] ?: 0,
            totalBlocksPlaced = prefs[Keys.TOTAL_BLOCKS] ?: 0,
            totalLinesCleared = prefs[Keys.TOTAL_LINES] ?: 0,
            totalCombos = prefs[Keys.TOTAL_COMBOS] ?: 0,
            totalLettersRevealed = prefs[Keys.TOTAL_LETTERS] ?: 0,
            totalBoostersUsed = prefs[Keys.TOTAL_BOOSTERS] ?: 0,
            lastLoginClaimDay = prefs[Keys.LAST_LOGIN_DAY] ?: -1L,
            loginStreakDay = prefs[Keys.LOGIN_STREAK] ?: 0,
            lastFreeWheelDay = prefs[Keys.LAST_WHEEL_DAY] ?: -1L,
            lastDailyChallengeDay = prefs[Keys.LAST_DAILY_CHALLENGE_DAY] ?: -1L,
            weeklyKey = prefs[Keys.WEEKLY_KEY] ?: -1L,
            weeklyScoreProgress = prefs[Keys.WEEKLY_PROGRESS] ?: 0,
            weeklyRewardClaimed = prefs[Keys.WEEKLY_CLAIMED] ?: false,
            completedEventIds = eventSet,
            savedClassicStateJson = prefs[Keys.SAVED_CLASSIC_JSON] ?: "",
            sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            sfxVolume = prefs[Keys.SFX_VOLUME] ?: 0.85f,
            musicVolume = prefs[Keys.MUSIC_VOLUME] ?: 0.45f,
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: false,
            tutorialSeen = prefs[Keys.TUTORIAL_SEEN] ?: false,
        )
    }

    suspend fun updateProfile(name: String, avatarIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PLAYER_NAME] = name.ifBlank { "کاشف بلوک‌شهر" }
            prefs[Keys.AVATAR_INDEX] = avatarIndex.coerceIn(0, 5)
        }
    }

    suspend fun addCoins(delta: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 200
            prefs[Keys.COINS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 200
            if (current >= amount) {
                prefs[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun addBooster(type: BoosterType, count: Int) {
        context.dataStore.edit { prefs ->
            when (type) {
                BoosterType.REMOVE_BLOCK -> {
                    prefs[Keys.HAMMER_COUNT] = ((prefs[Keys.HAMMER_COUNT] ?: 2) + count).coerceAtLeast(0)
                }
                BoosterType.SHUFFLE_PIECES -> {
                    prefs[Keys.SHUFFLE_COUNT] = ((prefs[Keys.SHUFFLE_COUNT] ?: 2) + count).coerceAtLeast(0)
                }
                BoosterType.REVEAL_LETTER -> {
                    prefs[Keys.REVEAL_LETTER_COUNT] = ((prefs[Keys.REVEAL_LETTER_COUNT] ?: 2) + count).coerceAtLeast(0)
                }
            }
        }
    }

    suspend fun consumeBooster(type: BoosterType): Boolean {
        var consumed = false
        context.dataStore.edit { prefs ->
            val key = when (type) {
                BoosterType.REMOVE_BLOCK -> Keys.HAMMER_COUNT
                BoosterType.SHUFFLE_PIECES -> Keys.SHUFFLE_COUNT
                BoosterType.REVEAL_LETTER -> Keys.REVEAL_LETTER_COUNT
            }
            val current = prefs[key] ?: 2
            if (current > 0) {
                prefs[key] = current - 1
                prefs[Keys.TOTAL_BOOSTERS] = (prefs[Keys.TOTAL_BOOSTERS] ?: 0) + 1
                consumed = true
            }
        }
        return consumed
    }

    suspend fun refreshHeartsIfNeeded(nowMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HEARTS] ?: MAX_HEARTS
            if (current >= MAX_HEARTS) {
                prefs[Keys.LAST_HEART_REGEN] = nowMillis
                return@edit
            }
            val last = prefs[Keys.LAST_HEART_REGEN] ?: nowMillis
            val intervalMillis = HEART_REGEN_MINUTES * 60_000L
            val gained = ((nowMillis - last) / intervalMillis).toInt()
            if (gained > 0) {
                val updated = (current + gained).coerceAtMost(MAX_HEARTS)
                prefs[Keys.HEARTS] = updated
                prefs[Keys.LAST_HEART_REGEN] = last + gained * intervalMillis
            }
        }
    }

    suspend fun consumeHeart(nowMillis: Long = System.currentTimeMillis()): Boolean {
        var ok = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HEARTS] ?: MAX_HEARTS
            if (current > 0) {
                if (current == MAX_HEARTS) {
                    prefs[Keys.LAST_HEART_REGEN] = nowMillis
                }
                prefs[Keys.HEARTS] = current - 1
                ok = true
            }
        }
        return ok
    }

    suspend fun addHearts(count: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.HEARTS] ?: MAX_HEARTS
            prefs[Keys.HEARTS] = (current + count).coerceAtMost(MAX_HEARTS)
        }
    }

    suspend fun refillHeartsFull() {
        context.dataStore.edit { prefs ->
            prefs[Keys.HEARTS] = MAX_HEARTS
            prefs[Keys.LAST_HEART_REGEN] = System.currentTimeMillis()
        }
    }

    suspend fun incrementPlayStats(
        blocksPlaced: Int,
        linesCleared: Int,
        combos: Int,
        lettersRevealed: Int,
        scoreGainForWeekly: Int,
        currentWeekKey: Long,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOTAL_BLOCKS] = (prefs[Keys.TOTAL_BLOCKS] ?: 0) + blocksPlaced
            prefs[Keys.TOTAL_LINES] = (prefs[Keys.TOTAL_LINES] ?: 0) + linesCleared
            prefs[Keys.TOTAL_COMBOS] = (prefs[Keys.TOTAL_COMBOS] ?: 0) + combos
            prefs[Keys.TOTAL_LETTERS] = (prefs[Keys.TOTAL_LETTERS] ?: 0) + lettersRevealed

            val savedWeek = prefs[Keys.WEEKLY_KEY] ?: -1L
            if (savedWeek != currentWeekKey) {
                prefs[Keys.WEEKLY_KEY] = currentWeekKey
                prefs[Keys.WEEKLY_PROGRESS] = scoreGainForWeekly
                prefs[Keys.WEEKLY_CLAIMED] = false
            } else {
                prefs[Keys.WEEKLY_PROGRESS] = (prefs[Keys.WEEKLY_PROGRESS] ?: 0) + scoreGainForWeekly
            }
        }
    }

    suspend fun recordClassicFinish(finalScore: Int) {
        context.dataStore.edit { prefs ->
            val best = prefs[Keys.CLASSIC_BEST] ?: 0
            if (finalScore > best) {
                prefs[Keys.CLASSIC_BEST] = finalScore
            }
            prefs[Keys.CLASSIC_GAMES] = (prefs[Keys.CLASSIC_GAMES] ?: 0) + 1
            prefs[Keys.SAVED_CLASSIC_JSON] = ""
        }
    }

    suspend fun updateClassicBestIfHigher(score: Int) {
        context.dataStore.edit { prefs ->
            val best = prefs[Keys.CLASSIC_BEST] ?: 0
            if (score > best) {
                prefs[Keys.CLASSIC_BEST] = score
            }
        }
    }

    suspend fun saveClassicBoardJson(json: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVED_CLASSIC_JSON] = json
        }
    }

    suspend fun markDailyLoginClaimed(dayKey: Long, nextStreakIndex: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_LOGIN_DAY] = dayKey
            prefs[Keys.LOGIN_STREAK] = nextStreakIndex
        }
    }

    suspend fun markFreeWheelUsed(dayKey: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_WHEEL_DAY] = dayKey
        }
    }

    suspend fun markDailyChallengeCompleted(dayKey: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_DAILY_CHALLENGE_DAY] = dayKey
        }
    }

    suspend fun markWeeklyRewardClaimed(weekKey: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WEEKLY_KEY] = weekKey
            prefs[Keys.WEEKLY_CLAIMED] = true
        }
    }

    suspend fun markEventCompleted(eventId: String) {
        context.dataStore.edit { prefs ->
            val raw = prefs[Keys.COMPLETED_EVENTS].orEmpty()
            val set = raw.split(",").filter { it.isNotBlank() }.toMutableSet()
            set.add(eventId)
            prefs[Keys.COMPLETED_EVENTS] = set.joinToString(",")
        }
    }

    suspend fun setSfxEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SFX_ENABLED] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.dataStore.edit { it[Keys.SFX_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setMusicVolume(volume: Float) {
        context.dataStore.edit { it[Keys.MUSIC_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setTutorialSeen(seen: Boolean) {
        context.dataStore.edit { it[Keys.TUTORIAL_SEEN] = seen }
    }
}
