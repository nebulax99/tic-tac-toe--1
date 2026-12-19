package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.clovergrid.data.AchievementDef
import com.rahat.clovergrid.data.AchievementProgress
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.BoardVariant
import com.rahat.clovergrid.data.GameMode
import com.rahat.clovergrid.data.MatchSummary
import com.rahat.clovergrid.data.ModeStats
import com.rahat.clovergrid.data.Player
import com.rahat.clovergrid.ui.components.CheckCircleIcon
import com.rahat.clovergrid.ui.components.ChevronRightIcon
import com.rahat.clovergrid.ui.components.ConnectedListGroupItem
import com.rahat.clovergrid.ui.components.ReplayIcon
import com.rahat.clovergrid.ui.components.ScallopedBurstShape
import com.rahat.clovergrid.ui.components.SparkleIcon
import com.rahat.clovergrid.ui.components.TrophyIcon
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import com.rahat.clovergrid.ui.theme.expressivePress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Analytics, achievements, and match history screen for Clover Grid.
 *
 * Displays:
 * - KPI hero row (Total Wins, Win Rate %, Best Streak) with tabular numerals
 * - Custom Canvas win-rate circular arc gauge and stacked win/loss/draw distribution bar
 * - Mode-by-mode breakdown in a connected expressive list group
 * - 12 achievement badges with scalloped medallions and progress bars
 * - Recent match history with tap-to-open [ReplaySheet]
 */
