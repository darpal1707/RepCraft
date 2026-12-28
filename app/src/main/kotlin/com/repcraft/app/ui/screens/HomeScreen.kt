package com.repcraft.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.repcraft.app.data.CatalogSnapshot
import com.repcraft.app.data.ExerciseThumbnail
import com.repcraft.app.data.ExerciseThumbnailCache
import com.repcraft.app.data.UserPrefsState
import com.repcraft.app.model.BodyPart
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.TrainingStyle
import com.repcraft.app.ui.components.InteractiveBodyMapCard
import com.repcraft.app.ui.components.icon
import com.repcraft.app.ui.motion.ElasticEntrance
import com.repcraft.app.ui.motion.elasticClickable
import com.repcraft.app.ui.theme.bodyPartColors

@Composable
fun HomeScreen(
    catalog: CatalogSnapshot,
    prefs: UserPrefsState,
    thumbnailCache: ExerciseThumbnailCache,
    onOpenBodyPart: (BodyPart) -> Unit,
    onOpenStyle: (TrainingStyle) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenExercise: (ExerciseItem, List<ExerciseItem>) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val recents = prefs.recents.mapNotNull { catalog.byId[it] }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Expressive Top Header
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "RepCraft",
                            style = MaterialTheme.typography.displaySmall,
                            color = cs.onBackground,
                        )
                        Surface(
                            shape = CircleShape,
                            color = cs.primaryContainer,
                        ) {
                            Text(
                                text = "${catalog.all.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                    Text(
                        text = "Interactive 3D form & anatomy trainer",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .elasticClickable(pressedScale = 0.88f, shape = CircleShape) { onOpenFavorites() },
                        shape = CircleShape,
                        color = if (prefs.favorites.isNotEmpty()) cs.errorContainer else cs.surfaceContainerHigh,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = "Saved exercises",
                                tint = if (prefs.favorites.isNotEmpty()) cs.error else cs.onSurfaceVariant,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .elasticClickable(pressedScale = 0.88f, shape = CircleShape) { onOpenSettings() },
                        shape = CircleShape,
                        color = cs.surfaceContainerHigh,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Studio settings",
                                tint = cs.onSurface,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }

        // Elastic Search Pill
        item(key = "search_pill") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .elasticClickable(pressedScale = 0.96f, shape = CircleShape) { onOpenSearch() },
                shape = CircleShape,
                color = cs.surfaceContainerHigh,
                tonalElevation = 2.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = "Search ${catalog.all.size} demos, muscles, gear…",
                        style = MaterialTheme.typography.bodyLarge,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = CircleShape,
                        color = cs.primaryContainer,
                    ) {
                        Text(
                            text = "ALL",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        // Interactive Front / Back Anatomical Body Map
        item(key = "body_map") {
            ElasticEntrance(index = 0, modifier = Modifier.padding(horizontal = 20.dp)) {
                InteractiveBodyMapCard(
                    countsByBodyPart = catalog.countsByBodyPart,
                    onOpenBodyPart = onOpenBodyPart,
                )
            }
        }

        // Train by Body Part — Bento Grid
        item(key = "body_parts_header") {
            SectionHeader(
                title = "Train by Body Part",
                subtitle = "Every muscle group mapped in interactive 3D",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        item(key = "body_parts_grid") {
            val parts = BodyPart.entries
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // First 6 in 2-column Bento pairs, 7th (Legs — largest group, 173 exercises!) as full-width feature tile
                val pairs = parts.dropLast(1).chunked(2)
                pairs.forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        pair.forEachIndexed { colIdx, part ->
                            ElasticEntrance(
                                index = rowIdx * 2 + colIdx + 1,
                                modifier = Modifier.weight(1f),
                            ) {
                                BodyPartBentoCard(
                                    part = part,
                                    count = catalog.countsByBodyPart[part] ?: 0,
                                    onClick = { onOpenBodyPart(part) },
                                )
                            }
                        }
                    }
                }
                val legs = parts.last()
                ElasticEntrance(index = 7) {
                    BodyPartWideCard(
                        part = legs,
                        count = catalog.countsByBodyPart[legs] ?: 0,
                        onClick = { onOpenBodyPart(legs) },
                    )
                }
            }
        }

        // Training Styles Strip
        item(key = "styles_section") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "By Training Style",
                    subtitle = "Strength, mobility, conditioning & explosive power",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(TrainingStyle.entries, key = { it.name }) { style ->
                        val count = catalog.countsByStyle[style] ?: 0
                        TrainingStyleChipCard(
                            style = style,
                            count = count,
                            onClick = { onOpenStyle(style) },
                        )
                    }
                }
            }
        }

        // Recently Viewed (if any)
        if (recents.isNotEmpty()) {
            item(key = "recents_section") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = cs.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Continue Watching",
                            style = MaterialTheme.typography.titleLarge,
                            color = cs.onBackground,
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(recents, key = { "recent_${it.id}" }) { item ->
                            QuickDemoCard(
                                item = item,
                                sex = prefs.defaultSex,
                                thumbnailCache = thumbnailCache,
                                onClick = { onOpenExercise(item, recents) },
                            )
                        }
                    }
                }
            }
        }

        // Featured 3D Demos
        item(key = "featured_section") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Featured 3D Demos",
                    subtitle = "Iconic lifts with interactive form-check coaching",
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(catalog.featured, key = { _, it -> "feat_${it.id}" }) { _, item ->
                        QuickDemoCard(
                            item = item,
                            sex = prefs.defaultSex,
                            thumbnailCache = thumbnailCache,
                            onClick = { onOpenExercise(item, catalog.featured) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BodyPartBentoCard(
    part: BodyPart,
    count: Int,
    onClick: () -> Unit,
) {
    val colors = bodyPartColors(part)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(144.dp)
            .elasticClickable(pressedScale = 0.93f, shape = MaterialTheme.shapes.large, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = colors.container,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.badge,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = part.icon(),
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = colors.badge,
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = part.shortTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = part.muscles.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onContainer.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BodyPartWideCard(
    part: BodyPart,
    count: Int,
    onClick: () -> Unit,
) {
    val colors = bodyPartColors(part)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .elasticClickable(pressedScale = 0.95f, shape = MaterialTheme.shapes.large, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = colors.container,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(colors.container, colors.badge.copy(alpha = 0.7f)),
                    ),
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.badge,
                modifier = Modifier.size(50.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = part.icon(),
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = part.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onContainer,
                )
                Text(
                    text = part.muscles.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onContainer.copy(alpha = 0.74f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.accent,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TrainingStyleChipCard(
    style: TrainingStyle,
    count: Int,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val icon: ImageVector = when (style) {
        TrainingStyle.STRENGTH -> Icons.Rounded.FitnessCenter
        TrainingStyle.MOBILITY -> Icons.Rounded.SelfImprovement
        TrainingStyle.CARDIO -> Icons.AutoMirrored.Rounded.DirectionsRun
        TrainingStyle.POWER -> Icons.Rounded.Bolt
    }
    Surface(
        modifier = Modifier.elasticClickable(pressedScale = 0.93f, shape = MaterialTheme.shapes.medium, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = cs.surfaceContainerHigh,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = cs.secondaryContainer,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = cs.onSecondaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = cs.onSurface,
                )
                Text(
                    text = "$count demos",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun QuickDemoCard(
    item: ExerciseItem,
    sex: app.talktofit.exerciseplayer.ExerciseSex,
    thumbnailCache: ExerciseThumbnailCache,
    onClick: () -> Unit,
) {
    val colors = bodyPartColors(item.primaryBodyPart)
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .width(256.dp)
            .elasticClickable(pressedScale = 0.94f, shape = MaterialTheme.shapes.large, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = cs.surfaceContainerLow,
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                ExerciseThumbnail(
                    exercise = item.exercise,
                    sex = sex,
                    cache = thumbnailCache,
                    size = 80.dp,
                    cornerRadius = 18.dp,
                )
                Surface(
                    shape = CircleShape,
                    color = colors.accent,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .size(24.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Launch 3D demo",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.badge,
                ) {
                    Text(
                        text = item.primaryMuscle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.equipment.label} · ${item.exercise.mistakes.size} checks",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
