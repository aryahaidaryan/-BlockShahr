package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MissionProgressEntity
import com.example.domain.model.MissionCatalog
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.SaffronGold

@Composable
fun MissionsScreen(
    currentDayKey: Long,
    missionsProgress: List<MissionProgressEntity>,
    onClaimMission: (String) -> Unit,
    onOpenDailyLogin: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val todayBatch = remember(currentDayKey) { MissionCatalog.dailyBatchForDay(currentDayKey) }
    val progressMap = remember(missionsProgress) { missionsProgress.associateBy { it.missionId } }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("مأموریت‌های روزانه", fontFamily = LalezarFontFamily, fontSize = 26.sp)
                Text(
                    text = "با انجام مأموریت‌های امروز سکه جایزه بگیر (${MissionCatalog.DAILY_MISSIONS.size.toPersianDigits()} مأموریت چرخشی).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onOpenDailyLogin,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, null, tint = SaffronGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تقویم ورود روزانه")
                    }
                    OutlinedButton(
                        onClick = onOpenLuckyWheel,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Casino, null, tint = PersianTurquoise, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("گردونه شانس")
                    }
                }
            }

            items(todayBatch, key = { it.id }) { def ->
                val state = progressMap[def.id]
                val progress = (state?.progress ?: 0).coerceAtMost(def.targetCount)
                val claimed = state?.claimed ?: false
                val ready = progress >= def.targetCount && !claimed

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (ready) SaffronGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mission_card_${def.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (claimed) Icons.Rounded.CheckCircle else Icons.Rounded.AssignmentTurnedIn,
                                    contentDescription = null,
                                    tint = if (claimed) EmeraldCaspian else PersianTurquoise,
                                )
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(def.titleFa, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = def.descriptionFa,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SaffronGold.copy(alpha = 0.2f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.MonetizationOn, null, tint = Color(0xFFD97706), modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        text = def.rewardCoins.toPersianDigits(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFB45309),
                                    )
                                }
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (progress / def.targetCount.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${progress.toPersianDigits()} / ${def.targetCount.toPersianDigits()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            when {
                                claimed -> {
                                    Text(
                                        text = "دریافت شد",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldCaspian,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                ready -> {
                                    Button(
                                        onClick = { onClaimMission(def.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldCaspian, contentColor = LapisNavy),
                                        modifier = Modifier.testTag("claim_mission_${def.id}"),
                                    ) {
                                        Text("دریافت جایزه")
                                    }
                                }
                                else -> {
                                    Text(
                                        text = "در حال انجام",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
