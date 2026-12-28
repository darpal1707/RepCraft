package app.talktofit.exerciseplayer

import android.graphics.Bitmap
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Renders crisp, Z-buffered 3D preview thumbnails directly from any exercise's real 3D clip,
 * rig, muscles, and equipment — on any background thread without needing an OpenGL ES context.
 */
object ExerciseThumbnailRenderer {
    private val rigCache = ConcurrentHashMap<String, Asset>()
    private val equipmentCache = ConcurrentHashMap<String, Asset>()

    private data class Mesh(val points: FloatArray, val normals: FloatArray, val indices: IntArray)

    private val boxMesh by lazy { buildBox() }
    private val cylinderMesh by lazy { buildCylinder(16) }
    private val ballMesh by lazy { buildBall(14, 10) }

    /**
     * Renders an ARGB_8888 Android [Bitmap] thumbnail for [exercise].
     * Call off the main thread.
     */
    fun renderBitmap(
        exercise: Exercise,
        sex: ExerciseSex,
        library: ExerciseLibrary,
        size: Int = 168,
        backdrop: ExerciseBackdrop = ExerciseTheme.SOFT_BLUE.toBackdrop(),
        accentRgb: Int = 0xff5a4e,
    ): Bitmap = renderStageBitmap(
        exercise = exercise,
        sex = sex,
        library = library,
        width = size,
        height = size,
        backdrop = backdrop,
        accentRgb = accentRgb,
        zoom = 1.08f,
    )

    /**
     * Renders an arbitrary-aspect ARGB_8888 [Bitmap] of the posed 3D scene (including optional
     * mistake zoom & form spotlight), matching the OpenGL ES stage framing.
     */
    fun renderStageBitmap(
        exercise: Exercise,
        sex: ExerciseSex,
        library: ExerciseLibrary,
        width: Int,
        height: Int,
        backdrop: ExerciseBackdrop = ExerciseTheme.SOFT_BLUE.toBackdrop(),
        accentRgb: Int = 0xff5a4e,
        zoom: Float = 1f,
        mistake: Exercise.Mistake? = null,
        wrong: Boolean = true,
        frame: Int? = null,
    ): Bitmap {
        val pixels = renderPixels(
            exercise = exercise,
            sex = sex,
            library = library,
            width = width,
            height = height,
            backdrop = backdrop,
            accentRgb = accentRgb,
            zoom = zoom,
            mistake = mistake,
            wrong = wrong,
            frame = frame,
        )
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }

    /**
     * Pure JVM-compatible ARGB pixel array renderer (used by [renderBitmap] and unit tests).
     */
    fun renderPixels(
        exercise: Exercise,
        sex: ExerciseSex,
        library: ExerciseLibrary,
        size: Int = 168,
        backdrop: ExerciseBackdrop = ExerciseTheme.SOFT_BLUE.toBackdrop(),
        accentRgb: Int = 0xff5a4e,
    ): IntArray = renderPixels(
        exercise = exercise,
        sex = sex,
        library = library,
        width = size,
        height = size,
        backdrop = backdrop,
        accentRgb = accentRgb,
        zoom = 1.08f,
    )

