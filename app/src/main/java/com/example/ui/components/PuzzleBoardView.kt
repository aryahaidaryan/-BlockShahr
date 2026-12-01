package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.domain.model.BlockBoardEngine
import com.example.domain.model.BlockPiece
import com.example.domain.model.BoardCell
import com.example.domain.model.CellCoord
import com.example.domain.model.GRID_SIZE
import com.example.domain.model.PlacementPreview
import com.example.ui.theme.BlockColors
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.PomegranateRuby
import com.example.ui.theme.SaffronGold
import kotlin.math.roundToInt

@Composable
fun PuzzleBoardAndTray(
    board: List<List<BoardCell>>,
    tray: List<BlockPiece?>,
    selectedTrayIndex: Int?,
    hammerModeActive: Boolean,
    hapticsEnabled: Boolean,
    recentClearedCells: Set<CellCoord>,
    floatingBannerText: String?,
    floatingEventId: Long,
    onSelectTrayPiece: (Int) -> Unit,
    onPlacePiece: (trayIndex: Int, anchorRow: Int, anchorCol: Int) -> Boolean,
    onBoardCellTapped: (row: Int, col: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    var boardTopLeftRoot by remember { mutableStateOf(Offset.Zero) }
    var boardWidthPx by remember { mutableStateOf(0f) }

    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var dragFingerRoot by remember { mutableStateOf(Offset.Zero) }
    var preview by remember { mutableStateOf<PlacementPreview?>(null) }

    // Finger-lift offset so the player's finger doesn't cover the target placement cells
    val liftOffsetPx = with(density) { 78.dp.toPx() }

    val trayCentersRoot = remember { mutableMapOf<Int, Offset>() }

    fun updateDragPreview(trayIdx: Int, fingerRoot: Offset) {
        val piece = tray.getOrNull(trayIdx) ?: return
        if (boardWidthPx <= 0f) return
        val cellPx = boardWidthPx / GRID_SIZE
        val liftedCenter = Offset(fingerRoot.x, fingerRoot.y - liftOffsetPx)

        val pieceWidthPx = piece.shape.width * cellPx
        val pieceHeightPx = piece.shape.height * cellPx
        val pieceTopLeftX = liftedCenter.x - pieceWidthPx / 2f
        val pieceTopLeftY = liftedCenter.y - pieceHeightPx / 2f

        val col = ((pieceTopLeftX - boardTopLeftRoot.x) / cellPx).roundToInt()
        val row = ((pieceTopLeftY - boardTopLeftRoot.y) / cellPx).roundToInt()

        if (row in -1..GRID_SIZE && col in -1..GRID_SIZE) {
            preview = BlockBoardEngine.computePreview(board, piece, row, col)
        } else {
            preview = null
        }
    }

    // Wrap entire board+tray coordinate system in LTR so (x, y) pixel math matches (row, col) 1:1
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // 10x10 Grid Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .aspectRatio(1f)
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(LapisNavy, Color(0xFF172B4D))
                            )
                        )
                        .border(
                            width = if (hammerModeActive) 2.5.dp else 1.5.dp,
                            color = if (hammerModeActive) PomegranateRuby else PersianTurquoise.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(20.dp),
                        )
                        .padding(8.dp)
                        .onGloballyPositioned { coords ->
                            boardTopLeftRoot = coords.positionInRoot()
                            boardWidthPx = coords.size.width.toFloat()
                        }
                        .testTag("puzzle_board_grid"),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        for (r in 0 until GRID_SIZE) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                for (c in 0 until GRID_SIZE) {
                                    val cell = board[r][c]
                                    val coord = CellCoord(r, c)
                                    val isInPreview = preview?.targetCells?.contains(coord) == true
                                    val previewValid = preview?.isValid == true
                                    val isWillClearHighlight =
                                        previewValid && (r in (preview?.willClearRows ?: emptySet()) || c in (preview?.willClearCols ?: emptySet()))
                                    val isRecentlyCleared = coord in recentClearedCells

                                    BoardCellView(
                                        cell = cell,
                                        isInPreview = isInPreview,
                                        previewValid = previewValid,
                                        previewColorIndex = draggingIndex?.let { tray.getOrNull(it)?.colorIndex } ?: 0,
                                        isWillClearHighlight = isWillClearHighlight,
                                        isRecentlyCleared = isRecentlyCleared,
                                        hammerModeActive = hammerModeActive,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clickable {
                                                if (hapticsEnabled) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onBoardCellTapped(r, c)
                                            }
                                            .testTag("board_cell_${r}_${c}"),
                                    )
                                }
                            }
                        }
                    }

                    // Floating score/combo banner inside board
                    FloatingComboBanner(
                        text = floatingBannerText,
                        eventId = floatingEventId,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 12.dp),
                    )
                }

                // 3-Piece Tray
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    tonalElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (idx in 0 until 3) {
                            val piece = tray.getOrNull(idx)
                            val isDragging = draggingIndex == idx
                            val isSelected = selectedTrayIndex == idx

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isSelected -> PersianTurquoise.copy(alpha = 0.18f)
                                            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                                        }
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) PersianTurquoise else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .onGloballyPositioned { coords ->
                                        val pos = coords.positionInRoot()
                                        trayCentersRoot[idx] = Offset(
                                            pos.x + coords.size.width / 2f,
                                            pos.y + coords.size.height / 2f,
                                        )
                                    }
                                    .then(
                                        if (piece != null) {
                                            Modifier
                                                .clickable {
                                                    if (hapticsEnabled) {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                    onSelectTrayPiece(idx)
                                                }
                                                .pointerInput(piece.uid, board) {
                                                    detectDragGestures(
                                                        onDragStart = { localOffset ->
                                                            draggingIndex = idx
                                                            val center = trayCentersRoot[idx] ?: Offset.Zero
                                                            // Estimate root coordinate from tray slot center
                                                            val approxRoot = Offset(
                                                                center.x + (localOffset.x - size.width / 2f),
                                                                center.y + (localOffset.y - size.height / 2f),
                                                            )
                                                            dragFingerRoot = approxRoot
                                                            updateDragPreview(idx, approxRoot)
                                                            if (hapticsEnabled) {
                                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                            }
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragFingerRoot += dragAmount
                                                            updateDragPreview(idx, dragFingerRoot)
                                                        },
                                                        onDragEnd = {
                                                            val currentPreview = preview
                                                            if (currentPreview != null && currentPreview.isValid) {
                                                                val placed = onPlacePiece(
                                                                    idx,
                                                                    currentPreview.anchorRow,
                                                                    currentPreview.anchorCol,
                                                                )
                                                                if (placed && hapticsEnabled) {
                                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                }
                                                            }
                                                            draggingIndex = null
                                                            preview = null
                                                        },
                                                        onDragCancel = {
                                                            draggingIndex = null
                                                            preview = null
                                                        },
                                                    )
                                                }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("tray_piece_$idx"),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (piece != null && !isDragging) {
                                    MiniPiecePreview(piece = piece)
                                }
                            }
                        }
                    }
                }
            }

            // Floating Dragged Piece Overlay
            val activeDragIdx = draggingIndex
            val activeDragPiece = activeDragIdx?.let { tray.getOrNull(it) }
            if (activeDragPiece != null && boardWidthPx > 0f) {
                val cellPx = boardWidthPx / GRID_SIZE
                val pieceW = activeDragPiece.shape.width * cellPx
                val pieceH = activeDragPiece.shape.height * cellPx
                var containerRoot by remember { mutableStateOf(Offset.Zero) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(10f)
                        .onGloballyPositioned { containerRoot = it.positionInRoot() },
                ) {
                    val drawX = (dragFingerRoot.x - containerRoot.x - pieceW / 2f).roundToInt()
                    val drawY = (dragFingerRoot.y - liftOffsetPx - containerRoot.y - pieceH / 2f).roundToInt()
                    val pieceWdp = with(density) { pieceW.toDp() }
                    val pieceHdp = with(density) { pieceH.toDp() }

                    Canvas(
                        modifier = Modifier
                            .offset { IntOffset(drawX, drawY) }
                            .size(width = pieceWdp, height = pieceHdp),
                    ) {
                        val cSize = size.width / activeDragPiece.shape.width
                        val palette = BlockColors[activeDragPiece.colorIndex % BlockColors.size]
                        for (cell in activeDragPiece.shape.cells) {
                            drawGlossyBlock(
                                topLeft = Offset(cell.col * cSize + 1.5f, cell.row * cSize + 1.5f),
                                size = Size(cSize - 3f, cSize - 3f),
                                fill = palette.fill,
                                light = palette.lightEdge,
                                dark = palette.darkEdge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardCellView(
    cell: BoardCell,
    isInPreview: Boolean,
    previewValid: Boolean,
    previewColorIndex: Int,
    isWillClearHighlight: Boolean,
    isRecentlyCleared: Boolean,
    hammerModeActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isRecentlyCleared -> 1.12f
            isInPreview && previewValid -> 0.96f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "cellScale",
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = (1f - scale) * size.width * 0.5f
            val drawTopLeft = Offset(pad, pad)
            val drawSize = Size(size.width * scale, size.height * scale)

            when {
                isRecentlyCleared -> {
                    drawRoundRect(
                        color = SaffronGold.copy(alpha = 0.85f),
                        topLeft = drawTopLeft,
                        size = drawSize,
                        cornerRadius = CornerRadius(8f, 8f),
                    )
                }
                cell.occupied -> {
                    if (cell.hiddenLetter != null) {
                        // Mystery treasure letter tile
                        drawGlossyBlock(
                            topLeft = drawTopLeft,
                            size = drawSize,
                            fill = Color(0xFFD97706),
                            light = SaffronGold,
                            dark = Color(0xFF92400E),
                        )
                    } else if (cell.isObstacle) {
                        // Stone obstacle tile
                        drawGlossyBlock(
                            topLeft = drawTopLeft,
                            size = drawSize,
                            fill = Color(0xFF475569),
                            light = Color(0xFF94A3B8),
                            dark = Color(0xFF1E293B),
                        )
                    } else {
                        val palette = BlockColors[cell.colorIndex % BlockColors.size]
                        drawGlossyBlock(
                            topLeft = drawTopLeft,
                            size = drawSize,
                            fill = if (isWillClearHighlight) SaffronGold else palette.fill,
                            light = if (isWillClearHighlight) Color.White else palette.lightEdge,
                            dark = palette.darkEdge,
                        )
                    }
                    if (hammerModeActive) {
                        drawRoundRect(
                            color = PomegranateRuby.copy(alpha = 0.32f),
                            topLeft = drawTopLeft,
                            size = drawSize,
                            cornerRadius = CornerRadius(7f, 7f),
                        )
                    }
                }
                isInPreview -> {
                    val previewColor = if (previewValid) {
                        BlockColors[previewColorIndex % BlockColors.size].fill.copy(alpha = 0.58f)
                    } else {
                        PomegranateRuby.copy(alpha = 0.45f)
                    }
                    drawRoundRect(
                        color = previewColor,
                        topLeft = drawTopLeft,
                        size = drawSize,
                        cornerRadius = CornerRadius(7f, 7f),
                    )
                }
                else -> {
                    drawRoundRect(
                        color = if (isWillClearHighlight) EmeraldCaspian.copy(alpha = 0.28f) else Color(0xFF213860),
                        topLeft = drawTopLeft,
                        size = drawSize,
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                }
            }
        }

        if (cell.occupied && cell.hiddenLetter != null) {
            Text(
                text = "؟",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun MiniPiecePreview(
    piece: BlockPiece,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        val cellDp = minOf(
            maxWidth / maxOf(piece.shape.width, 3),
            maxHeight / maxOf(piece.shape.height, 3),
        ).coerceAtMost(24.dp)

        val totalW = cellDp * piece.shape.width
        val totalH = cellDp * piece.shape.height
        val palette = BlockColors[piece.colorIndex % BlockColors.size]

        Canvas(modifier = Modifier.size(width = totalW, height = totalH)) {
            val cPx = cellDp.toPx()
            for (cell in piece.shape.cells) {
                drawGlossyBlock(
                    topLeft = Offset(cell.col * cPx + 1.5f, cell.row * cPx + 1.5f),
                    size = Size(cPx - 3f, cPx - 3f),
                    fill = palette.fill,
                    light = palette.lightEdge,
                    dark = palette.darkEdge,
                )
            }
        }
    }
}

@Composable
private fun FloatingComboBanner(
    text: String?,
    eventId: Long,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(eventId) {
        if (eventId > 0L && !text.isNullOrBlank()) {
            visible = true
            offsetY.snapTo(14f)
            offsetY.animateTo(-6f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            kotlinx.coroutines.delay(950L)
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible && !text.isNullOrBlank(),
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f),
        modifier = modifier.offset(y = offsetY.value.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                shape = RoundedCornerShape(50),
                color = SaffronGold,
                shadowElevation = 6.dp,
            ) {
                Text(
                    text = text.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = LapisNavy,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }
    }
}

private fun DrawScope.drawGlossyBlock(
    topLeft: Offset,
    size: Size,
    fill: Color,
    light: Color,
    dark: Color,
) {
    val radius = CornerRadius(size.width * 0.22f, size.height * 0.22f)
    // Base dark bevel
    drawRoundRect(
        color = dark,
        topLeft = topLeft,
        size = size,
        cornerRadius = radius,
    )
    // Main glossy body
    val inset = size.width * 0.08f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(light, fill)),
        topLeft = Offset(topLeft.x + inset * 0.4f, topLeft.y + inset * 0.3f),
        size = Size(size.width - inset * 0.8f, size.height - inset * 1.1f),
        cornerRadius = radius,
    )
    // Top specular highlight
    drawRoundRect(
        color = Color.White.copy(alpha = 0.28f),
        topLeft = Offset(topLeft.x + size.width * 0.16f, topLeft.y + size.height * 0.12f),
        size = Size(size.width * 0.68f, size.height * 0.18f),
        cornerRadius = CornerRadius(size.width * 0.1f, size.height * 0.1f),
    )
}
