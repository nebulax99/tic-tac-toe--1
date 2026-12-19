package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahat.clovergrid.data.AppLanguage
import com.rahat.clovergrid.data.BoardStyle
import com.rahat.clovergrid.data.PieceStyle
import com.rahat.clovergrid.data.Player
import com.rahat.clovergrid.data.UserSettings
import com.rahat.clovergrid.ui.components.CheckCircleIcon
import com.rahat.clovergrid.ui.components.ConnectedButtonGroup
import com.rahat.clovergrid.ui.components.GamePieceCanvas
import com.rahat.clovergrid.ui.components.LanguageIcon
import com.rahat.clovergrid.ui.components.ResetIcon
import com.rahat.clovergrid.ui.components.SplitSwatchMedallion
import com.rahat.clovergrid.ui.theme.ApprovedPalettes
import com.rahat.clovergrid.ui.theme.ExpressivePalette
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import com.rahat.clovergrid.ui.theme.expressivePress

private val DefaultPreviewBoard: List<Player> = listOf(
    Player.X, Player.NONE, Player.O,
    Player.NONE, Player.X, Player.NONE,
    Player.O, Player.NONE, Player.X,
)

/**
 * Flagship Material 3 Expressive Theme & Style Studio for Clover Grid v3.0.0.
 *
 * Highlights:
 * - Sunlit gradient Hero Live Interactive Preview Stage with X/O color dots, Reset pill & elevated board
 * - Auto-scrolling LazyRow Palette Gallery Carousel (11 vibrant sunlit palettes, zero nested clickables)
 * - Segmented Light-First / Dark Mode appearance toggle
 * - Visual Piece Studio with large 40dp X/O geometric previews & spring selection morphing
 * - Board Surface Studio with live miniature texture previews
 * - Instant English / বাংলা language toggle
 */
