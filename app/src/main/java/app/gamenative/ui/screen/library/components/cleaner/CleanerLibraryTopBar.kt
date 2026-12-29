package app.gamenative.ui.screen.library.components.cleaner

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.gamenative.PrefManager
import app.gamenative.R
import app.gamenative.ui.component.focusOnNavigationKey
import app.gamenative.ui.component.focusRing
import app.gamenative.ui.enums.LibraryTab
import app.gamenative.ui.screen.library.components.trapFocusWhile
import app.gamenative.ui.screen.support.SupportReplyWatcher
import kotlin.math.roundToInt

@Composable
fun CleanerLibraryTopBar(
    currentTab: LibraryTab,
    tabCounts: Map<LibraryTab, Int>,
    dropdownOpen: Boolean,
    pillFocusRequester: FocusRequester,
    onPillClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMenuClick: () -> Unit,
    onNavigateDownToGrid: () -> Unit,
    onPreviousTab: () -> Unit,
    onNextTab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val startPadding = cleanerStartPadding()
    val endPadding = cleanerEndPadding(CleanerBarsTokens.barEnd.value.roundToInt())
    val topPadding = cleanerTopPadding()
    val count = cleanerSourceCount(currentTab, tabCounts)
    val today = System.currentTimeMillis() / (24L * 60 * 60 * 1000)
    var recommendedSeenDay by remember(currentTab) { mutableLongStateOf(PrefManager.recommendedTabSeenDay) }
    LaunchedEffect(currentTab) {
        recommendedSeenDay = PrefManager.recommendedTabSeenDay
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(CleanerBarsTokens.topScrimHeight)
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to CleanerBarsTokens.background,
                            CleanerBarsTokens.topScrimSolidHeight / CleanerBarsTokens.topScrimHeight to
                                CleanerBarsTokens.background,
                            1f to Color.Transparent,
                        ),
                    ),
                ),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = startPadding, top = topPadding, end = endPadding)
                .focusGroup()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN && !dropdownOpen) {
                        when (keyEvent.nativeKeyEvent.keyCode) {
                            KeyEvent.KEYCODE_DPAD_DOWN -> {
                                onNavigateDownToGrid()
                                true
                            }
                            KeyEvent.KEYCODE_BUTTON_L1 -> {
                                onPreviousTab()
                                true
                            }
                            KeyEvent.KEYCODE_BUTTON_R1 -> {
                                onNextTab()
                                true
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val pillInteractionSource = remember { MutableInteractionSource() }
            val pillShape = RoundedCornerShape(CleanerBarsTokens.pillRadius)
            Box(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .heightIn(min = CleanerBarsTokens.pillHeight)
                        .clip(pillShape)
                        .background(CleanerBarsTokens.accent)
                        .focusRing(pillInteractionSource, pillShape, width = 2.dp)
                        .focusRequester(pillFocusRequester)
                        .selectable(
                            selected = dropdownOpen,
                            interactionSource = pillInteractionSource,
                            indication = null,
                            onClick = onPillClick,
                        )
                        .padding(horizontal = CleanerBarsTokens.pillPadding),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(CleanerBarsTokens.pillGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (currentTab == LibraryTab.FAVORITES) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = CleanerBarsTokens.text,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Text(
                            text = stringResource(cleanerTabLabelRes(currentTab)),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = CleanerBarsTokens.pillTextSize,
                                lineHeight = 20.sp,
                                letterSpacing = 0.sp,
                            ),
                            fontWeight = FontWeight.Bold,
                            color = CleanerBarsTokens.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (currentTab == LibraryTab.RECOMMENDED && recommendedSeenDay != today) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(CleanerBarsTokens.text, CircleShape),
                            )
                        }
                        if (count != null) {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = CleanerBarsTokens.pillTextSize,
                                    lineHeight = 20.sp,
                                    letterSpacing = 0.sp,
                                ),
                                fontWeight = FontWeight.Medium,
                                color = CleanerBarsTokens.text,
                                maxLines = 1,
                            )
                        }
                        Icon(
                            imageVector = if (dropdownOpen) {
                                Icons.Default.KeyboardArrowUp
                            } else {
                                Icons.Default.KeyboardArrowDown
                            },
                            contentDescription = null,
                            tint = CleanerBarsTokens.text,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            CleanerTopIconButton(
                icon = Icons.Default.Search,
                contentDescription = stringResource(R.string.search),
                badgeButton = CleanerFaceButton.Y,
                showSupportDot = false,
                onClick = onSearchClick,
            )
            Spacer(modifier = Modifier.width(CleanerBarsTokens.iconButtonGap))
            CleanerTopIconButton(
                icon = Icons.Default.Menu,
                contentDescription = stringResource(R.string.menu),
                badgeButton = CleanerFaceButton.B,
                showSupportDot = SupportReplyWatcher.unread.value.isNotEmpty(),
                onClick = onMenuClick,
            )
        }
    }
}

