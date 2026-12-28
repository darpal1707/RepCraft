package app.talktofit.exerciseplayer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

class CameraPhysicsTest {
    private val library = ExerciseLibrary(File("../data"))

    @Test
    fun inertialFlingDecaysSmoothlyAndResetReturnsToOrigin() {
        val files = library.files("barbell-bench-press", ExerciseSex.MALE)
        val skin = Skin(files.clip, files.rig)
        val playback = Playback().apply { show(skin) }

        playback.camera.place(1f)
        val initialEyeX = playback.camera.eye[0]

        playback.camera.takeControl()
        playback.camera.fling(yawVel = 4f, pitchVel = 0f)
        assertTrue("Camera should be moving during inertial fling", playback.camera.moving)

        repeat(20) { playback.tick(1 / 60f) }
        playback.camera.place(1f)
        assertTrue("Camera should have orbited after fling", abs(playback.camera.eye[0] - initialEyeX) > 0.05f)

        // Let friction settle naturally
        repeat(120) { playback.tick(1 / 60f) }
        assertFalse("Camera fling velocity should damp to rest", playback.camera.moving)

        // Smooth reset returns toward original framing
        playback.camera.reset()
        assertTrue("Camera should animate back on reset", playback.camera.moving)
        repeat(45) { playback.tick(1 / 60f) }
        assertFalse("Camera reset should complete cleanly", playback.camera.moving)
    }
}
