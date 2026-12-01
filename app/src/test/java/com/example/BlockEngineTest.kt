package com.example

import com.example.domain.model.BlockBoardEngine
import com.example.domain.model.BlockPiece
import com.example.domain.model.BlockShapes
import com.example.domain.model.BoardCell
import com.example.domain.model.CityCatalog
import com.example.domain.model.GRID_SIZE
import com.example.domain.model.MissionCatalog
import com.example.domain.model.toPersianDigits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockEngineTest {

    @Test
    fun `bounds check rejects out of range placements`() {
        val board = BlockBoardEngine.emptyBoard()
        val h5 = BlockShapes.findById("h_5")

        assertFalse(BlockBoardEngine.canPlace(board, h5, -1, 0))
        assertFalse(BlockBoardEngine.canPlace(board, h5, 0, -1))
        assertFalse(BlockBoardEngine.canPlace(board, h5, 0, 6))
        assertFalse(BlockBoardEngine.canPlace(board, h5, 10, 0))
        assertTrue(BlockBoardEngine.canPlace(board, h5, 0, 5))
    }

    @Test
    fun `row and column clear simultaneously with combo and hidden letter reveal`() {
        val mutable = BlockBoardEngine.emptyBoard().map { it.toMutableList() }.toMutableList()
        // Fill row 2 except col 4
        for (c in 0 until GRID_SIZE) {
            if (c != 4) mutable[2][c] = BoardCell(occupied = true, colorIndex = 1)
        }
        // Fill col 4 except row 2, and put a hidden letter at (5, 4)
        for (r in 0 until GRID_SIZE) {
            if (r != 2) {
                mutable[r][4] = if (r == 5) {
                    BoardCell(occupied = true, colorIndex = 2, hiddenLetter = 'ش', letterSlotIndex = 1)
                } else {
                    BoardCell(occupied = true, colorIndex = 2)
                }
            }
        }

        val dot = BlockPiece(uid = 1L, shape = BlockShapes.findById("dot_1"), colorIndex = 0)
        val outcome = BlockBoardEngine.placePiece(
            board = mutable.map { it.toList() },
            piece = dot,
            anchorRow = 2,
            anchorCol = 4,
            currentComboStreak = 0,
        )

        assertNotNull(outcome)
        outcome!!
        assertEquals(setOf(2), outcome.clearedRows)
        assertEquals(setOf(4), outcome.clearedCols)
        assertEquals(listOf(1), outcome.newlyRevealedSlotIndices)
        assertEquals(1, outcome.newComboStreak)
        assertTrue(outcome.pointsEarned >= 310)
        assertFalse(outcome.updatedBoard[2][0].occupied)
        assertFalse(outcome.updatedBoard[5][4].occupied)
    }

    @Test
    fun `game over detection triggers when no tray piece fits`() {
        val fullBoard = List(GRID_SIZE) { List(GRID_SIZE) { BoardCell(occupied = true) } }
        val dot = BlockPiece(uid = 10L, shape = BlockShapes.findById("dot_1"), colorIndex = 0)
        assertFalse(BlockBoardEngine.canAnyPieceFit(fullBoard, listOf(dot, null, null)))

        // Open a single 1x1 cell
        val oneOpen = fullBoard.map { it.toMutableList() }.toMutableList()
        oneOpen[4][4] = BoardCell(occupied = false)
        assertTrue(BlockBoardEngine.canAnyPieceFit(oneOpen.map { it.toList() }, listOf(dot, null, null)))

        val h2 = BlockPiece(uid = 11L, shape = BlockShapes.findById("h_2"), colorIndex = 0)
        assertFalse(BlockBoardEngine.canAnyPieceFit(oneOpen.map { it.toList() }, listOf(h2, null, null)))
    }

    @Test
    fun `board and tray serialization roundtrip preserves state`() {
        val board = BlockBoardEngine.emptyBoard().mapIndexed { r, row ->
            row.mapIndexed { c, _ ->
                if (r == 1 && c == 1) BoardCell(occupied = true, colorIndex = 3, hiddenLetter = 'ر', letterSlotIndex = 0)
                else BoardCell()
            }
        }
        val tray = listOf(
            BlockPiece(101L, BlockShapes.findById("sq_2x2"), 2),
            null,
            BlockPiece(102L, BlockShapes.findById("h_3"), 5),
        )

        val restoredBoard = BlockBoardEngine.deserializeBoard(BlockBoardEngine.serializeBoard(board))
        val restoredTray = BlockBoardEngine.deserializeTray(BlockBoardEngine.serializeTray(tray))

        assertNotNull(restoredBoard)
        assertNotNull(restoredTray)
        assertEquals('ر', restoredBoard!![1][1].hiddenLetter)
        assertEquals(0, restoredBoard[1][1].letterSlotIndex)
        assertEquals("sq_2x2", restoredTray!![0]?.shape?.id)
        assertNull(restoredTray[1])
        assertEquals("h_3", restoredTray[2]?.shape?.id)
    }

    @Test
    fun `catalog contains at least 50 cities 100 solvable stages and 30 missions`() {
        assertTrue(CityCatalog.CITIES.size >= 50)
        assertEquals(100, CityCatalog.STAGES.size)
        assertTrue(MissionCatalog.DAILY_MISSIONS.size >= 30)

        assertEquals("رشت", CityCatalog.stageForNumber(1).city.nameFa)
        assertEquals("یزد", CityCatalog.stageForNumber(2).city.nameFa)
        assertEquals("شیراز", CityCatalog.stageForNumber(3).city.nameFa)
        assertEquals("تبریز", CityCatalog.stageForNumber(4).city.nameFa)
        assertEquals("اصفهان", CityCatalog.stageForNumber(5).city.nameFa)

        // Verify every stage builds a valid solvable board with fitting initial pieces
        for (stage in CityCatalog.STAGES) {
            val (board, preRevealed) = BlockBoardEngine.buildAdventureBoard(
                secretWord = stage.city.puzzleLetters,
                hiddenLetterCount = stage.hiddenLetterCount,
                obstacleCount = stage.obstacleCount,
                seed = stage.stageNumber * 9973L,
            )
            val boardHiddenSlots = board.flatten().mapNotNull { it.letterSlotIndex }.toSet()
            assertEquals(
                "All secret letter indices must be either pre-revealed or on board for stage ${stage.stageNumber}",
                stage.city.puzzleLetters.indices.toSet(),
                boardHiddenSlots + preRevealed,
            )
            val tray = BlockBoardEngine.generateTray(board, preferSolvable = true)
            assertTrue(
                "Stage ${stage.stageNumber} must allow placing at least one starting piece",
                BlockBoardEngine.canAnyPieceFit(board, tray),
            )
        }
    }

    @Test
    fun `persian digits conversion formats correctly`() {
        assertEquals("۱۲۳۴۵", 12345.toPersianDigits())
        assertEquals("۰", 0.toPersianDigits())
    }
}
