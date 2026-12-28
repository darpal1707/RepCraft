package com.repcraft.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.talktofit.exerciseplayer.Exercise
import app.talktofit.exerciseplayer.ExerciseBackdrop
import app.talktofit.exerciseplayer.ExerciseLibrary
import app.talktofit.exerciseplayer.ExerciseSex
import app.talktofit.exerciseplayer.ExerciseThumbnailRenderer
import com.repcraft.app.ui.theme.muscleHighlightColor
import com.repcraft.app.ui.theme.toDynamicExerciseBackdrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Two-tier (in-memory LRU + persistent WebP disk) cache for real 3D exercise pose thumbnails.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseThumbnailCache(
    context: Context,
    private val library: ExerciseLibrary,
) {
    private val diskDir = File(context.cacheDir, "repcraft_thumbs_v1").apply { mkdirs() }
    private val memory = LruCache<String, ImageBitmap>(180)
    private val renderDispatcher = Dispatchers.Default.limitedParallelism(2)

    fun peek(key: String): ImageBitmap? = memory.get(key)

    suspend fun getOrRender(
        exercise: Exercise,
        sex: ExerciseSex,
        backdrop: ExerciseBackdrop,
        accentRgb: Int,
        sizePx: Int = 180,
    ): ImageBitmap? {
        val key = cacheKey(exercise.id, sex, backdrop, accentRgb, sizePx)
        memory.get(key)?.let { return it }

        val file = File(diskDir, "$key.webp")
        val fromDisk = withContext(Dispatchers.IO) {
            if (file.exists()) {
                runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
            } else null
        }
        if (fromDisk != null) {
            memory.put(key, fromDisk)
            return fromDisk
        }

        val rendered: Bitmap = withContext(renderDispatcher) {
            runCatching {
                ExerciseThumbnailRenderer.renderBitmap(
                    exercise = exercise,
                    sex = sex,
                    library = library,
                    size = sizePx,
                    backdrop = backdrop,
                    accentRgb = accentRgb,
                )
            }.getOrNull()
        } ?: return null

        val image = rendered.asImageBitmap()
        memory.put(key, image)

        withContext(Dispatchers.IO) {
            runCatching {
                FileOutputStream(file).use { out ->
                    rendered.compress(Bitmap.CompressFormat.WEBP_LOSSY, 88, out)
                }
            }
        }
        return image
    }

    fun cacheKey(
        exerciseId: String,
        sex: ExerciseSex,
        backdrop: ExerciseBackdrop,
        accentRgb: Int,
        sizePx: Int = 180,
    ): String {
        val styleHash = (backdrop.hashCode() * 31 + (accentRgb and 0xffffff)).toUInt().toString(16)
        return "${exerciseId}_${sex.name.lowercase()}_${sizePx}_$styleHash"
    }
}

/**
 * Displays a live-rendered 3D anatomical pose thumbnail for any exercise with Material You shimmer placeholder.
 */
@Composable
fun ExerciseThumbnail(
    exercise: Exercise,
    sex: ExerciseSex,
    cache: ExerciseThumbnailCache,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    cornerRadius: Dp = 18.dp,
    backdropOverride: ExerciseBackdrop? = null,
) {
    val cs = MaterialTheme.colorScheme
    val isDark = cs.background.red < 0.25f
    val backdrop = remember(backdropOverride, cs, isDark) {
        backdropOverride ?: cs.toDynamicExerciseBackdrop(isDark)
    }
    val accentRgb = remember(cs) { cs.muscleHighlightColor().toArgb() and 0xffffff }
    val key = remember(exercise.id, sex, backdrop, accentRgb) {
        cache.cacheKey(exercise.id, sex, backdrop, accentRgb)
    }

    var bitmap by remember(key) { mutableStateOf(cache.peek(key)) }

    LaunchedEffect(key) {
        if (bitmap == null) {
            bitmap = cache.getOrRender(exercise, sex, backdrop, accentRgb)
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(Color(0xff000000.toInt() or backdrop.middle)),
    ) {
        Crossfade(
            targetState = bitmap,
            animationSpec = tween(220),
            label = "thumbCrossfade",
        ) { img ->
            if (img != null) {
                Image(
                    bitmap = img,
                    contentDescription = "${exercise.name} 3D preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                val shimmer = rememberInfiniteTransition(label = "thumbShimmer")
                val alpha by shimmer.animateFloat(
                    initialValue = 0.28f,
                    targetValue = 0.62f,
                    animationSpec = infiniteRepeatable(tween(750), RepeatMode.Reverse),
                    label = "thumbShimmerAlpha",
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(cs.surfaceContainerHighest.copy(alpha = alpha)),
                )
            }
        }
    }
}
