package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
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
 * Flagship cardless Material 3 Expressive analytics, achievements, and match history screen (v3.0.0).
 *
 * Features a sunlit gradient Hero Analytics Surface with guarded 124dp [WinRateArcGauge],
 * 4-column inline KPI bar, spring-animated [OutcomeDistributionBar], cardless connected
 * mode breakdown, borderless tonal achievement grid, and instant match replay history.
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
    val winRate = if (totalMatches > 0) (totalWins.toFloat() / totalMatches.toFloat()).coerceIn(0f, 1f) else 0f
    val unlockedCount = achievements.count { it.second.unlocked }

    val heroStart = palette.resolvedHeroGradientStart(isDark)
    val heroEnd = palette.resolvedHeroGradientEnd(isDark)
    val heroBrush = Brush.linearGradient(
        colors = listOf(
            heroStart.copy(alpha = if (isDark) 0.22f else 0.14f),
            heroEnd.copy(alpha = if (isDark) 0.14f else 0.22f),
        ),
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 112.dp),
    ) {
        // Editorial header + trophy achievement counter pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f, fill = false).padding(end = 10.dp)) {
                Text(
                    text = if (isBengali) "পরিসংখ্যান" else "Statistics",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = if (isBengali) 38.sp else 34.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (isBengali) {
                        "আপনার খেলার ফলাফল, অর্জন ও ইতিহাস"
                    } else {
                        "Performance overview, milestones & replays"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = if (isBengali) 22.sp else 19.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                color = primaryColor.copy(alpha = if (isDark) 0.22f else 0.12f),
                shape = CircleShape,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TrophyIcon(modifier = Modifier.size(15.dp), tint = primaryColor)
                    Text(
                        text = "$unlockedCount/${achievements.size}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = primaryColor,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 1. Sunlit Hero Analytics Surface (single clean tonal plane, zero nested cards)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(palette.resolvedSurfaceLow(isDark))
                .background(heroBrush)
                .padding(20.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                WinRateArcGauge(
                    winRate = winRate,
                    winColor = playerXColor,
                    trackColor = palette.resolvedSurfaceHigh(isDark).copy(alpha = 0.85f),
                    isBengali = isBengali,
                    modifier = Modifier.size(132.dp),
                )

                // 4-column inline KPI bar with subtle hairline dividers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KpiStatColumn(
                        label = if (isBengali) "ম্যাচ" else "Played",
                        value = totalMatches.toString(),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    KpiHairlineDivider()
                    KpiStatColumn(
                        label = if (isBengali) "জয়" else "Wins",
                        value = totalWins.toString(),
                        valueColor = playerXColor,
                        modifier = Modifier.weight(1f),
                    )
                    KpiHairlineDivider()
                    KpiStatColumn(
                        label = if (isBengali) "ড্র" else "Draws",
                        value = totalDraws.toString(),
                        valueColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    KpiHairlineDivider()
                    KpiStatColumn(
                        label = if (isBengali) "ধারা" else "Streak",
                        value = bestStreak.toString(),
                        valueColor = primaryColor,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Spring-animated distribution bar + compact inline legend
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutcomeDistributionBar(
                        wins = totalWins,
                        draws = totalDraws,
                        losses = totalLosses,
                        winColor = playerXColor,
                        drawColor = MaterialTheme.colorScheme.tertiary,
                        lossColor = playerOColor,
                        trackColor = palette.resolvedSurfaceHigh(isDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CompactLegendDot(
                            label = if (isBengali) "জয় $totalWins" else "Win $totalWins",
                            color = playerXColor,
                        )
                        CompactLegendDot(
                            label = if (isBengali) "ড্র $totalDraws" else "Draw $totalDraws",
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        CompactLegendDot(
                            label = if (isBengali) "হার $totalLosses" else "Loss $totalLosses",
                            color = playerOColor,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // 2. Mode Breakdown — pure cardless connected list group
        SectionHeader(title = if (isBengali) "মোড অনুযায়ী ফলাফল" else "By Game Mode")
        Spacer(modifier = Modifier.height(10.dp))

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
                                .background(primaryColor.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${stat.variant.boardSize}×${stat.variant.boardSize}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = primaryColor,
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
                        Text(
                            text = "$rate%",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = if (games > 0) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // 3. Achievements — airy borderless tonal grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionHeader(title = if (isBengali) "অর্জনসমূহ" else "Achievements")
            Text(
                text = "$unlockedCount/${achievements.size}",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = primaryColor,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        val rows = achievements.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { (def, progress) ->
                        AchievementTonalTile(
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

        Spacer(modifier = Modifier.height(26.dp))

        // 4. Recent Matches — pure cardless connected list group
        SectionHeader(
            title = if (isBengali) "সাম্প্রতিক ম্যাচসমূহ" else "Recent Matches",
            subtitle = if (recentMatches.isNotEmpty()) {
                if (isBengali) "রিপ্লে দেখতে যেকোনো ম্যাচে ট্যাপ করুন" else "Tap any match to replay"
            } else {
                null
            },
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (recentMatches.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.resolvedSurfaceLow(isDark))
                    .padding(vertical = 28.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TrophyIcon(
                    modifier = Modifier.size(30.dp),
                    tint = primaryColor.copy(alpha = 0.65f),
                )
                Text(
                    text = if (isBengali) "এখনো কোনো ম্যাচ খেলা হয়নি" else "No matches recorded yet",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isBengali) {
                        "একটি রাউন্ড শেষ করলেই এখানে রিপ্লেসহ দেখা যাবে।"
                    } else {
                        "Finish a round to unlock step-by-step replays."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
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
private fun KpiStatColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
            ),
            color = valueColor,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun KpiHairlineDivider() {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(palette.resolvedOutlineHairline(isDark).copy(alpha = 0.55f)),
    )
}

@Composable
private fun CompactLegendDot(
    label: String,
    color: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
    val safeTarget = if (winRate.isFinite()) winRate.coerceIn(0f, 1f) else 0f
    var target by remember(safeTarget) { mutableFloatStateOf(0f) }
    LaunchedEffect(safeTarget) { target = safeTarget }
    val rawAnimatedRate by animateFloatAsState(
        targetValue = target,
        animationSpec = MotionTokens.defaultSpatialSpec(),
        label = "winRateArc",
    )
    val animatedRate = if (rawAnimatedRate.isFinite()) rawAnimatedRate.coerceIn(0f, 1f) else 0f

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 13.dp.toPx()
            val minDim = size.minDimension
            if (!minDim.isFinite() || minDim <= strokeWidth * 1.2f) return@Canvas

            val inset = strokeWidth * 0.5f
            val arcW = (size.width - strokeWidth).coerceAtLeast(1f)
            val arcH = (size.height - strokeWidth).coerceAtLeast(1f)
            val arcSize = Size(arcW, arcH)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            val sweep = (360f * animatedRate).coerceIn(0f, 360f)
            if (sweep > 0.5f) {
                drawArc(
                    color = winColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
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
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isBengali) "জয়ের হার" else "Win Rate",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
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
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    val totalCount = (wins + draws + losses).coerceAtLeast(0)
    val hasData = totalCount > 0
    val denom = totalCount.coerceAtLeast(1).toFloat()

    var revealTarget by remember(totalCount) { mutableFloatStateOf(0f) }
    LaunchedEffect(totalCount) { revealTarget = if (hasData) 1f else 0f }
    val rawReveal by animateFloatAsState(
        targetValue = revealTarget,
        animationSpec = MotionTokens.slowSpatialSpec(),
        label = "distBarReveal",
    )
    val reveal = if (rawReveal.isFinite()) rawReveal.coerceIn(0f, 1f) else 1f

    Canvas(modifier = modifier.clip(CircleShape)) {
        if (size.width <= 0f || size.height <= 0f || !size.width.isFinite() || !size.height.isFinite()) {
            return@Canvas
        }
        val radius = CornerRadius(size.height * 0.5f, size.height * 0.5f)
        drawRoundRect(color = trackColor, cornerRadius = radius, size = size)

        if (hasData && reveal > 0.01f) {
            val activeWidth = size.width * reveal
            val winW = ((wins / denom) * activeWidth).coerceAtLeast(0f)
            val drawW = ((draws / denom) * activeWidth).coerceAtLeast(0f)
            val lossW = ((losses / denom) * activeWidth).coerceAtLeast(0f)

            var currentX = 0f
            if (winW > 0.5f) {
                drawRect(color = winColor, topLeft = Offset(currentX, 0f), size = Size(winW, size.height))
                currentX += winW
            }
            if (drawW > 0.5f) {
                drawRect(color = drawColor, topLeft = Offset(currentX, 0f), size = Size(drawW, size.height))
                currentX += drawW
            }
            if (lossW > 0.5f) {
                drawRect(color = lossColor, topLeft = Offset(currentX, 0f), size = Size(lossW, size.height))
            }
        }
    }
}

@Composable
private fun AchievementTonalTile(
    def: AchievementDef,
    progress: AchievementProgress,
    isBengali: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val unlocked = progress.unlocked
    val fraction = if (def.targetProgress > 0) {
        (progress.current.toFloat() / def.targetProgress.toFloat()).coerceIn(0f, 1f)
    } else {
        if (unlocked) 1f else 0f
    }

    val containerColor by animateColorAsState(
        targetValue = if (unlocked) {
            primaryColor.copy(alpha = if (isDark) 0.22f else 0.12f)
        } else {
            palette.resolvedSurfaceLow(isDark)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "achBg_${def.id}",
    )
    val badgeColor = if (unlocked) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(ScallopedBurstShape())
                    .background(badgeColor.copy(alpha = if (unlocked) 0.22f else 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                if (unlocked) {
                    CheckCircleIcon(modifier = Modifier.size(16.dp), tint = badgeColor)
                } else {
                    SparkleIcon(modifier = Modifier.size(15.dp), tint = badgeColor)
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
            trackColor = palette.resolvedSurfaceHigh(isDark),
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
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
        runCatching {
            SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(match.timestampMs))
        }.getOrDefault("")
    }

    ConnectedListGroupItem(
        index = index,
        count = count,
        onClick = onClick,
        modifier = Modifier.expressivePress(),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(38.dp)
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
            if (formattedDate.isNotBlank()) {
                append(" • ")
                append(formattedDate)
            }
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
