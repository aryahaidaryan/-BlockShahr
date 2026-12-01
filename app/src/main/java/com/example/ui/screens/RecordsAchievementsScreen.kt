package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AchievementEntity
import com.example.data.local.GameRecordEntity
import com.example.data.local.PlayerProfileState
import com.example.domain.model.MissionCatalog
import com.example.domain.model.formatPersianNumber
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold

@Composable
fun RecordsAchievementsScreen(
    profile: PlayerProfileState,
    topRecords: List<GameRecordEntity>,
    achievementsState: List<AchievementEntity>,
    onClaimAchievement: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val achMap = remember(achievementsState) { achievementsState.associateBy { it.achievementId } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("records_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                }
                Text("رکوردها و دستاوردها", fontFamily = LalezarFontFamily, fontSize = 24.sp)
            }

            // Summary Stats Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatCell("رکورد کلاسیک", formatPersianNumber(profile.classicBestScore))
                    StatCell("بلوک چیده‌شده", formatPersianNumber(profile.totalBlocksPlaced))
                    StatCell("خط پاک‌شده", formatPersianNumber(profile.totalLinesCleared))
                    StatCell("کمبوها", formatPersianNumber(profile.totalCombos))
                }
            }

            Spacer(Modifier.height(10.dp))

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("مدال‌ها (${achievementsState.count { it.unlocked }.toPersianDigits()}/${MissionCatalog.ACHIEVEMENTS.size.toPersianDigits()})") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("جدول رکوردها") },
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(MissionCatalog.ACHIEVEMENTS.size) { index ->
                        val def = MissionCatalog.ACHIEVEMENTS[index]
                        val st = achMap[def.id]
                        val progress = (st?.progress ?: 0).coerceAtMost(def.targetCount)
                        val unlocked = st?.unlocked ?: false
                        val claimed = st?.rewardClaimed ?: false

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (unlocked) SaffronGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) SaffronGold else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.MilitaryTech,
                                        contentDescription = null,
                                        tint = if (unlocked) LapisNavy else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(def.titleFa, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = def.descriptionFa,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { (progress / def.targetCount.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                if (unlocked && !claimed) {
                                    Button(
                                        onClick = { onClaimAchievement(def.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCaspian, contentColor = LapisNavy),
                                    ) {
                                        Text("+${def.rewardCoins.toPersianDigits()}")
                                    }
                                } else {
                                    Text(
                                        text = if (claimed) "گرفته‌شد" else "${def.rewardCoins.toPersianDigits()} سکه",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (claimed) EmeraldCaspian else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (topRecords.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, null, tint = SaffronGold, modifier = Modifier.size(44.dp))
                                    Text("هنوز رکوردی ثبت نشده است!", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "یک دست بازی کلاسیک یا ماجراجویی انجام بده تا اولین رکوردت اینجا ثبت شود.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(topRecords) { index, rec ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when (index) {
                                                        0 -> SaffronGold
                                                        1 -> Color(0xFF94A3B8)
                                                        2 -> Color(0xFFCD7F32)
                                                        else -> PersianTurquoise.copy(alpha = 0.2f)
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = (index + 1).toPersianDigits(),
                                                fontWeight = FontWeight.Bold,
                                                color = if (index <= 2) LapisNavy else MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(rec.labelFa, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "${rec.mode} • ${rec.linesCleared.toPersianDigits()} خط",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    Text(
                                        text = formatPersianNumber(rec.score),
                                        fontFamily = LalezarFontFamily,
                                        fontSize = 22.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontFamily = LalezarFontFamily, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
