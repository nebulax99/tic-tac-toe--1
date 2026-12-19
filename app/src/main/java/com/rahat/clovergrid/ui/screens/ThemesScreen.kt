package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.rahat.clovergrid.ui.components.SplitSwatchMedallion
import com.rahat.clovergrid.ui.theme.ApprovedPalettes
import com.rahat.clovergrid.ui.theme.ExpressivePalette
import com.rahat.clovergrid.ui.theme.LocalCloverDarkTheme
import com.rahat.clovergrid.ui.theme.LocalExpressivePalette
import com.rahat.clovergrid.ui.theme.MotionTokens
import com.rahat.clovergrid.ui.theme.expressivePress

/**
 * Cardless Material 3 Expressive visual customization studio.
 *
 * Removes boxy nested card clutter in favor of open tonal surfaces, crisp spring scale
 * pops, and a single active rotating scalloped swatch medallion (zero idle GPU loops).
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

    var previewBoard by remember {
        mutableStateOf(
            listOf(
                Player.X, Player.NONE, Player.O,
                Player.NONE, Player.X, Player.NONE,
                Player.O, Player.NONE, Player.X,
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 112.dp),
    ) {
        Text(
            text = if (isBengali) "থিম ও স্টাইল" else "Themes & Style",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                lineHeight = if (isBengali) 38.sp else 34.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (isBengali) {
                "রঙ, পিস, বোর্ড এবং ভাষা এক ট্যাপে সাজান"
            } else {
                "Tune palette, pieces, board & language live"
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = if (isBengali) 22.sp else 19.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Open tonal live preview stage with fixed square bounds (prevents scroll measure jitter)
        Surface(
            color = activePalette.resolvedSurfaceLow(isDark),
            shape = RoundedCornerShape(30.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(vertical = 18.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${activePalette.displayName(isBengali)} • ${pieceStyleLabel(settings.pieceStyle, isBengali)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp),
                    )
                    Text(
                        text = if (isBengali) "ট্যাপ প্রিভিউ" else "Tap tiles",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = primaryColor,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(primaryColor.copy(alpha = 0.13f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }

                Box(modifier = Modifier.size(208.dp)) {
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

        Spacer(modifier = Modifier.height(24.dp))

        // Borderless airy palette medallion strip (only selected medallion spins!)
        SectionHeader(
            title = if (isBengali) "রঙের প্যালেট (${ApprovedPalettes.size})" else "Color Palettes (${ApprovedPalettes.size})",
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ApprovedPalettes.forEach { palette ->
                PaletteSwatchItem(
                    palette = palette,
                    selected = palette.id == settings.paletteId,
                    isBengali = isBengali,
                    onClick = { onPaletteChange(palette.id) },
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Appearance toggle row — clean cardless tonal pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(activePalette.resolvedSurfaceLow(isDark))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = if (isBengali) "ডার্ক মোড" else "Dark Mode",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (isBengali) {
                        "ডিফল্ট: সানলিট লাইট প্যাস্টেল"
                    } else {
                        "Default: Sunlit light pastel"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.darkMode,
                onCheckedChange = onDarkModeChange,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 6 Piece Styles — sleek borderless tonal tiles
        SectionHeader(title = if (isBengali) "পিস স্টাইল" else "Piece Styles")
        Spacer(modifier = Modifier.height(10.dp))

        val pieceRows = PieceStyle.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pieceRows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { style ->
                        PieceStyleTonalTile(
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

        Spacer(modifier = Modifier.height(24.dp))

        // 4 Board Styles — clean borderless connected tonal selector
        SectionHeader(title = if (isBengali) "বোর্ড স্টাইল" else "Board Style")
        Spacer(modifier = Modifier.height(10.dp))

        val boardRows = BoardStyle.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            boardRows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowItems.forEach { style ->
                        BoardStyleTonalTile(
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

        Spacer(modifier = Modifier.height(24.dp))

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

@Composable
private fun PaletteSwatchItem(
    palette: ExpressivePalette,
    selected: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
) {
    val isDark = LocalCloverDarkTheme.current
    val resolvedPrimary = palette.colorScheme(isDark).primary
    val rawScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = MotionTokens.fastSpatialSpec(),
        label = "swatchScale_${palette.id}",
    )
    val scale = if (rawScale.isFinite()) rawScale.coerceIn(0.85f, 1.2f) else 1f

    Column(
        modifier = Modifier
            .width(74.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .expressivePress()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SplitSwatchMedallion(
            primaryColor = resolvedPrimary,
            playerXColor = palette.resolvedPlayerXColor(isDark),
            playerOColor = palette.resolvedPlayerOColor(isDark),
            selected = selected,
            modifier = Modifier.size(56.dp),
            onClick = onClick,
        )
        Text(
            text = palette.displayName(isBengali),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) resolvedPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PieceStyleTonalTile(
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
            primaryColor.copy(alpha = if (isDark) 0.24f else 0.14f)
        } else {
            palette.resolvedSurfaceLow(isDark)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "pieceBg_${style.name}",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .expressivePress()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GamePieceCanvas(
                player = Player.X,
                style = style,
                color = xColor,
                secondaryColor = oColor,
                progress = 1f,
                modifier = Modifier.size(34.dp),
            )
            GamePieceCanvas(
                player = Player.O,
                style = style,
                color = oColor,
                secondaryColor = xColor,
                progress = 1f,
                modifier = Modifier.size(34.dp),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (selected) {
                CheckCircleIcon(modifier = Modifier.size(14.dp), tint = primaryColor)
            }
            Text(
                text = pieceStyleLabel(style, isBengali),
                style = MaterialTheme.typography.labelMedium.copy(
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
private fun BoardStyleTonalTile(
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
            primaryColor.copy(alpha = if (isDark) 0.24f else 0.14f)
        } else {
            palette.resolvedSurfaceLow(isDark)
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "boardBg_${style.name}",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .expressivePress()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = boardStyleLabel(style, isBengali),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                ),
                color = if (selected) primaryColor else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (selected) {
                CheckCircleIcon(modifier = Modifier.size(15.dp), tint = primaryColor)
            }
        }
        Text(
            text = boardStyleDesc(style, isBengali),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
