package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdRewardPurpose
import com.example.ads.IranMarketAdAdapter
import com.example.ads.TapsellAds
import android.app.Activity
import java.lang.ref.WeakReference
import com.example.ads.RewardedAdAdapter
import com.example.audio.SoundManager
import com.example.data.local.AchievementEntity
import com.example.data.local.AppDatabase
import com.example.data.local.GameRecordEntity
import com.example.data.local.GameRepository
import com.example.data.local.MissionProgressEntity
import com.example.data.local.PlayerPreferences
import com.example.data.local.PlayerProfileState
import com.example.data.local.StageProgressEntity
import com.example.data.online.LeaderboardBoard
import com.example.data.online.LeaderboardEntry
import com.example.data.online.OnlineRepository
import com.example.domain.model.AdventureStage
import com.example.domain.model.BlockBoardEngine
import com.example.domain.model.BlockPiece
import com.example.domain.model.BoardCell
import com.example.domain.model.BoosterType
import com.example.domain.model.CellCoord
import com.example.domain.model.CityCatalog
import com.example.domain.model.CityInfo
import com.example.domain.model.GRID_SIZE
import com.example.domain.model.GameMode
import com.example.domain.model.MissionCatalog
import com.example.domain.model.SpecialEventStage
import com.example.domain.model.WheelPrize
import com.example.domain.model.normalizePersianWord
import com.example.domain.model.toPersianDigits
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.random.Random

data class ActiveGameUiState(
    val mode: GameMode,
    val displayTitleFa: String,
    val subtitleFa: String,
    val board: List<List<BoardCell>>,
    val tray: List<BlockPiece?>,
    val selectedTrayIndex: Int? = null,
    val score: Int = 0,
    val bestScore: Int = 0,
    val linesCleared: Int = 0,
    val comboStreak: Int = 0,
    val maxCombo: Int = 0,
    val movesUsed: Int = 0,
    val maxMoves: Int = 0, // 0 means unlimited
    val targetScore: Int = 0,
    val stageNumber: Int? = null,
    val city: CityInfo? = null,
    val specialEvent: SpecialEventStage? = null,
    val secretWord: String = "",
    val revealedSlotIndices: Set<Int> = emptySet(),
    val guessedLetters: List<Char?> = emptyList(),
    val candidateKeyboardLetters: List<Char> = emptyList(),
    val hammerModeActive: Boolean = false,
    val recentClearedCells: Set<CellCoord> = emptySet(),
    val floatingBannerText: String? = null,
    val floatingEventId: Long = 0L,
    val wrongGuessEventId: Long = 0L,
    val isStageWon: Boolean = false,
    val wonStars: Int = 0,
    val wonCoins: Int = 0,
    val isGameOver: Boolean = false,
    val gameOverReasonFa: String = "",
)

data class PendingAdRequest(
    val purpose: AdRewardPurpose,
    val boosterType: BoosterType? = null,
)

class BlockShahrViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val preferences = PlayerPreferences(application)
    val repository = GameRepository(database, preferences)
    val soundManager = SoundManager()
    private var activityRef: WeakReference<Activity>? = null
    var adAdapter: RewardedAdAdapter = IranMarketAdAdapter()
        private set

    fun bindAdActivity(activity: Activity) {
        activityRef = WeakReference(activity)
        adAdapter = TapsellAds.createAdapter { activityRef?.get() }
        // پیش‌بارگذاری تبلیغ
        adAdapter.prepareAd(AdRewardPurpose.FREE_COINS)
    }
    val onlineRepository = OnlineRepository()

    val profile: StateFlow<PlayerProfileState> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlayerProfileState())

    val stages: StateFlow<List<StageProgressEntity>> = repository.stagesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val topRecords: StateFlow<List<GameRecordEntity>> = repository.topRecordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentRecords: StateFlow<List<GameRecordEntity>> = repository.recentRecordsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayMissions: StateFlow<List<MissionProgressEntity>> = repository.observeTodayMissions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeGame = MutableStateFlow<ActiveGameUiState?>(null)
    val activeGame: StateFlow<ActiveGameUiState?> = _activeGame.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showDailyLoginDialog = MutableStateFlow(false)
    val showDailyLoginDialog: StateFlow<Boolean> = _showDailyLoginDialog.asStateFlow()

    private val _showLuckyWheelDialog = MutableStateFlow(false)
    val showLuckyWheelDialog: StateFlow<Boolean> = _showLuckyWheelDialog.asStateFlow()

    private val _pendingAdRequest = MutableStateFlow<PendingAdRequest?>(null)
    val pendingAdRequest: StateFlow<PendingAdRequest?> = _pendingAdRequest.asStateFlow()

    private val _onlineLeaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val onlineLeaderboard: StateFlow<List<LeaderboardEntry>> = _onlineLeaderboard.asStateFlow()

    private val _leaderboardBoard = MutableStateFlow(LeaderboardBoard.CLASSIC_BEST)
    val leaderboardBoard: StateFlow<LeaderboardBoard> = _leaderboardBoard.asStateFlow()

    private val _onlineStatusMessage = MutableStateFlow<String?>(null)
    val onlineStatusMessage: StateFlow<String?> = _onlineStatusMessage.asStateFlow()

    private val _isOnlineSyncing = MutableStateFlow(false)
    val isOnlineSyncing: StateFlow<Boolean> = _isOnlineSyncing.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            val prof = repository.profileFlow.first()
            soundManager.updateSettings(
                sfxEnabled = prof.sfxEnabled,
                musicEnabled = prof.musicEnabled,
                sfxVolume = prof.sfxVolume,
                musicVolume = prof.musicVolume,
            )
            if (prof.musicEnabled) {
                soundManager.startMusicLoop()
            }
            if (prof.lastLoginClaimDay < repository.currentDayKey()) {
                _showDailyLoginDialog.value = true
            }
            // ورود ناشناس + همگام‌سازی لیدربورد
            bootstrapOnline(prof.playerName, prof.avatarIndex, prof.classicBestScore)
        }
        viewModelScope.launch {
            repository.profileFlow.collect { prof ->
                soundManager.updateSettings(
                    sfxEnabled = prof.sfxEnabled,
                    musicEnabled = prof.musicEnabled,
                    sfxVolume = prof.sfxVolume,
                    musicVolume = prof.musicVolume,
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.stopMusicLoop()
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun openDailyLoginDialog() {
        _showDailyLoginDialog.value = true
    }

    fun closeDailyLoginDialog() {
        _showDailyLoginDialog.value = false
    }

    fun openLuckyWheelDialog() {
        _showLuckyWheelDialog.value = true
    }

    fun closeLuckyWheelDialog() {
        _showLuckyWheelDialog.value = false
    }

    fun startClassicGame(forceNew: Boolean = false) {
        viewModelScope.launch {
            val prof = repository.profileFlow.first()
            if (!forceNew && prof.savedClassicStateJson.isNotBlank()) {
                val restored = restoreClassicState(prof.savedClassicStateJson, prof.classicBestScore)
                if (restored != null) {
                    _activeGame.value = restored
                    return@launch
                }
            }
            val board = BlockBoardEngine.emptyBoard()
            val tray = BlockBoardEngine.generateTray(board)
            val state = ActiveGameUiState(
                mode = GameMode.CLASSIC,
                displayTitleFa = "بازی کلاسیک",
                subtitleFa = "تا بی‌نهایت بلوک بچین و رکورد بزن!",
                board = board,
                tray = tray,
                score = 0,
                bestScore = prof.classicBestScore,
            )
            _activeGame.value = state
            saveClassicSnapshot(state)
        }
    }

    fun startAdventureStage(stageNumber: Int, bypassHeartCheck: Boolean = false) {
        viewModelScope.launch {
            repository.refreshHeartsIfNeeded()
            val prof = repository.profileFlow.first()
            if (!bypassHeartCheck && prof.hearts <= 0) {
                showToast("جان‌های شما تمام شده! از فروشگاه یا تبلیغ جایزه‌دار جان بگیرید.")
                return@launch
            }
            val stage = CityCatalog.stageForNumber(stageNumber)
            val (board, preRevealed) = BlockBoardEngine.buildAdventureBoard(
                secretWord = stage.city.puzzleLetters,
                hiddenLetterCount = stage.hiddenLetterCount,
                obstacleCount = stage.obstacleCount,
                seed = stageNumber * 9973L,
            )
            val tray = BlockBoardEngine.generateTray(board, Random(stageNumber * 131L))
            val secret = stage.city.puzzleLetters
            val initialGuessed = List(secret.length) { idx ->
                if (idx in preRevealed) secret[idx] else null
            }

            _activeGame.value = ActiveGameUiState(
                mode = GameMode.ADVENTURE,
                displayTitleFa = stage.titleFa,
                subtitleFa = "استان ${stage.city.provinceFa} • ${stage.tierLabelFa}",
                board = board,
                tray = tray,
                bestScore = stages.value.firstOrNull { it.stageNumber == stageNumber }?.bestScore ?: 0,
                movesUsed = 0,
                maxMoves = stage.maxMoves,
                targetScore = stage.targetScore,
                stageNumber = stageNumber,
                city = stage.city,
                secretWord = secret,
                revealedSlotIndices = preRevealed,
                guessedLetters = initialGuessed,
                candidateKeyboardLetters = buildKeyboardLetters(secret, stageNumber.toLong()),
            )
        }
    }

    fun startDailyChallenge() {
        viewModelScope.launch {
            val daySeed = repository.currentDayKey()
            val city = CityCatalog.dailyChallengeCity(daySeed)
            val secret = city.puzzleLetters
            val (board, preRevealed) = BlockBoardEngine.buildAdventureBoard(
                secretWord = secret,
                hiddenLetterCount = secret.length,  // همه حروف مخفی
                obstacleCount = 4,
                seed = daySeed * 7919L,
            )
            val tray = BlockBoardEngine.generateTray(board, Random(daySeed))
            val initialGuessed = List(secret.length) { idx ->
                if (idx in preRevealed) secret[idx] else null
            }
            _activeGame.value = ActiveGameUiState(
                mode = GameMode.DAILY_CHALLENGE,
                displayTitleFa = "چالش روزانه",
                subtitleFa = "کشف شهر امروز (${city.provinceFa}) + جایزه ویژه",
                board = board,
                tray = tray,
                movesUsed = 0,
                maxMoves = 34,
                targetScore = 600,
                city = city,
                secretWord = secret,
                revealedSlotIndices = preRevealed,
                guessedLetters = initialGuessed,
                candidateKeyboardLetters = buildKeyboardLetters(secret, daySeed),
            )
        }
    }

    fun startWeeklyChallenge() {
        viewModelScope.launch {
            val weekSeed = repository.currentWeekKey()
            val board = BlockBoardEngine.emptyBoard()
            val tray = BlockBoardEngine.generateTray(board, Random(weekSeed * 3571L))
            _activeGame.value = ActiveGameUiState(
                mode = GameMode.WEEKLY_CHALLENGE,
                displayTitleFa = "چالش هفتگی قهرمانان",
                subtitleFa = "امتیاز جمع کن تا به جایزه ۳۰۰ سکه‌ای هفته برسی!",
                board = board,
                tray = tray,
                targetScore = 2500,
            )
        }
    }

    fun startSpecialEvent(event: SpecialEventStage) {
        viewModelScope.launch {
            val secret = normalizePersianWord(event.secretWordFa)
            val (board, preRevealed) = BlockBoardEngine.buildAdventureBoard(
                secretWord = secret,
                hiddenLetterCount = secret.length,
                obstacleCount = 3,
                seed = event.id.hashCode().toLong(),
            )
            val tray = BlockBoardEngine.generateTray(board)
            val initialGuessed = List(secret.length) { idx ->
                if (idx in preRevealed) secret[idx] else null
            }
            _activeGame.value = ActiveGameUiState(
                mode = GameMode.SPECIAL_EVENT,
                displayTitleFa = event.titleFa,
                subtitleFa = event.occasionFa,
                board = board,
                tray = tray,
                movesUsed = 0,
                maxMoves = event.maxMoves,
                targetScore = 500,
                specialEvent = event,
                secretWord = secret,
                revealedSlotIndices = preRevealed,
                guessedLetters = initialGuessed,
                candidateKeyboardLetters = buildKeyboardLetters(secret, event.id.hashCode().toLong()),
            )
        }
    }

    fun selectTrayPiece(index: Int) {
        _activeGame.update { state ->
            if (state == null || state.isGameOver || state.isStageWon) return@update state
            if (state.tray.getOrNull(index) == null) return@update state
            val toggled = if (state.selectedTrayIndex == index) null else index
            state.copy(selectedTrayIndex = toggled, hammerModeActive = false)
        }
    }

    fun toggleHammerMode() {
        val prof = profile.value
        if (prof.hammerCount <= 0) {
            showToast("ابزار «حذف یک بلوک» ندارید! از فروشگاه تهیه کنید.")
            return
        }
        _activeGame.update { state ->
            if (state == null || state.isGameOver || state.isStageWon) return@update state
            state.copy(hammerModeActive = !state.hammerModeActive, selectedTrayIndex = null)
        }
    }

    fun onBoardCellTapped(row: Int, col: Int) {
        val current = _activeGame.value ?: return
        if (current.isGameOver || current.isStageWon) return

        if (current.hammerModeActive) {
            applyHammerOnCell(row, col)
            return
        }

        val selectedIndex = current.selectedTrayIndex
        if (selectedIndex != null) {
            placeTrayPiece(selectedIndex, row, col)
        }
    }

    private fun applyHammerOnCell(row: Int, col: Int) {
        val current = _activeGame.value ?: return
        if (!current.board[row][col].occupied) {
            showToast("روی یکی از بلوک‌های رنگی تخته بزنید.")
            return
        }
        viewModelScope.launch {
            if (!repository.consumeBooster(BoosterType.REMOVE_BLOCK)) return@launch
            repository.recordBoosterUsed()
            val (updatedBoard, revealedSlot) = BlockBoardEngine.clearSingleCell(current.board, row, col)
            soundManager.playLineClear(1)

            val updatedRevealed = current.revealedSlotIndices.toMutableSet()
            val updatedGuessed = current.guessedLetters.toMutableList()
            if (revealedSlot != null && revealedSlot in current.secretWord.indices) {
                updatedRevealed.add(revealedSlot)
                updatedGuessed[revealedSlot] = current.secretWord[revealedSlot]
                soundManager.playLetterRevealed()
            }

            val updated = current.copy(
                board = updatedBoard,
                hammerModeActive = false,
                revealedSlotIndices = updatedRevealed,
                guessedLetters = updatedGuessed,
                recentClearedCells = setOf(CellCoord(row, col)),
                floatingBannerText = "یک بلوک حذف شد!",
                floatingEventId = System.currentTimeMillis(),
            )
            _activeGame.value = updated
            if (current.mode == GameMode.CLASSIC) saveClassicSnapshot(updated)
            checkWordVictoryOrAutoCheck(updated)
            scheduleClearEffectReset()
        }
    }

    fun useShuffleBooster() {
        val current = _activeGame.value ?: return
        if (current.isGameOver || current.isStageWon) return
        val prof = profile.value
        if (prof.shuffleCount <= 0) {
            showToast("ابزار «جابه‌جایی قطعه» ندارید! از فروشگاه تهیه کنید.")
            return
        }
        viewModelScope.launch {
            if (!repository.consumeBooster(BoosterType.SHUFFLE_PIECES)) return@launch
            repository.recordBoosterUsed()
            val newTray = BlockBoardEngine.generateTray(current.board, preferSolvable = true)
            soundManager.playBlockPlace()
            val updated = current.copy(
                tray = newTray,
                selectedTrayIndex = null,
                hammerModeActive = false,
                floatingBannerText = "قطعات جدید جایگزین شدند!",
                floatingEventId = System.currentTimeMillis(),
            )
            _activeGame.value = updated
            if (current.mode == GameMode.CLASSIC) saveClassicSnapshot(updated)
        }
    }

    fun useRevealLetterBooster() {
        val current = _activeGame.value ?: return
        if (current.secretWord.isEmpty() || current.isGameOver || current.isStageWon) return
        val prof = profile.value
        if (prof.revealLetterCount <= 0) {
            showToast("ابزار «نمایش یک حرف» ندارید! از فروشگاه تهیه کنید.")
            return
        }
        val unrevealed = current.secretWord.indices.filter { it !in current.revealedSlotIndices }
        if (unrevealed.isEmpty()) {
            showToast("همه حروف نام شهر کشف شده‌اند!")
            return
        }
        viewModelScope.launch {
            if (!repository.consumeBooster(BoosterType.REVEAL_LETTER)) return@launch
            repository.recordBoosterUsed()
            val slotToReveal = unrevealed.first()
            val ch = current.secretWord[slotToReveal]
            // Also remove its tile from the board if it was sitting on the board
            val updatedBoard = current.board.map { row ->
                row.map { cell ->
                    if (cell.letterSlotIndex == slotToReveal) BoardCell() else cell
                }
            }
            val updatedRevealed = current.revealedSlotIndices + slotToReveal
            val updatedGuessed = current.guessedLetters.toMutableList()
            updatedGuessed[slotToReveal] = ch
            soundManager.playLetterRevealed()

            val updated = current.copy(
                board = updatedBoard,
                revealedSlotIndices = updatedRevealed,
                guessedLetters = updatedGuessed,
                floatingBannerText = "حرف «$ch» نمایان شد!",
                floatingEventId = System.currentTimeMillis(),
            )
            _activeGame.value = updated
            checkWordVictoryOrAutoCheck(updated)
        }
    }

    fun placeTrayPiece(trayIndex: Int, anchorRow: Int, anchorCol: Int): Boolean {
        val current = _activeGame.value ?: return false
        if (current.isGameOver || current.isStageWon) return false
        val piece = current.tray.getOrNull(trayIndex) ?: return false

        val outcome = BlockBoardEngine.placePiece(
            board = current.board,
            piece = piece,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            currentComboStreak = current.comboStreak,
        ) ?: return false

        val newScore = current.score + outcome.pointsEarned
        val newBest = maxOf(current.bestScore, newScore)
        val totalLines = current.linesCleared + outcome.clearedRows.size + outcome.clearedCols.size
        val nextMaxCombo = maxOf(current.maxCombo, outcome.newComboStreak)
        val nextMovesUsed = current.movesUsed + 1

        // Update tray (refill when all 3 used)
        val nextTrayMutable = current.tray.toMutableList()
        nextTrayMutable[trayIndex] = null
        val finalTray: List<BlockPiece?> = if (nextTrayMutable.all { it == null }) {
            BlockBoardEngine.generateTray(
                board = outcome.updatedBoard,
                preferSolvable = current.mode != GameMode.CLASSIC,
            )
        } else {
            nextTrayMutable
        }

        // Update revealed letters
        val updatedRevealed = current.revealedSlotIndices.toMutableSet()
        val updatedGuessed = current.guessedLetters.toMutableList()
        for (slotIdx in outcome.newlyRevealedSlotIndices) {
            if (slotIdx in current.secretWord.indices) {
                updatedRevealed.add(slotIdx)
                updatedGuessed[slotIdx] = current.secretWord[slotIdx]
            }
        }

        // Cleared cells animation set
        val clearedCells = buildSet {
            for (r in outcome.clearedRows) {
                for (c in 0 until GRID_SIZE) add(CellCoord(r, c))
            }
            for (c in outcome.clearedCols) {
                for (r in 0 until GRID_SIZE) add(CellCoord(r, c))
            }
        }

        // Sound effects
        soundManager.playBlockPlace()
        val clearedCount = outcome.clearedRows.size + outcome.clearedCols.size
        if (clearedCount > 0) {
            soundManager.playLineClear(clearedCount)
        }
        if (outcome.newComboStreak >= 2 || clearedCount >= 2) {
            soundManager.playCombo(maxOf(outcome.newComboStreak, clearedCount))
        }
        if (outcome.newlyRevealedSlotIndices.isNotEmpty()) {
            soundManager.playLetterRevealed()
        }
        if (outcome.coinsEarned > 0) {
            soundManager.playCoinEarned()
        }

        val bannerText = buildBannerText(
            points = outcome.pointsEarned,
            linesCleared = clearedCount,
            comboStreak = outcome.newComboStreak,
            lettersRevealed = outcome.newlyRevealedSlotIndices.size,
        )

        val updatedState = current.copy(
            board = outcome.updatedBoard,
            tray = finalTray,
            selectedTrayIndex = null,
            score = newScore,
            bestScore = newBest,
            linesCleared = totalLines,
            comboStreak = outcome.newComboStreak,
            maxCombo = nextMaxCombo,
            movesUsed = nextMovesUsed,
            revealedSlotIndices = updatedRevealed,
            guessedLetters = updatedGuessed,
            hammerModeActive = false,
            recentClearedCells = clearedCells,
            floatingBannerText = bannerText,
            floatingEventId = System.currentTimeMillis(),
        )
        _activeGame.value = updatedState
        scheduleClearEffectReset()

        viewModelScope.launch {
            if (outcome.coinsEarned > 0) {
                repository.addCoins(outcome.coinsEarned)
            }
            repository.recordPlacementStats(
                blocksPlaced = 1,
                linesCleared = clearedCount,
                comboTriggered = outcome.newComboStreak >= 2 || clearedCount >= 2,
                lettersRevealed = outcome.newlyRevealedSlotIndices.size,
                pointsEarned = outcome.pointsEarned,
                currentBestClassicOrRunScore = newScore,
                isClassicMode = current.mode == GameMode.CLASSIC,
            )
            if (current.mode == GameMode.CLASSIC) {
                saveClassicSnapshot(updatedState)
            }
        }

        // Check word victory first, then board space / move limit
        val wonNow = checkWordVictoryOrAutoCheck(updatedState)
        if (!wonNow) {
            val outOfMoves = updatedState.maxMoves > 0 && updatedState.movesUsed >= updatedState.maxMoves
            val noMoreSpace = !BlockBoardEngine.canAnyPieceFit(updatedState.board, updatedState.tray)
            if (outOfMoves || noMoreSpace) {
                triggerGameOver(
                    state = updatedState,
                    reasonFa = if (outOfMoves) {
                        "تعداد حرکات مجاز این مرحله به پایان رسید!"
                    } else {
                        "فضای کافی برای قرار دادن قطعات باقی نمانده است!"
                    },
                )
            }
        }

        return true
    }

    fun onKeyboardLetterTapped(letter: Char) {
        val current = _activeGame.value ?: return
        if (current.secretWord.isEmpty() || current.isGameOver || current.isStageWon) return

        val nextEmptySlot = current.guessedLetters.indexOfFirst { it == null }
        if (nextEmptySlot == -1) return

        val updated = current.guessedLetters.toMutableList()
        updated[nextEmptySlot] = letter
        soundManager.playBlockPlace()

        val nextState = current.copy(guessedLetters = updated)
        _activeGame.value = nextState

        if (updated.none { it == null }) {
            val formed = updated.filterNotNull().joinToString("")
            if (formed == current.secretWord) {
                handleStageVictory(nextState)
            } else {
                // Wrong guess feedback: reset only unrevealed slots
                val resetGuessed = List(current.secretWord.length) { idx ->
                    if (idx in current.revealedSlotIndices) current.secretWord[idx] else null
                }
                _activeGame.value = nextState.copy(
                    guessedLetters = resetGuessed,
                    wrongGuessEventId = System.currentTimeMillis(),
                    floatingBannerText = "نام شهر اشتباه بود! دوباره حدس بزن یا خط پاک کن.",
                    floatingEventId = System.currentTimeMillis(),
                )
            }
        }
    }

    fun onGuessSlotTapped(slotIndex: Int) {
        val current = _activeGame.value ?: return
        if (slotIndex in current.revealedSlotIndices) return
        if (slotIndex !in current.guessedLetters.indices) return
        val updated = current.guessedLetters.toMutableList()
        updated[slotIndex] = null
        _activeGame.value = current.copy(guessedLetters = updated)
    }

    private fun checkWordVictoryOrAutoCheck(state: ActiveGameUiState): Boolean {
        if (state.secretWord.isEmpty()) return false
        if (state.revealedSlotIndices.size >= state.secretWord.length) {
            handleStageVictory(state)
            return true
        }
        return false
    }

    private fun handleStageVictory(state: ActiveGameUiState) {
        if (state.isStageWon) return
        soundManager.playStageComplete()
        soundManager.playCoinEarned()

        val stars = when {
            state.maxMoves == 0 -> 3
            state.movesUsed <= (state.maxMoves * 0.55f) -> 3
            state.movesUsed <= (state.maxMoves * 0.80f) -> 2
            else -> 1
        }

        val rewardCoins = when (state.mode) {
            GameMode.ADVENTURE -> {
                val stage = state.stageNumber?.let { CityCatalog.stageForNumber(it) }
                (stage?.rewardCoins ?: 50) + (stars - 1) * 15
            }
            GameMode.DAILY_CHALLENGE -> 110
            GameMode.SPECIAL_EVENT -> state.specialEvent?.rewardCoins ?: 120
            else -> 50
        }

        val wonState = state.copy(
            isStageWon = true,
            wonStars = stars,
            wonCoins = rewardCoins,
            revealedSlotIndices = state.secretWord.indices.toSet(),
            guessedLetters = state.secretWord.toList(),
        )
        _activeGame.value = wonState

        viewModelScope.launch {
            when (state.mode) {
                GameMode.ADVENTURE -> {
                    state.stageNumber?.let { num ->
                        repository.completeAdventureStage(
                            stageNumber = num,
                            score = state.score,
                            stars = stars,
                            rewardCoins = rewardCoins,
                        )
                    }
                }
                GameMode.DAILY_CHALLENGE -> {
                    repository.addCoins(rewardCoins)
                    repository.markDailyChallengeCompleted(repository.currentDayKey())
                }
                GameMode.SPECIAL_EVENT -> {
                    repository.addCoins(rewardCoins)
                    state.specialEvent?.let { repository.markEventCompleted(it.id) }
                }
                else -> Unit
            }
        }
    }

    private fun triggerGameOver(state: ActiveGameUiState, reasonFa: String) {
        soundManager.playGameOver()
        _activeGame.value = state.copy(
            isGameOver = true,
            gameOverReasonFa = reasonFa,
        )
        viewModelScope.launch {
            when (state.mode) {
                GameMode.CLASSIC -> {
                    repository.finishClassicGame(
                        score = state.score,
                        linesCleared = state.linesCleared,
                        maxCombo = state.maxCombo,
                    )
                    // ارسال رکورد به لیدربورد زنده
                    syncClassicScoreToLeaderboard(state.score)
                }
                GameMode.ADVENTURE -> {
                    repository.consumeHeart()
                }
                else -> Unit
            }
        }
    }

    fun reviveWithCoins() {
        val current = _activeGame.value ?: return
        if (!current.isGameOver) return
        viewModelScope.launch {
            if (!repository.spendCoins(60)) {
                showToast("سکه کافی ندارید (۶۰ سکه لازم است).")
                return@launch
            }
            applySecondChance(current)
        }
    }

    fun requestRewardedAd(purpose: AdRewardPurpose, boosterType: BoosterType? = null) {
        adAdapter.prepareAd(purpose)
        _pendingAdRequest.value = PendingAdRequest(purpose, boosterType)
    }

    fun cancelRewardedAd() {
        _pendingAdRequest.value = null
    }

    /**
     * نمایش واقعی تبلیغ (تپسل). اگر SDK متصل نباشد، همان completeRewardedAd آزمایشی اجرا می‌شود.
     */
    fun showPendingRewardedAd() {
        val req = _pendingAdRequest.value ?: return
        if (!adAdapter.isLiveSdkConnected) {
            completeRewardedAd()
            return
        }
        adAdapter.showRewarded(
            purpose = req.purpose,
            onRewarded = {
                // جایزه را روی main thread اعمال کن
                viewModelScope.launch {
                    completeRewardedAd()
                }
            },
            onFailed = { msg ->
                viewModelScope.launch {
                    _pendingAdRequest.value = null
                    showToast("تبلیغ در دسترس نیست: $msg")
                }
            },
            onDismissed = { },
        )
    }

    fun completeRewardedAd() {
        val req = _pendingAdRequest.value ?: return
        _pendingAdRequest.value = null
        viewModelScope.launch {
            when (req.purpose) {
                AdRewardPurpose.FREE_COINS -> {
                    repository.addCoins(60)
                    soundManager.playCoinEarned()
                    showToast("۶۰ سکه هدیه اضافه شد!")
                }
                AdRewardPurpose.SECOND_CHANCE -> {
                    _activeGame.value?.let { applySecondChance(it) }
                }
                AdRewardPurpose.FREE_BOOSTER -> {
                    val b = req.boosterType ?: BoosterType.REMOVE_BLOCK
                    repository.addBooster(b, 1)
                    soundManager.playCoinEarned()
                    showToast("۱ عدد «${b.titleFa}» دریافت کردید!")
                }
                AdRewardPurpose.WHEEL_SPIN -> {
                    spinWheelGrantPrize()
                }
                AdRewardPurpose.REFILL_HEART -> {
                    repository.addHearts(2)
                    soundManager.playCoinEarned()
                    showToast("۲ جان اضافه دریافت کردید!")
                }
            }
        }
    }

    private fun applySecondChance(current: ActiveGameUiState) {
        val (clearedBoard, revealedSlots) = BlockBoardEngine.clearCenterBlast(current.board)
        val updatedRevealed = current.revealedSlotIndices.toMutableSet()
        val updatedGuessed = current.guessedLetters.toMutableList()
        for (slot in revealedSlots) {
            if (slot in current.secretWord.indices) {
                updatedRevealed.add(slot)
                updatedGuessed[slot] = current.secretWord[slot]
            }
        }
        val newTray = BlockBoardEngine.generateTray(clearedBoard, preferSolvable = true)
        val extraMaxMoves = if (current.maxMoves > 0) current.maxMoves + 10 else 0
        soundManager.playStageComplete()
        val revived = current.copy(
            board = clearedBoard,
            tray = newTray,
            maxMoves = extraMaxMoves,
            isGameOver = false,
            gameOverReasonFa = "",
            revealedSlotIndices = updatedRevealed,
            guessedLetters = updatedGuessed,
            floatingBannerText = "فرصت مجدد فعال شد!",
            floatingEventId = System.currentTimeMillis(),
        )
        _activeGame.value = revived
        checkWordVictoryOrAutoCheck(revived)
    }

    fun exitActiveGame() {
        _activeGame.value = null
    }

    fun claimDailyLoginReward() {
        viewModelScope.launch {
            val prof = repository.profileFlow.first()
            val today = repository.currentDayKey()
            if (prof.lastLoginClaimDay >= today) {
                _showDailyLoginDialog.value = false
                return@launch
            }
            val nextStreak = if (prof.lastLoginClaimDay == today - 1L) {
                (prof.loginStreakDay + 1) % 7
            } else {
                0
            }
            val reward = MissionCatalog.LOGIN_STREAK_REWARDS[nextStreak]
            repository.addCoins(reward.first)
            when (nextStreak) {
                2 -> repository.addBooster(BoosterType.REMOVE_BLOCK, 1)
                4 -> repository.addBooster(BoosterType.SHUFFLE_PIECES, 1)
                5 -> repository.addBooster(BoosterType.REVEAL_LETTER, 1)
                6 -> {
                    repository.addBooster(BoosterType.REMOVE_BLOCK, 1)
                    repository.addBooster(BoosterType.SHUFFLE_PIECES, 1)
                    repository.addBooster(BoosterType.REVEAL_LETTER, 1)
                }
            }
            repository.markDailyLoginClaimed(today, nextStreak)
            soundManager.playCoinEarned()
            showToast("جایزه روزانه دریافت شد: ${reward.second}")
            _showDailyLoginDialog.value = false
        }
    }

    fun spinLuckyWheel(useCoins: Boolean): WheelPrize? {
        val prof = profile.value
        val today = repository.currentDayKey()
        val hasFree = prof.lastFreeWheelDay < today
        if (!hasFree && !useCoins) return null

        val prize = MissionCatalog.WHEEL_PRIZES.random()
        viewModelScope.launch {
            if (hasFree) {
                repository.markFreeWheelUsed(today)
            } else {
                if (!repository.spendCoins(40)) {
                    showToast("سکه کافی نیست (۴۰ سکه).")
                    return@launch
                }
            }
            delay(2300L)
            applyWheelPrize(prize)
        }
        return prize
    }

    private suspend fun spinWheelGrantPrize() {
        val prize = MissionCatalog.WHEEL_PRIZES.random()
        applyWheelPrize(prize)
    }

    private suspend fun applyWheelPrize(prize: WheelPrize) {
        if (prize.coins > 0) repository.addCoins(prize.coins)
        if (prize.booster != null) repository.addBooster(prize.booster, 1)
        if (prize.hearts > 0) repository.addHearts(prize.hearts)
        soundManager.playCoinEarned()
        showToast("تبریک! برنده «${prize.labelFa}» شدید!")
    }

    fun buyBooster(type: BoosterType) {
        viewModelScope.launch {
            if (repository.spendCoins(type.coinCost)) {
                repository.addBooster(type, 1)
                soundManager.playCoinEarned()
                showToast("۱ عدد «${type.titleFa}» خریداری شد!")
            } else {
                showToast("سکه کافی ندارید! (${type.coinCost.toPersianDigits()} سکه لازم است)")
            }
        }
    }

    fun buyFullHearts() {
        viewModelScope.launch {
            if (repository.spendCoins(80)) {
                repository.refillHeartsFull()
                soundManager.playCoinEarned()
                showToast("جان‌های شما کاملاً پر شد!")
            } else {
                showToast("سکه کافی ندارید (۸۰ سکه لازم است).")
            }
        }
    }

    fun claimMission(missionId: String) {
        viewModelScope.launch {
            val coins = repository.claimMissionReward(missionId)
            if (coins > 0) {
                soundManager.playCoinEarned()
                showToast("+${coins.toPersianDigits()} سکه پاداش مأموریت دریافت شد!")
            }
        }
    }

    fun claimAchievement(achievementId: String) {
        viewModelScope.launch {
            val coins = repository.claimAchievementReward(achievementId)
            if (coins > 0) {
                soundManager.playCoinEarned()
                showToast("+${coins.toPersianDigits()} سکه پاداش مدال دریافت شد!")
            }
        }
    }

    fun claimWeeklyReward() {
        viewModelScope.launch {
            val prof = profile.value
            val weekKey = repository.currentWeekKey()
            if (prof.weeklyKey == weekKey && prof.weeklyScoreProgress >= 2500 && !prof.weeklyRewardClaimed) {
                repository.addCoins(300)
                repository.addBooster(BoosterType.REVEAL_LETTER, 1)
                repository.markWeeklyRewardClaimed(weekKey)
                soundManager.playStageComplete()
                showToast("جایزه چالش هفتگی (۳۰۰ سکه + ۱ نمایش حرف) دریافت شد!")
            }
        }
    }

    fun updatePlayerProfile(name: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.updateProfile(name, avatarIndex)
            showToast("پروفایل با موفقیت ذخیره شد.")
        }
    }

    fun setSfxEnabled(enabled: Boolean) = viewModelScope.launch { repository.setSfxEnabled(enabled) }
    fun setMusicEnabled(enabled: Boolean) = viewModelScope.launch { repository.setMusicEnabled(enabled) }
    fun setHapticsEnabled(enabled: Boolean) = viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    fun setSfxVolume(vol: Float) = viewModelScope.launch { repository.setSfxVolume(vol) }
    fun setMusicVolume(vol: Float) = viewModelScope.launch { repository.setMusicVolume(vol) }
    fun setDarkTheme(enabled: Boolean) = viewModelScope.launch { repository.setDarkThemeEnabled(enabled) }
    fun markTutorialSeen() = viewModelScope.launch { repository.setTutorialSeen(true) }
    fun reopenTutorial() = viewModelScope.launch { repository.setTutorialSeen(false) }

    private fun scheduleClearEffectReset() {
        viewModelScope.launch {
            delay(420L)
            _activeGame.update { it?.copy(recentClearedCells = emptySet()) }
        }
    }

    private fun buildKeyboardLetters(secretWord: String, seed: Long): List<Char> {
        val persianPool = listOf('ا', 'ب', 'پ', 'ت', 'ج', 'د', 'ر', 'ز', 'س', 'ش', 'ع', 'ف', 'ق', 'ک', 'گ', 'ل', 'م', 'ن', 'و', 'ه', 'ی')
        val uniqueWordChars = secretWord.toList().distinct()
        val rng = Random(seed)
        val distractors = persianPool.filter { it !in uniqueWordChars }.shuffled(rng).take(4)
        return (uniqueWordChars + distractors).shuffled(rng)
    }

    private fun buildBannerText(
        points: Int,
        linesCleared: Int,
        comboStreak: Int,
        lettersRevealed: Int,
    ): String {
        val parts = mutableListOf<String>()
        if (comboStreak >= 2) {
            parts.add("کمبو ×${comboStreak.toPersianDigits()}!")
        } else if (linesCleared >= 2) {
            parts.add("${linesCleared.toPersianDigits()} خط هم‌زمان!")
        } else if (linesCleared == 1) {
            parts.add("آفرین!")
        }
        if (lettersRevealed > 0) {
            parts.add("${lettersRevealed.toPersianDigits()} حرف کشف شد!")
        }
        parts.add("+${points.toPersianDigits()}")
        return parts.joinToString(" • ")
    }

    private suspend fun saveClassicSnapshot(state: ActiveGameUiState) {
        val obj = JSONObject()
        obj.put("b", BlockBoardEngine.serializeBoard(state.board))
        obj.put("t", BlockBoardEngine.serializeTray(state.tray))
        obj.put("s", state.score)
        obj.put("l", state.linesCleared)
        obj.put("c", state.comboStreak)
        obj.put("mc", state.maxCombo)
        repository.saveClassicBoardJson(obj.toString())
    }

    private fun restoreClassicState(json: String, bestScore: Int): ActiveGameUiState? {
        return try {
            val obj = JSONObject(json)
            val board = BlockBoardEngine.deserializeBoard(obj.getString("b")) ?: return null
            val tray = BlockBoardEngine.deserializeTray(obj.getString("t")) ?: return null
            val score = obj.optInt("s", 0)
            ActiveGameUiState(
                mode = GameMode.CLASSIC,
                displayTitleFa = "بازی کلاسیک",
                subtitleFa = "ادامه بازی ذخیره‌شده",
                board = board,
                tray = tray,
                score = score,
                bestScore = maxOf(bestScore, score),
                linesCleared = obj.optInt("l", 0),
                comboStreak = obj.optInt("c", 0),
                maxCombo = obj.optInt("mc", 0),
            )
        } catch (_: Exception) {
            null
        }
    }

    // ───────────────── Online / Leaderboard ─────────────────

    private fun bootstrapOnline(displayName: String, avatarIndex: Int, classicBest: Int) {
        viewModelScope.launch {
            if (!onlineRepository.isOnlineAvailable) {
                _onlineStatusMessage.value = "حالت آفلاین – برای لیدربورد زنده google-services.json را اضافه کنید"
                return@launch
            }
            _isOnlineSyncing.value = true
            val uid = onlineRepository.ensureSignedIn()
            if (uid == null) {
                _onlineStatusMessage.value = "اتصال آنلاین برقرار نشد"
                _isOnlineSyncing.value = false
                return@launch
            }
            val stagesDone = stages.value.count { it.stars > 0 }
            val stars = stages.value.sumOf { it.stars }
            onlineRepository.upsertPlayerProfile(
                displayName = displayName,
                avatarIndex = avatarIndex,
                classicBestScore = classicBest,
                adventureStars = stars,
                stagesCompleted = stagesDone,
            )
            _onlineStatusMessage.value = "آنلاین شدید"
            _isOnlineSyncing.value = false
            observeLeaderboard(LeaderboardBoard.CLASSIC_BEST)
        }
    }

    fun observeLeaderboard(board: LeaderboardBoard) {
        _leaderboardBoard.value = board
        viewModelScope.launch {
            onlineRepository.observeLeaderboard(board).collect { list ->
                _onlineLeaderboard.value = list
            }
        }
    }

    fun switchLeaderboardBoard(board: LeaderboardBoard) {
        observeLeaderboard(board)
    }

    fun registerOrUpdateNickname(nickname: String) {
        viewModelScope.launch {
            val name = nickname.trim().take(24)
            if (name.length < 2) {
                showToast("نام کاربری حداقل ۲ حرف باشد")
                return@launch
            }
            val prof = repository.profileFlow.first()
            repository.updateProfile(name, prof.avatarIndex)
            val stagesDone = stages.value.count { it.stars > 0 }
            val starsSum = stages.value.sumOf { it.stars }
            val ok = onlineRepository.upsertPlayerProfile(
                displayName = name,
                avatarIndex = prof.avatarIndex,
                classicBestScore = prof.classicBestScore,
                adventureStars = starsSum,
                stagesCompleted = stagesDone,
            )
            showToast(if (ok) "نام شما در لیدربورد ثبت شد" else "ثبت آنلاین انجام نشد (آفلاین؟)")
        }
    }

    fun syncClassicScoreToLeaderboard(score: Int) {
        viewModelScope.launch {
            val prof = repository.profileFlow.first()
            onlineRepository.submitClassicScore(prof.playerName, prof.avatarIndex, score)
        }
    }
}
