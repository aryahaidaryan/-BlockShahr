package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ads.AdRewardPurpose
import com.example.domain.model.CityInfo
import com.example.domain.model.GameMode
import com.example.domain.model.MissionCatalog
import com.example.domain.model.SpecialEventStage
import com.example.domain.model.WheelPrize
import com.example.domain.model.formatPersianNumber
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.PomegranateRuby
import com.example.ui.theme.SaffronGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CityDiscoveryDialog(
    city: CityInfo?,
    specialEvent: SpecialEventStage?,
    stars: Int,
    wonCoins: Int,
    score: Int,
    hasNextStage: Boolean,
    onNextStage: () -> Unit,
    onBackToMap: () -> Unit,
) {
    Dialog(onDismissRequest = onBackToMap) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_city_discovery),
                        contentDescription = "چشم‌انداز شهر کشف‌شده",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                                )
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = if (city != null) "شهر ${city.nameFa} کشف شد!" else "${specialEvent?.titleFa.orEmpty()} کامل شد!",
                            fontFamily = LalezarFontFamily,
                            fontSize = 24.sp,
                            color = Color.White,
                        )
                        if (city != null) {
                            Text(
                                text = "استان ${city.provinceFa} • ${city.landmarkFa}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SaffronGold,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Stars
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 1..3) {
                            Icon(
                                imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = SaffronGold,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }

                    // Coins & Score chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaffronGold.copy(alpha = 0.18f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.MonetizationOn, null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("+${wonCoins.toPersianDigits()} سکه", fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PersianTurquoise.copy(alpha = 0.14f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, null, tint = PersianTurquoise, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("امتیاز: ${formatPersianNumber(score)}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // City description & Fun fact
                    if (city != null) {
                        Text(
                            text = city.descriptionFa,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text("حقیقت جالب:", style = MaterialTheme.typography.labelLarge, color = Color(0xFFB45309))
                                    Text(city.funFactFa, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    } else if (specialEvent != null) {
                        Text(
                            text = specialEvent.descriptionFa,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onBackToMap,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("بازگشت")
                        }
                        if (hasNextStage) {
                            Button(
                                onClick = onNextStage,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("next_stage_button"),
                            ) {
                                Icon(Icons.Rounded.LocationCity, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("شهر بعدی")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameOverDialog(
    mode: GameMode,
    score: Int,
    bestScore: Int,
    reasonFa: String,
    coins: Int,
    onReviveWithCoins: () -> Unit,
    onReviveWithAd: () -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    val isNewRecord = mode == GameMode.CLASSIC && score > 0 && score >= bestScore
    Dialog(onDismissRequest = onExit) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (isNewRecord) "رکورد جدید ثبت شد!" else "پایان دور بازی",
                    fontFamily = LalezarFontFamily,
                    fontSize = 26.sp,
                    color = if (isNewRecord) SaffronGold else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = reasonFa,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("امتیاز شما", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = formatPersianNumber(score),
                                fontFamily = LalezarFontFamily,
                                fontSize = 26.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("بهترین رکورد", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = formatPersianNumber(bestScore),
                                fontFamily = LalezarFontFamily,
                                fontSize = 26.sp,
                                color = Color(0xFFD97706),
                            )
                        }
                    }
                }

                // Second Chance options
                Button(
                    onClick = onReviveWithCoins,
                    enabled = coins >= 60,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldCaspian, contentColor = LapisNavy),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("revive_coins_button"),
                ) {
                    Icon(Icons.Rounded.MonetizationOn, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فرصت مجدد (۶۰ سکه)")
                }

                OutlinedButton(
                    onClick = onReviveWithAd,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("revive_ad_button"),
                ) {
                    Icon(Icons.Rounded.PlayCircle, null, tint = PersianTurquoise, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("فرصت مجدد با تبلیغ جایزه‌دار")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(onClick = onExit, modifier = Modifier.weight(1f)) {
                        Text("خروج")
                    }
                    Button(
                        onClick = onRetry,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("retry_game_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("شروع مجدد")
                    }
                }
            }
        }
    }
}

@Composable
fun DailyLoginDialog(
    currentStreakDay: Int,
    alreadyClaimedToday: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("جایزه ورود روزانه", fontFamily = LalezarFontFamily, fontSize = 24.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن")
                    }
                }

                Text(
                    text = "هر روز سر بزن و سکه‌ها و ابزارهای بیشتری جایزه بگیر!",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )

                val rewards = MissionCatalog.LOGIN_STREAK_REWARDS
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (rowStart in listOf(0, 4)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (i in rowStart until minOf(rowStart + 4, rewards.size)) {
                                val isCurrent = i == currentStreakDay
                                val isPast = i < currentStreakDay
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            width = if (isCurrent) 2.dp else 1.dp,
                                            color = if (isCurrent) SaffronGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(14.dp),
                                        ),
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isCurrent -> SaffronGold.copy(alpha = 0.2f)
                                        isPast -> EmeraldCaspian.copy(alpha = 0.14f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text("روز ${(i + 1).toPersianDigits()}", style = MaterialTheme.typography.labelSmall)
                                        Spacer(Modifier.height(4.dp))
                                        Icon(
                                            imageVector = if (isPast) Icons.Rounded.CheckCircle else Icons.Rounded.MonetizationOn,
                                            contentDescription = null,
                                            tint = if (isPast) EmeraldCaspian else Color(0xFFD97706),
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "${rewards[i].first.toPersianDigits()}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onClaim,
                    enabled = !alreadyClaimedToday,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_daily_login_button"),
                ) {
                    Text(if (alreadyClaimedToday) "جایزه امروز دریافت شده است" else "دریافت جایزه امروز")
                }
            }
        }
    }
}

@Composable
fun LuckyWheelDialog(
    hasFreeSpin: Boolean,
    coins: Int,
    onSpin: (useCoins: Boolean) -> WheelPrize?,
    onWatchAdSpin: () -> Unit,
    onDismiss: () -> Unit,
) {
    val prizes = MissionCatalog.WHEEL_PRIZES
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var spinning by remember { mutableStateOf(false) }
    var lastPrize by remember { mutableStateOf<WheelPrize?>(null) }

    fun triggerSpin(useCoins: Boolean) {
        if (spinning) return
        val prize = onSpin(useCoins) ?: return
        spinning = true
        lastPrize = null
        val index = prizes.indexOfFirst { it.id == prize.id }.coerceAtLeast(0)
        val sliceAngle = 360f / prizes.size
        val targetAngle = rotation.value + 360f * 5f + (360f - index * sliceAngle - sliceAngle / 2f)
        scope.launch {
            rotation.animateTo(
                targetValue = targetAngle,
                animationSpec = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            )
            spinning = false
            lastPrize = prize
        }
    }

    Dialog(onDismissRequest = { if (!spinning) onDismiss() }) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("گردونه شانس", fontFamily = LalezarFontFamily, fontSize = 24.sp)
                    IconButton(onClick = { if (!spinning) onDismiss() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن")
                    }
                }

                Box(
                    modifier = Modifier.size(230.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(216.dp)) {
                        val sweep = 360f / prizes.size
                        rotate(degrees = rotation.value) {
                            prizes.forEachIndexed { i, prize ->
                                drawArc(
                                    color = Color(prize.colorHex),
                                    startAngle = i * sweep - 90f,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(size.width, size.height),
                                )
                            }
                        }
                        drawCircle(color = LapisNavy, radius = 26.dp.toPx())
                        drawCircle(color = SaffronGold, radius = 16.dp.toPx())
                    }

                    // Pointer arrow at top
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(24.dp),
                    ) {
                        val path = Path().apply {
                            moveTo(size.width * 0.5f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path, LapisNavy)
                    }
                }

                // Prize legend grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    prizes.take(4).forEach { p ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(p.colorHex).copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = p.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(4.dp),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    prizes.drop(4).forEach { p ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(p.colorHex).copy(alpha = 0.16f),
                        ) {
                            Text(
                                text = p.labelFa,
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(4.dp),
                            )
                        }
                    }
                }

                if (lastPrize != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldCaspian.copy(alpha = 0.2f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "برنده شدید: ${lastPrize!!.labelFa}!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                if (hasFreeSpin) {
                    Button(
                        onClick = { triggerSpin(useCoins = false) },
                        enabled = !spinning,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("spin_free_wheel_button"),
                    ) {
                        Icon(Icons.Rounded.Casino, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("چرخش رایگان امروز")
                    }
                } else {
                    Button(
                        onClick = { triggerSpin(useCoins = true) },
                        enabled = !spinning && coins >= 40,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("چرخش با ۴۰ سکه")
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onWatchAdSpin()
                        },
                        enabled = !spinning,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.PlayCircle, null, tint = PersianTurquoise, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("چرخش رایگان با تبلیغ")
                    }
                }
            }
        }
    }
}