@Composable
fun CleanerSourceDropdownOverlay(
    currentTab: LibraryTab,
    tabs: List<LibraryTab>,
    tabCounts: Map<LibraryTab, Int>,
    dropdownOpen: Boolean,
    pillFocusRequester: FocusRequester,
    suppressPillRefocus: Boolean,
    onSuppressPillRefocusChange: (Boolean) -> Unit,
    onDropdownOpenChange: (Boolean) -> Unit,
    onTabSelected: (LibraryTab) -> Unit,
    onFiltersClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedRowFocusRequester = remember { FocusRequester() }
    val inputModeManager = LocalInputModeManager.current
    var wasOpen by remember { mutableStateOf(false) }

    LaunchedEffect(dropdownOpen) {
        if (dropdownOpen) {
            wasOpen = true
            if (inputModeManager.inputMode == InputMode.Keyboard) {
                try {
                    selectedRowFocusRequester.requestFocus()
                } catch (_: IllegalStateException) {
                }
            }
        } else if (wasOpen) {
            wasOpen = false
            if (!suppressPillRefocus && inputModeManager.inputMode == InputMode.Keyboard) {
                try {
                    pillFocusRequester.requestFocus()
                } catch (_: IllegalStateException) {
                }
            }
            onSuppressPillRefocusChange(false)
        }
    }

    BackHandler(enabled = dropdownOpen) {
        onDropdownOpenChange(false)
    }

    if (!dropdownOpen) {
        Box(modifier = modifier)
        return
    }

    val focusTab = if (currentTab in tabs) currentTab else tabs.firstOrNull()
    val today = System.currentTimeMillis() / (24L * 60 * 60 * 1000)

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CleanerBarsTokens.dim)
                .focusProperties { canFocus = false }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { onDropdownOpenChange(false) },
                ),
        )
        val startPadding = cleanerStartPadding()
        val panelWidth = minOf(
            CleanerBarsTokens.panelWidth,
            (maxWidth - startPadding - 12.dp).coerceAtLeast(160.dp),
        )
        val panelTop = cleanerTopPadding() + CleanerBarsTokens.pillHeight + CleanerBarsTokens.panelTopGap
        val panelShape = RoundedCornerShape(CleanerBarsTokens.panelRadius)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = startPadding, top = panelTop)
                .width(panelWidth)
                .heightIn(max = (maxHeight - panelTop - 16.dp).coerceAtLeast(120.dp))
                .clip(panelShape)
                .background(CleanerBarsTokens.panel)
                .border(1.dp, CleanerBarsTokens.panelBorder, panelShape)
                .trapFocusWhile { dropdownOpen }
                .focusOnNavigationKey(selectedRowFocusRequester, enabled = dropdownOpen),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(CleanerBarsTokens.panelPadding),
                verticalArrangement = Arrangement.spacedBy(CleanerBarsTokens.rowGap),
            ) {
                cleanerDropdownEntries(tabs, tabCounts).forEach { entry ->
                    when (entry) {
                        is CleanerDropdownEntry.Source -> CleanerDropdownRow(
                            label = stringResource(cleanerTabLabelRes(entry.tab)),
                            count = entry.count,
                            selected = entry.tab == currentTab,
                            showStar = entry.tab == LibraryTab.FAVORITES,
                            showDot = entry.tab == LibraryTab.RECOMMENDED &&
                                PrefManager.recommendedTabSeenDay != today,
                            focusRequester = if (entry.tab == focusTab) selectedRowFocusRequester else null,
                            onClick = {
                                onTabSelected(entry.tab)
                                onDropdownOpenChange(false)
                            },
                        )
                        CleanerDropdownEntry.Divider -> HorizontalDivider(
                            color = CleanerBarsTokens.panelBorder,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                        CleanerDropdownEntry.Filters -> CleanerDropdownRow(
                            label = stringResource(R.string.cleaner_bars_filters_and_sort),
                            count = null,
                            selected = false,
                            showStar = false,
                            showDot = false,
                            focusRequester = null,
                            onClick = {
                                onSuppressPillRefocusChange(true)
                                onDropdownOpenChange(false)
                                onFiltersClick()
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CleanerDropdownRow(
    label: String,
    count: Int?,
    selected: Boolean,
    showStar: Boolean,
    showDot: Boolean,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(CleanerBarsTokens.rowRadius)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = CleanerBarsTokens.rowHeight)
            .clip(shape)
            .background(
                when {
                    selected -> CleanerBarsTokens.accent
                    isFocused -> CleanerBarsTokens.rowFocused
                    else -> Color.Transparent
                },
            )
            .focusRing(interactionSource, shape, width = 2.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .selectable(
                selected = selected,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = CleanerBarsTokens.rowPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CleanerBarsTokens.pillGap),
        ) {
            if (showStar) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = CleanerBarsTokens.text,
                    modifier = Modifier.size(15.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = CleanerBarsTokens.rowTextSize,
                    lineHeight = 19.sp,
                    letterSpacing = 0.sp,
                ),
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = CleanerBarsTokens.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(CleanerBarsTokens.accent, CircleShape),
                )
            }
            if (count != null) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = CleanerBarsTokens.rowTextSize,
                        lineHeight = 19.sp,
                        letterSpacing = 0.sp,
                    ),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) CleanerBarsTokens.text else CleanerBarsTokens.count,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CleanerTopIconButton(
    icon: ImageVector,
    contentDescription: String,
    badgeButton: CleanerFaceButton,
    showSupportDot: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.15f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cleanerIconButtonScale",
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(CleanerBarsTokens.iconButtonSize)
            .focusRing(interactionSource, CircleShape, width = 2.dp)
            .selectable(
                selected = false,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = CleanerBarsTokens.text,
            modifier = Modifier.size(CleanerBarsTokens.iconSize),
        )
        CleanerFaceBadge(
            button = badgeButton,
            modifier = Modifier.align(Alignment.BottomEnd),
        )
        if (showSupportDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .background(CleanerBarsTokens.accent, CircleShape),
            )
        }
    }
}

private fun cleanerTabLabelRes(tab: LibraryTab): Int =
    if (tab == LibraryTab.ALL) R.string.tab_all_games else tab.labelResId

@Composable
private fun cleanerSafeInsets(): Triple<Dp, Dp, Dp> {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val sideInsets = WindowInsets.statusBars
        .union(WindowInsets.navigationBars)
    val topInsets = sideInsets
        .union(WindowInsets.displayCutout)
    return with(density) {
        Triple(
            sideInsets.getLeft(density, layoutDirection).toDp(),
            sideInsets.getRight(density, layoutDirection).toDp(),
            topInsets.getTop(density).toDp(),
        )
    }
}

@Composable
fun cleanerStartPadding(): Dp {
    val (startInset, _, _) = cleanerSafeInsets()
    return cleanerFramePadding(
        CleanerBarsTokens.barStart.value.roundToInt(),
        startInset.value.roundToInt(),
        12,
    ).dp
}

@Composable
fun cleanerEndPadding(frameEdgeDp: Int): Dp {
    val (_, endInset, _) = cleanerSafeInsets()
    return cleanerFramePadding(frameEdgeDp, endInset.value.roundToInt(), 12).dp
}

@Composable
private fun cleanerTopPadding(): Dp {
    val (_, _, topInset) = cleanerSafeInsets()
    return cleanerFramePadding(
        CleanerBarsTokens.barTop.value.roundToInt(),
        topInset.value.roundToInt(),
        8,
    ).dp
}
