package app.gamenative.ui.screen.library.components.cleaner

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gamenative.R
import app.gamenative.ui.component.focusRing
import app.gamenative.ui.util.shouldShowGamepadUI
import kotlin.math.roundToInt

@Composable
fun CleanerLibraryBottomBar(
    @StringRes favoriteLabelRes: Int,
    onOptionsClick: () -> Unit,
    onSystemClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!shouldShowGamepadUI()) return

    val density = LocalDensity.current
    val bottomInset = with(density) { WindowInsets.navigationBars.getBottom(density).toDp() }
    val bottomPadding = maxOf(
        CleanerBarsTokens.hintsBottom,
        bottomInset + 12.dp,
    )

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(CleanerBarsTokens.bottomScrimHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            CleanerBarsTokens.bottomScrimFadeHeight / CleanerBarsTokens.bottomScrimHeight to
                                CleanerBarsTokens.background,
                            1f to CleanerBarsTokens.background,
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = cleanerEndPadding(CleanerBarsTokens.hintsEnd.value.roundToInt()),
                    bottom = bottomPadding,
                ),
            horizontalArrangement = Arrangement.spacedBy(CleanerBarsTokens.hintGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CleanerHint(
                label = stringResource(R.string.action_select),
                onClick = null,
            ) {
                CleanerFaceBadge(button = CleanerFaceButton.A)
            }
            CleanerHint(
                label = stringResource(R.string.options),
                onClick = onOptionsClick,
            ) {
                CleanerWindowsIcon()
            }
            CleanerHint(
                label = stringResource(R.string.action_system),
                onClick = onSystemClick,
            ) {
                CleanerSystemIcon()
            }
            CleanerHint(
                label = stringResource(favoriteLabelRes),
                onClick = onFavoriteClick,
            ) {
                CleanerFaceBadge(button = CleanerFaceButton.X)
            }
        }
    }
}

@Composable
private fun CleanerHint(
    label: String,
    onClick: (() -> Unit)?,
    icon: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .focusRing(interactionSource, shape, width = 2.dp)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                } else {
                    Modifier
                },
            ),
        horizontalArrangement = Arrangement.spacedBy(CleanerBarsTokens.hintLabelGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = CleanerBarsTokens.hintTextSize,
                lineHeight = 18.sp,
                letterSpacing = 0.sp,
            ),
            fontWeight = FontWeight.Medium,
            color = CleanerBarsTokens.text,
            maxLines = 1,
        )
    }
}

@Composable
private fun CleanerWindowsIcon() {
    Canvas(modifier = Modifier.size(CleanerBarsTokens.hintCircleSize)) {
        val stroke = 1.5.dp.toPx()
        drawCircle(
            color = CleanerBarsTokens.text,
            radius = (size.minDimension - stroke) / 2f,
            style = Stroke(width = stroke),
        )
        val cell = 3.5.dp.toPx()
        val gap = 1.dp.toPx()
        val total = cell * 2f + gap
        val left = (size.width - total) / 2f
        val top = (size.height - total) / 2f
        listOf(
            Offset(left, top),
            Offset(left + cell + gap, top),
            Offset(left, top + cell + gap),
            Offset(left + cell + gap, top + cell + gap),
        ).forEach { offset ->
            drawRect(
                color = CleanerBarsTokens.text,
                topLeft = offset,
                size = Size(cell, cell),
            )
        }
    }
}

@Composable
private fun CleanerSystemIcon() {
    Canvas(modifier = Modifier.size(CleanerBarsTokens.hintCircleSize)) {
        val stroke = 1.5.dp.toPx()
        drawCircle(
            color = CleanerBarsTokens.text,
            radius = (size.minDimension - stroke) / 2f,
            style = Stroke(width = stroke),
        )
        val lineWidth = 8.dp.toPx()
        val left = (size.width - lineWidth) / 2f
        listOf(-3.dp, 0.dp, 3.dp).forEach { offset ->
            val y = size.height / 2f + offset.toPx()
            drawLine(
                color = CleanerBarsTokens.text,
                start = Offset(left, y),
                end = Offset(left + lineWidth, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