    fun renderPixels(
        exercise: Exercise,
        sex: ExerciseSex,
        library: ExerciseLibrary,
        width: Int,
        height: Int,
        backdrop: ExerciseBackdrop = ExerciseTheme.SOFT_BLUE.toBackdrop(),
        accentRgb: Int = 0xff5a4e,
        zoom: Float = 1f,
        mistake: Exercise.Mistake? = null,
        wrong: Boolean = true,
        frame: Int? = null,
    ): IntArray {
        val files = loadCachedFiles(exercise.id, sex, library)
        val skin = Skin(files.clip, files.rig)
        val targetFrame = (frame ?: pickShowcaseFrame(skin)).coerceIn(0, max(0, skin.frames - 1))
        val modeWeights = if (mistake != null && wrong) mapOf(mistake.id to 1f) else GOOD
        skin.pose(targetFrame, modeWeights)
        skin.bend()

        val guide = mistake?.let { skin.header.guides[it.id] }
        val spot = if (guide != null && guide.radius > 0f) {
            paintSpot(skin, mistake.region, guide.radius)
        } else null
        val paint = spot ?: paintMuscles(skin, exercise.muscles.map { 0.8f * it.share }, 0)
        val tintRgb = when {
            spot == null -> accentRgb and 0xffffff
            wrong -> 0xff2417
            else -> 0x03d173
        }

        val camera = Camera()
        skin.header.camera?.let { camera.show(it, skin.header.bounds) }
        if (guide != null) {
            camera.look(guide, mistake = true, jump = true)
        }
        if (zoom != 1f) camera.zoom(zoom)
        camera.place(height.toFloat() / width.toFloat())

        val fb = Framebuffer(width, height, backdrop, camera)
        fb.drawBackdrop()

        val header = skin.header

        // 1. Draw stationary & moving equipment assets
        val equipList = ArrayList<Pair<Asset, Place>>()
        header.stationary?.let { name ->
            files.equipment[name]?.let { equipList += it to Place() }
        }
        header.pieces.forEach { piece ->
            files.equipment[piece.name]?.let { equipList += it to Place().apply { set(piece.place) } }
        }
        header.rigid.forEachIndexed { idx, name ->
            files.equipment[name]?.let { equipList += it to Place().apply { set(skin.places, 7 * idx) } }
        }
        header.prop?.let { propName ->
            files.equipment[propName]?.let { propAsset ->
                if (skin.propJoints.isEmpty()) {
                    equipList += propAsset to Place().apply { skin.bar.copyInto(move) }
                } else {
                    skin.propJoints.forEach { joint ->
                        val p = Place()
                        skin.hold(joint, p.move, p.turn)
                        equipList += propAsset to p
                    }
                }
            }
        }
        for ((asset, place) in equipList) {
            drawEquipmentAsset(fb, asset, place)
        }

        // 2. Draw primitive equipment parts (benches, cables, bands, pull-up bars)
        drawPrimitiveParts(fb, header, skin.ends)

        // 3. Draw posed 3D body with anatomical muscle or mistake highlighting
        drawBody(fb, skin, paint, backdrop.body, tintRgb)

        return fb.pixels
    }

    private fun pickShowcaseFrame(skin: Skin): Int {
        if (skin.frames <= 1) return 0
        // Mid-cycle (~45%) usually captures peak contraction / most recognizable pose
        return ((skin.frames * 0.45f).toInt()).coerceIn(0, skin.frames - 1)
    }

    private fun loadCachedFiles(id: String, sex: ExerciseSex, library: ExerciseLibrary): ClipFiles {
        val clip = library.readClip(id, sex)
        val header = clip.header
        val rigKey = "${library.hashCode()}:${header.rig}"
        val rig = rigCache.getOrPut(rigKey) { library.readShared("rigs", header.rig) }
        val names = (listOfNotNull(header.stationary, header.prop) + header.pieces.map { it.name } + header.rigid).distinct()
        val equip = names.associateWith { name ->
            val key = "${library.hashCode()}:$name"
            equipmentCache.getOrPut(key) { library.readShared("equipment", name) }
        }
        return ClipFiles(clip, rig, equip)
    }

