package com.example.kinetic

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Mesh procedural pentru figura de recuperare. Fiecare grupă musculară este
 * construită ca un set separat de triunghiuri (grup = ordinalul din
 * [MuscleGroup]); nucleul corpului are grup = [NO_GROUP].
 *
 * Modelul e construit o singură dată și nu depinde de Android — doar de
 * matematică. Toate coordonatele sunt în metri, Y în sus, fața privind spre +Z.
 */

internal const val NO_GROUP = -1

internal class AnatomyMesh(
    val positions: FloatArray,
    val normals: FloatArray,
    val groups: IntArray,
    val ambientOcclusion: FloatArray,
    val triangleCount: Int
)

private data class V(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: V) = V(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: V) = V(x - o.x, y - o.y, z - o.z)
    operator fun times(s: Float) = V(x * s, y * s, z * s)
    fun cross(o: V) = V(
        y * o.z - z * o.y,
        z * o.x - x * o.z,
        x * o.y - y * o.x
    )
    fun dot(o: V) = x * o.x + y * o.y + z * o.z
    fun length() = sqrt(x * x + y * y + z * z)
    fun normalized(): V {
        val len = length()
        return if (len < 1e-6f) V(0f, 1f, 0f) else V(x / len, y / len, z / len)
    }
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun lerp(a: V, b: V, t: Float) = V(lerp(a.x, b.x, t), lerp(a.y, b.y, t), lerp(a.z, b.z, t))

private class MeshSink(expectedTriangles: Int = 6_000) {
    private var positions = FloatArray(expectedTriangles * 9)
    private var normals = FloatArray(expectedTriangles * 9)
    private var groups = IntArray(expectedTriangles)
    private var ao = FloatArray(expectedTriangles * 3)
    private var count = 0

    private fun ensure() {
        if (count < groups.size) return
        val cap = groups.size + groups.size / 2
        positions = positions.copyOf(cap * 9)
        normals = normals.copyOf(cap * 9)
        groups = groups.copyOf(cap)
        ao = ao.copyOf(cap * 3)
    }

    fun add(
        a: V,
        b0: V,
        c0: V,
        na: V,
        nb0: V,
        nc0: V,
        group: Int,
        hint: V,
        aoA: Float = 1f,
        aoB: Float = 1f,
        aoC: Float = 1f
    ) {
        var b = b0
        var c = c0
        var nb = nb0
        var nc = nc0
        var aB = aoB
        var aC = aoC
        // Winding consistent: normala geometrică să indice spre exterior (hint).
        if ((b - a).cross(c - a).dot(hint) < 0f) {
            val tmp = b; b = c; c = tmp
            val tmpN = nb; nb = nc; nc = tmpN
            val tmpA = aB; aB = aC; aC = tmpA
        }
        ensure()
        var o = count * 9
        positions[o] = a.x; positions[o + 1] = a.y; positions[o + 2] = a.z
        positions[o + 3] = b.x; positions[o + 4] = b.y; positions[o + 5] = b.z
        positions[o + 6] = c.x; positions[o + 7] = c.y; positions[o + 8] = c.z

        normals[o] = na.x; normals[o + 1] = na.y; normals[o + 2] = na.z
        normals[o + 3] = nb.x; normals[o + 4] = nb.y; normals[o + 5] = nb.z
        normals[o + 6] = nc.x; normals[o + 7] = nc.y; normals[o + 8] = nc.z

        groups[count] = group
        ao[count * 3] = aoA
        ao[count * 3 + 1] = aB
        ao[count * 3 + 2] = aC
        count++
    }

    fun quad(
        p0: V, p1: V, p2: V, p3: V,
        n0: V, n1: V, n2: V, n3: V,
        group: Int,
        hint: V,
        a0: Float = 1f, a1: Float = 1f, a2: Float = 1f, a3: Float = 1f
    ) {
        add(p0, p1, p2, n0, n1, n2, group, hint, a0, a1, a2)
        add(p0, p2, p3, n0, n2, n3, group, hint, a0, a2, a3)
    }

    fun build() = AnatomyMesh(
        positions = positions.copyOf(count * 9),
        normals = normals.copyOf(count * 9),
        groups = groups.copyOf(count),
        ambientOcclusion = ao.copyOf(count * 3),
        triangleCount = count
    )
}

internal object AnatomyMeshFactory {

    private const val P = PI.toFloat()

