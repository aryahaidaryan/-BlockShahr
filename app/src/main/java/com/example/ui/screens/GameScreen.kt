package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PlayerProfileState
import com.example.domain.model.BoosterType
import com.example.domain.model.CityCatalog
import com.example.domain.model.GameMode
import com.example.domain.model.formatPersianNumber
import com.example.domain.model.toPersianDigits
import com.example.ui.components.CityDiscoveryDialog
import com.example.ui.components.GameOverDialog
import com.example.ui.components.PuzzleBoardAndTray
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.PomegranateRuby
import com.example.ui.theme.SaffronGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameScreen(
    gameState: com.example.ui.viewmodel.ActiveGameUiState,
    profile: PlayerProfileState,
    onBack: () -> Unit,
    onSelectTrayPiece: (Int) -> Unit,
    onPlacePiece: (trayIndex: Int, anchorRow: Int, anchorCol: Int) -> Boolean,
    onBoardCellTapped: (row: Int, col: Int) -> Unit,
    onToggleHammer: () -> Unit,
    onShufflePieces: () -> Unit,
    onRevealLetter: () -> Unit,
    onKeyboardLetterTapped: (Char) -> Unit,
    onGuessSlotTapped: (Int) -> Unit,
    onRestartGame: () -> Unit,
    onNextStage: (Int) -> Unit,
    onReviveWithCoins: () -> Unit,
    onReviveWithAd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val isWordMode = gameState.secretWord.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("game_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                }
                Column {
                    Text(
                        text = gameState.displayTitleFa,
                        fontFamily = LalezarFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 24.sp,
                    )
                    Text(
                        text = gameState.subtitleFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SaffronGold.copy(alpha = 0.18f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(profile.coins.toPersianDigits(), style = MaterialTheme.typography.labelLarge, color = Color(0xFFB45309))
                    }
                }
                if (gameState.mode == GameMode.CLASSIC) {
                    IconButton(
                        onClick = onRestartGame,
                        modifier = Modifier.testTag("classic_restart_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "شروع مجدد")
                    }
                }
            }
        }

        // Score & Moves Stats Bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("امتیاز", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = formatPersianNumber(gameState.score),
                        fontFamily = LalezarFontFamily,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("game_score_text"),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (gameState.maxMoves > 0) "حرکت باقی‌مانده" else "بهترین رکورد",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (gameState.maxMoves > 0) {
                            (gameState.maxMoves - gameState.movesUsed).coerceAtLeast(0).toPersianDigits()
                        } else {
                            formatPersianNumber(gameState.bestScore)
                        },
                        fontFamily = LalezarFontFamily,
                        fontSize = 22.sp,
                        color = if (gameState.maxMoves > 0 && (gameState.maxMoves - gameState.movesUsed) <= 5) PomegranateRuby else Color(0xFFD97706),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("خط پاک‌شده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = gameState.linesCleared.toPersianDigits(),
                        fontFamily = LalezarFontFamily,
                        fontSize = 22.sp,
                        color = EmeraldCaspian,
                    )
                }
            }
        }

        // City / Secret Word Discovery Strip (for Adventure, Daily, Special Event)
        if (isWordMode) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "با پاک کردن خانه‌های «؟» حروف شهر را پیدا کن یا نامش را حدس بزن:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Letter Slots (in natural RTL Persian reading order!)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        gameState.secretWord.indices.forEach { slotIdx ->
                            val isRevealed = slotIdx in gameState.revealedSlotIndices
                            val ch = gameState.guessedLetters.getOrNull(slotIdx)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isRevealed -> EmeraldCaspian.copy(alpha = 0.22f)
                                            ch != null -> PersianTurquoise.copy(alpha = 0.2f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .border(
                                        width = 1.5.dp,
                                        color = when {
                                            isRevealed -> EmeraldCaspian
                                            ch != null -> PersianTurquoise
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable(enabled = !isRevealed && ch != null) {
                                        onGuessSlotTapped(slotIdx)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = ch?.toString() ?: "؟",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = when {
                                        isRevealed -> Color(0xFF047857)
                                        ch != null -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }

                    // Candidate Persian Letter Keyboard
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        gameState.candidateKeyboardLetters.forEach { letter ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onKeyboardLetterTapped(letter) }
                                    .testTag("keyboard_letter_$letter"),
                            ) {
                                Text(
                                    text = letter.toString(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Main 10x10 Board + 3-Piece Tray
        PuzzleBoardAndTray(
            board = gameState.board,
            tray = gameState.tray,
            selectedTrayIndex = gameState.selectedTrayIndex,
            hammerModeActive = gameState.hammerModeActive,
            hapticsEnabled = profile.hapticsEnabled,
            recentClearedCells = gameState.recentClearedCells,
            floatingBannerText = gameState.floatingBannerText,
            floatingEventId = gameState.floatingEventId,
            onSelectTrayPiece = onSelectTrayPiece,
            onPlacePiece = onPlacePiece,
            onBoardCellTapped = onBoardCellTapped,
        )

        // Boosters Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BoosterChipButton(
                title = BoosterType.REMOVE_BLOCK.titleFa,
                count = profile.hammerCount,
                active = gameState.hammerModeActive,
                icon = Icons.Rounded.Build,
                accent = PomegranateRuby,
                onClick = onToggleHammer,
                modifier = Modifier
                    .weight(1f)
                    .testTag("booster_hammer_button"),
            )
            BoosterChipButton(
                title = BoosterType.SHUFFLE_PIECES.titleFa,
                count = profile.shuffleCount,
                active = false,
                icon = Icons.Rounded.Shuffle,
                accent = PersianTurquoise,
                onClick = onShufflePieces,
                modifier = Modifier
                    .weight(1f)
                    .testTag("booster_shuffle_button"),
            )
            if (isWordMode) {
                BoosterChipButton(
                    title = BoosterType.REVEAL_LETTER.titleFa,
                    count = profile.revealLetterCount,
                    active = false,
                    icon = Icons.Rounded.Lightbulb,
                    accent = SaffronGold,
                    onClick = onRevealLetter,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("booster_reveal_button"),
                )
            }
        }

        if (gameState.hammerModeActive) {
            Text(
                text = "حالت حذف فعال است: روی یک بلوک در صفحه بزنید تا پاک شود.",
                style = MaterialTheme.typography.labelMedium,
                color = PomegranateRuby,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    // Victory Modal for Adventure / Daily / Special Events
    if (gameState.isStageWon) {
        val nextNum = (gameState.stageNumber ?: 0) + 1
        val hasNext = gameState.mode == GameMode.ADVENTURE && nextNum <= CityCatalog.STAGES.size
        CityDiscoveryDialog(
            city = gameState.city,
            specialEvent = gameState.specialEvent,
            stars = gameState.wonStars,
            wonCoins = gameState.wonCoins,
            score = gameState.score,
            hasNextStage = hasNext,
            onNextStage = { onNextStage(nextNum) },
            onBackToMap = onBack,
        )
    }

    // Game Over Modal
    if (gameState.isGameOver) {
        GameOverDialog(
            mode = gameState.mode,
            score = gameState.score,
            bestScore = gameState.bestScore,
            reasonFa = gameState.gameOverReasonFa,
            coins = profile.coins,
            onReviveWithCoins = onReviveWithCoins,
            onReviveWithAd = onReviveWithAd,
            onRetry = onRestartGame,
            onExit = onBack,
        )
    }
}

@Composable
private fun BoosterChipButton(
    title: String,
    count: Int,
    active: Boolean,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (active) accent.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                shape = RoundedCornerShape(16.dp),
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            BadgedBox(
                badge = {
                    Badge(containerColor = accent, contentColor = Color.White) {
                        Text(count.toPersianDigits())
                    }
                },
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}