@Composable
fun StatsScreen(
    modeStats: List<ModeStats>,
    achievements: List<Pair<AchievementDef, AchievementProgress>>,
    recentMatches: List<MatchSummary>,
    bestStreak: Int,
    language: AppLanguage,
    onMatchClick: (MatchSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBengali = language == AppLanguage.BENGALI
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val playerXColor = palette.resolvedPlayerXColor(isDark)
    val playerOColor = palette.resolvedPlayerOColor(isDark)

    val totalWins = modeStats.sumOf { it.wins }
    val totalLosses = modeStats.sumOf { it.losses }
    val totalDraws = modeStats.sumOf { it.draws }
    val totalMatches = totalWins + totalLosses + totalDraws
    val winRate = if (totalMatches > 0) (totalWins.toFloat() / totalMatches.toFloat()) else 0f

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 104.dp),
    ) {
        // Header
        Text(
            text = if (isBengali) "পরিসংখ্যান" else "Statistics",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (isBengali) {
                "আপনার পারফরম্যান্স, অর্জন এবং খেলার ইতিহাস"
            } else {
                "Your performance, achievements & match history"
            },
            style = MaterialTheme.typography.bodySmall.copy(
                lineHeight = if (isBengali) 20.sp else 16.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // KPI Hero Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatsKpiTile(
                title = if (isBengali) "মোট জয়" else "Total Wins",
                value = totalWins.toString(),
                accentColor = playerXColor,
                modifier = Modifier.weight(1f),
            )
            StatsKpiTile(
                title = if (isBengali) "জয়ের হার" else "Win Rate",
                value = "${(winRate * 100f).roundToInt()}%",
                accentColor = playerOColor,
                modifier = Modifier.weight(1f),
            )
            StatsKpiTile(
                title = if (isBengali) "সেরা ধারা" else "Best Streak",
                value = bestStreak.toString(),
                accentColor = primaryColor,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Custom Canvas circular win-rate arc & distribution bar card
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    WinRateArcGauge(
                        winRate = winRate,
                        winColor = playerXColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        isBengali = isBengali,
                        modifier = Modifier.size(104.dp),
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (isBengali) "ফলাফল বিশ্লেষণ" else "Outcome Breakdown",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (isBengali) {
                                "মোট $totalMatches টি সম্পন্ন ম্যাচ"
                            } else {
                                "$totalMatches completed matches"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        OutcomeLegendRow(
                            label = if (isBengali) "জয়" else "Wins",
                            count = totalWins,
                            color = playerXColor,
                        )
                        OutcomeLegendRow(
                            label = if (isBengali) "ড্র" else "Draws",
                            count = totalDraws,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        OutcomeLegendRow(
                            label = if (isBengali) "পরাজয়" else "Losses",
                            count = totalLosses,
                            color = playerOColor,
                        )
                    }
                }

                // Stacked horizontal distribution bar
                OutcomeDistributionBar(
                    wins = totalWins,
                    draws = totalDraws,
                    losses = totalLosses,
                    winColor = playerXColor,
                    drawColor = MaterialTheme.colorScheme.tertiary,
                    lossColor = playerOColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Mode-by-mode breakdown in ConnectedListGroup
        SectionHeader(
            title = if (isBengali) "মোড অনুযায়ী পরিসংখ্যান" else "Mode Breakdown",
        )
        Spacer(modifier = Modifier.height(8.dp))

        val displayStats = if (modeStats.isNotEmpty()) {
            modeStats
        } else {
            BoardVariant.entries.map { variant ->
                ModeStats(winsX = 0, winsO = 0, draws = 0, currentStreak = 0, variant = variant)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            displayStats.forEachIndexed { index, stat ->
                val games = stat.wins + stat.losses + stat.draws
                val rate = if (games > 0) ((stat.wins * 100f) / games).roundToInt() else 0
                ConnectedListGroupItem(
                    index = index,
                    count = displayStats.size,
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${stat.variant.boardSize}×${stat.variant.boardSize}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.primary,
                            )
                        }
                    },
                    title = variantLabel(stat.variant, isBengali),
                    subtitle = if (isBengali) {
                        "জয় ${stat.wins} • ড্র ${stat.draws} • হার ${stat.losses}"
                    } else {
                        "W ${stat.wins} • D ${stat.draws} • L ${stat.losses}"
                    },
                    trailingContent = {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            shape = CircleShape,
                        ) {
                            Text(
                                text = "$rate%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 12 Achievement Badges grid
        val unlockedCount = achievements.count { it.second.unlocked }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionHeader(title = if (isBengali) "অর্জনসমূহ" else "Achievements")
            Text(
                text = "$unlockedCount / ${achievements.size}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.primary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        val rows = achievements.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { (def, progress) ->
                        AchievementBadgeCard(
                            def = def,
                            progress = progress,
                            isBengali = isBengali,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Recent match history list
        SectionHeader(
            title = if (isBengali) "সাম্প্রতিক ম্যাচসমূহ" else "Recent Matches",
            subtitle = if (recentMatches.isNotEmpty()) {
                if (isBengali) "রিপ্লে দেখতে যেকোনো ম্যাচে ট্যাপ করুন" else "Tap any match to launch replay"
            } else {
                null
            },
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (recentMatches.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp, horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TrophyIcon(
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isBengali) "এখনো কোনো ম্যাচ খেলা হয়নি" else "No matches recorded yet",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isBengali) {
                            "একটি রাউন্ড শেষ করলে এখানে রিপ্লেসহ দেখা যাবে।"
                        } else {
                            "Finish a round to see it here with step-by-step replay."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            val shownMatches = recentMatches.take(15)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                shownMatches.forEachIndexed { index, match ->
                    MatchHistoryRow(
                        match = match,
                        index = index,
                        count = shownMatches.size,
                        isBengali = isBengali,
                        onClick = { onMatchClick(match) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsKpiTile(
    title: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(accentColor.copy(alpha = 0.11f))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = accentColor,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WinRateArcGauge(
    winRate: Float,
    winColor: Color,
    trackColor: Color,
    isBengali: Boolean,
    modifier: Modifier = Modifier,
) {
    var target by remember(winRate) { mutableFloatStateOf(0f) }
    LaunchedEffect(winRate) { target = winRate.coerceIn(0f, 1f) }
    val rawAnimatedRate by animateFloatAsState(
        targetValue = target,
        animationSpec = MotionTokens.slowSpatialSpec(),
        label = "winRateArc",
    )
    val animatedRate = rawAnimatedRate.coerceIn(0f, 1f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 11.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            // Full background ring
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            // Win-rate foreground arc
            if (animatedRate > 0f) {
                drawArc(
                    color = winColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedRate,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animatedRate * 100f).roundToInt()}%",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isBengali) "জয়" else "Win",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun OutcomeLegendRow(
    label: String,
    count: Int,
    color: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun OutcomeDistributionBar(
    wins: Int,
    draws: Int,
    losses: Int,
    winColor: Color,
    drawColor: Color,
    lossColor: Color,
    modifier: Modifier = Modifier,
) {
    val total = (wins + draws + losses).coerceAtLeast(1).toFloat()
    val hasData = (wins + draws + losses) > 0
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Canvas(modifier = modifier.clip(CircleShape)) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = radius, size = size)

        if (hasData) {
            val winW = (wins / total) * size.width
            val drawW = (draws / total) * size.width
            val lossW = (losses / total) * size.width

            var currentX = 0f
            if (winW > 0f) {
                drawRect(color = winColor, topLeft = Offset(currentX, 0f), size = Size(winW, size.height))
                currentX += winW
            }
            if (drawW > 0f) {
                drawRect(color = drawColor, topLeft = Offset(currentX, 0f), size = Size(drawW, size.height))
                currentX += drawW
            }
            if (lossW > 0f) {
                drawRect(color = lossColor, topLeft = Offset(currentX, 0f), size = Size(lossW, size.height))
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(
    def: AchievementDef,
    progress: AchievementProgress,
    isBengali: Boolean,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val unlocked = progress.unlocked
    val fraction = if (def.targetProgress > 0) {
        (progress.current.toFloat() / def.targetProgress.toFloat()).coerceIn(0f, 1f)
    } else {
        if (unlocked) 1f else 0f
    }

    val badgeColor = if (unlocked) primaryColor else MaterialTheme.colorScheme.outlineVariant
    val containerColor = if (unlocked) {
        primaryColor.copy(alpha = 0.11f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (unlocked) primaryColor.copy(alpha = 0.35f) else Color.Transparent,
                shape = RoundedCornerShape(20.dp),
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(ScallopedBurstShape())
                    .background(badgeColor.copy(alpha = if (unlocked) 0.24f else 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                if (unlocked) {
                    CheckCircleIcon(modifier = Modifier.size(18.dp), tint = badgeColor)
                } else {
                    SparkleIcon(
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }
            }
            Text(
                text = "${progress.current.coerceAtMost(def.targetProgress)}/${def.targetProgress}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = if (unlocked) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (isBengali && def.titleBn.isNotBlank()) def.titleBn else def.titleEn,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = if (isBengali) 22.sp else 18.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (isBengali && def.descBn.isNotBlank()) def.descBn else def.descEn,
                style = MaterialTheme.typography.labelSmall.copy(
                    lineHeight = if (isBengali) 18.sp else 15.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }

        LinearProgressIndicator(
            progress = { fraction },
            color = if (unlocked) primaryColor else MaterialTheme.colorScheme.secondary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
        )
    }
}

@Composable
private fun MatchHistoryRow(
    match: MatchSummary,
    index: Int,
    count: Int,
    isBengali: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val outcomeColor = when (match.winner) {
        Player.X -> palette.resolvedPlayerXColor(isDark)
        Player.O -> palette.resolvedPlayerOColor(isDark)
        Player.NONE -> MaterialTheme.colorScheme.tertiary
    }
    val outcomeText = when (match.winner) {
        Player.X -> if (isBengali) "X জিতেছে" else "X Won"
        Player.O -> if (isBengali) "O জিতেছে" else "O Won"
        Player.NONE -> if (isBengali) "ড্র" else "Draw"
    }
    val formattedDate = remember(match.timestampMs) {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(match.timestampMs))
    }

    ConnectedListGroupItem(
        index = index,
        count = count,
        onClick = onClick,
        modifier = Modifier.expressivePress(),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(outcomeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                ReplayIcon(modifier = Modifier.size(18.dp), tint = outcomeColor)
            }
        },
        title = "$outcomeText • ${variantLabel(match.variant, isBengali)}",
        subtitle = buildString {
            append(
                if (match.mode == GameMode.VS_AI) {
                    if (isBengali) "বনাম এআই" else "vs AI"
                } else {
                    if (isBengali) "২ জন" else "2P"
                },
            )
            append(" • ")
            append(if (isBengali) "${match.moves.size} চাল" else "${match.moves.size} moves")
            append(" • ")
            append(formattedDate)
        },
        trailingContent = {
            ChevronRightIcon(
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
    )
}

@Composable
internal fun SectionHeader(
    title: String,
    subtitle: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