@Composable
fun RewardedAdDialog(
    purpose: AdRewardPurpose,
    providerInfoFa: String,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(purpose) {
        val steps = 30
        for (i in 1..steps) {
            delay(100L)
            progress = i / steps.toFloat()
        }
        finished = true
    }

    Dialog(onDismissRequest = onCancel) {
        Card(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = PersianTurquoise,
                    modifier = Modifier.size(40.dp),
                )
                Text(purpose.titleFa, fontFamily = LalezarFontFamily, fontSize = 22.sp)
                Text(
                    text = purpose.rewardSummaryFa,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
                Text(
                    text = providerInfoFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                        Text("انصراف")
                    }
                    Button(
                        onClick = onComplete,
                        enabled = finished,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("confirm_ad_reward_button"),
                    ) {
                        Text(if (finished) "دریافت پاداش" else "در حال نمایش...")
                    }
                }
            }
        }
    }
}

@Composable
fun TutorialOverlayDialog(
    onFinish: () -> Unit,
) {
    var step by remember { mutableIntStateOf(0) }
    val titles = listOf(
        "به بلوک‌شهر خوش آمدی!",
        "امتیاز و کمبو بزن!",
        "شهرهای ایران را کشف کن!",
    )
    val descriptions = listOf(
        "بلوک‌های پایین صفحه را بکش و روی تخته ۱۰×۱۰ قرار بده (یا روی قطعه بزن و خانه مقصد را لمس کن). با پر شدن هر ردیف یا ستون، بلوک‌ها پاک می‌شوند.",
        "پاک کردن هم‌زمان چند ردیف یا حذف پیاپی در نوبت‌های متوالی، کمبو و امتیاز چندبرابر به همراه سکه هدیه می‌دهد.",
        "در بخش ماجراجویی، خانه‌های طلایی «؟» حروف نام شهرهای ایران را پنهان کرده‌اند. با پاک کردن ردیف آن‌ها حروف آزاد می‌شوند و با حدس یا کشف کامل، شهر روی نقشه فتح می‌شود!",
    )

    Dialog(onDismissRequest = onFinish) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PersianTurquoise.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    BlockShahrEmblem(size = 46.dp)
                }

                Text(
                    text = titles[step],
                    fontFamily = LalezarFontFamily,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = descriptions[step],
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (i in 0..2) {
                        Box(
                            modifier = Modifier
                                .size(width = if (i == step) 22.dp else 8.dp, height = 8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    if (i == step) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                ),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(onClick = onFinish, modifier = Modifier.weight(1f)) {
                        Text("رد کردن")
                    }
                    Button(
                        onClick = {
                            if (step < 2) step++ else onFinish()
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("tutorial_next_button"),
                    ) {
                        Text(if (step < 2) "بعدی" else "شروع بازی!")
                    }
                }
            }
        }
    }
}
