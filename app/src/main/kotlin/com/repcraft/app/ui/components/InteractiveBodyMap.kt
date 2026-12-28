package com.repcraft.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsGymnastics
import androidx.compose.material.icons.rounded.SportsMartialArts
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.repcraft.app.model.BodyPart
import com.repcraft.app.ui.motion.ElasticMotion
import com.repcraft.app.ui.motion.ElasticSegmentedPill
import com.repcraft.app.ui.motion.elasticClickable
import com.repcraft.app.ui.theme.bodyPartColors

enum class BodySide(val label: String) {
    FRONT("Front"),
    BACK("Back"),
}

private data class HitZone(
    val part: BodyPart,
    val rect: Rect, // normalized 0..1 coordinates
)

private val FrontZones = listOf(
    HitZone(BodyPart.SHOULDERS, Rect(0.18f, 0.16f, 0.36f, 0.28f)),
    HitZone(BodyPart.SHOULDERS, Rect(0.64f, 0.16f, 0.82f, 0.28f)),
    HitZone(BodyPart.CHEST, Rect(0.35f, 0.19f, 0.65f, 0.33f)),
    HitZone(BodyPart.ARMS, Rect(0.10f, 0.27f, 0.31f, 0.54f)),
    HitZone(BodyPart.ARMS, Rect(0.69f, 0.27f, 0.90f, 0.54f)),
    HitZone(BodyPart.CORE, Rect(0.36f, 0.33f, 0.64f, 0.51f)),
    HitZone(BodyPart.GLUTES, Rect(0.34f, 0.50f, 0.66f, 0.60f)),
    HitZone(BodyPart.LEGS, Rect(0.31f, 0.59f, 0.69f, 0.96f)),
)