    private data class Ring(val y: Float, val rx: Float, val rz: Float, val z: Float)
    private data class Shell(val rx: Float, val rz: Float, val z: Float)

    private val torsoRings = arrayOf(
        Ring(0.585f, 0.168f, 0.098f, 0.000f),
        Ring(0.540f, 0.208f, 0.124f, 0.002f),
        Ring(0.480f, 0.240f, 0.150f, 0.010f),
        Ring(0.410f, 0.248f, 0.168f, 0.014f),
        Ring(0.330f, 0.236f, 0.160f, 0.008f),
        Ring(0.235f, 0.214f, 0.148f, 0.000f),
        Ring(0.140f, 0.190f, 0.134f, -0.002f),
        Ring(0.050f, 0.183f, 0.130f, 0.000f),
        Ring(-0.040f, 0.197f, 0.140f, -0.002f),
        Ring(-0.130f, 0.216f, 0.154f, -0.006f),
        Ring(-0.220f, 0.196f, 0.142f, -0.010f),
        Ring(-0.225f, 0.176f, 0.128f, -0.012f)
    )

    private fun shellAt(y: Float): Shell {
        if (y >= torsoRings.first().y) {
            val r = torsoRings.first()
            return Shell(r.rx, r.rz, r.z)
        }
        for (i in 0 until torsoRings.size - 1) {
            val a = torsoRings[i]
            val b = torsoRings[i + 1]
            if (y <= a.y && y >= b.y) {
                val t = (a.y - y) / (a.y - b.y)
                return Shell(lerp(a.rx, b.rx, t), lerp(a.rz, b.rz, t), lerp(a.z, b.z, t))
            }
        }
        val last = torsoRings.last()
        return Shell(last.rx, last.rz, last.z)
    }

    private fun shellPoint(y: Float, theta: Float, offset: Float = 0f): V {
        val s = shellAt(y)
        return V(sin(theta) * (s.rx + offset), y, s.z + cos(theta) * (s.rz + offset))
    }

    private fun shellNormal(y: Float, theta: Float): V {
        val s = shellAt(y)
        return V(sin(theta) / s.rx, 0f, cos(theta) / s.rz).normalized()
    }

    private fun MeshSink.ellipsoid(
        cx: Float, cy: Float, cz: Float,
        rx: Float, ry: Float, rz: Float,
        group: Int,
        segments: Int = 12,
        rings: Int = 8
    ) {
        fun point(phi: Float, theta: Float) = V(
            cx + rx * sin(phi) * sin(theta),
            cy + ry * cos(phi),
            cz + rz * sin(phi) * cos(theta)
        )

        fun normal(phi: Float, theta: Float) = V(
            sin(phi) * sin(theta) / rx,
            cos(phi) / ry,
            sin(phi) * cos(theta) / rz
        ).normalized()

        for (j in 0 until rings) {
            // 0..π închide polii (triunghiurile degenere de la pol sunt ignorate la randare).
            val phi0 = P * j / rings
            val phi1 = P * (j + 1f) / rings
            for (i in 0 until segments) {
                val t0 = 2f * P * i / segments
                val t1 = 2f * P * (i + 1) / segments
                val tm = (t0 + t1) / 2f
                val pm = (phi0 + phi1) / 2f
                quad(
                    point(phi0, t0), point(phi1, t0), point(phi1, t1), point(phi0, t1),
                    normal(phi0, t0), normal(phi1, t0), normal(phi1, t1), normal(phi0, t1),
                    group, normal(pm, tm)
                )
            }
        }
    }

