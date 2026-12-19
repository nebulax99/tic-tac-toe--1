package com.rahat.clovergrid.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
 * Visual customization studio for Clover Grid.
 *
 * Includes:
 * - Live interactive mini-board preview right at the top (tap tiles to toggle pieces)
 * - All 11 approved Sunlit Pastel-Tonal palettes via [SplitSwatchMedallion]
 * - Light-First default with optional Dark Mode toggle
 * - 6 Piece Style cards with live X/O [GamePieceCanvas] previews
 * - 4 Board Style selector chips
 * - Instant English / Bengali language switcher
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

    // Local interactive mini-board state so users can play-test styles instantly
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
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 104.dp),
    ) {
        Text(
            text = if (isBengali) "থিম ও স্টাইল" else "Themes & Style",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (isBengali) {
                "তাৎক্ষণিকভাবে রঙ, পিস, বোর্ড এবং ভাষা পরিবর্তন করুন"
            } else {
                "Instantly customize palette, pieces, board & language"
            },
            style = MaterialTheme.typography.bodySmall.copy(
                lineHeight = if (isBengali) 20.sp else 16.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Live interactive mini-board preview
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)) {
                        Text(
                            text = if (isBengali) "লাইভ প্রিভিউ" else "Live Preview",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${activePalette.displayName(isBengali)} • ${pieceStyleLabel(settings.pieceStyle, isBengali)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        color = primaryColor.copy(alpha = 0.14f),
                        shape = CircleShape,
                    ) {
                        Text(
                            text = if (isBengali) "ট্যাপ করুন" else "Interactive",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = primaryColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.64f)
                        .widthIn(max = 220.dp)
                        .aspectRatio(1f),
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

        Spacer(modifier = Modifier.height(20.dp))

        // Appearance: Light-First default + optional Dark Mode toggle
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isBengali) "ডার্ক মোড" else "Dark Mode",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isBengali) {
                            "সানলিট লাইট থিম ডিফল্ট হিসেবে সেট করা আছে"
                        } else {
                            "Sunlit light-first palette is enabled by default"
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
        }

        Spacer(modifier = Modifier.height(22.dp))

        // All 11 approved palettes with SplitSwatchMedallion
        SectionHeader(
            title = if (isBengali) "রঙের প্যালেট (${ApprovedPalettes.size})" else "Color Palettes (${ApprovedPalettes.size})",
            subtitle = if (isBengali) "অনুমোদিত সানলিট প্যাস্টেল-টোনাল থিম" else "Curated Sunlit Pastel-Tonal themes",
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ApprovedPalettes.forEach { palette ->
                PaletteSwatchCard(
                    palette = palette,
                    selected = palette.id == settings.paletteId,
                    onClick = { onPaletteChange(palette.id) },
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 6 Piece Style cards with live GamePieceCanvas previews
        SectionHeader(
            title = if (isBengali) "পিস স্টাইল (${PieceStyle.entries.size})" else "Piece Styles (${PieceStyle.entries.size})",
            subtitle = if (isBengali) "X এবং O চিহ্নের নকশা নির্বাচন করুন" else "Choose the look of your X & O marks",
        )
        Spacer(modifier = Modifier.height(10.dp))

        val pieceRows = PieceStyle.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            pieceRows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { style ->
                        PieceStylePreviewCard(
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

        Spacer(modifier = Modifier.height(22.dp))

        // 4 Board Style selector chips
        SectionHeader(
            title = if (isBengali) "বোর্ড স্টাইল" else "Board Style",
            subtitle = if (isBengali) "গ্রিড সারফেস এবং বর্ডারের ধরন" else "Surface feel and optical grid depth",
        )
        Spacer(modifier = Modifier.height(10.dp))

        val boardRows = BoardStyle.entries.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            boardRows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { style ->
                        BoardStyleChipCard(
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

        Spacer(modifier = Modifier.height(22.dp))

        // Instant Language Toggle (English / বাংলা)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LanguageIcon(
                modifier = Modifier.size(20.dp),
                tint = primaryColor,
            )
            SectionHeader(
                title = if (isBengali) "ভাষা (Language)" else "Language (ভাষা)",
            )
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
private fun PaletteSwatchCard(
    palette: ExpressivePalette,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val isDark = LocalCloverDarkTheme.current
    val resolvedPrimary = palette.colorScheme(isDark).primary
    val borderColor by animateColorAsState(
        targetValue = if (selected) resolvedPrimary else Color.Transparent,
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "paletteBorder_${palette.id}",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            resolvedPrimary.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "paletteBg_${palette.id}",
    )

    Column(
        modifier = Modifier
            .width(96.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(22.dp))
            .expressivePress()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            SplitSwatchMedallion(
                primaryColor = palette.resolvedPlayerXColor(isDark),
                secondaryColor = palette.resolvedPlayerOColor(isDark),
                modifier = Modifier.size(50.dp),
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center,
                ) {
                    CheckCircleIcon(
                        modifier = Modifier.size(16.dp),
                        tint = resolvedPrimary,
                    )
                }
            }
        }
        Text(
            text = palette.name,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PieceStylePreviewCard(
    style: PieceStyle,
    selected: Boolean,
    xColor: Color,
    oColor: Color,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            palette.primary.copy(alpha = 0.13f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = MotionTokens.fastEffectsSpec(),
        label = "pieceBg_${style.name}",
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(
                BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) palette.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                ),
                RoundedCornerShape(20.dp),
            )
            .expressivePress()
            .clickable(onClick = onClick)
            .padding(14.dp),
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
                modifier = Modifier.size(38.dp),
            )
            GamePieceCanvas(
                player = Player.O,
                style = style,
                color = oColor,
                secondaryColor = xColor,
                progress = 1f,
                modifier = Modifier.size(38.dp),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (selected) {
                CheckCircleIcon(
                    modifier = Modifier.size(14.dp),
                    tint = palette.primary,
                )
            }
            Text(
                text = pieceStyleLabel(style, isBengali),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BoardStyleChipCard(
    style: BoardStyle,
    selected: Boolean,
    isBengali: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalExpressivePalette.current
    Surface(
        color = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = RoundedCornerShape(18.dp),
        border = if (selected) {
            BorderStroke(1.8.dp, palette.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        },
        modifier = modifier
            .expressivePress()
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = boardStyleLabel(style, isBengali),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selected) {
                    CheckCircleIcon(
                        modifier = Modifier.size(16.dp),
                        tint = palette.primary,
                    )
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
    BoardStyle.SOFT_TONAL -> if (isBengali) "নরম ছায়াময় সারফেস" else "Soft elevated surfaces"
    BoardStyle.CRISP_HAIRLINE -> if (isBengali) "পরিষ্কার পাতলা লাইন" else "Sharp hairline borders"
    BoardStyle.PAPER_GRID -> if (isBengali) "উষ্ণ কাগজের অনুভূতি" else "Warm matte paper feel"
    BoardStyle.GLASSY_MIST -> if (isBengali) "স্বচ্ছ রঙিন স্তর" else "Translucent frosted tint"
}
