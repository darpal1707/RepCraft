package com.repcraft.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.talktofit.exerciseplayer.ExerciseSex
import com.repcraft.app.data.CatalogSnapshot
import com.repcraft.app.data.ExerciseRepository
import com.repcraft.app.data.ExerciseThumbnail
import com.repcraft.app.data.ExerciseThumbnailCache
import com.repcraft.app.model.BodyPart
import com.repcraft.app.model.EquipmentType
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.TrainingStyle
import com.repcraft.app.ui.components.icon
import com.repcraft.app.ui.motion.ElasticFavoriteButton
import com.repcraft.app.ui.motion.ElasticMotion
import com.repcraft.app.ui.motion.elasticClickable
import com.repcraft.app.ui.theme.bodyPartColors
import java.util.Locale

sealed interface ExplorerTarget {
    data class ByBodyPart(val bodyPart: BodyPart) : ExplorerTarget
    data class ByStyle(val style: TrainingStyle) : ExplorerTarget
    data object Favorites : ExplorerTarget
    data object SearchAll : ExplorerTarget
}

@Composable
fun ExplorerScreen(
    target: ExplorerTarget,
    catalog: CatalogSnapshot,
    favorites: Set<String>,
    sex: ExerciseSex,
    thumbnailCache: ExerciseThumbnailCache,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenExercise: (ExerciseItem, List<ExerciseItem>) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var query by rememberSaveable(target) { mutableStateOf("") }
    var selectedMuscle by rememberSaveable(target) { mutableStateOf<String?>(null) }
    var selectedBodyPartFilter by rememberSaveable(target) {
        mutableStateOf<BodyPart?>((target as? ExplorerTarget.ByBodyPart)?.bodyPart)
    }
    var includeSecondary by rememberSaveable(target) { mutableStateOf(false) }
    var selectedEquipment by rememberSaveable(target) { mutableStateOf(EquipmentType.ALL) }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(target) {
        if (target is ExplorerTarget.SearchAll) {
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    val activeBodyPart = when (target) {
        is ExplorerTarget.ByBodyPart -> target.bodyPart
        else -> selectedBodyPartFilter
    }

    val baseForFacets = remember(catalog.all, target, activeBodyPart, includeSecondary, favorites) {
        ExerciseRepository.filter(
            items = catalog.all,
            bodyPart = activeBodyPart,
            includeSecondary = includeSecondary,
            style = (target as? ExplorerTarget.ByStyle)?.style,
            favoritesOnly = target is ExplorerTarget.Favorites,
            favorites = favorites,
        )
    }

    val availableEquipment = remember(baseForFacets) {
        val present = baseForFacets.map { it.equipment }.toSet()
        listOf(EquipmentType.ALL) + EquipmentType.entries.filter { it != EquipmentType.ALL && it in present }
    }

    val filtered = remember(
        catalog.all, target, activeBodyPart, selectedMuscle, includeSecondary, selectedEquipment, favorites, query,
    ) {
        ExerciseRepository.filter(
            items = catalog.all,
            bodyPart = activeBodyPart,
            muscle = selectedMuscle,
            includeSecondary = includeSecondary,
            equipment = selectedEquipment,
            style = (target as? ExplorerTarget.ByStyle)?.style,
            favoritesOnly = target is ExplorerTarget.Favorites,
            favorites = favorites,
            query = query,
        )
    }

    val listState = rememberLazyListState()
    LaunchedEffect(activeBodyPart, selectedMuscle, selectedEquipment, includeSecondary) {
        listState.scrollToItem(0)
    }

    val title = when (target) {
        is ExplorerTarget.ByBodyPart -> target.bodyPart.title
        is ExplorerTarget.ByStyle -> target.style.label
        ExplorerTarget.Favorites -> "Saved Demos"
        ExplorerTarget.SearchAll -> "All 3D Demos"
    }

    val accentColor = when (target) {
        is ExplorerTarget.ByBodyPart -> bodyPartColors(target.bodyPart).accent
        else -> cs.primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding(),
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier
                    .size(42.dp)
                    .elasticClickable(pressedScale = 0.88f, shape = CircleShape, onClick = onBack),
                shape = CircleShape,
                color = cs.surfaceContainerHigh,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = cs.onSurface,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = cs.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (filtered.size == 1) "1 interactive 3D demo" else "${filtered.size} interactive 3D demos",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }

            if (target is ExplorerTarget.ByBodyPart) {
                val colors = bodyPartColors(target.bodyPart)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.badge,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = target.bodyPart.icon(),
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Inline Material You Search Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = CircleShape,
            color = cs.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = cs.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Filter by name, muscle, or equipment…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = cs.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = cs.onSurface),
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                }
                AnimatedVisibility(
                    visible = query.isNotEmpty(),
                    enter = fadeIn(ElasticMotion.snappyEffect()),
                    exit = fadeOut(ElasticMotion.snappyEffect()),
                ) {
                    Surface(
                        modifier = Modifier
                            .size(26.dp)
                            .elasticClickable(pressedScale = 0.85f, shape = CircleShape) { query = "" },
                        shape = CircleShape,
                        color = cs.surfaceContainerHighest,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        // Body part or sub-muscle elastic filter row
        if (target is ExplorerTarget.ByBodyPart) {
            val subMuscles = target.bodyPart.muscles
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "muscle_all") {
                    ElasticFilterChip(
                        label = "All ${target.bodyPart.shortTitle}",
                        selected = selectedMuscle == null,
                        accent = accentColor,
                        onClick = { selectedMuscle = null },
                    )
                }
                if (subMuscles.size > 1) {
                    items(subMuscles, key = { "sub_$it" }) { muscle ->
                        ElasticFilterChip(
                            label = muscle,
                            selected = selectedMuscle == muscle,
                            accent = accentColor,
                            onClick = { selectedMuscle = if (selectedMuscle == muscle) null else muscle },
                        )
                    }
                }
                item(key = "secondary_toggle") {
                    ElasticFilterChip(
                        label = if (includeSecondary) "+ Secondary" else "Primary Only",
                        selected = includeSecondary,
                        accent = cs.secondary,
                        onClick = { includeSecondary = !includeSecondary },
                    )
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "bp_all") {
                    ElasticFilterChip(
                        label = "All Parts",
                        selected = selectedBodyPartFilter == null,
                        accent = cs.primary,
                        onClick = { selectedBodyPartFilter = null },
                    )
                }
                items(BodyPart.entries, key = { "bp_${it.name}" }) { part ->
                    ElasticFilterChip(
                        label = part.shortTitle,
                        selected = selectedBodyPartFilter == part,
                        accent = bodyPartColors(part).accent,
                        onClick = {
                            selectedBodyPartFilter = if (selectedBodyPartFilter == part) null else part
                        },
                    )
                }
            }
        }

        // Equipment filter row
        AnimatedVisibility(
            visible = availableEquipment.size > 2,
            enter = expandVertically(ElasticMotion.expressiveSpatial()) + fadeIn(),
            exit = shrinkVertically(ElasticMotion.expressiveSpatial()) + fadeOut(),
        ) {
            LazyRow(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(availableEquipment, key = { "eq_${it.name}" }) { eq ->
                    ElasticFilterChip(
                        label = eq.label,
                        selected = selectedEquipment == eq,
                        accent = cs.tertiary,
                        compact = true,
                        onClick = { selectedEquipment = eq },
                    )
                }
            }
        }

        // Exercise List or Empty State
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier.size(64.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Text(
                        text = if (target is ExplorerTarget.Favorites && favorites.isEmpty()) {
                            "No saved exercises yet"
                        } else {
                            "No matching exercises"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = cs.onSurface,
                    )
                    Text(
                        text = if (target is ExplorerTarget.Favorites && favorites.isEmpty()) {
                            "Tap the heart on any 3D demo to build your go-to list."
                        } else {
                            "Try clearing a filter or enabling secondary muscles."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { item ->
                    ExerciseCatalogCard(
                        item = item,
                        sex = sex,
                        thumbnailCache = thumbnailCache,
                        isFavorite = item.id in favorites,
                        onToggleFavorite = { onToggleFavorite(item.id) },
                        onClick = { onOpenExercise(item, filtered) },
                        modifier = Modifier.animateItem(
                            placementSpec = ElasticMotion.expressiveSpatial(),
                        ),
                    )
                }
                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ElasticFilterChip(
    label: String,
    selected: Boolean,
    accent: Color,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) accent else cs.surfaceContainerHigh,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "chipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else cs.onSurfaceVariant,
        animationSpec = ElasticMotion.snappyEffect(),
        label = "chipFg",
    )

    Surface(
        modifier = Modifier.elasticClickable(pressedScale = 0.91f, shape = CircleShape, onClick = onClick),
        shape = CircleShape,
        color = bg,
    ) {
        Text(
            text = label,
            style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            modifier = Modifier.padding(
                horizontal = if (compact) 12.dp else 15.dp,
                vertical = if (compact) 6.dp else 8.dp,
            ),
        )
    }
}

@Composable
private fun ExerciseCatalogCard(
    item: ExerciseItem,
    sex: ExerciseSex,
    thumbnailCache: ExerciseThumbnailCache,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val colors = bodyPartColors(item.primaryBodyPart)
    val topMuscles = item.exercise.muscles.take(3)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .elasticClickable(pressedScale = 0.965f, shape = MaterialTheme.shapes.large, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = cs.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live 3D pose preview thumbnail on the left side of every workout card
                Box {
                    ExerciseThumbnail(
                        exercise = item.exercise,
                        sex = sex,
                        cache = thumbnailCache,
                        size = 74.dp,
                        cornerRadius = 18.dp,
                    )
                    Surface(
                        shape = CircleShape,
                        color = colors.accent,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open 3D demo",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.badge,
                        ) {
                            Text(
                                text = item.primaryBodyPart.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = cs.surfaceContainerHighest,
                        ) {
                            Text(
                                text = item.equipment.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                    Text(
                        text = String.format(Locale.US, "%.1fs · %d form checks", item.durationSeconds, item.exercise.mistakes.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                    )
                }

                ElasticFavoriteButton(
                    isFavorite = isFavorite,
                    onToggle = onToggleFavorite,
                    size = 38.dp,
                )
            }

            // Muscle activation mini-bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                topMuscles.forEachIndexed { idx, muscle ->
                    val fillFraction by animateFloatAsState(
                        targetValue = muscle.share.coerceIn(0.15f, 1f),
                        animationSpec = ElasticMotion.expressiveSpatial(),
                        label = "muscleFill",
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = muscle.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 0) cs.onSurface else cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${(muscle.share * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (idx == 0) colors.accent else cs.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(cs.surfaceContainerHighest),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        if (idx == 0) colors.accent else colors.accent.copy(alpha = 0.5f),
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}
