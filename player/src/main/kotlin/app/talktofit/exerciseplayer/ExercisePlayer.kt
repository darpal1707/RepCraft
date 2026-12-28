package app.talktofit.exerciseplayer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView

/**
 * The player for Jetpack Compose.
 *
 * [mistake] moves the camera to that part of the body. With [wrong] false it stays there and shows the good form.
 * [frame] goes to a frame whenever it changes, best while the player is not [playing].
 * [muscle] shows only one muscle: 1 is the first one, 0 shows all. Without it, a tap on the body chooses the muscle.
 * [backdrop] overrides [theme] when provided (for example, to match Material You dynamic colors).
 * Increment [resetCameraSignal] to smoothly spring-reset the camera to its default angle.
 */
@Composable
fun ExercisePlayer(
    exercise: Exercise,
    library: ExerciseLibrary,
    modifier: Modifier = Modifier,
    sex: ExerciseSex = ExerciseSex.MALE,
    playing: Boolean = true,
    speed: Float = 1f,
    frame: Int? = null,
    mistake: Exercise.Mistake? = null,
    wrong: Boolean = true,
    muscle: Int? = null,
    theme: ExerciseTheme = ExerciseTheme.SOFT_BLUE,
    backdrop: ExerciseBackdrop? = null,
    accent: Color = Color(0xffff5a4e),
    resetCameraSignal: Int = 0,
    onReady: () -> Unit = {},
    onCameraMoved: () -> Unit = {},
    onMuscle: (Int) -> Unit = {},
    onFrame: (Int) -> Unit = {},
    onError: (Exception) -> Unit = {},
) {
    AndroidView(
        factory = { ExercisePlayerView(it).apply { tag = Shown() } },
        modifier = modifier,
        update = { view ->
            val shown = view.tag as Shown
            view.onReady = onReady
            view.onCameraMoved = onCameraMoved
            view.onMuscle = onMuscle
            view.onFrame = onFrame
            view.onError = onError
            if (backdrop != null) {
                view.backdrop = backdrop
            } else {
                view.theme = theme
            }
            view.accent = accent.toArgb()
            view.playing = playing
            view.speed = speed
            if (shown.mistake != mistake || shown.wrong != wrong) {
                shown.mistake = mistake
                shown.wrong = wrong
                view.compare(mistake, wrong)
            }
            if (shown.exercise != exercise.id || shown.sex != sex) {
                shown.exercise = exercise.id
                shown.sex = sex
                view.load(exercise, sex, library)
            }
            if (muscle != null) view.muscle = muscle
            if (shown.frame != frame) {
                shown.frame = frame
                frame?.let(view::seek)
            }
            if (shown.resetSignal != resetCameraSignal) {
                shown.resetSignal = resetCameraSignal
                if (resetCameraSignal > 0) view.resetCamera()
            }
        },
    )
}

/** Compose calls the update for every change, but only a new exercise may load. */
private class Shown {
    var exercise: String? = null
    var sex: ExerciseSex? = null
    var mistake: Exercise.Mistake? = null
    var wrong = true
    var frame: Int? = null
    var resetSignal = 0
}