    /**
     * Tub conic între p0 și p1. [thetaStart]/[thetaEnd] limitează patch-ul
     * (ex. fața brațului pentru biceps, spatele pentru triceps), lăsând o
     * cusătură neutră între grupe.
     */
    private fun MeshSink.tube(
        p0: V,
        p1: V,
        r0: Float,
        r1: Float,
        group: Int,
        segments: Int = 10,
        rings: Int = 6,
        tStart: Float = 0f,
        tEnd: Float = 1f,
        thetaStart: Float = 0f,
        thetaEnd: Float = 2f * P,
        radiusScale: Float = 1f,
        bulge: Float = 0f
    ) {
        val axis = (p1 - p0).normalized()
        val len = (p1 - p0).length()
        val patched = (thetaEnd - thetaStart) < (2f * P - 0.01f)
        var front = V(0f, 0f, 1f) - axis * axis.z
        if (front.length() < 0.01f) front = V(1f, 0f, 0f)
        front = front.normalized()
        val side = axis.cross(front).normalized()

        fun radial(theta: Float) = V(
            cos(theta) * front.x + sin(theta) * side.x,
            cos(theta) * front.y + sin(theta) * side.y,
            cos(theta) * front.z + sin(theta) * side.z
        )

        fun point(t: Float, theta: Float): V {
            val center = p0 + axis * (len * t)
            val radius = lerp(r0, r1, t) * radiusScale * (1f + bulge * sin(P * t))
            return center + radial(theta) * radius
        }

        for (j in 0 until rings) {
            val ta = lerp(tStart, tEnd, j.toFloat() / rings)
            val tb = lerp(tStart, tEnd, (j + 1f) / rings)
            for (i in 0 until segments) {
                val a = lerp(thetaStart, thetaEnd, i.toFloat() / segments)
                val b = lerp(thetaStart, thetaEnd, (i + 1f) / segments)
                val vm = (j + 0.5f) / rings
                val um = (i + 0.5f) / segments
                val edge = (sin(P * vm) * sin(P * um)).coerceIn(0f, 1f).pow(0.35f)
                val shade = if (patched) 0.62f + 0.38f * edge else 1f
                quad(
                    point(ta, a), point(tb, a), point(tb, b), point(ta, b),
                    radial(a), radial(a), radial(b), radial(b),
                    group, radial((a + b) / 2f),
                    shade, shade, shade, shade
                )
            }
        }
    }

    private fun MeshSink.torsoBase() {
        val segments = 22
        for (j in 0 until torsoRings.size - 1) {
            for (i in 0 until segments) {
                val y0 = torsoRings[j].y - 0.004f
                val y1 = torsoRings[j + 1].y + 0.004f
                val a = 2f * P * i / segments
                val b = 2f * P * (i + 1) / segments
                quad(
                    shellPoint(y0, a), shellPoint(y1, a), shellPoint(y1, b), shellPoint(y0, b),
                    shellNormal(y0, a), shellNormal(y1, a), shellNormal(y1, b), shellNormal(y0, b),
                    NO_GROUP, shellNormal((y0 + y1) / 2f, (a + b) / 2f)
                )
            }
        }
    }

    private fun MeshSink.shellPatch(
        y0: Float,
        y1: Float,
        theta0: Float,
        theta1: Float,
        group: Int,
        cols: Int = 6,
        rows: Int = 4,
        bulge: Float = 0.012f
    ) {
        val baseOffset = 0.007f

        fun point(u: Float, v: Float): V {
            val lift = baseOffset + bulge * sin(P * u) * sin(P * v)
            return shellPoint(lerp(y0, y1, v), lerp(theta0, theta1, u), lift)
        }

        for (j in 0 until rows) {
            for (i in 0 until cols) {
                val u0 = i.toFloat() / cols
                val u1 = (i + 1f) / cols
                val v0 = j.toFloat() / rows
                val v1 = (j + 1f) / rows
                val edge = (sin(P * (u0 + u1) / 2f) * sin(P * (v0 + v1) / 2f))
                    .coerceIn(0f, 1f).pow(0.35f)
                val shade = 0.60f + 0.40f * edge
                val n = shellNormal(lerp(y0, y1, (v0 + v1) / 2f), lerp(theta0, theta1, (u0 + u1) / 2f))
                quad(
                    point(u0, v0), point(u0, v1), point(u1, v1), point(u1, v0),
                    shellNormal(lerp(y0, y1, v0), lerp(theta0, theta1, u0)),
                    shellNormal(lerp(y0, y1, v1), lerp(theta0, theta1, u0)),
                    shellNormal(lerp(y0, y1, v1), lerp(theta0, theta1, u1)),
                    shellNormal(lerp(y0, y1, v0), lerp(theta0, theta1, u1)),
                    group, n,
                    shade, shade, shade, shade
                )
            }
        }
    }

