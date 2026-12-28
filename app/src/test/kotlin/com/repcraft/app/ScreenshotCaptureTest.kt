package com.repcraft.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseThumbnailRenderer
import com.repcraft.app.data.CatalogSnapshot
import com.repcraft.app.data.ExerciseThumbnailCache
import com.repcraft.app.data.UserPrefsState
import com.repcraft.app.model.BodyPart
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.StageBackdropMode
import com.repcraft.app.model.ThemeMode
import com.repcraft.app.model.TrainingStyle
import com.repcraft.app.ui.screens.ExerciseDemoScreen
import com.repcraft.app.ui.screens.ExplorerScreen
import com.repcraft.app.ui.screens.ExplorerTarget
import com.repcraft.app.ui.screens.HomeScreen
import com.repcraft.app.ui.theme.RepCraftTheme
import com.repcraft.app.ui.theme.muscleHighlightColor
import com.repcraft.app.ui.theme.resolveBackdrop
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

/**
 * Renders the EXACT RepCraft Jetpack Compose screens via Robolectric Native Graphics
 * and writes real PNG screenshots when REPCRAFT_CAPTURE_DIR is set.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-420dpi")
class ScreenshotCaptureTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val context: Context get() = ApplicationProvider.getApplicationContext()
    private val library by lazy { ExerciseLibrary(File("../data")) }
    private val catalog by lazy { buildCatalog(library) }
    private val outDir: File?
        get() = System.getenv("REPCRAFT_CAPTURE_DIR")
            ?.takeIf { it.isNotBlank() }
            ?.let { File(it).apply { mkdirs() } }

    @Test
    fun captureHomeScreen() {
        val cache = ExerciseThumbnailCache(context, library)
        val prefs = UserPrefsState(
            themeMode = ThemeMode.LIGHT,
            useDynamicColor = false,
            defaultSex = ExerciseSex.MALE,
            favorites = setOf("barbell-bench-press", "barbell-squat"),
            recents = listOf("barbell-bench-press", "pull-ups", "barbell-squat"),
        )
        composeRule.setContent {
            RepCraftTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                HomeScreen(
                    catalog = catalog,
                    prefs = prefs,
                    thumbnailCache = cache,
                    onOpenBodyPart = {},
                    onOpenStyle = {},
                    onOpenFavorites = {},
                    onOpenSearch = {},
                    onOpenSettings = {},
                    onOpenExercise = { _, _ -> },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(1200)
        composeRule.waitForIdle()
        saveWindowScreenshot("home.png")
    }

    @Test
    fun captureExplorerChestScreen() {
        val cache = ExerciseThumbnailCache(context, library)
        val chestItems = catalog.all.filter { it.primaryBodyPart == BodyPart.CHEST }.take(8)
        val ready = androidx.compose.runtime.mutableStateOf(false)

        composeRule.setContent {
            RepCraftTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                val cs = MaterialTheme.colorScheme
                val backdrop = remember(cs) {
                    StageBackdropMode.MATERIAL_YOU.resolveBackdrop(cs, isDark = false)
                }
                val accent = remember(cs) { cs.muscleHighlightColor().toArgb() and 0xffffff }
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    chestItems.forEach { item ->
                        cache.getOrRender(item.exercise, ExerciseSex.MALE, backdrop, accent)
                    }
                    ready.value = true
                }
                if (ready.value) {
                    ExplorerScreen(
                        target = ExplorerTarget.ByBodyPart(BodyPart.CHEST),
                        catalog = catalog,
                        favorites = setOf("barbell-bench-press"),
                        sex = ExerciseSex.MALE,
                        thumbnailCache = cache,
                        onBack = {},
                        onToggleFavorite = {},
                        onOpenExercise = { _, _ -> },
                    )
                }
            }
        }
        composeRule.waitUntil(timeoutMillis = 15_000) { ready.value }
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        saveWindowScreenshot("explorer.png")
    }

    @Test
    fun captureStudio3DScreen() {
        val bench = catalog.byId.getValue("barbell-bench-press")
        composeRule.setContent {
            RepCraftTheme(themeMode = ThemeMode.LIGHT, useDynamicColor = false) {
                val cs = MaterialTheme.colorScheme
                val backdrop = remember(cs) { StageBackdropMode.MATERIAL_YOU.resolveBackdrop(cs, isDark = false) }
                val accent = remember(cs) { cs.muscleHighlightColor().toArgb() and 0xffffff }
                val stageBmp = remember(bench.id, backdrop, accent) {
                    ExerciseThumbnailRenderer.renderStageBitmap(
                        exercise = bench.exercise,
                        sex = ExerciseSex.MALE,
                        library = library,
                        width = 640,
                        height = 880,
                        backdrop = backdrop,
                        accentRgb = accent,
                        frame = 48,
                    ).asImageBitmap()
                }
                ExerciseDemoScreen(
                    item = bench,
                    playlistSize = 60,
                    playlistIndex = 0,
                    library = library,
                    sex = ExerciseSex.MALE,
                    backdropMode = StageBackdropMode.MATERIAL_YOU,
                    themeMode = ThemeMode.LIGHT,
                    isFavorite = false,
                    onChangeSex = {},
                    onChangeBackdrop = {},
                    onToggleFavorite = {},
                    onPrevious = {},
                    onNext = {},
                    onBack = {},
                    initialFrame = 48,
                    initialShowGestureHint = false,
                    stageOverride = { mod ->
                        Image(
                            bitmap = stageBmp,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = mod.fillMaxSize(),
                        )
                    },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        saveWindowScreenshot("studio_3d.png")
    }

    @Test
    fun captureFormCoachDarkScreen() {
        val squat = catalog.byId.getValue("barbell-squat")
        val kneesMistake = squat.exercise.mistakes.first { it.id == "knees" }
        composeRule.setContent {
            RepCraftTheme(themeMode = ThemeMode.DARK, useDynamicColor = false) {
                val cs = MaterialTheme.colorScheme
                val backdrop = remember(cs) { StageBackdropMode.DARK.resolveBackdrop(cs, isDark = true) }
                val accent = remember(cs) { cs.muscleHighlightColor().toArgb() and 0xffffff }
                val stageBmp = remember(squat.id, backdrop, accent) {
                    ExerciseThumbnailRenderer.renderStageBitmap(
                        exercise = squat.exercise,
                        sex = ExerciseSex.FEMALE,
                        library = library,
                        width = 640,
                        height = 880,
                        backdrop = backdrop,
                        accentRgb = accent,
                        mistake = kneesMistake,
                        wrong = true,
                        frame = 64,
                    ).asImageBitmap()
                }
                ExerciseDemoScreen(
                    item = squat,
                    playlistSize = 173,
                    playlistIndex = 1,
                    library = library,
                    sex = ExerciseSex.FEMALE,
                    backdropMode = StageBackdropMode.DARK,
                    themeMode = ThemeMode.DARK,
                    isFavorite = true,
                    onChangeSex = {},
                    onChangeBackdrop = {},
                    onToggleFavorite = {},
                    onPrevious = {},
                    onNext = {},
                    onBack = {},
                    initialFrame = 64,
                    initialSpeed = 0.5f,
                    initialMistake = kneesMistake,
                    initialShowWrong = true,
                    initialCameraMoved = true,
                    initialShowGestureHint = false,
                    stageOverride = { mod ->
                        Image(
                            bitmap = stageBmp,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = mod.fillMaxSize(),
                        )
                    },
                )
            }
        }
        composeRule.mainClock.advanceTimeBy(600)
        composeRule.waitForIdle()
        saveWindowScreenshot("form_coach_dark.png")
    }

    private fun saveWindowScreenshot(fileName: String) {
        composeRule.onRoot().assertExists()
        val decorView: View = composeRule.activity.window.decorView
        val width = decorView.width
        val height = decorView.height
        assertTrue("Expected positive window dimensions, got ${width}x$height", width > 0 && height > 0)

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        composeRule.runOnUiThread {
            decorView.draw(canvas)
        }

        val dir = outDir ?: return
        val outFile = File(dir, fileName)
        FileOutputStream(outFile).use { fos ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        assertTrue("Expected non-empty screenshot at ${outFile.absolutePath}", outFile.length() > 5_000)
    }

    private fun buildCatalog(library: ExerciseLibrary): CatalogSnapshot {
        val items = library.exercises().map(ExerciseItem::from)
        val byId = items.associateBy { it.id }
        return CatalogSnapshot(
            all = items,
            byId = byId,
            countsByBodyPart = BodyPart.entries.associateWith { p -> items.count { it.primaryBodyPart == p } },
            countsByStyle = TrainingStyle.entries.associateWith { s -> items.count { it.style == s } },
            featured = listOf("barbell-bench-press", "barbell-squat", "pull-ups", "barbell-deadlift")
                .mapNotNull { byId[it] },
        )
    }
}
