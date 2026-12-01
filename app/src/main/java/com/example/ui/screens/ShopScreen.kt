package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdRewardPurpose
import com.example.data.local.PlayerProfileState
import com.example.domain.model.BoosterType
import com.example.domain.model.MAX_HEARTS
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.PomegranateRuby
import com.example.ui.theme.SaffronGold

@Composable
fun ShopScreen(
    profile: PlayerProfileState,
    onBuyBooster: (BoosterType) -> Unit,
    onBuyFullHearts: () -> Unit,
    onRequestRewardedAd: (AdRewardPurpose, BoosterType?) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                Text("فروشگاه ابزارهای کمکی", fontFamily = LalezarFontFamily, fontSize = 26.sp)
                Text(
                    text = "تمام ابزارها را می‌توانی با سکه‌های داخل بازی بخری — هیچ پرداخت اجباری وجود ندارد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Wallet banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SaffronGold.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MonetizationOn, null, tint = Color(0xFFD97706), modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("موجودی سکه شما", style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = "${profile.coins.toPersianDigits()} سکه",
                                    fontFamily = LalezarFontFamily,
                                    fontSize = 22.sp,
                                    color = Color(0xFFB45309),
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Favorite, null, tint = PomegranateRuby, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${profile.hearts.toPersianDigits()} / ${MAX_HEARTS.toPersianDigits()} جان",
                                style = MaterialTheme.typography.titleMedium,
                                color = PomegranateRuby,
                            )
                        }
                    }
                }
            }

            // Boosters list
            items(BoosterType.entries) { booster ->
                val icon: ImageVector
                val accent: Color
                when (booster) {
                    BoosterType.REMOVE_BLOCK -> {
                        icon = Icons.Rounded.Build
                        accent = PomegranateRuby
                    }
                    BoosterType.SHUFFLE_PIECES -> {
                        icon = Icons.Rounded.Shuffle
                        accent = PersianTurquoise
                    }
                    BoosterType.REVEAL_LETTER -> {
                        icon = Icons.Rounded.Lightbulb
                        accent = SaffronGold
                    }
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth(),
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
                                    .background(accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(icon, contentDescription = booster.titleFa, tint = accent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${booster.titleFa} (موجود: ${profile.boosterCount(booster).toPersianDigits()})",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = booster.descriptionFa,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onBuyBooster(booster) },
                            enabled = profile.coins >= booster.coinCost,
                            modifier = Modifier.testTag("buy_${booster.name}"),
                        ) {
                            Text("${booster.coinCost.toPersianDigits()} سکه")
                        }
                    }
                }
            }

            // Full Hearts Pack
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth(),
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
                                    .background(PomegranateRuby.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Favorite, null, tint = PomegranateRuby)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("پر کردن کامل جان‌ها", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "جان‌های ماجراجویی را فوراً به ۵ می‌رساند.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onBuyFullHearts,
                            enabled = profile.coins >= 80 && profile.hearts < MAX_HEARTS,
                        ) {
                            Text("۸۰ سکه")
                        }
                    }
                }
            }

            // Optional Rewarded Ad Section
            item {
                Spacer(Modifier.height(4.dp))
                Text("پاداش‌های اختیاری رایگان", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "با مشاهده اختیاری تبلیغ جایزه‌دار، سکه یا ابزار رایگان بگیر.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("۶۰ سکه رایگان", style = MaterialTheme.typography.titleMedium)
                                Text("پاداش ویژه حمایت اختیاری", style = MaterialTheme.typography.bodyMedium)
                            }
                            Button(
                                onClick = { onRequestRewardedAd(AdRewardPurpose.FREE_COINS, null) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldCaspian, contentColor = LapisNavy),
                                modifier = Modifier.testTag("ad_free_coins_button"),
                            ) {
                                Icon(Icons.Rounded.PlayCircle, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("دریافت")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { onRequestRewardedAd(AdRewardPurpose.FREE_BOOSTER, BoosterType.REMOVE_BLOCK) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("۱ حذف بلوک رایگان")
                            }
                            OutlinedButton(
                                onClick = { onRequestRewardedAd(AdRewardPurpose.REFILL_HEART, null) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("+۲ جان رایگان")
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}