    private fun drawBody(
        fb: Framebuffer,
        skin: Skin,
        paint: FloatArray,
        bodyRgb: Int,
        accentRgb: Int,
    ) {
        val bodyR = linearize(((bodyRgb shr 16) and 0xff) / 255f)
        val bodyG = linearize(((bodyRgb shr 8) and 0xff) / 255f)
        val bodyB = linearize((bodyRgb and 0xff) / 255f)

        val accR = linearize(((accentRgb shr 16) and 0xff) / 255f)
        val accG = linearize(((accentRgb shr 8) and 0xff) / 255f)
        val accB = linearize((accentRgb and 0xff) / 255f)

        val pts = skin.points
        val nrm = skin.normals
        val nVerts = skin.spans.size
        val sx = FloatArray(nVerts)
        val sy = FloatArray(nVerts)
        val sz = FloatArray(nVerts)
        val vr = FloatArray(nVerts)
        val vg = FloatArray(nVerts)
        val vb = FloatArray(nVerts)

        for (i in 0 until nVerts) {
            val px = pts[3 * i]
            val py = pts[3 * i + 1]
            val pz = pts[3 * i + 2]
            fb.project(px, py, pz, i, sx, sy, sz)

            val w = smoothstep(paint[i].coerceIn(0f, 1f)) * 0.86f
            val baseR = bodyR * (1f - w) + accR * w
            val baseG = bodyG * (1f - w) + accG * w
            val baseB = bodyB * (1f - w) + accB * w

            fb.shadeVertex(
                px, py, pz,
                nrm[3 * i], nrm[3 * i + 1], nrm[3 * i + 2],
                baseR, baseG, baseB,
                i, vr, vg, vb,
            )
        }

        val tris = skin.triangles
        for (t in tris.indices step 3) {
            fb.rasterizeTriangle(
                tris[t], tris[t + 1], tris[t + 2],
                sx, sy, sz, vr, vg, vb,
                doubleSided = false,
            )
        }
    }

    private fun drawEquipmentAsset(fb: Framebuffer, asset: Asset, place: Place) {
        if (!place.visible) return
        val positions = asset.floats("positions")
        val normals = asset.floats("normals")
        val indices = asset.shorts("indices")
        val counts = asset.header.counts
        val colors = asset.header.colors
        val nVerts = positions.size / 3
        val sx = FloatArray(nVerts)
        val sy = FloatArray(nVerts)
        val sz = FloatArray(nVerts)
        val wx = FloatArray(nVerts)
        val wy = FloatArray(nVerts)
        val wz = FloatArray(nVerts)
        val wnx = FloatArray(nVerts)
        val wny = FloatArray(nVerts)
        val wnz = FloatArray(nVerts)

        val tmp = FloatArray(3)
        for (i in 0 until nVerts) {
            tmp[0] = positions[3 * i] * place.scale[0]
            tmp[1] = positions[3 * i + 1] * place.scale[1]
            tmp[2] = positions[3 * i + 2] * place.scale[2]
            place.turn.turn(tmp)
            val px = tmp[0] + place.move[0]
            val py = tmp[1] + place.move[1]
            val pz = tmp[2] + place.move[2]
            wx[i] = px; wy[i] = py; wz[i] = pz
            fb.project(px, py, pz, i, sx, sy, sz)

            tmp[0] = normals[3 * i] / place.scale[0]
            tmp[1] = normals[3 * i + 1] / place.scale[1]
            tmp[2] = normals[3 * i + 2] / place.scale[2]
            place.turn.turn(tmp)
            wnx[i] = tmp[0]; wny[i] = tmp[1]; wnz[i] = tmp[2]
        }

        val vr = FloatArray(nVerts)
        val vg = FloatArray(nVerts)
        val vb = FloatArray(nVerts)
        var start = 0
        for ((groupIdx, count) in counts.withIndex()) {
            val rgb = colors.getOrElse(groupIdx) { 0x444b54 }
            val cr = linearize(((rgb shr 16) and 0xff) / 255f)
            val cg = linearize(((rgb shr 8) and 0xff) / 255f)
            val cb = linearize((rgb and 0xff) / 255f)

            for (k in start until start + count) {
                val vi = indices[k]
                fb.shadeVertex(
                    wx[vi], wy[vi], wz[vi],
                    wnx[vi], wny[vi], wnz[vi],
                    cr, cg, cb,
                    vi, vr, vg, vb,
                )
            }
            for (k in start until start + count step 3) {
                fb.rasterizeTriangle(
                    indices[k], indices[k + 1], indices[k + 2],
                    sx, sy, sz, vr, vg, vb,
                    doubleSided = true,
                )
            }
            start += count
        }
    }

