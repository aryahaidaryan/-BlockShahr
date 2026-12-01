package com.example.domain.model

import kotlin.math.max
import kotlin.random.Random

object BlockShapes {

    private fun shape(id: String, weight: Int = 1, vararg coords: Pair<Int, Int>): BlockShape {
        val cells = coords.map { CellCoord(it.first, it.second) }
        val maxR = cells.maxOf { it.row }
        val maxC = cells.maxOf { it.col }
        return BlockShape(
            id = id,
            cells = cells,
            width = maxC + 1,
            height = maxR + 1,
            difficultyWeight = weight,
        )
    }

    val ALL_SHAPES: List<BlockShape> = listOf(
        // Single & Dominoes
        shape("dot_1", 1, 0 to 0),
        shape("h_2", 2, 0 to 0, 0 to 1),
        shape("v_2", 2, 0 to 0, 1 to 0),

        // Triominoes
        shape("h_3", 3, 0 to 0, 0 to 1, 0 to 2),
        shape("v_3", 3, 0 to 0, 1 to 0, 2 to 0),
        shape("corner_3a", 3, 0 to 0, 1 to 0, 1 to 1),
        shape("corner_3b", 3, 0 to 1, 1 to 0, 1 to 1),
        shape("corner_3c", 3, 0 to 0, 0 to 1, 1 to 0),
        shape("corner_3d", 3, 0 to 0, 0 to 1, 1 to 1),

        // Tetrominoes
        shape("h_4", 4, 0 to 0, 0 to 1, 0 to 2, 0 to 3),
        shape("v_4", 4, 0 to 0, 1 to 0, 2 to 0, 3 to 0),
        shape("sq_2x2", 4, 0 to 0, 0 to 1, 1 to 0, 1 to 1),
        shape("t_up", 4, 0 to 1, 1 to 0, 1 to 1, 1 to 2),
        shape("t_down", 4, 0 to 0, 0 to 1, 0 to 2, 1 to 1),
        shape("l_a", 4, 0 to 0, 1 to 0, 2 to 0, 2 to 1),
        shape("l_b", 4, 0 to 1, 1 to 1, 2 to 0, 2 to 1),
        shape("l_c", 4, 0 to 0, 0 to 1, 1 to 0, 2 to 0),
        shape("l_d", 4, 0 to 0, 0 to 1, 1 to 1, 2 to 1),
        shape("z_h", 4, 0 to 0, 0 to 1, 1 to 1, 1 to 2),
        shape("s_h", 4, 0 to 1, 0 to 2, 1 to 0, 1 to 1),

        // Pentominoes & Large Blocks
        shape("h_5", 5, 0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4),
        shape("v_5", 5, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0),
        shape("big_l_1", 5, 0 to 0, 1 to 0, 2 to 0, 2 to 1, 2 to 2),
        shape("big_l_2", 5, 0 to 2, 1 to 2, 2 to 0, 2 to 1, 2 to 2),
        shape("big_l_3", 5, 0 to 0, 0 to 1, 0 to 2, 1 to 0, 2 to 0),
        shape("big_l_4", 5, 0 to 0, 0 to 1, 0 to 2, 1 to 2, 2 to 2),
        shape("rect_2x3", 5, 0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2),
        shape("rect_3x2", 5, 0 to 0, 0 to 1, 1 to 0, 1 to 1, 2 to 0, 2 to 1),
        shape("sq_3x3", 6, 0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2, 2 to 0, 2 to 1, 2 to 2),
    )

    private val shapeById = ALL_SHAPES.associateBy { it.id }

    fun findById(id: String): BlockShape = shapeById[id] ?: ALL_SHAPES.first()
}

object BlockBoardEngine {

    private var pieceUidCounter = System.currentTimeMillis()

    fun nextPieceUid(): Long {
        pieceUidCounter += 1L
        return pieceUidCounter
    }

    fun emptyBoard(): List<List<BoardCell>> =
        List(GRID_SIZE) { List(GRID_SIZE) { BoardCell() } }

