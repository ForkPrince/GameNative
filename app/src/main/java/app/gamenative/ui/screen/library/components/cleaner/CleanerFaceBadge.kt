package app.gamenative.ui.screen.library.components.cleaner

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.gamenative.PrefManager

@Composable
fun CleanerFaceBadge(
    button: CleanerFaceButton,
    modifier: Modifier = Modifier,
) {
    val shown = cleanerSwappedFaceButton(button, PrefManager.swapFaceButtons)
    Box(
        modifier = modifier
            .size(CleanerBarsTokens.badgeSize)
            .background(CleanerBarsTokens.faceButtonColor(shown), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = shown.name,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = CleanerBarsTokens.badgeTextSize,
                lineHeight = CleanerBarsTokens.badgeTextSize,
                letterSpacing = 0.sp,
            ),
            fontWeight = FontWeight.Bold,
            color = CleanerBarsTokens.background,
            maxLines = 1,
        )
    }
}