private val BackZones = listOf(
    HitZone(BodyPart.SHOULDERS, Rect(0.18f, 0.16f, 0.36f, 0.28f)),
    HitZone(BodyPart.SHOULDERS, Rect(0.64f, 0.16f, 0.82f, 0.28f)),
    HitZone(BodyPart.BACK, Rect(0.34f, 0.18f, 0.66f, 0.49f)),
    HitZone(BodyPart.ARMS, Rect(0.10f, 0.27f, 0.31f, 0.54f)),
    HitZone(BodyPart.ARMS, Rect(0.69f, 0.27f, 0.90f, 0.54f)),
    HitZone(BodyPart.GLUTES, Rect(0.33f, 0.49f, 0.67f, 0.63f)),
    HitZone(BodyPart.LEGS, Rect(0.31f, 0.62f, 0.69f, 0.96f)),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveBodyMapCard(
    countsByBodyPart: Map<BodyPart, Int>,
    onOpenBodyPart: (BodyPart) -> Unit,
    modifier: Modifier = Modifier,
) {
    var side by remember { mutableStateOf(BodySide.FRONT) }
    var selected by remember { mutableStateOf(BodyPart.CHEST) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val flipRotation by animateFloatAsState(
        targetValue = if (side == BodySide.FRONT) 0f else 180f,
        animationSpec = ElasticMotion.plush(),
        label = "bodyMapFlip",
    )
    val showingBack = flipRotation > 90f

    val pulseTransition = rememberInfiniteTransition(label = "zonePulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "zonePulseAlpha",
    )

    val partColors = bodyPartColors(selected)
    val cs = MaterialTheme.colorScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = cs.surfaceContainerLow,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left: Interactive Anatomical Body Canvas with 3D elastic flip
            Box(
                modifier = Modifier
                    .width(142.dp)
                    .height(252.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(cs.surfaceContainer)
                    .graphicsLayer {
                        rotationY = flipRotation
                        cameraDistance = 14f * density.density
                    }
                    .pointerInput(showingBack) {
                        detectTapGestures { offset ->
                            val rawNx = offset.x / size.width
                            val nx = if (showingBack) 1f - rawNx else rawNx
                            val ny = offset.y / size.height
                            val zones = if (showingBack) BackZones else FrontZones
                            val hit = zones.firstOrNull { it.rect.contains(Offset(nx, ny)) }?.part
                            if (hit != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (hit == selected) {
                                    onOpenBodyPart(hit)
                                } else {
                                    selected = hit
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                val baseBody = cs.outlineVariant.copy(alpha = 0.58f)
                val highlight = partColors.accent
                val highlightGlow = partColors.accent.copy(alpha = 0.25f * pulse)
                val outline = cs.onSurfaceVariant.copy(alpha = 0.22f)

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .graphicsLayer {
                            // Mirror drawing back when rotated past 90 deg so left/right stay natural
                            if (showingBack) scaleX = -1f
                        },
                ) {
                    drawAnatomicalSilhouette(
                        isBack = showingBack,
                        selected = selected,
                        baseColor = baseBody,
                        selectedColor = highlight,
                        glowColor = highlightGlow,
                        detailColor = outline,
                    )
                }
            }

            // Right: Controls, selected zone readout & elastic CTA
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "TAP BODY TO TRAIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.primary,
                )

                ElasticSegmentedPill(
                    options = BodySide.entries,
                    selected = side,
                    label = { it.label },
                    onSelect = { newSide ->
                        side = newSide
                        selected = when {
                            newSide == BodySide.BACK && (selected == BodyPart.CHEST || selected == BodyPart.CORE) -> BodyPart.BACK
                            newSide == BodySide.FRONT && selected == BodyPart.BACK -> BodyPart.CHEST
                            else -> selected
                        }
                    },
                    height = 36.dp,
                )

                AnimatedContent(
                    targetState = selected,
                    transitionSpec = {
                        (fadeIn(ElasticMotion.snappyEffect()) + slideInVertically(ElasticMotion.bouncy()) { it / 3 })
                            .togetherWith(fadeOut(ElasticMotion.snappyEffect()) + slideOutVertically { -it / 4 })
                    },
                    label = "selectedBodyPartReadout",
                ) { part ->
                    val colors = bodyPartColors(part)
                    val count = countsByBodyPart[part] ?: 0
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent),
                            )
                            Text(
                                text = part.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = cs.onSurface,
                            )
                        }
                        Text(
                            text = part.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            part.muscles.forEach { muscle ->
                                Surface(
                                    shape = CircleShape,
                                    color = colors.badge,
                                ) {
                                    Text(
                                        text = muscle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onContainer,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = { onOpenBodyPart(part) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accent,
                                contentColor = Color.White,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .elasticClickable(pressedScale = 0.94f, shape = CircleShape) {
                                    onOpenBodyPart(part)
                                },
                        ) {
                            Text(
                                text = "$count Demos",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawAnatomicalSilhouette(
    isBack: Boolean,
    selected: BodyPart,
    baseColor: Color,
    selectedColor: Color,
    glowColor: Color,
    detailColor: Color,
) {
    val w = size.width
    val h = size.height

    fun fillFor(part: BodyPart): Color = if (selected == part) selectedColor else baseColor
    fun drawMuscleCapsule(
        part: BodyPart,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radiusFactor: Float = 0.45f,
    ) {
        val x = left * w
        val y = top * h
        val rw = (right - left) * w
        val rh = (bottom - top) * h
        val r = minOf(rw, rh) * radiusFactor
        if (selected == part) {
            drawRoundRect(
                color = glowColor,
                topLeft = Offset(x - 5f, y - 5f),
                size = Size(rw + 10f, rh + 10f),
                cornerRadius = CornerRadius(r + 5f, r + 5f),
            )
        }
        drawRoundRect(
            color = fillFor(part),
            topLeft = Offset(x, y),
            size = Size(rw, rh),
            cornerRadius = CornerRadius(r, r),
        )
    }

    // Head (neutral)
    drawCircle(
        color = baseColor,
        radius = w * 0.115f,
        center = Offset(w * 0.5f, h * 0.085f),
    )
    // Neck (Shoulders & Neck group)
    drawMuscleCapsule(BodyPart.SHOULDERS, 0.44f, 0.145f, 0.56f, 0.195f, 0.4f)

    // Deltoids (left & right)
    drawMuscleCapsule(BodyPart.SHOULDERS, 0.21f, 0.19f, 0.355f, 0.285f, 0.5f)
    drawMuscleCapsule(BodyPart.SHOULDERS, 0.645f, 0.19f, 0.79f, 0.285f, 0.5f)

    // Upper arms & forearms (Arms)
    drawMuscleCapsule(BodyPart.ARMS, 0.165f, 0.28f, 0.29f, 0.415f, 0.48f)
    drawMuscleCapsule(BodyPart.ARMS, 0.71f, 0.28f, 0.835f, 0.415f, 0.48f)
    drawMuscleCapsule(BodyPart.ARMS, 0.125f, 0.41f, 0.245f, 0.545f, 0.48f)
    drawMuscleCapsule(BodyPart.ARMS, 0.755f, 0.41f, 0.875f, 0.545f, 0.48f)

    if (!isBack) {
        // FRONT VIEW: Chest (left & right pecs)
        drawMuscleCapsule(BodyPart.CHEST, 0.355f, 0.20f, 0.492f, 0.32f, 0.34f)
        drawMuscleCapsule(BodyPart.CHEST, 0.508f, 0.20f, 0.645f, 0.32f, 0.34f)

        // Core & Obliques
        drawMuscleCapsule(BodyPart.CORE, 0.385f, 0.332f, 0.615f, 0.50f, 0.28f)
        // Subtle ab segmentation lines
        drawLine(detailColor, Offset(w * 0.5f, h * 0.345f), Offset(w * 0.5f, h * 0.485f), strokeWidth = 2f)
        drawLine(detailColor, Offset(w * 0.41f, h * 0.39f), Offset(w * 0.59f, h * 0.39f), strokeWidth = 2f)
        drawLine(detailColor, Offset(w * 0.41f, h * 0.44f), Offset(w * 0.59f, h * 0.44f), strokeWidth = 2f)

        // Hips / Adductors / Glute wrap
        drawMuscleCapsule(BodyPart.GLUTES, 0.345f, 0.508f, 0.655f, 0.595f, 0.42f)

        // Quads & Calves
        drawMuscleCapsule(BodyPart.LEGS, 0.335f, 0.598f, 0.482f, 0.775f, 0.42f)
        drawMuscleCapsule(BodyPart.LEGS, 0.518f, 0.598f, 0.665f, 0.775f, 0.42f)
        drawMuscleCapsule(BodyPart.LEGS, 0.355f, 0.785f, 0.468f, 0.945f, 0.45f)
        drawMuscleCapsule(BodyPart.LEGS, 0.532f, 0.785f, 0.645f, 0.945f, 0.45f)
    } else {
        // BACK VIEW: Traps, Upper Back, Lats, Lower Back
        drawMuscleCapsule(BodyPart.BACK, 0.355f, 0.195f, 0.645f, 0.345f, 0.32f)
        drawMuscleCapsule(BodyPart.BACK, 0.385f, 0.352f, 0.615f, 0.495f, 0.32f)
        drawLine(detailColor, Offset(w * 0.5f, h * 0.21f), Offset(w * 0.5f, h * 0.48f), strokeWidth = 2f)

        // Glutes (prominent posterior pair)
        drawMuscleCapsule(BodyPart.GLUTES, 0.335f, 0.502f, 0.492f, 0.625f, 0.46f)
        drawMuscleCapsule(BodyPart.GLUTES, 0.508f, 0.502f, 0.665f, 0.625f, 0.46f)

        // Hamstrings & Calves
        drawMuscleCapsule(BodyPart.LEGS, 0.34f, 0.632f, 0.482f, 0.782f, 0.42f)
        drawMuscleCapsule(BodyPart.LEGS, 0.518f, 0.632f, 0.66f, 0.782f, 0.42f)
        drawMuscleCapsule(BodyPart.LEGS, 0.355f, 0.79f, 0.468f, 0.945f, 0.45f)
        drawMuscleCapsule(BodyPart.LEGS, 0.532f, 0.79f, 0.645f, 0.945f, 0.45f)
    }
}

fun BodyPart.icon(): ImageVector = when (this) {
    BodyPart.CHEST -> Icons.Rounded.Shield
    BodyPart.BACK -> Icons.Rounded.AccessibilityNew
    BodyPart.SHOULDERS -> Icons.Rounded.SportsGymnastics
    BodyPart.ARMS -> Icons.Rounded.FitnessCenter
    BodyPart.CORE -> Icons.Rounded.SelfImprovement
    BodyPart.GLUTES -> Icons.Rounded.SportsMartialArts
    BodyPart.LEGS -> Icons.AutoMirrored.Rounded.DirectionsRun
}