@Composable
fun ThemesScreen(
    settings: UserSettings,
    onPaletteChange: (String) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onPieceStyleChange: (PieceStyle) -> Unit,
    onBoardStyleChange: (BoardStyle) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePalette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val playerXColor = activePalette.resolvedPlayerXColor(isDark)
    val playerOColor = activePalette.resolvedPlayerOColor(isDark)
    val isBengali = settings.language == AppLanguage.BENGALI

    var previewBoard by remember { mutableStateOf(DefaultPreviewBoard) }

    val heroStart = activePalette.resolvedHeroGradientStart(isDark)
    val heroEnd = activePalette.resolvedHeroGradientEnd(isDark)
    val heroBrush = Brush.linearGradient(
        colors = listOf(
            heroStart.copy(alpha = if (isDark) 0.26f else 0.18f),
            heroEnd.copy(alpha = if (isDark) 0.18f else 0.28f),
        ),
    )

    val paletteRowState = rememberLazyListState()
    LaunchedEffect(settings.paletteId) {
        val idx = ApprovedPalettes.indexOfFirst { it.id == settings.paletteId }
        if (idx >= 0) {
            runCatching {
                paletteRowState.animateScrollToItem(idx)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 14.dp, bottom = 112.dp),
    ) {
        // Editorial header
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = if (isBengali) "থিম স্টুডিও" else "Theme Studio",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = if (isBengali) 38.sp else 34.sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = if (isBengali) {
                    "পছন্দের রঙ, পিস এবং বোর্ড এক ট্যাপে সাজিয়ে নিন"
                } else {
                    "Craft your board with sunlit palettes & tactile styles"
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = if (isBengali) 22.sp else 19.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 1. Sunlit Hero Live Interactive Preview Stage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(activePalette.resolvedSurfaceLowest(isDark))
                .background(heroBrush)
                .border(
                    width = 1.dp,
                    color = primaryColor.copy(alpha = if (isDark) 0.24f else 0.16f),
                    shape = RoundedCornerShape(32.dp),
                )
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp),
                    ) {
                        Text(
                            text = activePalette.displayName(isBengali),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${pieceStyleLabel(settings.pieceStyle, isBengali)} • ${boardStyleLabel(settings.boardStyle, isBengali)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // Two-dot X/O Live Preview badge
                        Surface(
                            color = activePalette.resolvedSurfaceLowest(isDark).copy(alpha = 0.88f),
                            shape = CircleShape,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(playerXColor),
                                )
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(playerOColor),
                                )
                                Text(
                                    text = if (isBengali) "প্রিভিউ" else "Live",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = primaryColor,
                                )
                            }
                        }

                        // Compact Reset preview pill
                        if (previewBoard != DefaultPreviewBoard) {
                            Surface(
                                color = activePalette.resolvedSurfaceLowest(isDark).copy(alpha = 0.90f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .expressivePress(pressedScale = 0.90f)
                                    .clickable { previewBoard = DefaultPreviewBoard },
                            ) {
                                Box(
                                    modifier = Modifier.padding(6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ResetIcon(
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Elevated 212dp live interactive board frame
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 6.dp,
                    color = Color.Transparent,
                    modifier = Modifier.size(212.dp),
                ) {
                    ExpressiveGameBoard(
                        board = previewBoard,
                        boardSize = 3,
                        boardStyle = settings.boardStyle,
                        pieceStyle = settings.pieceStyle,
                        playerXColor = playerXColor,
                        playerOColor = playerOColor,
                        winningLine = if (
                            previewBoard[0] == Player.X &&
                            previewBoard[4] == Player.X &&
                            previewBoard[8] == Player.X
                        ) {
                            listOf(0, 4, 8)
                        } else {
                            emptyList()
                        },
                        winningLineColor = playerXColor,
                        winningLineProgress = 1f,
                        fadingCellIndex = null,
                        hintCellIndex = null,
                        enabled = true,
                        isBengali = isBengali,
                        onCellClick = { index ->
                            previewBoard = previewBoard.toMutableList().also { list ->
                                list[index] = when (list[index]) {
                                    Player.NONE -> Player.X
                                    Player.X -> Player.O
                                    Player.O -> Player.NONE
                                }
                            }
                        },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // 2. Sunlit Palette Showcase Carousel (full-bleed horizontal LazyRow)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SectionHeader(title = if (isBengali) "রঙের প্যালেট" else "Color Palettes")
            Text(
                text = "${ApprovedPalettes.size} ${if (isBengali) "টি থিম" else "themes"}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = primaryColor,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            state = paletteRowState,
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(items = ApprovedPalettes, key = { it.id }) { palette ->
                SunlitPaletteGalleryTile(
                    palette = palette,
                    selected = palette.id == settings.paletteId,
                    isBengali = isBengali,
                    onClick = { onPaletteChange(palette.id) },
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        // Remaining studio sections padded cleanly at 20.dp
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            // 3. Appearance Mode — sleek segmented M3E pill
            SectionHeader(title = if (isBengali) "অ্যাপিয়ারেন্স" else "Appearance")
            Spacer(modifier = Modifier.height(10.dp))

            ConnectedButtonGroup(
                options = if (isBengali) listOf("সানলিট লাইট", "ডার্ক মোড") else listOf("Sunlit Light", "Dark Mode"),
                selectedIndex = if (settings.darkMode) 1 else 0,
                onOptionSelected = { index -> onDarkModeChange(index == 1) },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(26.dp))

            // 4. Visual Piece Studio (6 expressive geometric styles)
            SectionHeader(
                title = if (isBengali) "পিস স্টাইল" else "Piece Styles",
                subtitle = if (isBengali) "X ও O এর নকশা বেছে নিন" else "Choose your X & O mark craft",
            )
            Spacer(modifier = Modifier.height(12.dp))

            val pieceRows = PieceStyle.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                pieceRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { style ->
                            PieceStyleStudioTile(
                                style = style,
                                selected = style == settings.pieceStyle,
                                xColor = playerXColor,
                                oColor = playerOColor,
                                isBengali = isBengali,
                                onClick = { onPieceStyleChange(style) },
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

            // 5. Board Surface Studio (4 tactile surface finishes with miniature visual previews)
            SectionHeader(
                title = if (isBengali) "বোর্ড সারফেস" else "Board Surface",
                subtitle = if (isBengali) "গ্রিডের ফিনিশ ও গভীরতা" else "Grid finish & optical depth",
            )
            Spacer(modifier = Modifier.height(12.dp))

            val boardRows = BoardStyle.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                boardRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEach { style ->
                            BoardStyleStudioTile(
                                style = style,
                                selected = style == settings.boardStyle,
                                isBengali = isBengali,
                                onClick = { onBoardStyleChange(style) },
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

            // 6. Language switcher
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LanguageIcon(modifier = Modifier.size(18.dp), tint = primaryColor)
                SectionHeader(title = if (isBengali) "ভাষা (Language)" else "Language (ভাষা)")
            }
            Spacer(modifier = Modifier.height(10.dp))

            ConnectedButtonGroup(
                options = listOf("English", "বাংলা"),
                selectedIndex = if (settings.language == AppLanguage.ENGLISH) 0 else 1,
                onOptionSelected = { index ->
                    onLanguageChange(if (index == 0) AppLanguage.ENGLISH else AppLanguage.BENGALI)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SunlitPaletteGalleryTile(
    palette: ExpressivePalette,
    selected: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
) {
    val isDark = LocalCloverDarkTheme.current
    val resolvedPrimary = palette.colorScheme(isDark).primary
    val rawScale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "paletteScale_${palette.id}",
    )
    val scale = if (rawScale.isFinite()) rawScale.coerceIn(0.9f, 1.12f) else 1f
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 2.2.dp else 1.dp,
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "paletteBorderW_${palette.id}",
    )
    val safeBorderWidth = borderWidth.coerceAtLeast(0.5.dp)

    val bannerBrush = Brush.linearGradient(
        colors = listOf(
            palette.resolvedHeroGradientStart(isDark),
            palette.resolvedHeroGradientEnd(isDark),
        ),
    )

    Column(
        modifier = Modifier
            .width(108.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .background(palette.resolvedSurfaceLowest(isDark))
            .border(
                width = safeBorderWidth,
                color = if (selected) resolvedPrimary else palette.resolvedOutlineHairline(isDark).copy(alpha = 0.55f),
                shape = RoundedCornerShape(24.dp),
            )
            .expressivePress(pressedScale = 0.94f)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Sunlit top color ribbon
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .background(bannerBrush),
            contentAlignment = Alignment.TopEnd,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CheckCircleIcon(
                        modifier = Modifier.size(15.dp),
                        tint = resolvedPrimary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Non-clickable medallion (outer tile handles tap cleanly—zero nested click conflict)
        SplitSwatchMedallion(
            primaryColor = resolvedPrimary,
            playerXColor = palette.resolvedPlayerXColor(isDark),
            playerOColor = palette.resolvedPlayerOColor(isDark),
            selected = selected,
            modifier = Modifier.size(50.dp),
            onClick = null,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = palette.displayName(isBengali),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) resolvedPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Spacer(modifier = Modifier.height(11.dp))
    }
}

@Composable
private fun PieceStyleStudioTile(
    style: PieceStyle,
    selected: Boolean,
    xColor: Color,
    oColor: Color,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val primaryColor = MaterialTheme.colorScheme.primary

    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            primaryColor.copy(alpha = if (isDark) 0.22f else 0.12f)
        } else {
            palette.resolvedSurfaceLowest(isDark)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "pieceBg_${style.name}",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            primaryColor
        } else {
            palette.resolvedOutlineHairline(isDark).copy(alpha = 0.45f)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "pieceBorder_${style.name}",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(
                BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                RoundedCornerShape(24.dp),
            )
            .expressivePress(pressedScale = 0.94f)
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GamePieceCanvas(
                player = Player.X,
                style = style,
                color = xColor,
                secondaryColor = oColor,
                progress = 1f,
                modifier = Modifier.size(40.dp),
            )
            GamePieceCanvas(
                player = Player.O,
                style = style,
                color = oColor,
                secondaryColor = xColor,
                progress = 1f,
                modifier = Modifier.size(40.dp),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (selected) {
                CheckCircleIcon(modifier = Modifier.size(15.dp), tint = primaryColor)
            }
            Text(
                text = pieceStyleLabel(style, isBengali),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) primaryColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BoardStyleStudioTile(
    style: BoardStyle,
    selected: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val isDark = LocalCloverDarkTheme.current
    val primaryColor = MaterialTheme.colorScheme.primary

    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            primaryColor.copy(alpha = if (isDark) 0.22f else 0.12f)
        } else {
            palette.resolvedSurfaceLowest(isDark)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "boardBg_${style.name}",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            primaryColor
        } else {
            palette.resolvedOutlineHairline(isDark).copy(alpha = 0.45f)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "boardBorder_${style.name}",
    )

    val miniCellColor = when (style) {
        BoardStyle.SOFT_TONAL -> palette.resolvedSurfaceHigh(isDark)
        BoardStyle.CRISP_HAIRLINE -> palette.resolvedSurfaceLowest(isDark)
        BoardStyle.PAPER_GRID -> if (isDark) Color(0xFF282620) else Color(0xFFF6F1E6)
        BoardStyle.GLASSY_MIST -> primaryColor.copy(alpha = if (isDark) 0.24f else 0.16f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .border(
                BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
                RoundedCornerShape(22.dp),
            )
            .expressivePress(pressedScale = 0.95f)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Miniature 3-cell surface texture preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(miniCellColor)
                            .then(
                                if (style == BoardStyle.CRISP_HAIRLINE) {
                                    Modifier.border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(4.dp),
                                    )
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
            }
            if (selected) {
                CheckCircleIcon(modifier = Modifier.size(16.dp), tint = primaryColor)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = boardStyleLabel(style, isBengali),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) primaryColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = boardStyleDesc(style, isBengali),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

internal fun pieceStyleLabel(style: PieceStyle, isBengali: Boolean): String =
    style.label(if (isBengali) AppLanguage.BENGALI else AppLanguage.ENGLISH)

internal fun boardStyleLabel(style: BoardStyle, isBengali: Boolean): String = when (style) {
    BoardStyle.SOFT_TONAL -> if (isBengali) "সফট টোনাল" else "Soft Tonal"
    BoardStyle.CRISP_HAIRLINE -> if (isBengali) "ক্রিস্প হেয়ারলাইন" else "Crisp Hairline"
    BoardStyle.PAPER_GRID -> if (isBengali) "পেপার গ্রিড" else "Paper Grid"
    BoardStyle.GLASSY_MIST -> if (isBengali) "গ্লাসি মিস্ট" else "Glassy Mist"
}

private fun boardStyleDesc(style: BoardStyle, isBengali: Boolean): String = when (style) {
    BoardStyle.SOFT_TONAL -> if (isBengali) "নরম টোনাল সারফেস" else "Soft tonal planes"
    BoardStyle.CRISP_HAIRLINE -> if (isBengali) "পরিষ্কার পাতলা লাইন" else "Sharp hairline grid"
    BoardStyle.PAPER_GRID -> if (isBengali) "উষ্ণ কাগজের অনুভূতি" else "Warm matte paper"
    BoardStyle.GLASSY_MIST -> if (isBengali) "স্বচ্ছ রঙিন স্তর" else "Frosted mist tint"
}
