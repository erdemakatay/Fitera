package com.fitera.app.ui.main

import androidx.annotation.StringRes
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitera.app.R
import com.fitera.app.ui.components.AppleIcon
import com.fitera.app.ui.components.DumbbellIcon
import com.fitera.app.ui.components.FittedText
import com.fitera.app.ui.components.HomeIcon
import com.fitera.app.ui.components.PersonIcon
import com.fitera.app.ui.components.SparkIcon
import com.fitera.app.ui.components.screenEntrance
import kotlinx.coroutines.launch

private val BarShape = RoundedCornerShape(28.dp)
private val BarHeight = 72.dp
private val BarSidePadding = 13.dp
private val BarMinBottomMargin = 14.5.dp
private val BarFadeHeight = 34.dp
private const val BarFadeEnd = 0.62f
private val BarEntrance =
    slideInVertically(tween(620, delayMillis = 190, easing = CubicBezierEasing(0.22f, 0.9f, 0.2f, 1f))) { it }

private val TabShape = RoundedCornerShape(20.dp)
private val TabIconSize = 22.dp
private val TabIconLabelGap = 5.dp
private val TabLabelSidePadding = 4.dp
private const val TabMaxFontScale = 1.1f

private val CoachButtonSize = 46.dp
private val CoachButtonShape = RoundedCornerShape(13.5.dp)
private val CoachRingWidth = 6.dp
private val CoachRingShape = RoundedCornerShape(19.5.dp)
private val CoachLift = (-14).dp
private val CoachIconSize = 26.dp

private val MessageShape = RoundedCornerShape(22.dp)
private val MessageBarGap = 28.dp

enum class MainTab(@get:StringRes val label: Int) {
    HOME(R.string.main_tab_home),
    WORKOUT(R.string.main_tab_workout),
    COACH(R.string.main_tab_coach),
    NUTRITION(R.string.main_tab_nutrition),
    PROFILE(R.string.main_tab_profile),
}

@Composable
fun mainBarSpace(): Dp = BarHeight + barBottomMargin()

@Composable
fun MainScaffold(
    selectedTab: MainTab,
    modifier: Modifier = Modifier,
    content: @Composable (onComingSoon: (name: Int) -> Unit) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val showComingSoon = { name: Int ->
        snackbarHostState.currentSnackbarData?.dismiss()
        scope.launch {
            snackbarHostState.showSnackbar(resources.getString(R.string.main_coming_soon, resources.getString(name)))
        }
        Unit
    }

    Box(
        modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
    ) {
        content(showComingSoon)
        MainBar(
            selectedTab = selectedTab,
            onTabClick = { tab -> if (tab != selectedTab) showComingSoon(tab.label) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .screenEntrance(BarEntrance),
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = mainBarSpace() + MessageBarGap),
        ) { data ->
            Text(
                text = data.visuals.message,
                style = MaterialTheme.typography.titleSmall,
                color = colors.inverseOnSurface,
                modifier = Modifier
                    .background(colors.inverseSurface, MessageShape)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun barBottomMargin(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().coerceAtLeast(BarMinBottomMargin)

@Composable
private fun MainBar(selectedTab: MainTab, onTabClick: (MainTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    Box(
        modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(0f to colors.background.copy(alpha = 0f), BarFadeEnd to colors.background))
            .padding(
                start = BarSidePadding,
                top = BarFadeHeight,
                end = BarSidePadding,
                bottom = barBottomMargin(),
            )
            .height(BarHeight),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(colors.surfaceContainerLow, BarShape)
                .border(1.dp, colors.surfaceContainerHighest, BarShape),
        )
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(TabMaxFontScale)),
        ) {
            Row(Modifier.selectableGroup()) {
                MainTab.entries.forEach { tab ->
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        if (tab == MainTab.COACH) {
                            CoachButton(onClick = { onTabClick(tab) })
                        } else {
                            TabItem(tab, isSelected = tab == selectedTab, onClick = { onTabClick(tab) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabItem(tab: MainTab, isSelected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val color = if (isSelected) colors.onSurface else colors.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TabIconLabelGap, Alignment.CenterVertically),
        modifier = Modifier
            .fillMaxSize()
            .clip(TabShape)
            .selectable(selected = isSelected, role = Role.Tab, onClick = onClick),
    ) {
        TabIcon(tab, color)
        FittedText(
            text = AnnotatedString(stringResource(tab.label)),
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                letterSpacing = 0.sp,
            ),
            modifier = Modifier.padding(horizontal = TabLabelSidePadding),
        )
    }
}

@Composable
private fun TabIcon(tab: MainTab, color: Color) = when (tab) {
    MainTab.HOME -> HomeIcon(color, size = TabIconSize)
    MainTab.WORKOUT -> DumbbellIcon(color, size = TabIconSize)
    MainTab.COACH -> SparkIcon(color, size = TabIconSize)
    MainTab.NUTRITION -> AppleIcon(color, size = TabIconSize)
    MainTab.PROFILE -> PersonIcon(color, size = TabIconSize)
}

@Composable
private fun CoachButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val description = stringResource(MainTab.COACH.label)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .offset(y = CoachLift)
            .requiredSize(CoachButtonSize + CoachRingWidth * 2)
            .rotate(45f)
            .background(colors.background, CoachRingShape)
            .padding(CoachRingWidth)
            .clip(CoachButtonShape)
            .background(colors.primary)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        SparkIcon(color = colors.onPrimary, modifier = Modifier.rotate(-45f), size = CoachIconSize)
    }
}
