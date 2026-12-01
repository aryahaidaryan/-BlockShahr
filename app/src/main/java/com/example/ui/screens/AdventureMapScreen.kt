package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.StageProgressEntity
import com.example.domain.model.CityCatalog
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold

@Composable
fun AdventureMapScreen(
    stagesProgress: List<StageProgressEntity>,
    onStartStage: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val progressByNumber = remember(stagesProgress) {
        stagesProgress.associateBy { it.stageNumber }
    }
    val completedCount = stagesProgress.count { it.completed }
    val highestUnlocked = stagesProgress.filter { it.unlocked }.maxOfOrNull { it.stageNumber } ?: 1
    var selectedChapter by remember { mutableIntStateOf(((highestUnlocked - 1) / 20).coerceIn(0, 4)) }

    val chapters = listOf(
        "فصل ۱ (۱-۲۰)",
        "فصل ۲ (۲۱-۴۰)",
        "فصل ۳ (۴۱-۶۰)",
        "فصل ۴ (۶۱-۸۰)",
        "فصل ۵ (۸۱-۱۰۰)",
    )
    val startStageNum = selectedChapter * 20 + 1
    val endStageNum = startStageNum + 19
    val visibleStages = remember(selectedChapter) {
        CityCatalog.STAGES.filter { it.stageNumber in startStageNum..endStageNum }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("map_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                        }
                        Column {
                            Text("نقشه ماجراجویی ایران", fontFamily = LalezarFontFamily, fontSize = 24.sp)
                            Text(
                                text = "${completedCount.toPersianDigits()} از ۱۰۰ مرحله (${CityCatalog.CITIES.size.toPersianDigits()} شهر)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Button(
                        onClick = { onStartStage(highestUnlocked) },
                        modifier = Modifier.testTag("play_current_stage_button"),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("مرحله ${highestUnlocked.toPersianDigits()}")
                    }
                }
            }

            // Interactive Iran Map with City Pins
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_iran_map_bg),
                                contentDescription = "نقشه گرافیکی ایران",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, LapisNavy.copy(alpha = 0.25f))
                                        )
                                    ),
                            )

                            // Show pins for the first 20 key cities or visible chapter cities
                            val pinStages = visibleStages.take(15)
                            for (stage in pinStages) {
                                val st = progressByNumber[stage.stageNumber]
                                val isUnlocked = st?.unlocked ?: (stage.stageNumber == 1)
                                val isCompleted = st?.completed ?: false
                                val isCurrent = stage.stageNumber == highestUnlocked

                                val pinX = maxWidth * stage.city.mapX - 16.dp
                                val pinY = maxHeight * stage.city.mapY - 16.dp

                                Box(
                                    modifier = Modifier
                                        .offset(x = pinX, y = pinY)
                                        .size(if (isCurrent) 34.dp else 26.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCurrent -> SaffronGold
                                                isCompleted -> EmeraldCaspian
                                                isUnlocked -> PersianTurquoise
                                                else -> LapisNavy.copy(alpha = 0.72f)
                                            }
                                        )
                                        .border(2.dp, Color.White, CircleShape)
                                        .clickable(enabled = isUnlocked) {
                                            onStartStage(stage.stageNumber)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stage.stageNumber.toPersianDigits(),
                                        color = if (isCurrent) LapisNavy else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Chapter Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chapters.indices.toList()) { chapterIdx ->
                        FilterChip(
                            selected = selectedChapter == chapterIdx,
                            onClick = { selectedChapter = chapterIdx },
                            label = { Text(chapters[chapterIdx]) },
                        )
                    }
                }
            }

            // Stage Cards List
            items(visibleStages, key = { it.stageNumber }) { stage ->
                val state = progressByNumber[stage.stageNumber]
                val unlocked = state?.unlocked ?: (stage.stageNumber == 1)
                val completed = state?.completed ?: false
                val stars = state?.stars ?: 0

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            stage.stageNumber == highestUnlocked -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                            unlocked -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(enabled = unlocked) { onStartStage(stage.stageNumber) }
                        .testTag("stage_card_${stage.stageNumber}"),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            completed -> EmeraldCaspian
                                            unlocked -> PersianTurquoise
                                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "قفل", tint = Color.White)
                                } else if (completed) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "تکمیل", tint = Color.White)
                                } else {
                                    Text(
                                        text = stage.stageNumber.toPersianDigits(),
                                        fontFamily = LalezarFontFamily,
                                        fontSize = 20.sp,
                                        color = Color.White,
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stage.titleFa,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = "استان ${stage.city.provinceFa} • ${stage.maxMoves.toPersianDigits()} حرکت • +${stage.rewardCoins.toPersianDigits()} سکه",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (unlocked) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                for (s in 1..3) {
                                    Icon(
                                        imageVector = if (s <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = null,
                                        tint = SaffronGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
