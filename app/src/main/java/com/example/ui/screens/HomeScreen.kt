package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AchievementEntity
import com.example.data.local.PlayerProfileState
import com.example.data.local.StageProgressEntity
import com.example.domain.model.CityCatalog
import com.example.domain.model.SpecialEventStage
import com.example.domain.model.formatPersianNumber
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.CoralTerracotta
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold
import com.example.ui.theme.TurquoiseDeep

@Composable
fun HomeScreen(
    profile: PlayerProfileState,
    stages: List<StageProgressEntity>,
    achievements: List<AchievementEntity>,
    currentDayKey: Long,
    currentWeekKey: Long,
    onStartClassic: () -> Unit,
    onOpenAdventureMap: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartWeeklyChallenge: () -> Unit,
    onClaimWeeklyReward: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenDailyLogin: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onStartSpecialEvent: (SpecialEventStage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val completedStagesCount = stages.count { it.completed }
    val highestUnlockedStage = stages.filter { it.unlocked }.maxOfOrNull { it.stageNumber } ?: 1
    val unlockedMedals = achievements.count { it.unlocked }
    val dailyDone = profile.lastDailyChallengeDay == currentDayKey
    val hasFreeWheel = profile.lastFreeWheelDay < currentDayKey
    val hasDailyGift = profile.lastLoginClaimDay < currentDayKey
    val weeklyPoints = if (profile.weeklyKey == currentWeekKey) profile.weeklyScoreProgress else 0
    val weeklyGoal = 2500

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_blockshahr_hero),
                            contentDescription = "تصویر بلوک‌شهر",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            LapisNavy.copy(alpha = 0.25f),
                                            LapisNavy.copy(alpha = 0.88f),
                                        )
                                    )
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                        ) {
                            Text(
                                text = "سلام ${profile.playerName}!",
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronGold,
                            )
                            Text(
                                text = "بلوک بچین، رکورد بزن، شهرها رو کشف کن!",
                                fontFamily = LalezarFontFamily,
                                fontSize = 22.sp,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.18f),
                                ) {
                                    Text(
                                        text = "${completedStagesCount.toPersianDigits()} از ۱۰۰ مرحله فتح شده",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SaffronGold.copy(alpha = 0.25f),
                                ) {
                                    Text(
                                        text = "بهترین رکورد: ${formatPersianNumber(profile.classicBestScore)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SaffronGold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Reward Row: Daily Login + Lucky Wheel
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionPill(
                        title = "هدیه روزانه",
                        subtitle = if (hasDailyGift) "آماده دریافت!" else "دریافت شد",
                        icon = Icons.Rounded.CardGiftcard,
                        accent = SaffronGold,
                        highlight = hasDailyGift,
                        onClick = onOpenDailyLogin,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_daily_login_button"),
                    )
                    QuickActionPill(
                        title = "گردونه شانس",
                        subtitle = if (hasFreeWheel) "۱ چرخش رایگان!" else "شانست رو امتحان کن",
                        icon = Icons.Rounded.Casino,
                        accent = PersianTurquoise,
                        highlight = hasFreeWheel,
                        onClick = onOpenLuckyWheel,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_lucky_wheel_button"),
                    )
                }
            }

            // Four Big Primary Menu Options
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MainModeCard(
                            title = "بازی کلاسیک",
                            subtitle = if (profile.savedClassicStateJson.isNotBlank()) "ادامه بازی یا رکورد جدید" else "بلوک‌چینی بی‌نهایت ۱۰×۱۰",
                            badge = "رکورد: ${formatPersianNumber(profile.classicBestScore)}",
                            icon = Icons.Rounded.GridView,
                            gradient = listOf(TurquoiseDeep, PersianTurquoise),
                            onClick = onStartClassic,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_classic_card"),
                        )
                        MainModeCard(
                            title = "ماجراجویی شهرها",
                            subtitle = "نقشه ایران • مرحله ${highestUnlockedStage.toPersianDigits()}",
                            badge = "${completedStagesCount.toPersianDigits()}/۱۰۰ شهر",
                            icon = Icons.Rounded.Explore,
                            gradient = listOf(Color(0xFFD97706), SaffronGold),
                            onClick = onOpenAdventureMap,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_adventure_card"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MainModeCard(
                            title = "چالش روزانه",
                            subtitle = if (dailyDone) "چالش امروز کامل شد!" else "معمای امروز + ۱۱۰ سکه",
                            badge = if (dailyDone) "تکمیل‌شده" else "فعال",
                            icon = Icons.Rounded.CalendarMonth,
                            gradient = listOf(Color(0xFF059669), EmeraldCaspian),
                            onClick = onStartDailyChallenge,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_daily_card"),
                        )
                        MainModeCard(
                            title = "رکوردها و دستاوردها",
                            subtitle = "مدال‌ها و جدول برترین‌ها",
                            badge = "${unlockedMedals.toPersianDigits()}/${achievements.size.coerceAtLeast(15).toPersianDigits()} مدال",
                            icon = Icons.Rounded.EmojiEvents,
                            gradient = listOf(Color(0xFF7C3AED), Color(0xFFA855F7)),
                            onClick = onOpenRecords,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_records_card"),
                        )
                    }
                }
            }

            // Weekly Challenge Banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, null, tint = SaffronGold, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("چالش هفتگی قهرمانان", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${formatPersianNumber(weeklyPoints)} از ${formatPersianNumber(weeklyGoal)} امتیاز هفته",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            if (weeklyPoints >= weeklyGoal && !profile.weeklyRewardClaimed) {
                                Button(
                                    onClick = onClaimWeeklyReward,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCaspian, contentColor = LapisNavy),
                                ) {
                                    Text("دریافت ۳۰۰ سکه")
                                }
                            } else {
                                Button(onClick = onStartWeeklyChallenge) {
                                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("بازی هفته")
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { (weeklyPoints / weeklyGoal.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                    }
                }
            }

            // Special Occasion Stages
            item {
                Text(
                    text = "مراحل ویژه مناسبتی ایران",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(CityCatalog.SPECIAL_EVENTS, key = { it.id }) { event ->
                        val completed = event.id in profile.completedEventIds
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(event.badgeColorHex).copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onStartSpecialEvent(event) }
                                .testTag("special_event_${event.id}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Celebration,
                                        contentDescription = null,
                                        tint = Color(event.badgeColorHex),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(event.badgeColorHex),
                                    ) {
                                        Text(
                                            text = if (completed) "تکمیل شد" else "+${event.rewardCoins.toPersianDigits()} سکه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Text(event.titleFa, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = event.occasionFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MainModeCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .height(152.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable { onClick() },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(gradient))
                .padding(14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.22f),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Column {
                    Text(
                        text = title,
                        fontFamily = LalezarFontFamily,
                        fontSize = 20.sp,
                        color = Color.White,
                        lineHeight = 24.sp,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    highlight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (highlight) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
