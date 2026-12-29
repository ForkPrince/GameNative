package app.gamenative.ui.screen.library.components.cleaner

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object CleanerBarsTokens {
    val background = Color(0xFF0B0A0D)
    val text = Color(0xFFFFFFFF)
    val accent = Color(0xFF9C1FAA)
    val panel = Color(0xFF1B1920)
    val panelBorder = Color(0xFF37333F)
    val rowFocused = Color(0xFF2A2733)
    val count = Color(0xFFB9B5C0)
    val dim = Color(0x73050408)
    val buttonA = Color(0xFF7FBA00)
    val buttonB = Color(0xFFF04E2A)
    val buttonX = Color(0xFF009FE8)
    val buttonY = Color(0xFFFFB300)

    val topScrimHeight = 126.dp
    val topScrimSolidHeight = 75.dp
    val barTop = 20.dp
    val barStart = 28.dp
    val barEnd = 66.dp
    val pillHeight = 44.dp
    val pillRadius = 22.dp
    val pillPadding = 18.dp
    val pillGap = 8.dp
    val pillTextSize = 16.sp
    val iconButtonSize = 44.dp
    val iconSize = 22.dp
    val iconButtonGap = 14.dp
    val badgeSize = 18.dp
    val badgeTextSize = 11.sp

    val panelTopGap = 8.dp
    val panelWidth = 250.dp
    val panelPadding = 8.dp
    val panelRadius = 18.dp
    val rowHeight = 40.dp
    val rowRadius = 10.dp
    val rowPadding = 14.dp
    val rowGap = 2.dp
    val rowTextSize = 15.sp

    val bottomScrimHeight = 134.dp
    val bottomScrimFadeHeight = 36.dp
    val hintsBottom = 24.dp
    val hintsEnd = 66.dp
    val hintGap = 26.dp
    val hintCircleSize = 18.dp
    val hintLabelGap = 7.dp
    val hintTextSize = 14.sp

    fun faceButtonColor(button: CleanerFaceButton): Color = when (button) {
        CleanerFaceButton.A -> buttonA
        CleanerFaceButton.B -> buttonB
        CleanerFaceButton.X -> buttonX
        CleanerFaceButton.Y -> buttonY
    }
}
