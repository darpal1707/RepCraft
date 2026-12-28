package com.repcraft.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.talktofit.exerciseplayer.Exercise
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExercisePlayer
import app.talktofit.exerciseplayer.ExerciseSex
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.StageBackdropMode
import com.repcraft.app.model.ThemeMode
import com.repcraft.app.ui.motion.ElasticFavoriteButton
import com.repcraft.app.ui.motion.ElasticMotion
import com.repcraft.app.ui.motion.ElasticSegmentedPill
import com.repcraft.app.ui.motion.elasticClickable
import com.repcraft.app.ui.theme.bodyPartColors
import com.repcraft.app.ui.theme.edgeColor
import com.repcraft.app.ui.theme.isLightStage
import com.repcraft.app.ui.theme.muscleHighlightColor
import com.repcraft.app.ui.theme.resolveBackdrop
import kotlinx.coroutines.delay
import java.util.Locale

private val SpeedSteps = listOf(0.25f, 0.5f, 0.75f, 1f, 1.5f)
private val GoodFormGreen = Color(0xFF0A9F5B)
private val MistakeRed = Color(0xFFE53935)

@Composable
fun ExerciseDemoScreen(
    item: ExerciseItem,
    playlistSize: Int,
    playlistIndex: Int,
    library: ExerciseLibrary,
    sex: ExerciseSex,
    backdropMode: StageBackdropMode,
    themeMode: ThemeMode,
    isFavorite: Boolean,
    onChangeSex: (ExerciseSex) -> Unit,
    onChangeBackdrop: (StageBackdropMode) -> Unit,
    onToggleFavorite: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    initialFrame: Int = 0,
    initialSpeed: Float = 1f,
    initialMistake: Exercise.Mistake? = null,
    initialShowWrong: Boolean = true,
    initialCameraMoved: Boolean = false,
    initialShowGestureHint: Boolean = true,
    stageOverride: (@Composable (Modifier) -> Unit)? = null,
) {
    val cs = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val haptic = LocalHapticFeedback.current
    val exercise = item.exercise

    var playing by remember { mutableStateOf(true) }
    var speed by remember { mutableFloatStateOf(initialSpeed) }
    var frame by remember(exercise.id) { mutableIntStateOf(initialFrame) }
    var seekFrame by remember(exercise.id) { mutableStateOf<Int?>(null) }
    var selectedMuscle by remember(exercise.id) { mutableIntStateOf(0) }
    var activeMistake by remember(exercise.id) { mutableStateOf(initialMistake) }
    var showWrongForm by remember(exercise.id) { mutableStateOf(initialShowWrong) }
    var ready by remember(exercise.id, sex) { mutableStateOf(stageOverride != null) }
    var error by remember(exercise.id, sex) { mutableStateOf<String?>(null) }
    var cameraMoved by remember(exercise.id) { mutableStateOf(initialCameraMoved) }
    var resetSignal by remember(exercise.id) { mutableIntStateOf(0) }
    var showGestureHint by remember { mutableStateOf(initialShowGestureHint) }
    var backdropToast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        delay(3800)
        showGestureHint = false
    }
    LaunchedEffect(backdropToast) {
        if (backdropToast != null) {
            delay(1500)
            backdropToast = null
        }
    }

    val stageBackdrop = remember(backdropMode, cs, isDarkTheme) {
        backdropMode.resolveBackdrop(cs, isDarkTheme)
    }
    val stageEdge = remember(backdropMode, cs, isDarkTheme) {
        backdropMode.edgeColor(cs, isDarkTheme)
    }
    val lightStage = backdropMode.isLightStage(isDarkTheme)
    val overlaySurface = if (lightStage) {
        Color.White.copy(alpha = 0.84f)
    } else {
        Color(0xFF141B26).copy(alpha = 0.82f)
    }
    val overlayContent = if (lightStage) Color(0xFF131A22) else Color(0xFFF1F5F9)
    val muscleAccent = cs.muscleHighlightColor()
    val partColors = bodyPartColors(item.primaryBodyPart)

    fun selectMistake(mistake: Exercise.Mistake) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (activeMistake?.id == mistake.id) {
            if (showWrongForm) {
                showWrongForm = false
            } else {
                activeMistake = null
            }
        } else {
            activeMistake = mistake
            showWrongForm = true
            selectedMuscle = 0
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.surfaceContainerLow),
    ) {
        // Upper 3D Interactive Stage
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(stageEdge),
        ) {
            if (stageOverride != null) {
                stageOverride(Modifier.fillMaxSize())
            } else {
                ExercisePlayer(
                    exercise = exercise,
                    library = library,
                    modifier = Modifier.fillMaxSize(),
                    sex = sex,
                    playing = playing,
                    speed = speed,
                    frame = seekFrame,
                    mistake = activeMistake,
                    wrong = showWrongForm,
                    muscle = selectedMuscle,
                    backdrop = stageBackdrop,
                    accent = muscleAccent,
                    resetCameraSignal = resetSignal,
                    onReady = { ready = true },
                    onCameraMoved = {
                        cameraMoved = true
                        showGestureHint = false
                    },
                    onMuscle = { hit ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedMuscle = hit
                        if (hit != 0) activeMistake = null
                    },
                    onFrame = { frame = it },
                    onError = { error = it.message ?: it.toString() },
                )
            }

            // Smooth Loading Veil until first 3D frame renders
            androidx.compose.animation.AnimatedVisibility(
                visible = !ready && error == null,
                enter = fadeIn(ElasticMotion.snappyEffect()),
                exit = fadeOut(ElasticMotion.snappyEffect()),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Surface(
                    shape = CircleShape,
                    color = overlaySurface,
                    tonalElevation = 4.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.4.dp,
                            color = cs.primary,
                        )
                        Text(
                            text = "Loading 3D rig…",
                            style = MaterialTheme.typography.labelLarge,
                            color = overlayContent,
                        )
                    }
                }
            }

            // Bottom subtle fade into control deck
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, cs.surfaceContainerLow),
                        ),
                    ),
            )

            // Top Floating HUD
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .size(42.dp)
                            .elasticClickable(pressedScale = 0.88f, shape = CircleShape, onClick = onBack),
                        shape = CircleShape,
                        color = overlaySurface,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = overlayContent,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        color = overlaySurface,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = exercise.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = overlayContent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${item.primaryBodyPart.shortTitle} · ${item.equipment.label}" +
                                    if (playlistSize > 1) " · ${playlistIndex + 1}/$playlistSize" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = overlayContent.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    // Quick studio backdrop cycler
                    Surface(
                        modifier = Modifier
                            .size(42.dp)
                            .elasticClickable(pressedScale = 0.88f, shape = CircleShape) {
                                val modes = StageBackdropMode.entries
                                val next = modes[(modes.indexOf(backdropMode) + 1) % modes.size]
                                onChangeBackdrop(next)
                                backdropToast = next.label
                            },
                        shape = CircleShape,
                        color = overlaySurface,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = "Switch 3D studio backdrop",
                                tint = overlayContent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    ElasticFavoriteButton(
                        isFavorite = isFavorite,
                        onToggle = onToggleFavorite,
                        containerColor = overlaySurface,
                        size = 42.dp,
                    )
                }

                // Second HUD row: Male/Female elastic toggle + Camera Reset pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ElasticSegmentedPill(
                        options = ExerciseSex.entries,
                        selected = sex,
                        label = { if (it == ExerciseSex.MALE) "Male" else "Female" },
                        onSelect = onChangeSex,
                        modifier = Modifier.width(156.dp),
                        height = 36.dp,
                        containerColor = overlaySurface,
                        indicatorColor = cs.primary,
                        selectedTextColor = cs.onPrimary,
                        unselectedTextColor = overlayContent.copy(alpha = 0.78f),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        AnimatedVisibility(
                            visible = backdropToast != null,
                            enter = scaleIn(ElasticMotion.bouncy()) + fadeIn(),
                            exit = scaleOut(ElasticMotion.snappyEffect()) + fadeOut(),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = cs.primaryContainer,
                            ) {
                                Text(
                                    text = backdropToast.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = cs.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = cameraMoved,
                            enter = scaleIn(ElasticMotion.bouncy()) + fadeIn(),
                            exit = scaleOut(ElasticMotion.snappyEffect()) + fadeOut(),
                        ) {
                            Surface(
                                modifier = Modifier.elasticClickable(pressedScale = 0.90f, shape = CircleShape) {
                                    resetSignal++
                                    cameraMoved = false
                                },
                                shape = CircleShape,
                                color = overlaySurface,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Reset 3D angle",
                                        tint = overlayContent,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Reset",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = overlayContent,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Gesture discovery hint pill (auto-hides)
            androidx.compose.animation.AnimatedVisibility(
                visible = showGestureHint && activeMistake == null && ready,
                enter = fadeIn() + slideInVertically(ElasticMotion.bouncy()) { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 22.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = overlaySurface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Drag to spin · Pinch to zoom · Tap muscle",
                            style = MaterialTheme.typography.labelSmall,
                            color = overlayContent.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Floating Form Coach Comparison Banner when inspecting a mistake
            androidx.compose.animation.AnimatedVisibility(
                visible = activeMistake != null,
                enter = slideInVertically(ElasticMotion.bouncy()) { it } + fadeIn(),
                exit = slideOutVertically(ElasticMotion.expressiveSpatial()) { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                activeMistake?.let { mistake ->
                    val bannerAccent by animateColorAsState(
                        targetValue = if (showWrongForm) MistakeRed else GoodFormGreen,
                        animationSpec = ElasticMotion.snappyEffect(),
                        label = "formBannerAccent",
                    )
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = overlaySurface,
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (showWrongForm) Icons.Rounded.WarningAmber else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = bannerAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mistake.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = overlayContent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Focus zone: ${mistake.region.replaceFirstChar { it.uppercase() }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = overlayContent.copy(alpha = 0.72f),
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .elasticClickable(pressedScale = 0.85f, shape = CircleShape) {
                                            activeMistake = null
                                        },
                                    shape = CircleShape,
                                    color = overlayContent.copy(alpha = 0.12f),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Back to full body",
                                            tint = overlayContent,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                            ElasticSegmentedPill(
                                options = listOf(true, false),
                                selected = showWrongForm,
                                label = { if (it) "Common Mistake" else "Correct Form" },
                                onSelect = { showWrongForm = it },
                                height = 36.dp,
                                containerColor = overlayContent.copy(alpha = 0.10f),
                                indicatorColor = bannerAccent,
                                selectedTextColor = Color.White,
                                unselectedTextColor = overlayContent.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }

            error?.let { message ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    shape = MaterialTheme.shapes.large,
                    color = cs.errorContainer,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }

        // Bottom Material You Control Deck
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = cs.surfaceContainerLow,
            tonalElevation = 2.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 6.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // 1. Interactive Muscle Isolation Row
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    item(key = "muscle_all") {
                        MuscleChip(
                            name = "All Muscles",
                            percent = null,
                            selected = selectedMuscle == 0 && activeMistake == null,
                            accent = partColors.accent,
                            onClick = {
                                selectedMuscle = 0
                                activeMistake = null
                            },
                        )
                    }
                    itemsIndexed(exercise.muscles, key = { idx, m -> "m_${idx}_${m.name}" }) { idx, m ->
                        val slot = idx + 1
                        MuscleChip(
                            name = m.name,
                            percent = (m.share * 100).toInt(),
                            selected = selectedMuscle == slot && activeMistake == null,
                            accent = muscleAccent,
                            onClick = {
                                activeMistake = null
                                selectedMuscle = if (selectedMuscle == slot) 0 else slot
                            },
                        )
                    }
                }

                // 2. Form Coach — Common Mistakes Strip
                if (exercise.mistakes.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        item(key = "coach_tag") {
                            Text(
                                text = "FORM",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(end = 2.dp),
                            )
                        }
                        itemsIndexed(exercise.mistakes, key = { _, m -> "err_${m.id}" }) { _, mistake ->
                            val isActive = activeMistake?.id == mistake.id
                            val chipColor by animateColorAsState(
                                targetValue = when {
                                    !isActive -> cs.surfaceContainerHigh
                                    showWrongForm -> MistakeRed
                                    else -> GoodFormGreen
                                },
                                animationSpec = ElasticMotion.snappyEffect(),
                                label = "mistakeChipBg",
                            )
                            val fgColor by animateColorAsState(
                                targetValue = if (isActive) Color.White else cs.onSurface,
                                animationSpec = ElasticMotion.snappyEffect(),
                                label = "mistakeChipFg",
                            )
                            Surface(
                                modifier = Modifier.elasticClickable(pressedScale = 0.92f, shape = CircleShape) {
                                    selectMistake(mistake)
                                },
                                shape = CircleShape,
                                color = chipColor,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isActive && !showWrongForm) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = if (isActive) Color.White else MistakeRed,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = mistake.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                        color = fgColor,
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Elastic Timeline Scrubber + Frame Readout
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val currentSec = if (exercise.fps > 0) frame.toFloat() / exercise.fps else 0f
                        Text(
                            text = String.format(Locale.US, "%.1fs / %.1fs", currentSec, item.durationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AnimatedVisibility(
                                visible = !playing,
                                enter = expandHorizontally(ElasticMotion.bouncy()) + fadeIn(),
                                exit = shrinkHorizontally(ElasticMotion.snappyEffect()) + fadeOut(),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FrameNudgePill("-1f") {
                                        val prev = (frame - 1).mod(exercise.frames)
                                        frame = prev
                                        seekFrame = prev
                                    }
                                    FrameNudgePill("+1f") {
                                        val next = (frame + 1).mod(exercise.frames)
                                        frame = next
                                        seekFrame = next
                                    }
                                }
                            }
                            Text(
                                text = "Frame ${frame + 1}/${exercise.frames}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }

                    ElasticTimelineSlider(
                        frame = frame,
                        totalFrames = exercise.frames,
                        accent = cs.primary,
                        onSeek = { targetFrame ->
                            playing = false
                            frame = targetFrame
                            seekFrame = targetFrame
                        },
                    )
                }

                // 4. Expressive Playback Transport Dock
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = CircleShape,
                    color = cs.surfaceContainerHigh,
                    tonalElevation = 3.dp,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Speed Pill (cycles 0.25x, 0.5x, 0.75x, 1x, 1.5x)
                        Surface(
                            modifier = Modifier
                                .width(64.dp)
                                .height(44.dp)
                                .elasticClickable(pressedScale = 0.88f, shape = CircleShape) {
                                    val idx = SpeedSteps.indexOf(speed).coerceAtLeast(0)
                                    speed = SpeedSteps[(idx + 1) % SpeedSteps.size]
                                },
                            shape = CircleShape,
                            color = if (speed != 1f) cs.secondaryContainer else cs.surfaceContainerHighest,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AnimatedContent(
                                    targetState = speed,
                                    transitionSpec = {
                                        (scaleIn(ElasticMotion.bouncy()) + fadeIn())
                                            .togetherWith(scaleOut() + fadeOut())
                                    },
                                    label = "speedText",
                                ) { s ->
                                    val label = if (s == 1f) "1×" else if (s == 0.5f) "0.5×" else if (s == 1.5f) "1.5×" else "${s}×"
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (s != 1f) cs.onSecondaryContainer else cs.onSurface,
                                    )
                                }
                            }
                        }

                        // Previous / Morphing Play-Pause / Next
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TransportIconButton(
                                icon = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous exercise",
                                enabled = playlistSize > 1,
                                onClick = onPrevious,
                            )

                            // Material 3 Expressive Morphing Play/Pause FAB (circle <-> squircle)
                            val playCorner by animateDpAsState(
                                targetValue = if (playing) 16.dp else 28.dp,
                                animationSpec = ElasticMotion.bouncy(),
                                label = "playCornerMorph",
                            )
                            val playWidth by animateDpAsState(
                                targetValue = if (playing) 82.dp else 66.dp,
                                animationSpec = ElasticMotion.bouncy(),
                                label = "playWidthMorph",
                            )
                            val playBg by animateColorAsState(
                                targetValue = if (playing) cs.primary else cs.tertiary,
                                animationSpec = ElasticMotion.snappyEffect(),
                                label = "playBgColor",
                            )
                            val playFg by animateColorAsState(
                                targetValue = if (playing) cs.onPrimary else cs.onTertiary,
                                animationSpec = ElasticMotion.snappyEffect(),
                                label = "playFgColor",
                            )

                            Surface(
                                modifier = Modifier
                                    .width(playWidth)
                                    .height(50.dp)
                                    .elasticClickable(pressedScale = 0.88f, shape = RoundedCornerShape(playCorner)) {
                                        playing = !playing
                                        if (playing) seekFrame = null
                                    },
                                shape = RoundedCornerShape(playCorner),
                                color = playBg,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    AnimatedContent(
                                        targetState = playing,
                                        transitionSpec = {
                                            (scaleIn(ElasticMotion.bouncy()) + fadeIn())
                                                .togetherWith(scaleOut() + fadeOut())
                                        },
                                        label = "playPauseIcon",
                                    ) { isPlaying ->
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = if (isPlaying) "Pause" else "Play",
                                            tint = playFg,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                            }

                            TransportIconButton(
                                icon = Icons.Rounded.SkipNext,
                                contentDescription = "Next exercise",
                                enabled = playlistSize > 1,
                                onClick = onNext,
                            )
                        }

                        // Slow-mo instant 0.5x toggle shortcut
                        Surface(
                            modifier = Modifier
                                .width(64.dp)
                                .height(44.dp)
                                .elasticClickable(pressedScale = 0.88f, shape = CircleShape) {
                                    speed = if (speed == 0.5f) 1f else 0.5f
                                },
                            shape = CircleShape,
                            color = if (speed == 0.5f) cs.primaryContainer else cs.surfaceContainerHighest,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "SLOW",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (speed == 0.5f) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuscleChip(
    name: String,
    percent: Int?,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) accent else cs.surfaceContainerHigh,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "muscleChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else cs.onSurface,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "muscleChipFg",
    )

    Surface(
        modifier = Modifier.elasticClickable(pressedScale = 0.91f, shape = CircleShape, onClick = onClick),
        shape = CircleShape,
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = fg,
            )
            if (percent != null) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Color.White.copy(alpha = 0.88f) else accent,
                )
            }
        }
    }
}

@Composable
private fun FrameNudgePill(label: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.elasticClickable(pressedScale = 0.88f, shape = CircleShape, onClick = onClick),
        shape = CircleShape,
        color = cs.surfaceContainerHighest,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = cs.onSurface,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun TransportIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .size(44.dp)
            .elasticClickable(enabled = enabled, pressedScale = 0.86f, shape = CircleShape, onClick = onClick),
        shape = CircleShape,
        color = cs.surfaceContainerHighest.copy(alpha = if (enabled) 1f else 0.45f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = cs.onSurface.copy(alpha = if (enabled) 1f else 0.35f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ElasticTimelineSlider(
    frame: Int,
    totalFrames: Int,
    accent: Color,
    onSeek: (Int) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val maxFrame = (totalFrames - 1).coerceAtLeast(1)
    val fraction = (frame.toFloat() / maxFrame).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "timelineFraction",
    )

    Slider(
        value = frame.coerceIn(0, maxFrame).toFloat(),
        onValueChange = { onSeek(it.toInt().coerceIn(0, maxFrame)) },
        valueRange = 0f..maxFrame.toFloat(),
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp),
        thumb = {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .shadow(3.dp, CircleShape)
                    .background(cs.surfaceContainerLowest, CircleShape)
                    .padding(4.dp)
                    .background(accent, CircleShape),
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHighest),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
            }
        },
    )
}
