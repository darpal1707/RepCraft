package com.repcraft.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.talktofit.exerciseplayer.ExerciseSex
import com.repcraft.app.data.UserPrefsState
import com.repcraft.app.model.StageBackdropMode
import com.repcraft.app.model.ThemeMode
import com.repcraft.app.ui.motion.ElasticMotion
import com.repcraft.app.ui.motion.ElasticSegmentedPill
import com.repcraft.app.ui.motion.elasticClickable
import com.repcraft.app.ui.theme.resolveBackdrop

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSettingsSheet(
    prefs: UserPrefsState,
    gym3dLicenseText: String,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetStageBackdrop: (StageBackdropMode) -> Unit,
    onSetDefaultSex: (ExerciseSex) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cs = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()
    val isDark = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    var showLicenses by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Studio & Appearance",
                        style = MaterialTheme.typography.headlineSmall,
                        color = cs.onSurface,
                    )
                    Surface(
                        shape = CircleShape,
                        color = cs.primaryContainer,
                    ) {
                        Text(
                            text = "RepCraft v1.0.0",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = "Personalize Material You colors, 3D model, and studio lighting",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                )
            }

            // Theme Mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Theme", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                ElasticSegmentedPill(
                    options = ThemeMode.entries,
                    selected = prefs.themeMode,
                    label = { it.label },
                    onSelect = onSetThemeMode,
                )
            }

            // Material You Dynamic Color Toggle
            Surface(
                shape = MaterialTheme.shapes.large,
                color = cs.surfaceContainer,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Material You Dynamic Color",
                            style = MaterialTheme.typography.titleSmall,
                            color = cs.onSurface,
                        )
                        Text(
                            text = "Sync app surfaces and 3D lighting with your Android wallpaper",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = prefs.useDynamicColor,
                        onCheckedChange = onSetDynamicColor,
                    )
                }
            }

            // Default 3D Athlete Model
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Default 3D Model", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                ElasticSegmentedPill(
                    options = ExerciseSex.entries,
                    selected = prefs.defaultSex,
                    label = { if (it == ExerciseSex.MALE) "Male Athlete" else "Female Athlete" },
                    onSelect = onSetDefaultSex,
                )
            }

            // 3D Stage Backdrop Swatches
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3D Stage Backdrop", style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                LazyRow(
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(StageBackdropMode.entries, key = { it.name }) { mode ->
                        val resolved = mode.resolveBackdrop(cs, isDark)
                        val haloColor = Color(0xFF000000.toInt() or resolved.halo)
                        val edgeColor = Color(0xFF000000.toInt() or resolved.edge)
                        val selected = prefs.stageBackdrop == mode

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.elasticClickable(pressedScale = 0.90f, shape = RoundedCornerShape(16.dp)) {
                                onSetStageBackdrop(mode)
                            },
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.radialGradient(listOf(haloColor, edgeColor)))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) cs.primary else cs.outlineVariant,
                                        shape = RoundedCornerShape(18.dp),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = cs.primary,
                                        modifier = Modifier.size(24.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = cs.onPrimary,
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) cs.primary else cs.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Open Source Attribution & Licenses (MIT for talktofit-3d-exercises & gym3d)
            Surface(
                shape = MaterialTheme.shapes.large,
                color = cs.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .elasticClickable(pressedScale = 0.97f, shape = RoundedCornerShape(12.dp)) {
                                showLicenses = !showLicenses
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Open Source Licenses",
                                style = MaterialTheme.typography.titleSmall,
                                color = cs.onSurface,
                            )
                            Text(
                                text = "3D exercise motions, OpenGL player & gym3d equipment (MIT)",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = if (showLicenses) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle licenses",
                            tint = cs.onSurfaceVariant,
                        )
                    }

                    AnimatedVisibility(
                        visible = showLicenses,
                        enter = expandVertically(ElasticMotion.expressiveSpatial()) + fadeIn(),
                        exit = shrinkVertically(ElasticMotion.expressiveSpatial()) + fadeOut(),
                    ) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "3D Exercise Engine & Motion Library (talktofit-3d-exercises) — MIT License\n" +
                                    "Copyright (c) Cihat Aykaş. Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files under the MIT License.",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                            Text(
                                text = "Gym Equipment 3D Models (gym3d)\n$gym3dLicenseText",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}