    private fun drawPrimitiveParts(fb: Framebuffer, header: Header, ends: FloatArray) {
        if (header.parts.isEmpty()) return
        var endAt = 0
        for (part in header.parts) {
            val place = Place().apply {
                scale[0] = part[1]
                scale[2] = part[2]
                if (part.size == 10) {
                    stretch(part, 4)
                } else {
                    stretch(ends, endAt)
                    endAt += 6
                }
            }
            if (!place.visible) continue
            val mesh = when (part[0].toInt()) {
                0 -> cylinderMesh
                1 -> boxMesh
                else -> ballMesh
            }
            val rgb = part[3].toInt()
            drawPrimitiveMesh(fb, mesh, place, rgb)
        }
    }

    private fun drawPrimitiveMesh(fb: Framebuffer, mesh: Mesh, place: Place, rgb: Int) {
        val cr = linearize(((rgb shr 16) and 0xff) / 255f)
        val cg = linearize(((rgb shr 8) and 0xff) / 255f)
        val cb = linearize((rgb and 0xff) / 255f)

        val nVerts = mesh.points.size / 3
        val sx = FloatArray(nVerts)
        val sy = FloatArray(nVerts)
        val sz = FloatArray(nVerts)
        val vr = FloatArray(nVerts)
        val vg = FloatArray(nVerts)
        val vb = FloatArray(nVerts)
        val tmp = FloatArray(3)
        val ntmp = FloatArray(3)

        for (i in 0 until nVerts) {
            tmp[0] = mesh.points[3 * i] * place.scale[0]
            tmp[1] = mesh.points[3 * i + 1] * place.scale[1]
            tmp[2] = mesh.points[3 * i + 2] * place.scale[2]
            place.turn.turn(tmp)
            val px = tmp[0] + place.move[0]
            val py = tmp[1] + place.move[1]
            val pz = tmp[2] + place.move[2]
            fb.project(px, py, pz, i, sx, sy, sz)

            ntmp[0] = mesh.normals[3 * i] / max(0.0001f, place.scale[0])
            ntmp[1] = mesh.normals[3 * i + 1] / max(0.0001f, place.scale[1])
            ntmp[2] = mesh.normals[3 * i + 2] / max(0.0001f, place.scale[2])
            place.turn.turn(ntmp)
            fb.shadeVertex(px, py, pz, ntmp[0], ntmp[1], ntmp[2], cr, cg, cb, i, vr, vg, vb)
        }

        val indices = mesh.indices
        for (k in indices.indices step 3) {
            fb.rasterizeTriangle(
                indices[k], indices[k + 1], indices[k + 2],
                sx, sy, sz, vr, vg, vb,
                doubleSided = true,
            )
        }
    }