    fun canPlace(
        board: List<List<BoardCell>>,
        shape: BlockShape,
        anchorRow: Int,
        anchorCol: Int,
    ): Boolean {
        for (cell in shape.cells) {
            val r = anchorRow + cell.row
            val c = anchorCol + cell.col
            if (r !in 0 until GRID_SIZE || c !in 0 until GRID_SIZE) return false
            if (board[r][c].occupied) return false
        }
        return true
    }

    fun computePreview(
        board: List<List<BoardCell>>,
        piece: BlockPiece,
        anchorRow: Int,
        anchorCol: Int,
    ): PlacementPreview {
        val targetCells = piece.shape.cells.map {
            CellCoord(anchorRow + it.row, anchorCol + it.col)
        }.toSet()
        val isValid = canPlace(board, piece.shape, anchorRow, anchorCol)
        if (!isValid) {
            return PlacementPreview(
                anchorRow = anchorRow,
                anchorCol = anchorCol,
                isValid = false,
                targetCells = targetCells,
                willClearRows = emptySet(),
                willClearCols = emptySet(),
            )
        }
        val simulated = board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cell ->
                if (CellCoord(r, c) in targetCells) cell.copy(occupied = true) else cell
            }
        }
        val clearRows = (0 until GRID_SIZE).filter { r ->
            simulated[r].all { it.occupied }
        }.toSet()
        val clearCols = (0 until GRID_SIZE).filter { c ->
            (0 until GRID_SIZE).all { r -> simulated[r][c].occupied }
        }.toSet()

        return PlacementPreview(
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            isValid = true,
            targetCells = targetCells,
            willClearRows = clearRows,
            willClearCols = clearCols,
        )
    }

    fun placePiece(
        board: List<List<BoardCell>>,
        piece: BlockPiece,
        anchorRow: Int,
        anchorCol: Int,
        currentComboStreak: Int,
    ): PlacementOutcome? {
        if (!canPlace(board, piece.shape, anchorRow, anchorCol)) return null

        val mutable = board.map { it.toMutableList() }.toMutableList()
        for (cell in piece.shape.cells) {
            val r = anchorRow + cell.row
            val c = anchorCol + cell.col
            mutable[r][c] = BoardCell(
                occupied = true,
                colorIndex = piece.colorIndex,
                hiddenLetter = null,
                letterSlotIndex = null,
                isObstacle = false,
            )
        }

        val fullRows = (0 until GRID_SIZE).filter { r ->
            mutable[r].all { it.occupied }
        }.toSet()
        val fullCols = (0 until GRID_SIZE).filter { c ->
            (0 until GRID_SIZE).all { r -> mutable[r][c].occupied }
        }.toSet()

        val revealedSlots = mutableListOf<Int>()
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                if (r in fullRows || c in fullCols) {
                    val existing = mutable[r][c]
                    if (existing.hiddenLetter != null && existing.letterSlotIndex != null) {
                        revealedSlots.add(existing.letterSlotIndex)
                    }
                    mutable[r][c] = BoardCell()
                }
            }
        }

        val linesCleared = fullRows.size + fullCols.size
        val nextStreak = if (linesCleared > 0) currentComboStreak + 1 else 0
        val placementPoints = piece.shape.cells.size * 10
        val clearBasePoints = if (linesCleared > 0) {
            val multiLineMultiplier = when (linesCleared) {
                1 -> 1
                2 -> 3
                3 -> 6
                else -> linesCleared * 3
            }
            val streakBonus = max(1, nextStreak)
            100 * multiLineMultiplier + (streakBonus - 1) * 40
        } else {
            0
        }

        val coinsEarned = when {
            linesCleared >= 3 -> 10
            linesCleared == 2 -> 5
            linesCleared == 1 -> 2
            else -> 0
        } + revealedSlots.size * 3

        return PlacementOutcome(
            updatedBoard = mutable.map { it.toList() },
            clearedRows = fullRows,
            clearedCols = fullCols,
            newlyRevealedSlotIndices = revealedSlots,
            pointsEarned = placementPoints + clearBasePoints,
            newComboStreak = nextStreak,
            coinsEarned = coinsEarned,
        )
    }

    fun canAnyPieceFit(
        board: List<List<BoardCell>>,
        trayPieces: List<BlockPiece?>,
    ): Boolean {
        val active = trayPieces.filterNotNull()
        if (active.isEmpty()) return true
        for (piece in active) {
            for (r in 0 until GRID_SIZE) {
                for (c in 0 until GRID_SIZE) {
                    if (canPlace(board, piece.shape, r, c)) {
                        return true
                    }
                }
            }
        }
        return false
    }

    fun clearSingleCell(
        board: List<List<BoardCell>>,
        row: Int,
        col: Int,
    ): Pair<List<List<BoardCell>>, Int?> {
        if (row !in 0 until GRID_SIZE || col !in 0 until GRID_SIZE) return board to null
        val cell = board[row][col]
        if (!cell.occupied) return board to null
        val revealedSlot = cell.letterSlotIndex
        val updated = board.mapIndexed { r, rowList ->
            if (r != row) rowList
            else rowList.mapIndexed { c, item -> if (c == col) BoardCell() else item }
        }
        return updated to revealedSlot
    }

    fun clearCenterBlast(board: List<List<BoardCell>>): Pair<List<List<BoardCell>>, List<Int>> {
        val revealed = mutableListOf<Int>()
        val updated = board.mapIndexed { r, rowList ->
            rowList.mapIndexed { c, cell ->
                if (r in 3..6 && c in 3..6 && cell.occupied) {
                    cell.letterSlotIndex?.let { revealed.add(it) }
                    BoardCell()
                } else {
                    cell
                }
            }
        }
        return updated to revealed
    }

    fun generateTray(
        board: List<List<BoardCell>>,
        random: Random = Random.Default,
        preferSolvable: Boolean = true,
    ): List<BlockPiece> {
        val easyShapes = BlockShapes.ALL_SHAPES.filter { it.difficultyWeight <= 3 }
        val mediumShapes = BlockShapes.ALL_SHAPES.filter { it.difficultyWeight == 4 }
        val allShapes = BlockShapes.ALL_SHAPES

        val candidates = MutableList(3) { idx ->
            val pool = when {
                idx == 0 && random.nextFloat() < 0.55f -> easyShapes
                random.nextFloat() < 0.70f -> easyShapes + mediumShapes
                else -> allShapes
            }
            val shape = pool[random.nextInt(pool.size)]
            BlockPiece(
                uid = nextPieceUid(),
                shape = shape,
                colorIndex = random.nextInt(8),
            )
        }

        if (preferSolvable && !canAnyPieceFit(board, candidates)) {
            val fittingShapes = allShapes.filter { shape ->
                (0 until GRID_SIZE).any { r ->
                    (0 until GRID_SIZE).any { c -> canPlace(board, shape, r, c) }
                }
            }
            if (fittingShapes.isNotEmpty()) {
                val chosen = fittingShapes[random.nextInt(fittingShapes.size)]
                candidates[0] = BlockPiece(
                    uid = nextPieceUid(),
                    shape = chosen,
                    colorIndex = random.nextInt(8),
                )
            }
        }

        return candidates
    }

    fun buildAdventureBoard(
        secretWord: String,
        hiddenLetterCount: Int,
        obstacleCount: Int,
        seed: Long,
    ): Pair<List<List<BoardCell>>, Set<Int>> {
        val rng = Random(seed)
        val normalized = normalizePersianWord(secretWord)
        val totalLetters = normalized.length
        val actualHiddenCount = hiddenLetterCount.coerceIn(1, totalLetters)

        val mutable = List(GRID_SIZE) { MutableList(GRID_SIZE) { BoardCell() } }

        // Pre-revealed indices are those NOT hidden on the board
        val allSlotIndices = (0 until totalLetters).shuffled(rng)
        val hiddenSlots = allSlotIndices.take(actualHiddenCount).sorted()
        val preRevealedSlots = allSlotIndices.drop(actualHiddenCount).toSet()

        // Place hidden letter tiles on strategic inner grid rows/cols (rows 1..8, cols 1..8)
        // ensuring no row or column becomes 100% blocked on spawn
        val usedCoords = mutableSetOf<CellCoord>()
        for (slotIdx in hiddenSlots) {
            var placed = false
            var attempts = 0
            while (!placed && attempts < 80) {
                attempts++
                val r = rng.nextInt(1, GRID_SIZE - 1)
                val c = rng.nextInt(1, GRID_SIZE - 1)
                val coord = CellCoord(r, c)
                val rowOccupied = mutable[r].count { it.occupied }
                val colOccupied = (0 until GRID_SIZE).count { mutable[it][c].occupied }
                if (coord !in usedCoords && rowOccupied < 4 && colOccupied < 4) {
                    usedCoords.add(coord)
                    mutable[r][c] = BoardCell(
                        occupied = true,
                        colorIndex = rng.nextInt(8),
                        hiddenLetter = normalized[slotIdx],
                        letterSlotIndex = slotIdx,
                        isObstacle = false,
                    )
                    placed = true
                }
            }
        }

        // Place extra obstacle blocks on higher difficulty stages
        var placedObstacles = 0
        var obsAttempts = 0
        while (placedObstacles < obstacleCount && obsAttempts < 120) {
            obsAttempts++
            val r = rng.nextInt(0, GRID_SIZE)
            val c = rng.nextInt(0, GRID_SIZE)
            val coord = CellCoord(r, c)
            val rowOccupied = mutable[r].count { it.occupied }
            val colOccupied = (0 until GRID_SIZE).count { mutable[it][c].occupied }
            if (coord !in usedCoords && rowOccupied < 5 && colOccupied < 5) {
                usedCoords.add(coord)
                mutable[r][c] = BoardCell(
                    occupied = true,
                    colorIndex = rng.nextInt(8),
                    hiddenLetter = null,
                    letterSlotIndex = null,
                    isObstacle = true,
                )
                placedObstacles++
            }
        }

        return mutable.map { it.toList() } to preRevealedSlots
    }

    fun serializeBoard(board: List<List<BoardCell>>): String {
        return board.joinToString(";") { row ->
            row.joinToString(",") { cell ->
                val o = if (cell.occupied) "1" else "0"
                val l = cell.hiddenLetter?.toString() ?: ""
                val i = cell.letterSlotIndex?.toString() ?: ""
                val x = if (cell.isObstacle) "1" else "0"
                "$o:${cell.colorIndex}:$l:$i:$x"
            }
        }
    }

    fun deserializeBoard(data: String?): List<List<BoardCell>>? {
        if (data.isNullOrBlank()) return null
        return try {
            val rows = data.split(";")
            if (rows.size != GRID_SIZE) return null
            rows.map { rowStr ->
                val cols = rowStr.split(",")
                if (cols.size != GRID_SIZE) return null
                cols.map { cellStr ->
                    val parts = cellStr.split(":")
                    if (parts.size < 5) return null
                    BoardCell(
                        occupied = parts[0] == "1",
                        colorIndex = parts[1].toIntOrNull() ?: 0,
                        hiddenLetter = parts[2].firstOrNull(),
                        letterSlotIndex = parts[3].toIntOrNull(),
                        isObstacle = parts[4] == "1",
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun serializeTray(tray: List<BlockPiece?>): String {
        return tray.joinToString(";") { item ->
            if (item == null) "-"
            else "${item.uid}:${item.shape.id}:${item.colorIndex}"
        }
    }

    fun deserializeTray(data: String?): List<BlockPiece?>? {
        if (data.isNullOrBlank()) return null
        return try {
            val items = data.split(";")
            if (items.size != 3) return null
            items.map { token ->
                if (token == "-") null
                else {
                    val parts = token.split(":")
                    if (parts.size < 3) return null
                    BlockPiece(
                        uid = parts[0].toLong(),
                        shape = BlockShapes.findById(parts[1]),
                        colorIndex = parts[2].toInt(),
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
