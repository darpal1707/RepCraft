package com.repcraft.app

import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repcraft.app.data.AppPreferences
import com.repcraft.app.data.CatalogSnapshot
import com.repcraft.app.data.ExerciseRepository
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.ThemeMode
import com.repcraft.app.ui.components.StudioSettingsSheet
import com.repcraft.app.ui.motion.ElasticMotion
import com.repcraft.app.ui.screens.ExerciseDemoScreen
import com.repcraft.app.ui.screens.ExplorerScreen
import com.repcraft.app.ui.screens.ExplorerTarget
import com.repcraft.app.ui.screens.HomeScreen
import com.repcraft.app.ui.theme.RepCraftTheme

private sealed interface Route {
    val depth: Int

    data object Home : Route {
        override val depth = 0
    }

    data class Explorer(val target: ExplorerTarget) : Route {
        override val depth = 1
    }

    data class Demo(
        val item: ExerciseItem,
        val playlist: List<ExerciseItem>,
        val returnTo: Route,
    ) : Route {
        override val depth = 2
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = ExerciseRepository(applicationContext)
        val preferences = AppPreferences(applicationContext)
        val thumbnailCache = com.repcraft.app.data.ExerciseThumbnailCache(applicationContext, repository.library)

        setContent {
            val prefs by preferences.state.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(TRANSPARENT)
                } else {
                    SystemBarStyle.light(TRANSPARENT, TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            RepCraftTheme(
                themeMode = prefs.themeMode,
                useDynamicColor = prefs.useDynamicColor,
            ) {
                RepCraftApp(
                    repository = repository,
                    preferences = preferences,
                    thumbnailCache = thumbnailCache,
                )
            }
        }
    }
}

@Composable
private fun RepCraftApp(
    repository: ExerciseRepository,
    preferences: AppPreferences,
    thumbnailCache: com.repcraft.app.data.ExerciseThumbnailCache,
) {
    val prefs by preferences.state.collectAsState()
    var catalog by remember { mutableStateOf<CatalogSnapshot?>(null) }
    var gym3dLicense by remember { mutableStateOf("") }
    var route by remember { mutableStateOf<Route>(Route.Home) }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        catalog = repository.loadCatalog()
        gym3dLicense = repository.loadGym3dLicense()
    }

    val snapshot = catalog
    if (snapshot == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Preparing 680 3D Demos…",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        return
    }

    BackHandler(enabled = route !is Route.Home) {
        route = when (val current = route) {
            is Route.Demo -> current.returnTo
            is Route.Explorer -> Route.Home
            Route.Home -> Route.Home
        }
    }

    fun openExercise(item: ExerciseItem, playlist: List<ExerciseItem>) {
        preferences.recordRecent(item.id)
        val returnRoute = when (val current = route) {
            is Route.Demo -> current.returnTo
            else -> current
        }
        route = Route.Demo(
            item = item,
            playlist = playlist.ifEmpty { listOf(item) },
            returnTo = returnRoute,
        )
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            val forward = targetState.depth >= initialState.depth
            if (forward) {
                (slideInHorizontally(ElasticMotion.expressiveSpatial()) { it / 4 } +
                    scaleIn(ElasticMotion.expressiveSpatial(), initialScale = 0.95f) +
                    fadeIn(ElasticMotion.snappyEffect()))
                    .togetherWith(
                        slideOutHorizontally(ElasticMotion.expressiveSpatial()) { -it / 6 } +
                            scaleOut(ElasticMotion.expressiveSpatial(), targetScale = 0.96f) +
                            fadeOut(ElasticMotion.snappyEffect()),
                    )
            } else {
                (slideInHorizontally(ElasticMotion.expressiveSpatial()) { -it / 5 } +
                    scaleIn(ElasticMotion.expressiveSpatial(), initialScale = 0.96f) +
                    fadeIn(ElasticMotion.snappyEffect()))
                    .togetherWith(
                        slideOutHorizontally(ElasticMotion.expressiveSpatial()) { it / 4 } +
                            scaleOut(ElasticMotion.expressiveSpatial(), targetScale = 0.95f) +
                            fadeOut(ElasticMotion.snappyEffect()),
                    )
            }
        },
        contentKey = { r ->
            when (r) {
                Route.Home -> "home"
                is Route.Explorer -> "explorer_${r.target}"
                is Route.Demo -> "demo"
            }
        },
        label = "rootNavigationTransition",
    ) { current ->
        when (current) {
            Route.Home -> HomeScreen(
                catalog = snapshot,
                prefs = prefs,
                thumbnailCache = thumbnailCache,
                onOpenBodyPart = { route = Route.Explorer(ExplorerTarget.ByBodyPart(it)) },
                onOpenStyle = { route = Route.Explorer(ExplorerTarget.ByStyle(it)) },
                onOpenFavorites = { route = Route.Explorer(ExplorerTarget.Favorites) },
                onOpenSearch = { route = Route.Explorer(ExplorerTarget.SearchAll) },
                onOpenSettings = { showSettings = true },
                onOpenExercise = ::openExercise,
            )

            is Route.Explorer -> ExplorerScreen(
                target = current.target,
                catalog = snapshot,
                favorites = prefs.favorites,
                sex = prefs.defaultSex,
                thumbnailCache = thumbnailCache,
                onBack = { route = Route.Home },
                onToggleFavorite = preferences::toggleFavorite,
                onOpenExercise = ::openExercise,
            )

            is Route.Demo -> {
                val list = current.playlist
                val idx = list.indexOfFirst { it.id == current.item.id }.coerceAtLeast(0)
                fun step(delta: Int) {
                    if (list.size <= 1) return
                    val next = list[(idx + delta).mod(list.size)]
                    preferences.recordRecent(next.id)
                    route = current.copy(item = next)
                }

                ExerciseDemoScreen(
                    item = current.item,
                    playlistSize = list.size,
                    playlistIndex = idx,
                    library = repository.library,
                    sex = prefs.defaultSex,
                    backdropMode = prefs.stageBackdrop,
                    themeMode = prefs.themeMode,
                    isFavorite = current.item.id in prefs.favorites,
                    onChangeSex = preferences::setDefaultSex,
                    onChangeBackdrop = preferences::setStageBackdrop,
                    onToggleFavorite = { preferences.toggleFavorite(current.item.id) },
                    onPrevious = { step(-1) },
                    onNext = { step(1) },
                    onBack = { route = current.returnTo },
                )
            }
        }
    }

    if (showSettings) {
        StudioSettingsSheet(
            prefs = prefs,
            gym3dLicenseText = gym3dLicense,
            onSetThemeMode = preferences::setThemeMode,
            onSetDynamicColor = preferences::setUseDynamicColor,
            onSetStageBackdrop = preferences::setStageBackdrop,
            onSetDefaultSex = preferences::setDefaultSex,
            onDismiss = { showSettings = false },
        )
    }
}