    private class Framebuffer(
        val w: Int,
        val h: Int,
        private val backdrop: ExerciseBackdrop,
        private val camera: Camera,
    ) {
        val pixels = IntArray(w * h)
        private val depth = FloatArray(w * h) { Float.POSITIVE_INFINITY }

        private val rimR = linearize(((backdrop.rim shr 16) and 0xff) / 255f)
        private val rimG = linearize(((backdrop.rim shr 8) and 0xff) / 255f)
        private val rimB = linearize((backdrop.rim and 0xff) / 255f)

        // Pre-normalized light directions matching Shaders.kt
        private val keyL = normalize(-2.5f, 5.0f, 3.5f)
        private val rimL = normalize(2.0f, 2.0f, -3.0f)
        private val fillL = normalize(1.0f, 0.0f, 2.0f)

        private val invSlope = 1f / Camera.SLOPE
        private val halfW = w * 0.5f
        private val halfH = h * 0.5f

        fun drawBackdrop() {
            val hr = ((backdrop.halo shr 16) and 0xff) / 255f
            val hg = ((backdrop.halo shr 8) and 0xff) / 255f
            val hb = (backdrop.halo and 0xff) / 255f

            val mr = ((backdrop.middle shr 16) and 0xff) / 255f
            val mg = ((backdrop.middle shr 8) and 0xff) / 255f
            val mb = (backdrop.middle and 0xff) / 255f

            val er = ((backdrop.edge shr 16) and 0xff) / 255f
            val eg = ((backdrop.edge shr 8) and 0xff) / 255f
            val eb = (backdrop.edge and 0xff) / 255f

            for (y in 0 until h) {
                val vy = 1f - 2f * (y + 0.5f) / h
                val dy = (vy - 0.04f) * 1.05f
                val row = y * w
                for (x in 0 until w) {
                    val vx = 2f * (x + 0.5f) / w - 1f
                    val dx = vx * 0.62f
                    val d = sqrt(dx * dx + dy * dy)
                    val r: Float
                    val g: Float
                    val b: Float
                    if (d < 0.62f) {
                        val t = d / 0.62f
                        r = hr + (mr - hr) * t
                        g = hg + (mg - hg) * t
                        b = hb + (mb - hb) * t
                    } else {
                        val t = min(1f, (d - 0.62f) / 0.38f)
                        r = mr + (er - mr) * t
                        g = mg + (eg - mg) * t
                        b = mb + (eb - mb) * t
                    }
                    pixels[row + x] = packSrgb(r, g, b)
                }
            }
        }

        fun project(
            px: Float, py: Float, pz: Float,
            idx: Int,
            sx: FloatArray, sy: FloatArray, sz: FloatArray,
        ) {
            val dx = px - camera.eye[0]
            val dy = py - camera.eye[1]
            val dz = pz - camera.eye[2]
            // Camera forward is -camera.direction
            val cz = -(dx * camera.direction[0] + dy * camera.direction[1] + dz * camera.direction[2])
            if (cz <= 0.05f) {
                sz[idx] = -1f
                return
            }
            val cx = dx * camera.right[0] + dy * camera.right[1] + dz * camera.right[2]
            val cy = dx * camera.up[0] + dy * camera.up[1] + dz * camera.up[2]
            val scale = invSlope / cz
            sx[idx] = halfW + cx * scale * halfH
            sy[idx] = halfH - cy * scale * halfH
            sz[idx] = cz
        }

        fun shadeVertex(
            px: Float, py: Float, pz: Float,
            nxIn: Float, nyIn: Float, nzIn: Float,
            cr: Float, cg: Float, cb: Float,
            idx: Int,
            vr: FloatArray, vg: FloatArray, vb: FloatArray,
        ) {
            val nLen = sqrt(nxIn * nxIn + nyIn * nyIn + nzIn * nzIn)
            var nx = if (nLen > 1e-6f) nxIn / nLen else 0f
            var ny = if (nLen > 1e-6f) nyIn / nLen else 1f
            var nz = if (nLen > 1e-6f) nzIn / nLen else 0f

            // View vector toward camera eye
            val vxRaw = camera.eye[0] - px
            val vyRaw = camera.eye[1] - py
            val vzRaw = camera.eye[2] - pz
            val vLen = sqrt(vxRaw * vxRaw + vyRaw * vyRaw + vzRaw * vzRaw).coerceAtLeast(1e-5f)
            val vx = vxRaw / vLen
            val vy = vyRaw / vLen
            val vz = vzRaw / vLen

            // Flip normal if facing away so double-sided equipment parts stay evenly lit
            if (nx * vx + ny * vy + nz * vz < 0f) {
                nx = -nx; ny = -ny; nz = -nz
            }

            // Ambient hemisphere sky light matching Shaders.kt
            val skyT = 0.5f * ny + 0.5f
            val skyR = (0.485f + (1f - 0.485f) * skyT) * 1.55f / PI.toFloat()
            val skyG = (0.546f + (1f - 0.546f) * skyT) * 1.55f / PI.toFloat()
            val skyB = (0.624f + (1f - 0.624f) * skyT) * 1.55f / PI.toFloat()

            // Key, rim, and fill diffuse + subtle specular sheen
            val keyNl = max(0f, nx * keyL[0] + ny * keyL[1] + nz * keyL[2])
            val rimNl = max(0f, nx * rimL[0] + ny * rimL[1] + nz * rimL[2])
            val fillNl = max(0f, nx * fillL[0] + ny * fillL[1] + nz * fillL[2])

            val invPi = 1f / PI.toFloat()
            val diffKey = keyNl * 2.15f * invPi
            val diffFill = fillNl * 0.55f * invPi
            val diffRim = rimNl * 1.65f * invPi

            // Subtle Blinn-Phong specular highlight from key light
            val hx = keyL[0] + vx
            val hy = keyL[1] + vy
            val hz = keyL[2] + vz
            val hLen = sqrt(hx * hx + hy * hy + hz * hz).coerceAtLeast(1e-5f)
            val nh = max(0f, (nx * hx + ny * hy + nz * hz) / hLen)
            val spec = if (keyNl > 0f) nh.pow(14f) * 0.16f * keyNl else 0f

            vr[idx] = cr * (skyR + diffKey + diffFill + diffRim * rimR) + spec
            vg[idx] = cg * (skyG + diffKey + diffFill + diffRim * rimG) + spec
            vb[idx] = cb * (skyB + diffKey + diffFill + diffRim * rimB) + spec
        }

        fun rasterizeTriangle(
            i0: Int, i1: Int, i2: Int,
            sx: FloatArray, sy: FloatArray, sz: FloatArray,
            vr: FloatArray, vg: FloatArray, vb: FloatArray,
            doubleSided: Boolean,
        ) {
            val z0 = sz[i0]; val z1 = sz[i1]; val z2 = sz[i2]
            if (z0 <= 0f || z1 <= 0f || z2 <= 0f) return

            val x0 = sx[i0]; val y0 = sy[i0]
            val x1 = sx[i1]; val y1 = sy[i1]
            val x2 = sx[i2]; val y2 = sy[i2]

            val area = (x1 - x0) * (y2 - y0) - (y1 - y0) * (x2 - x0)
            if (abs(area) < 0.01f) return
            if (!doubleSided && area > 0f) return

            val minX = max(0, floor(min(x0, min(x1, x2))).toInt())
            val maxX = min(w - 1, floor(max(x0, max(x1, x2))).toInt())
            val minY = max(0, floor(min(y0, min(y1, y2))).toInt())
            val maxY = min(h - 1, floor(max(y0, max(y1, y2))).toInt())
            if (minX > maxX || minY > maxY) return

            val invArea = 1f / area
            val r0 = vr[i0]; val g0 = vg[i0]; val b0 = vb[i0]
            val r1 = vr[i1]; val g1 = vg[i1]; val b1 = vb[i1]
            val r2 = vr[i2]; val g2 = vg[i2]; val b2 = vb[i2]

            for (y in minY..maxY) {
                val py = y + 0.5f
                val row = y * w
                for (x in minX..maxX) {
                    val px = x + 0.5f
                    val w0 = ((x1 - px) * (y2 - py) - (y1 - py) * (x2 - px)) * invArea
                    if (w0 < -1e-4f) continue
                    val w1 = ((x2 - px) * (y0 - py) - (y2 - py) * (x0 - px)) * invArea
                    if (w1 < -1e-4f) continue
                    val w2 = 1f - w0 - w1
                    if (w2 < -1e-4f) continue

                    val z = w0 * z0 + w1 * z1 + w2 * z2
                    val at = row + x
                    if (z < depth[at]) {
                        depth[at] = z
                        val lr = w0 * r0 + w1 * r1 + w2 * r2
                        val lg = w0 * g0 + w1 * g1 + w2 * g2
                        val lb = w0 * b0 + w1 * b1 + w2 * b2
                        pixels[at] = packLinearToSrgb(lr, lg, lb)
                    }
                }
            }
        }
    }

