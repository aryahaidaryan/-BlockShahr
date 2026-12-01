package com.example.domain.model

const val GRID_SIZE = 10
const val MAX_HEARTS = 5
const val HEART_REGEN_MINUTES = 15

enum class GameMode {
    CLASSIC,
    ADVENTURE,
    DAILY_CHALLENGE,
    WEEKLY_CHALLENGE,
    SPECIAL_EVENT,
}

enum class BoosterType(
    val titleFa: String,
    val descriptionFa: String,
    val coinCost: Int,
) {
    REMOVE_BLOCK(
        titleFa = "حذف یک بلوک",
        descriptionFa = "یک خانه دلخواه از صفحه را پاک می‌کند تا جا باز شود.",
        coinCost = 40,
    ),
    SHUFFLE_PIECES(
        titleFa = "جابه‌جایی قطعه",
        descriptionFa = "سه قطعه جدید و متفاوت برایت می‌آورد.",
        coinCost = 35,
    ),
    REVEAL_LETTER(
        titleFa = "نمایش یک حرف",
        descriptionFa = "یکی از حروف پنهان نام شهر را فوراً نمایان می‌کند.",
        coinCost = 50,
    ),
}

data class CellCoord(
    val row: Int,
    val col: Int,
)

data class BlockShape(
    val id: String,
    val cells: List<CellCoord>,
    val width: Int,
    val height: Int,
    val difficultyWeight: Int = 1,
)

data class BlockPiece(
    val uid: Long,
    val shape: BlockShape,
    val colorIndex: Int,
)

data class BoardCell(
    val occupied: Boolean = false,
    val colorIndex: Int = 0,
    val hiddenLetter: Char? = null,
    val letterSlotIndex: Int? = null,
    val isObstacle: Boolean = false,
)

data class PlacementPreview(
    val anchorRow: Int,
    val anchorCol: Int,
    val isValid: Boolean,
    val targetCells: Set<CellCoord>,
    val willClearRows: Set<Int>,
    val willClearCols: Set<Int>,
)

data class PlacementOutcome(
    val updatedBoard: List<List<BoardCell>>,
    val clearedRows: Set<Int>,
    val clearedCols: Set<Int>,
    val newlyRevealedSlotIndices: List<Int>,
    val pointsEarned: Int,
    val newComboStreak: Int,
    val coinsEarned: Int,
)

data class CityInfo(
    val id: String,
    val nameFa: String,
    val provinceFa: String,
    val descriptionFa: String,
    val funFactFa: String,
    val landmarkFa: String,
    val mapX: Float, // normalized 0f..1f left-to-right on Iran map
    val mapY: Float, // normalized 0f..1f top-to-bottom on Iran map
) {
    val puzzleLetters: String
        get() = normalizePersianWord(nameFa)
}

data class AdventureStage(
    val stageNumber: Int,
    val city: CityInfo,
    val titleFa: String,
    val hiddenLetterCount: Int,
    val obstacleCount: Int,
    val maxMoves: Int,
    val targetScore: Int,
    val rewardCoins: Int,
    val tierLabelFa: String,
)

data class SpecialEventStage(
    val id: String,
    val titleFa: String,
    val occasionFa: String,
    val secretWordFa: String,
    val descriptionFa: String,
    val rewardCoins: Int,
    val maxMoves: Int,
    val badgeColorHex: Long,
)

data class DailyMissionDef(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val targetCount: Int,
    val rewardCoins: Int,
    val category: MissionCategory,
)

enum class MissionCategory {
    PLACE_BLOCKS,
    CLEAR_LINES,
    COMBO_COUNT,
    SCORE_POINTS,
    COMPLETE_STAGES,
    PLAY_CLASSIC,
    USE_BOOSTERS,
    DISCOVER_LETTERS,
}

data class AchievementDef(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val targetCount: Int,
    val rewardCoins: Int,
    val badgeType: String,
)

data class WheelPrize(
    val id: String,
    val labelFa: String,
    val coins: Int = 0,
    val booster: BoosterType? = null,
    val hearts: Int = 0,
    val colorHex: Long,
)
