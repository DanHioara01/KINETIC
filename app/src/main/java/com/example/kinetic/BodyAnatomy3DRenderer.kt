package com.example.kinetic

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Canvas.VertexMode
import android.graphics.Path
import java.util.Arrays
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Randare software a mesh-ului de anatomie, fără dependențe 3D și fără texturi.
 *
 * Fiecare triunghi e proiectat în perspectivă, sortat după adâncime
 * (painter's algorithm) și desenat într-un singur `Canvas.drawVertices`. Culorile
 * sunt calculate per vertex cu iluminare difuză + rim + AO, apoi compuse cu
 * aceeași paletă de recuperare folosită de harta 2D.
 *
 * Alocările se fac doar în constructor; `draw()` nu alocă nimic pe frame.
 */
internal class AnatomyRenderer {

    private val mesh = AnatomyMeshFactory.build()
    private val triangleCount = mesh.triangleCount

    // per-vertex screen space (x,y) and colors
    private val screenXy = FloatArray(triangleCount * 6)
    private val vertexColors = IntArray(triangleCount * 3)
    private val depthKeys = LongArray(triangleCount)
    private val drawXy = FloatArray(triangleCount * 6)
    private val drawColors = IntArray(triangleCount * 3)

    private val paint by lazy(LazyThreadSafetyMode.NONE) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = android.graphics.Color.WHITE
            isDither = false
        }
    }
    private val fallbackPath by lazy(LazyThreadSafetyMode.NONE) { Path() }

    // bounds per group for tap hit-testing
    private val boundMinX = FloatArray(MuscleGroup.entries.size) { Float.MAX_VALUE }
    private val boundMinY = FloatArray(MuscleGroup.entries.size) { Float.MAX_VALUE }
    private val boundMaxX = FloatArray(MuscleGroup.entries.size) { -Float.MAX_VALUE }
    private val boundMaxY = FloatArray(MuscleGroup.entries.size) { -Float.MAX_VALUE }
    private val boundFaces = IntArray(MuscleGroup.entries.size)
    private var lastWidth = 0f
    private var lastHeight = 0f

    // Material constants (same values as the approved mockup).
    private val neutralBaseR = 0.210f
    private val neutralBaseG = 0.170f
    private val neutralBaseB = 0.186f
    private val neutralMuscleR = 0.335f
    private val neutralMuscleG = 0.275f
    private val neutralMuscleB = 0.300f

    private val light = run {
        val x = -0.48f
        val y = 0.74f
        val z = 0.95f
        val l = sqrt(x * x + y * y + z * z)
        floatArrayOf(x / l, y / l, z / l)
    }
    private val half = run {
        val hx = light[0]
        val hy = light[1]
        val hz = light[2] + 1f
        val l = sqrt(hx * hx + hy * hy + hz * hz)
        floatArrayOf(hx / l, hy / l, hz / l)
    }

    // Precomputed per-group tint (recomputed only when levels change).
    private val tintR = FloatArray(MuscleGroup.entries.size)
    private val tintG = FloatArray(MuscleGroup.entries.size)
    private val tintB = FloatArray(MuscleGroup.entries.size)
    private var lastLevelsHash = 0

    /** Recalculează culoarea de bază a fiecărei grupe din paleta existentă. */
    fun updateLevels(levels: FloatArray) {
        var hash = 17
        for (i in levels.indices) hash = hash * 31 + (levels[i] * 10_000f).toInt()
        if (hash == lastLevelsHash) return
        lastLevelsHash = hash
        for (i in MuscleGroup.entries.indices) {
            val level = levels.getOrElse(i) { 0f }.coerceIn(0f, 1f).toDouble()
            val tint = getRecoveryBodyColor(level)
            val alpha = getRecoveryBodyAlpha(level)
            tintR[i] = neutralMuscleR + (tint.red - neutralMuscleR) * alpha
            tintG[i] = neutralMuscleG + (tint.green - neutralMuscleG) * alpha
            tintB[i] = neutralMuscleB + (tint.blue - neutralMuscleB) * alpha
        }
    }

    fun draw(canvas: Canvas, widthPx: Float, heightPx: Float, rotationDegrees: Float) {
        val visible = prepare(widthPx, heightPx, rotationDegrees)
        if (visible == 0) return
        if (canvas.isHardwareAccelerated) {
            paint.isAntiAlias = false
            canvas.drawVertices(
                VertexMode.TRIANGLES,
                visible * 3,
                drawXy, 0,
                null, 0,
                drawColors, 0,
                null, 0, 0,
                paint
            )
        } else {
            // Software preview / screenshot fallback: paint each sorted triangle.
            paint.isAntiAlias = true
            for (i in 0 until visible) {
                val o = i * 6
                fallbackPath.reset()
                fallbackPath.moveTo(drawXy[o], drawXy[o + 1])
                fallbackPath.lineTo(drawXy[o + 2], drawXy[o + 3])
                fallbackPath.lineTo(drawXy[o + 4], drawXy[o + 5])
                fallbackPath.close()
                paint.color = drawColors[i * 3]
                canvas.drawPath(fallbackPath, paint)
            }
        }
    }

    /** Proiectează, sortează și colorează mesh-ul. Fără apeluri Android — testabil pe JVM. */
    internal fun prepare(widthPx: Float, heightPx: Float, rotationDegrees: Float): Int {
        if (widthPx < 2f || heightPx < 2f) return 0
        lastWidth = widthPx
        lastHeight = heightPx

        val rad = Math.toRadians(rotationDegrees.toDouble()).toFloat()
        val c = cos(rad)
        val s = sin(rad)
        val focal = heightPx * 1.94f
        val cam = 4.2f
        val cx = widthPx * 0.5f
        val cy = heightPx * 0.49f

        for (i in 0 until MuscleGroup.entries.size) {
            boundMinX[i] = Float.MAX_VALUE
            boundMinY[i] = Float.MAX_VALUE
            boundMaxX[i] = -Float.MAX_VALUE
            boundMaxY[i] = -Float.MAX_VALUE
            boundFaces[i] = 0
        }

        val positions = mesh.positions
        val normals = mesh.normals
        val groups = mesh.groups
        val ao = mesh.ambientOcclusion

        var visible = 0
        for (tri in 0 until triangleCount) {
            val p = tri * 9
            val ax = positions[p] * c + positions[p + 2] * s
            val az = -positions[p] * s + positions[p + 2] * c
            val ay = positions[p + 1]
            val bx = positions[p + 3] * c + positions[p + 5] * s
            val bz = -positions[p + 3] * s + positions[p + 5] * c
            val by = positions[p + 4]
            val gx = positions[p + 6] * c + positions[p + 8] * s
            val gz = -positions[p + 6] * s + positions[p + 8] * c
            val gy = positions[p + 7]

            // Backface culling using the rotated normals (smooth, per vertex).
            val n0x = normals[p] * c + normals[p + 2] * s
            val n0y = normals[p + 1]
            val n0z = -normals[p] * s + normals[p + 2] * c
            val n1x = normals[p + 3] * c + normals[p + 5] * s
            val n1y = normals[p + 4]
            val n1z = -normals[p + 3] * s + normals[p + 5] * c
            val n2x = normals[p + 6] * c + normals[p + 8] * s
            val n2y = normals[p + 7]
            val n2z = -normals[p + 6] * s + normals[p + 8] * c
            if ((n0z + n1z + n2z) / 3f <= 0.015f) continue

            val w0 = (cam - az).coerceAtLeast(0.35f)
            val w1 = (cam - bz).coerceAtLeast(0.35f)
            val w2 = (cam - gz).coerceAtLeast(0.35f)
            val x0 = cx + ax * focal / w0
            val y0 = cy - ay * focal / w0
            val x1 = cx + bx * focal / w1
            val y1 = cy - by * focal / w1
            val x2 = cx + gx * focal / w2
            val y2 = cy - gy * focal / w2

            val group = groups[tri]
            if (group >= 0) {
                var minX = minOf(x0, x1, x2)
                var maxX = maxOf(x0, x1, x2)
                var minY = minOf(y0, y1, y2)
                var maxY = maxOf(y0, y1, y2)
                if (minX < boundMinX[group]) boundMinX[group] = minX
                if (maxX > boundMaxX[group]) boundMaxX[group] = maxX
                if (minY < boundMinY[group]) boundMinY[group] = minY
                if (maxY > boundMaxY[group]) boundMaxY[group] = maxY
                boundFaces[group]++
            }

            val aoBase = tri * 3
            val cr = if (group >= 0) tintR[group] else neutralBaseR
            val cg = if (group >= 0) tintG[group] else neutralBaseG
            val cb = if (group >= 0) tintB[group] else neutralBaseB

            val color0 = shade(n0x, n0y, n0z, cr, cg, cb, ao[aoBase])
            val color1 = shade(n1x, n1y, n1z, cr, cg, cb, ao[aoBase + 1])
            val color2 = shade(n2x, n2y, n2z, cr, cg, cb, ao[aoBase + 2])

            val o = tri * 6
            screenXy[o] = x0
            screenXy[o + 1] = y0
            screenXy[o + 2] = x1
            screenXy[o + 3] = y1
            screenXy[o + 4] = x2
            screenXy[o + 5] = y2

            val co = tri * 3
            vertexColors[co] = color0
            vertexColors[co + 1] = color1
            vertexColors[co + 2] = color2

            // depth: farther first
            val depth = (az + bz + gz) / 3f
            val quantized = ((depth + 2f) * 200_000f).toInt().coerceIn(0, 800_000)
            depthKeys[visible] = (quantized.toLong() shl 32) or tri.toLong()
            visible++
        }

        Arrays.sort(depthKeys, 0, visible)

        var out = 0
        for (k in 0 until visible) {
            val tri = (depthKeys[k] and 0xFFFF_FFFFL).toInt()
            val src = tri * 6
            val dst = out * 6
            drawXy[dst] = screenXy[src]
            drawXy[dst + 1] = screenXy[src + 1]
            drawXy[dst + 2] = screenXy[src + 2]
            drawXy[dst + 3] = screenXy[src + 3]
            drawXy[dst + 4] = screenXy[src + 4]
            drawXy[dst + 5] = screenXy[src + 5]

            val srcC = tri * 3
            val dstC = out * 3
            drawColors[dstC] = vertexColors[srcC]
            drawColors[dstC + 1] = vertexColors[srcC + 1]
            drawColors[dstC + 2] = vertexColors[srcC + 2]
            out++
        }

        return visible
    }

    private fun shade(
        nx: Float,
        ny: Float,
        nz: Float,
        baseR: Float,
        baseG: Float,
        baseB: Float,
        ao: Float
    ): Int {
        val diff = max(0f, nx * light[0] + ny * light[1] + nz * light[2])
        val hDot = max(0f, nx * half[0] + ny * half[1] + nz * half[2])
        val h2 = hDot * hDot
        val h4 = h2 * h2
        val spec = h4 * h4 * 0.10f
        val facing = nz.coerceIn(0f, 1f)
        val rim = (1f - facing) * (1f - facing)
        val lightAmount = (0.38f + 0.80f * diff) * ao
        val r = (baseR * lightAmount + 0.84f * rim * 0.30f + spec).coerceIn(0f, 1f)
        val g = (baseG * lightAmount + 0.07f * rim * 0.30f + spec).coerceIn(0f, 1f)
        val b = (baseB * lightAmount + 0.10f * rim * 0.30f + spec).coerceIn(0f, 1f)
        return (0xFF shl 24) or
            ((r * 255f).toInt() shl 16) or
            ((g * 255f).toInt() shl 8) or
            (b * 255f).toInt()
    }

    /** Copie a culorilor sortate din ultimul frame — folosită de testul de colorare per grupă. */
    internal fun debugColors(vertexCount: Int): IntArray =
        drawColors.copyOf((vertexCount * 3).coerceAtMost(drawColors.size))

    /** Grupa atinsă la coordonatele ecranului, sau null. */
    fun hitTest(x: Float, y: Float): MuscleGroup? {
        var best: MuscleGroup? = null
        var bestScore = Float.MAX_VALUE
        for (group in MuscleGroup.entries) {
            val i = group.ordinal
            if (boundFaces[i] == 0) continue
            val pad = lastHeight * 0.012f
            if (x < boundMinX[i] - pad || x > boundMaxX[i] + pad) continue
            if (y < boundMinY[i] - pad || y > boundMaxY[i] + pad) continue
            val ccx = (boundMinX[i] + boundMaxX[i]) * 0.5f
            val ccy = (boundMinY[i] + boundMaxY[i]) * 0.5f
            val dx = (x - ccx) / (boundMaxX[i] - boundMinX[i] + 1f)
            val dy = (y - ccy) / (boundMaxY[i] - boundMinY[i] + 1f)
            val score = dx * dx + dy * dy
            if (score < bestScore) {
                bestScore = score
                best = group
            }
        }
        return best
    }

}