    private fun normalize(x: Float, y: Float, z: Float): FloatArray {
        val l = sqrt(x * x + y * y + z * z)
        return floatArrayOf(x / l, y / l, z / l)
    }

    private fun smoothstep(t: Float): Float = t * t * (3f - 2f * t)

    private fun linearize(c: Float): Float =
        if (c <= 0.04045f) c / 12.92f else ((c + 0.055f) / 1.055f).pow(2.4f)

    private fun toDisplay(c: Float): Float {
        val clamped = c.coerceIn(0f, 1f)
        return if (clamped <= 0.0031308f) clamped * 12.92f else 1.055f * clamped.pow(1f / 2.4f) - 0.055f
    }

    private fun packLinearToSrgb(r: Float, g: Float, b: Float): Int =
        packSrgb(toDisplay(r), toDisplay(g), toDisplay(b))

    private fun packSrgb(r: Float, g: Float, b: Float): Int {
        val ri = (r.coerceIn(0f, 1f) * 255f + 0.5f).toInt()
        val gi = (g.coerceIn(0f, 1f) * 255f + 0.5f).toInt()
        val bi = (b.coerceIn(0f, 1f) * 255f + 0.5f).toInt()
        return (0xff shl 24) or (ri shl 16) or (gi shl 8) or bi
    }

