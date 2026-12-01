package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.GameRepository
import com.example.data.local.PlayerPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read persian app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("بلوک‌شهر", appName)
    }

    @Test
    fun `repository initializes 100 stages and unlocks stage 2 after completing stage 1`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getInstance(context)
        val prefs = PlayerPreferences(context)
        val repo = GameRepository(db, prefs)

        repo.ensureInitialized()
        val initialStages = repo.stagesFlow.first()
        assertEquals(100, initialStages.size)
        assertTrue(initialStages.first { it.stageNumber == 1 }.unlocked)

        repo.completeAdventureStage(stageNumber = 1, score = 450, stars = 3, rewardCoins = 50)
        val updatedStages = repo.stagesFlow.first()
        assertTrue(updatedStages.first { it.stageNumber == 1 }.completed)
        assertTrue(updatedStages.first { it.stageNumber == 2 }.unlocked)
    }
}
