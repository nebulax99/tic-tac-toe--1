package com.rahat.clovergrid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.Difficulty
import com.rahat.clovergrid.data.GameMode
import com.rahat.clovergrid.data.UserSettings
import com.rahat.clovergrid.ui.components.ConnectedButtonGroup
import com.rahat.clovergrid.ui.components.ConnectedListGroupItem
import com.rahat.clovergrid.ui.components.HapticsIcon
import com.rahat.clovergrid.ui.components.HintBulbIcon
import com.rahat.clovergrid.ui.components.InfoIcon
import com.rahat.clovergrid.ui.components.SoundOffIcon
import com.rahat.clovergrid.ui.components.SoundOnIcon
import com.rahat.clovergrid.ui.components.SparkleIcon
import com.rahat.clovergrid.ui.components.TrashIcon
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import kotlin.math.roundToInt

/**
 * Settings screen organized into clean, cardless connected list groups.
 *
 * Sections:
 * - Audio & Haptics (sound toggle + volume slider, haptics toggle + intensity slider)
 * - Gameplay Defaults (default mode, variant, difficulty, show hints, custom X/O names)
 * - Data & History (clear match history / reset all stats with confirmation AlertDialogs)
 * - About Clover Grid (version 1.0.0, Material 3 Expressive 1.5.0 badge)
 */
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onSettingsChange: (UserSettings) -> Unit,
    onClearHistory: () -> Unit,
    onResetStats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val playerOColor = palette.resolvedPlayerOColor(isDark)
    val isBengali = settings.language == AppLanguage.BENGALI

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showResetStatsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 104.dp),
    ) {
        Text(
            text = if (isBengali) "সেটিংস" else "Settings",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (isBengali) {
                "অডিও, হ্যাপটিক্স এবং খেলার ডিফল্ট পছন্দসমূহ"
            } else {
                "Audio, haptics, gameplay defaults & history"
            },
            style = MaterialTheme.typography.bodySmall.copy(
                lineHeight = if (isBengali) 20.sp else 16.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section 1: Audio & Haptics
        SectionHeader(title = if (isBengali) "অডিও ও হ্যাপটিক্স" else "Audio & Haptics")
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ConnectedListGroupItem(
                index = 0,
                count = 4,
                leadingContent = {
                    SettingIconBubble(color = primaryColor) {
                        if (settings.soundEnabled) {
                            SoundOnIcon(modifier = Modifier.size(18.dp), tint = primaryColor)
                        } else {
                            SoundOffIcon(modifier = Modifier.size(18.dp), tint = primaryColor)
                        }
                    }
                },
                title = if (isBengali) "সাউন্ড এফেক্টস" else "Sound Effects",
                subtitle = if (isBengali) "চাল ও জয়ের মৃদু শব্দ" else "Subtle clicks and win chimes",
                trailingContent = {
                    Switch(
                        checked = settings.soundEnabled,
                        onCheckedChange = { onSettingsChange(settings.copy(soundEnabled = it)) },
                    )
                },
            )

            ConnectedSliderRow(
                index = 1,
                count = 4,
                title = if (isBengali) "ভলিউম" else "Sound Volume",
                valueLabel = "${(settings.soundVolume * 100f).roundToInt()}%",
                value = settings.soundVolume,
                onValueChange = { onSettingsChange(settings.copy(soundVolume = it)) },
                enabled = settings.soundEnabled,
                accentColor = primaryColor,
            )

            ConnectedListGroupItem(
                index = 2,
                count = 4,
                leadingContent = {
                    SettingIconBubble(color = playerOColor) {
                        HapticsIcon(modifier = Modifier.size(18.dp), tint = playerOColor)
                    }
                },
                title = if (isBengali) "হ্যাপটিক ফিডব্যাক" else "Haptic Feedback",
                subtitle = if (isBengali) "ট্যাপে হালকা ভাইব্রেশন" else "Tactile response on every move",
                trailingContent = {
                    Switch(
                        checked = settings.hapticsEnabled,
                        onCheckedChange = { onSettingsChange(settings.copy(hapticsEnabled = it)) },
                    )
                },
            )

            ConnectedSliderRow(
                index = 3,
                count = 4,
                title = if (isBengali) "হ্যাপটিক তীব্রতা" else "Haptic Intensity",
                valueLabel = "${(settings.hapticsIntensity * 100f).roundToInt()}%",
                value = settings.hapticsIntensity,
                onValueChange = { onSettingsChange(settings.copy(hapticsIntensity = it)) },
                enabled = settings.hapticsEnabled,
                accentColor = playerOColor,
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Section 2: Gameplay Defaults
        SectionHeader(title = if (isBengali) "গেমপ্লে ডিফল্টস" else "Gameplay Defaults")
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Default Mode
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isBengali) "ডিফল্ট মোড" else "Default Mode",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    ConnectedButtonGroup(
                        options = listOf(
                            if (isBengali) "বনাম এআই" else "You vs AI",
                            if (isBengali) "২ জন" else "2 Players",
                        ),
                        selectedIndex = if (settings.defaultMode == GameMode.VS_AI) 0 else 1,
                        onOptionSelected = { index ->
                            onSettingsChange(
                                settings.copy(
                                    defaultMode = if (index == 0) GameMode.VS_AI else GameMode.LOCAL_2P,
                                ),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Default Variant
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isBengali) "ডিফল্ট বোর্ড" else "Default Board Variant",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    ConnectedButtonGroup(
                        options = BoardVariant.entries.map {
                            when (it) {
                                BoardVariant.CLASSIC_3X3 -> "3×3"
                                BoardVariant.DECAY_3X3 -> "3×3 ∞"
                                BoardVariant.EXTENDED_4X4 -> "4×4"
                                BoardVariant.STRATEGY_5X5 -> "5×5"
                            }
                        },
                        selectedIndex = BoardVariant.entries.indexOf(settings.defaultVariant).coerceAtLeast(0),
                        onOptionSelected = { index ->
                            onSettingsChange(settings.copy(defaultVariant = BoardVariant.entries[index]))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Default Difficulty
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isBengali) "ডিফল্ট এআই কাঠিন্য" else "Default AI Difficulty",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    ConnectedButtonGroup(
                        options = Difficulty.entries.map { difficultyLabel(it, isBengali) },
                        selectedIndex = Difficulty.entries.indexOf(settings.defaultDifficulty).coerceAtLeast(0),
                        onOptionSelected = { index ->
                            onSettingsChange(settings.copy(defaultDifficulty = Difficulty.entries[index]))
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Show Hints Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        SettingIconBubble(color = MaterialTheme.colorScheme.tertiary) {
                            HintBulbIcon(
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        Column {
                            Text(
                                text = if (isBengali) "ইঙ্গিত বাটন দেখান" else "Show Move Hints",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isBengali) "সেরা চালটি আলোকিত করুন" else "Highlight suggested optimal tile",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = settings.showHints,
                        onCheckedChange = { onSettingsChange(settings.copy(showHints = it)) },
                    )
                }

                // Custom Player X & O names
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = settings.playerXName,
                        onValueChange = { onSettingsChange(settings.copy(playerXName = it.take(16))) },
                        label = { Text(if (isBengali) "খেলোয়াড় X নাম" else "Player X") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = settings.playerOName,
                        onValueChange = { onSettingsChange(settings.copy(playerOName = it.take(16))) },
                        label = { Text(if (isBengali) "খেলোয়াড় O নাম" else "Player O") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Section 3: Data & History
        SectionHeader(title = if (isBengali) "ডেটা ও ইতিহাস" else "Data & History")
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            ConnectedListGroupItem(
                index = 0,
                count = 2,
                onClick = { showClearHistoryDialog = true },
                leadingContent = {
                    SettingIconBubble(color = MaterialTheme.colorScheme.error) {
                        TrashIcon(modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                },
                title = if (isBengali) "ম্যাচ ইতিহাস মুছুন" else "Clear Match History",
                subtitle = if (isBengali) "সব সংরক্ষিত রিপ্লে মুছে ফেলা হবে" else "Deletes all saved replay records",
            )
            ConnectedListGroupItem(
                index = 1,
                count = 2,
                onClick = { showResetStatsDialog = true },
                leadingContent = {
                    SettingIconBubble(color = MaterialTheme.colorScheme.error) {
                        TrashIcon(modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                },
                title = if (isBengali) "সব পরিসংখ্যান রিসেট করুন" else "Reset All Stats",
                subtitle = if (isBengali) "জয়, ড্র, ধারা এবং অর্জন রিসেট হবে" else "Resets wins, draws, streaks & badges",
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Section 4: About Clover Grid
        SectionHeader(title = if (isBengali) "ক্লোভার গ্রিড সম্পর্কে" else "About Clover Grid")
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(22.dp),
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SettingIconBubble(color = palette.primary) {
                            InfoIcon(modifier = Modifier.size(18.dp), tint = palette.primary)
                        }
                        Column {
                            Text(
                                text = "Clover Grid",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isBengali) "সংস্করণ 1.0.0" else "Version 1.0.0",
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Material 3 Expressive 1.5.0 badge
                    Surface(
                        color = palette.primary.copy(alpha = 0.14f),
                        shape = CircleShape,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            SparkleIcon(modifier = Modifier.size(12.dp), tint = palette.primary)
                            Text(
                                text = "M3 Expressive 1.5.0",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.primary,
                            )
                        }
                    }
                }

                Text(
                    text = if (isBengali) {
                        "কম্পোজ, ম্যাটেরিয়াল ৩ এক্সপ্রেসিভ স্প্রিং মোশন এবং সানলিট প্যাস্টেল প্যালেট দিয়ে তৈরি।"
                    } else {
                        "Built with Jetpack Compose, Material 3 Expressive spring physics, and curated Sunlit Pastel palettes."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = {
                Text(if (isBengali) "ইতিহাস মুছে ফেলবেন?" else "Clear match history?")
            },
            text = {
                Text(
                    if (isBengali) {
                        "আপনার সব সংরক্ষিত ম্যাচ এবং রিপ্লে স্থায়ীভাবে মুছে যাবে।"
                    } else {
                        "All saved match records and step-by-step replays will be permanently deleted."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(if (isBengali) "মুছে ফেলুন" else "Clear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(if (isBengali) "বাতিল" else "Cancel")
                }
            },
        )
    }

    if (showResetStatsDialog) {
        AlertDialog(
            onDismissRequest = { showResetStatsDialog = false },
            title = {
                Text(if (isBengali) "সব পরিসংখ্যান রিসেট করবেন?" else "Reset all statistics?")
            },
            text = {
                Text(
                    if (isBengali) {
                        "মোট জয়, পরাজয়, ড্র, ধারা এবং সব অর্জন শূন্যে ফিরে যাবে।"
                    } else {
                        "All wins, losses, draws, win streaks, and achievement progress will be reset."
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetStats()
                        showResetStatsDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(if (isBengali) "রিসেট করুন" else "Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStatsDialog = false }) {
                    Text(if (isBengali) "বাতিল" else "Cancel")
                }
            },
        )
    }
}

@Composable
private fun ConnectedSliderRow(
    index: Int,
    count: Int,
    title: String,
    valueLabel: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    enabled: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val outerRadius = 20.dp
    val innerRadius = 4.dp
    val topCorner = if (index <= 0) outerRadius else innerRadius
    val bottomCorner = if (index >= count - 1) outerRadius else innerRadius
    val shape = RoundedCornerShape(
        topStart = topCorner,
        topEnd = topCorner,
        bottomStart = bottomCorner,
        bottomEnd = bottomCorner,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.resolvedSurfaceLow(isDark))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(0.9f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SettingIconBubble(
    color: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
