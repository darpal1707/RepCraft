package com.repcraft.app.ui.motion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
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
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Material 3 Expressive elastic spring tokens for tactile, responsive physics across the app.
 */
object ElasticMotion {
    /** Playful elastic overshoot for chips, toggles, hearts, and interactive cards. */
    fun <T> bouncy(): SpringSpec<T> = spring(
        dampingRatio = 0.56f,
        stiffness = 380f,
    )

    /** Expressive spatial spring for container morphs, sheets, and screen choreography. */
    fun <T> expressiveSpatial(): SpringSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = 420f,
    )

    /** Plush elastic spring for 3D flips, hero cards, and dramatic reveals. */
    fun <T> plush(): SpringSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = 260f,
    )

    /** Fast non-bouncy spring for color, alpha, and indicator responsiveness. */
    fun <T> snappyEffect(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 900f,
    )
}

/**
 * Elastic touch response modifier: smoothly compresses on touch-down and springs back with
 * tactile overshoot and subtle haptic feedback on click.
 */
fun Modifier.elasticClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    shape: Shape? = null,
    haptic: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hapticFeedback = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = ElasticMotion.bouncy(),
        label = "elasticPressScale",
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .let { if (shape != null) it.clip(shape) else it }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = {
                if (haptic) hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        )
}

/**
 * Material You segmented pill with a physically sliding elastic capsule indicator.
 */
@Composable
fun <T> ElasticSegmentedPill(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    indicatorColor: Color = MaterialTheme.colorScheme.primary,
    selectedTextColor: Color = MaterialTheme.colorScheme.onPrimary,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current

    Surface(
        modifier = modifier.height(height),
        shape = CircleShape,
        color = containerColor,
        tonalElevation = 1.dp,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
        ) {
            val segmentWidth = if (options.isNotEmpty()) maxWidth / options.size else maxWidth
            val indicatorOffset by animateDpAsState(
                targetValue = segmentWidth * selectedIndex,
                animationSpec = ElasticMotion.bouncy(),
                label = "segmentIndicatorOffset",
            )
            val animatedIndicatorColor by animateColorAsState(
                targetValue = indicatorColor,
                animationSpec = ElasticMotion.snappyEffect(),
                label = "segmentIndicatorColor",
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(animatedIndicatorColor),
            )

            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                options.forEachIndexed { idx, option ->
                    val isSelected = idx == selectedIndex
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) selectedTextColor else unselectedTextColor,
                        animationSpec = ElasticMotion.snappyEffect(),
                        label = "segmentLabelColor",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(option)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label(option),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Elastic favorite heart button with celebratory overshoot pop and haptic feedback.
 */
@Composable
fun ElasticFavoriteButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    size: Dp = 40.dp,
) {
    var burst by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(burst) {
        if (burst) {
            delay(170)
            burst = false
        }
    }

    val iconScale by animateFloatAsState(
        targetValue = if (burst) 1.38f else 1f,
        animationSpec = ElasticMotion.bouncy(),
        label = "favoriteBurstScale",
    )
    val tint by animateColorAsState(
        targetValue = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "favoriteTint",
    )
    val bg by animateColorAsState(
        targetValue = if (isFavorite) MaterialTheme.colorScheme.errorContainer else containerColor,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "favoriteBg",
    )

    Surface(
        modifier = modifier
            .size(size)
            .elasticClickable(pressedScale = 0.86f, shape = CircleShape, haptic = false) {
                haptic.performHapticFeedback(
                    if (!isFavorite) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                )
                if (!isFavorite) burst = true
                onToggle()
            },
        shape = CircleShape,
        color = bg,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavorite) "Remove from favorites" else "Save to favorites",
                tint = tint,
                modifier = Modifier
                    .size(size * 0.52f)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    },
            )
        }
    }
}

/**
 * Subtle staggered elastic entrance for cards when a screen or category first appears.
 */
@Composable
fun ElasticEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val delayMs = (index.coerceAtMost(8) * 28L)
        if (delayMs > 0) delay(delayMs)
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = ElasticMotion.expressiveSpatial(),
        label = "elasticEntrance",
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress.coerceIn(0f, 1f)
            val s = 0.94f + 0.06f * progress
            scaleX = s
            scaleY = s
            translationY = (1f - progress) * 28f
        },
    ) {
        content()
    }
}
