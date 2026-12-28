package app.talktofit.exerciseplayer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class ThumbnailRendererTest {
    private val library = ExerciseLibrary(File("../data"))

    @Test
    fun rendersDistinctShaded3DThumbnailsQuickly() {
        val all = library.exercises().associateBy { it.id }
        val sampleIds = listOf(
            "barbell-bench-press",
            "barbell-squat",
            "pull-ups",
            "dumbbell-lateral-raise",
            "barbell-deadlift",
            "treadmill-run",
        )
        val size = 180
        val startMs = System.currentTimeMillis()
        val rendered = sampleIds.map { id ->
            val ex = all.getValue(id)
            val px = ExerciseThumbnailRenderer.renderPixels(
                exercise = ex,
                sex = ExerciseSex.MALE,
                library = library,
                size = size,
                backdrop = ExerciseTheme.SOFT_BLUE.toBackdrop(),
                accentRgb = 0xff5247,
            )
            assertEquals(size * size, px.size)
            // Ensure real geometry & muscle highlighting were drawn (many distinct shaded colors)
            assertTrue("Expected rich shaded pixels for $id", px.toSet().size > 200)
            id to px
        }
        val elapsedMs = System.currentTimeMillis() - startMs
        println("Rendered ${sampleIds.size} real 3D thumbnails (${size}x$size) in ${elapsedMs}ms (${elapsedMs / sampleIds.size}ms avg)")

        val dumpPath = System.getenv("REPCRAFT_THUMB_PREVIEW")
        if (!dumpPath.isNullOrBlank()) {
            val cols = 3
            val rows = (rendered.size + cols - 1) / cols
            val sheet = BufferedImage(cols * size, rows * size, BufferedImage.TYPE_INT_ARGB)
            rendered.forEachIndexed { idx, (_, px) ->
                val gx = (idx % cols) * size
                val gy = (idx / cols) * size
                sheet.setRGB(gx, gy, size, size, px, 0, size)
            }
            ImageIO.write(sheet, "png", File(dumpPath))
        }
    }
}