    private fun buildBox(): Mesh {
        val points = ArrayList<Float>()
        val normals = ArrayList<Float>()
        val indices = ArrayList<Int>()
        for (axis in 0..2) for (side in listOf(-0.5f, 0.5f)) {
            val first = points.size / 3
            for ((u, v) in listOf(-0.5f to -0.5f, 0.5f to -0.5f, 0.5f to 0.5f, -0.5f to 0.5f)) {
                val p = FloatArray(3)
                p[axis] = side
                p[(axis + 1) % 3] = u * 2 * side
                p[(axis + 2) % 3] = v
                points += p.asList()
                normals += List(3) { if (it == axis) 2 * side else 0f }
            }
            indices += listOf(0, 1, 2, 0, 2, 3).map { first + it }
        }
        return Mesh(points.toFloatArray(), normals.toFloatArray(), indices.toIntArray())
    }

    private fun buildCylinder(sides: Int): Mesh {
        val points = ArrayList<Float>()
        val normals = ArrayList<Float>()
        val indices = ArrayList<Int>()
        fun corner(i: Int) = (2 * PI.toFloat() * i / sides).let { sin(it) to cos(it) }
        for (i in 0..sides) {
            val (x, z) = corner(i)
            points += listOf(x / 2, -0.5f, z / 2, x / 2, 0.5f, z / 2)
            normals += listOf(x, 0f, z, x, 0f, z)
            if (i < sides) indices += listOf(0, 2, 3, 0, 3, 1).map { 2 * i + it }
        }
        for (y in listOf(-0.5f, 0.5f)) {
            val first = points.size / 3
            points += listOf(0f, y, 0f)
            normals += listOf(0f, 2 * y, 0f)
            for (i in 0..sides) {
                val (x, z) = corner(i)
                points += listOf(x / 2, y, z / 2)
                normals += listOf(0f, 2 * y, 0f)
                if (i < sides) indices += if (y > 0) listOf(first, first + i + 1, first + i + 2) else listOf(first, first + i + 2, first + i + 1)
            }
        }
        return Mesh(points.toFloatArray(), normals.toFloatArray(), indices.toIntArray())
    }

    private fun buildBall(sides: Int, rows: Int): Mesh {
        val normals = ArrayList<Float>()
        val indices = ArrayList<Int>()
        for (r in 0..rows) for (i in 0..sides) {
            val down = PI.toFloat() * r / rows
            val around = 2 * PI.toFloat() * i / sides
            normals += listOf(sin(down) * sin(around), cos(down), sin(down) * cos(around))
            if (r == rows || i == sides) continue
            val a = r * (sides + 1) + i
            val b = a + sides + 1
            indices += listOf(a, b, b + 1, a, b + 1, a + 1)
        }
        return Mesh(normals.map { it / 2 }.toFloatArray(), normals.toFloatArray(), indices.toIntArray())
    }
}
