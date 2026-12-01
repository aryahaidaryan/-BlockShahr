package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.toPersianDigits
import com.example.ui.theme.CoralTerracotta
import com.example.ui.theme.EmeraldCaspian
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LapisNavy
import com.example.ui.theme.PersianTurquoise
import com.example.ui.theme.PomegranateRuby
import com.example.ui.theme.SaffronGold

@Composable
fun BlockShahrEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Deep Navy rounded crest
        drawRoundRect(
            brush = Brush.linearGradient(listOf(LapisNavy, Color(0xFF1F3B6D))),
            cornerRadius = CornerRadius(w * 0.28f, w * 0.28f),
        )

        // Stylized Persian turquoise dome top
        val domePath = Path().apply {
            moveTo(w * 0.26f, h * 0.44f)
            quadraticTo(w * 0.50f, h * 0.12f, w * 0.74f, h * 0.44f)
            close()
        }
        drawPath(
            path = domePath,
            brush = Brush.verticalGradient(listOf(Color(0xFF72EFDD), PersianTurquoise)),
        )

        // 3 colorful puzzle blocks forming the city base
        val blockSize = w * 0.22f
        val gap = w * 0.03f
        val startX = (w - (blockSize * 2 + gap)) / 2f
        val row1Y = h * 0.48f
        val row2Y = row1Y + blockSize + gap

        drawRoundRect(
            color = SaffronGold,
            topLeft = Offset(startX, row1Y),
            size = Size(blockSize, blockSize),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        drawRoundRect(
            color = CoralTerracotta,
            topLeft = Offset(startX + blockSize + gap, row1Y),
            size = Size(blockSize, blockSize),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        drawRoundRect(
            color = EmeraldCaspian,
            topLeft = Offset(startX, row2Y),
            size = Size(blockSize, blockSize),
            cornerRadius = CornerRadius(w * 0.06f),
        )
        drawRoundRect(
            color = PersianTurquoise,
            topLeft = Offset(startX + blockSize + gap, row2Y),
            size = Size(blockSize, blockSize),
            cornerRadius = CornerRadius(w * 0.06f),
        )
    }
}

@Composable
fun BlockShahrTopBar(
    coins: Int,
    hearts: Int,
    playerName: String,
    avatarIndex: Int,
    onCoinsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Logo + Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                BlockShahrEmblem(size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "بلوک‌شهر",
                        fontFamily = LalezarFontFamily,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 24.sp,
                    )
                    Text(
                        text = "BlockShahr",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Hearts + Coins + Profile
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Hearts pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PomegranateRuby.copy(alpha = 0.13f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onCoinsClick() }
                        .testTag("top_hearts_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = "جان",
                            tint = PomegranateRuby,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = hearts.toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            color = PomegranateRuby,
                        )
                    }
                }

                // Coins pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SaffronGold.copy(alpha = 0.2f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onCoinsClick() }
                        .testTag("top_coins_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "سکه‌ها",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = coins.toPersianDigits(),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFB45309),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // Profile avatar button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable { onProfileClick() }
                        .testTag("top_profile_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = avatarIconFor(avatarIndex),
                        contentDescription = playerName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

fun avatarIconFor(index: Int): ImageVector = when (index % 6) {
    0 -> Icons.Rounded.Explore
    1 -> Icons.Rounded.Star
    2 -> Icons.Rounded.RocketLaunch
    3 -> Icons.Rounded.Psychology
    4 -> Icons.Rounded.AutoAwesome
    5 -> Icons.Rounded.Face
    else -> Icons.Rounded.AccountCircle
}
