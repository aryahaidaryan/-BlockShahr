package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PlayerProfileState
import com.example.ui.components.avatarIconFor
import com.example.ui.theme.LalezarFontFamily

@Composable
fun SettingsScreen(
    profile: PlayerProfileState,
    adAdapterInfoFa: String,
    onSaveProfile: (name: String, avatarIndex: Int) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onOpenTutorial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draftName by remember(profile.playerName) { mutableStateOf(profile.playerName) }
    var draftAvatar by remember(profile.avatarIndex) { mutableIntStateOf(profile.avatarIndex) }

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
                Text("تنظیمات و پروفایل", fontFamily = LalezarFontFamily, fontSize = 26.sp)
            }

            // Player Profile Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("پروفایل بازیکن", style = MaterialTheme.typography.titleMedium)

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (i in 0..5) {
                                val selected = draftAvatar == i
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                            shape = CircleShape,
                                        )
                                        .clickable { draftAvatar = i },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = avatarIconFor(i),
                                        contentDescription = "آواتار",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = draftName,
                            onValueChange = { draftName = it },
                            label = { Text("نام بازیکن") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_name_input"),
                        )

                        Button(
                            onClick = { onSaveProfile(draftName, draftAvatar) },
                            modifier = Modifier
                                .align(Alignment.End)
                                .testTag("save_profile_button"),
                        ) {
                            Text("ذخیره پروفایل")
                        }
                    }
                }
            }

            // Audio & Haptics Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("صدا و تجربه بازی", style = MaterialTheme.typography.titleMedium)

                        SettingSwitchRow(
                            title = "افکت‌های صوتی (SFX)",
                            icon = Icons.Rounded.VolumeUp,
                            checked = profile.sfxEnabled,
                            onCheckedChange = onToggleSfx,
                        )
                        if (profile.sfxEnabled) {
                            Slider(
                                value = profile.sfxVolume,
                                onValueChange = onSfxVolumeChange,
                                valueRange = 0f..1f,
                            )
                        }

                        SettingSwitchRow(
                            title = "موسیقی آرام پس‌زمینه",
                            icon = Icons.Rounded.MusicNote,
                            checked = profile.musicEnabled,
                            onCheckedChange = onToggleMusic,
                        )
                        if (profile.musicEnabled) {
                            Slider(
                                value = profile.musicVolume,
                                onValueChange = onMusicVolumeChange,
                                valueRange = 0f..1f,
                            )
                        }

                        SettingSwitchRow(
                            title = "لرزش لمسی (Haptics)",
                            icon = Icons.Rounded.Vibration,
                            checked = profile.hapticsEnabled,
                            onCheckedChange = onToggleHaptics,
                        )

                        SettingSwitchRow(
                            title = "پوسته تیره (حالت شب)",
                            icon = Icons.Rounded.DarkMode,
                            checked = profile.darkThemeEnabled,
                            onCheckedChange = onToggleDarkTheme,
                        )
                    }
                }
            }

            // Tutorial & Market Info
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onOpenTutorial,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.HelpOutline, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("نمایش مجدد آموزش بازی")
                        }
                        Text(
                            text = "بلوک‌شهر (BlockShahr) • نسخه ۱.۰.۰",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "ساخته شده با عشق برای شما\nآریاژستدیو",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "اجرای ۱۰۰٪ آفلاین با ذخیره امن روی دستگاه.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.bodyLarge)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
