package com.fitera.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.roundToInt

private val CardShape = RoundedCornerShape(18.dp)
private val CardMinHeight = 60.dp
private val RadioSize = 22.dp
private val RadioDotRadius = 5.dp
private val SegmentsHeight = 52.dp
private val SegmentsPadding = 4.dp
private val ChipHeight = 44.dp
private val ChipHorizontalPadding = 19.dp
private val HairlineWidth = 1.dp
private val SelectedBorderWidth = 1.5.dp
private val ChoiceTextSize = 14.5.sp

private const val SelectionMillis = 300
private val RadioDotSpring = spring<Float>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
private val ThumbSpring = spring<Float>(dampingRatio = 0.8f, stiffness = 320f)

@Composable
fun ChoiceCard(
    title: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = CardMinHeight,
    leading: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val selection by animateFloatAsState(if (isSelected) 1f else 0f, tween(SelectionMillis), label = "selection")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clip(CardShape)
            .background(lerp(colors.background, colors.surfaceContainer, selection))
            .border(HairlineWidth, lerp(colors.outlineVariant, colors.outline, selection), CardShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 19.dp, vertical = 9.dp),
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                color = colors.onSurfaceVariant,
            )
        }
        RadioMark(isSelected = isSelected, selection = selection)
    }
}

@Composable
private fun RadioMark(isSelected: Boolean, selection: Float) {
    val colors = MaterialTheme.colorScheme
    val dot = animateFloatAsState(if (isSelected) 1f else 0f, RadioDotSpring, label = "dot")
    Box(
        Modifier
            .size(RadioSize)
            .border(
                width = lerp(HairlineWidth, SelectedBorderWidth, selection),
                color = lerp(colors.outline, colors.primary, selection),
                shape = CircleShape,
            )
            .drawBehind { drawCircle(colors.primary, radius = RadioDotRadius.toPx() * dot.value.coerceAtLeast(0f)) },
    )
}

@Composable
fun ChoiceSegments(
    options: List<String>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    dragPosition: () -> Float? = { null },
) {
    val colors = MaterialTheme.colorScheme
    val currentDragPosition by rememberUpdatedState(dragPosition)
    val thumb = remember { Animatable(selectedIndex?.toFloat() ?: 0f) }
    val highlighted by remember(selectedIndex) {
        derivedStateOf { currentDragPosition()?.roundToInt() ?: selectedIndex }
    }
    val thumbAlpha = animateFloatAsState(if (highlighted == null) 0f else 1f, label = "thumb alpha")
    LaunchedEffect(selectedIndex) {
        snapshotFlow { currentDragPosition() }.collectLatest { dragged ->
            if (dragged != null) {
                thumb.snapTo(dragged)
            } else if (selectedIndex != null) {
                thumb.animateTo(selectedIndex.toFloat(), ThumbSpring)
            }
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SegmentsHeight)
            .background(colors.surfaceContainer, CircleShape)
            .padding(SegmentsPadding)
            .drawBehind {
                val width = size.width / options.size
                drawRoundRect(
                    color = colors.secondaryContainer,
                    topLeft = Offset(width * thumb.value, 0f),
                    size = Size(width, size.height),
                    cornerRadius = CornerRadius(size.height / 2f),
                    alpha = thumbAlpha.value,
                )
            }
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            val emphasis by animateFloatAsState(
                targetValue = if (index == highlighted) 1f else 0f,
                animationSpec = tween(SelectionMillis),
                label = "emphasis",
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .selectable(
                        selected = index == selectedIndex,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) },
                    ),
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = ChoiceTextSize),
                    color = lerp(colors.onSurfaceVariant, colors.onSecondaryContainer, emphasis),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ChoiceChip(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val selection by animateFloatAsState(if (isSelected) 1f else 0f, tween(SelectionMillis), label = "selection")
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(ChipHeight)
            .clip(CircleShape)
            .background(colors.background)
            .border(
                width = lerp(HairlineWidth, SelectedBorderWidth, selection),
                color = lerp(colors.outline, colors.primary, selection),
                shape = CircleShape,
            )
            .toggleable(value = isSelected, role = Role.Checkbox, onValueChange = { onClick() })
            .padding(horizontal = ChipHorizontalPadding),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = ChoiceTextSize),
            color = lerp(colors.onSurface, colors.primary, selection),
            maxLines = 1,
        )
    }
}