    fun build(): AnatomyMesh {
        val sink = MeshSink()

        // ---------------- nucleu neutru ----------------
        sink.torsoBase()
        sink.ellipsoid(0f, -0.195f, -0.005f, 0.195f, 0.110f, 0.132f, NO_GROUP, 14, 7)
        // masă neutră între coapse, acoperă joncțiunea fără pete colorate
        sink.ellipsoid(0f, -0.235f, 0.010f, 0.108f, 0.062f, 0.108f, NO_GROUP, 10, 5)
        sink.tube(                V(0f, 0.558f, 0.000f), V(0f, 0.708f, 0.006f),
                0.064f, 0.056f, NO_GROUP, segments = 10, rings = 3
        )
        sink.ellipsoid(0f, 0.798f, 0.006f, 0.100f, 0.117f, 0.108f, NO_GROUP, 14, 9)
        sink.ellipsoid(0f, 0.734f, 0.026f, 0.079f, 0.063f, 0.084f, NO_GROUP, 12, 6)

        // ---------------- piept ----------------
        sink.shellPatch(0.342f, 0.508f, 0.068f, 0.78f, MuscleGroup.CHEST.ordinal, 7, 6, 0.030f)
        sink.shellPatch(0.342f, 0.508f, -0.068f, -0.78f, MuscleGroup.CHEST.ordinal, 7, 6, 0.030f)

        // ---------------- abdomen: 3 rânduri x 2 coloane ----------------
        val absRows = arrayOf(
            floatArrayOf(0.238f, 0.298f),
            floatArrayOf(0.166f, 0.226f),
            floatArrayOf(0.094f, 0.154f)
        )
        for (row in absRows) {
            sink.shellPatch(row[0], row[1], 0.058f, 0.335f, MuscleGroup.ABS.ordinal, 4, 2, 0.011f)
            sink.shellPatch(row[0], row[1], -0.058f, -0.335f, MuscleGroup.ABS.ordinal, 4, 2, 0.011f)
        }

        // ---------------- oblici ----------------
        sink.shellPatch(0.040f, 0.236f, 0.430f, 1.100f, MuscleGroup.OBLIQUES.ordinal, 4, 5, 0.016f)
        sink.shellPatch(0.040f, 0.236f, -0.430f, -1.100f, MuscleGroup.OBLIQUES.ordinal, 4, 5, 0.016f)

        // ---------------- spate superior: lats + trapez ----------------
        sink.shellPatch(0.218f, 0.540f, P - 1.06f, P - 0.095f, MuscleGroup.UPPER_BACK.ordinal, 7, 6, 0.020f)
        sink.shellPatch(0.218f, 0.540f, -(P - 1.06f), -(P - 0.095f), MuscleGroup.UPPER_BACK.ordinal, 7, 6, 0.020f)
        sink.shellPatch(0.455f, 0.578f, P - 0.54f, P + 0.54f, MuscleGroup.UPPER_BACK.ordinal, 7, 3, 0.012f)
        // puntea trapezului dintre umeri și gât (umple silueta)
        sink.ellipsoid(0f, 0.566f, -0.018f, 0.145f, 0.048f, 0.078f, MuscleGroup.UPPER_BACK.ordinal, 12, 5)

        // ---------------- spate inferior ----------------
        sink.shellPatch(-0.058f, 0.180f, P - 0.43f, P - 0.072f, MuscleGroup.LOWER_BACK.ordinal, 3, 4, 0.010f)
        sink.shellPatch(-0.058f, 0.180f, P + 0.072f, P + 0.43f, MuscleGroup.LOWER_BACK.ordinal, 3, 4, 0.010f)

        // ---------------- fesieri ----------------
        // Plăci pe cochilia pelvisului (nu sfere care intră în coapse).
        sink.shellPatch(-0.215f, -0.075f, P - 1.02f, P - 0.09f, MuscleGroup.GLUTES.ordinal, 6, 5, 0.050f)
        sink.shellPatch(-0.215f, -0.075f, -(P - 1.02f), -(P - 0.09f), MuscleGroup.GLUTES.ordinal, 6, 5, 0.050f)

        // ---------------- umeri ----------------
        for (s in intArrayOf(-1, 1)) {
            val sign = s.toFloat()
            sink.tube(
                V(sign * 0.242f, 0.552f, 0.000f),
                V(sign * 0.252f, 0.466f, 0.002f),
                0.056f, 0.060f, MuscleGroup.SHOULDERS.ordinal,
                segments = 10, rings = 5, bulge = 0.26f
            )
            sink.ellipsoid(
                sign * 0.242f, 0.552f, 0.000f,
                0.056f, 0.036f, 0.062f, MuscleGroup.SHOULDERS.ordinal, 10, 5
            )
        }

        // ---------------- brațe ----------------
        val arms = arrayOf(
            floatArrayOf(-1f, -0.252f, 0.500f, 0.001f, -0.300f, 0.180f, 0.003f, -0.332f, -0.190f, 0.018f),
            floatArrayOf(1f, 0.252f, 0.500f, 0.001f, 0.300f, 0.180f, 0.003f, 0.332f, -0.190f, 0.018f)
        )
        for (a in arms) {
            val sign = a[0]
            val sh = V(a[1], a[2], a[3])
            val el = V(a[4], a[5], a[6])
            val wr = V(a[7], a[8], a[9])

            // nucleul brațului, vizibil pe cusăturile dintre biceps și triceps
            sink.tube(sh, el, 0.067f, 0.054f, NO_GROUP, segments = 10, rings = 6, radiusScale = 0.955f)
            sink.tube(
                sh, el, 0.068f, 0.055f, MuscleGroup.BICEPS.ordinal,
                segments = 8, rings = 5,
                tStart = 0.06f, tEnd = 0.94f,
                thetaStart = -P * 0.40f, thetaEnd = P * 0.40f,
                radiusScale = 1.03f, bulge = 0.11f
            )
            sink.tube(
                sh, el, 0.068f, 0.055f, MuscleGroup.TRICEPS.ordinal,
                segments = 8, rings = 5,
                tStart = 0.06f, tEnd = 0.94f,
                thetaStart = P * 0.60f, thetaEnd = P * 1.40f,
                radiusScale = 1.03f, bulge = 0.09f
            )
            sink.ellipsoid(el.x, el.y, el.z, 0.054f, 0.056f, 0.054f, NO_GROUP, 10, 5)
            // antebrațul e obiect separat: nu intră niciodată în triceps
            sink.tube(el, wr, 0.056f, 0.031f, MuscleGroup.FOREARMS.ordinal, segments = 10, rings = 6, tStart = 0.02f, bulge = 0.08f)
            sink.ellipsoid(wr.x, wr.y, wr.z, 0.032f, 0.033f, 0.032f, NO_GROUP, 8, 4)
            sink.ellipsoid(
                wr.x + sign * 0.007f, wr.y - 0.062f, wr.z + 0.011f,
                0.034f, 0.066f, 0.027f, NO_GROUP, 9, 5
            )
        }

        // ---------------- picioare ----------------
        val legs = arrayOf(
            floatArrayOf(-0.102f, -0.205f, 0.000f, -0.110f, -0.585f, 0.010f, -0.106f, -0.985f, 0.000f),
            floatArrayOf(0.102f, -0.205f, 0.000f, 0.110f, -0.585f, 0.010f, 0.106f, -0.985f, 0.000f)
        )
        for (l in legs) {
            val hip = V(l[0], l[1], l[2])
            val knee = V(l[3], l[4], l[5])
            val ankle = V(l[6], l[7], l[8])

            sink.tube(hip, knee, 0.100f, 0.064f, NO_GROUP, segments = 10, rings = 6, radiusScale = 0.955f)
            sink.tube(
                hip, knee, 0.101f, 0.065f, MuscleGroup.QUADS.ordinal,
                segments = 8, rings = 6,
                tStart = 0.12f, tEnd = 0.94f,
                thetaStart = -P * 0.43f, thetaEnd = P * 0.43f,
                radiusScale = 1.03f, bulge = 0.08f
            )
            sink.tube(
                hip, knee, 0.101f, 0.065f, MuscleGroup.HAMSTRINGS.ordinal,
                segments = 8, rings = 6,
                tStart = 0.12f, tEnd = 0.94f,
                thetaStart = P * 0.57f, thetaEnd = P * 1.43f,
                radiusScale = 1.03f, bulge = 0.08f
            )
            sink.ellipsoid(knee.x, knee.y, knee.z, 0.063f, 0.061f, 0.063f, NO_GROUP, 10, 5)
            // gamba e obiect separat, pornește sub genunchi
            sink.tube(
                V(knee.x, knee.y - 0.014f, knee.z), ankle,
                0.062f, 0.032f, MuscleGroup.CALVES.ordinal,
                segments = 10, rings = 6, tStart = 0.02f, bulge = 0.16f
            )
            sink.ellipsoid(ankle.x, ankle.y - 0.006f, ankle.z, 0.035f, 0.037f, 0.037f, NO_GROUP, 8, 4)
            sink.ellipsoid(
                ankle.x, ankle.y - 0.030f, ankle.z + 0.060f,
                0.046f, 0.040f, 0.104f, NO_GROUP, 10, 6
            )
        }

        return sink.build()
    }
}
