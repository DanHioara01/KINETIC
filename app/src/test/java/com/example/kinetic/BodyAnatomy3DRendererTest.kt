package com.example.kinetic

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyAnatomy3DRendererTest {

    @Test
    fun `prepare projects and colors a full frame`() {
        val renderer = AnatomyRenderer()
        renderer.updateLevels(floatArrayOf(0.8f, 0.5f, 0.2f, 0.1f, 0f, 0.6f, 0.4f, 0.9f, 0.7f, 0.3f, 0.75f, 0.45f, 0.05f))
        val visible = renderer.prepare(420f, 860f, 25f)
        assertTrue("Nicio față proiectată", visible > 1_000)
    }

    @Test
    fun `per-frame CPU preparation stays within the 60 fps budget`() {
        val renderer = AnatomyRenderer()
        renderer.updateLevels(floatArrayOf(0.8f, 0.5f, 0.2f, 0.1f, 0f, 0.6f, 0.4f, 0.9f, 0.7f, 0.3f, 0.75f, 0.45f, 0.05f))
        repeat(30) { renderer.prepare(420f, 860f, it * 6f) }

        val frames = 300
        val start = System.nanoTime()
        repeat(frames) { renderer.prepare(420f, 860f, it * 1.2f) }
        val averageMs = (System.nanoTime() - start) / 1_000_000.0 / frames
        println("AnatomyRenderer.prepare average: %.3f ms/frame (JVM, 420x860)".format(averageMs))

        // Buget larg pentru JVM-ul de CI; pe desktop măsuratul e sub 1 ms.
        assertTrue("prepare prea lent: $averageMs ms/frame", averageMs < 12.0)
    }

    @Test
    fun `every muscle group changes color independently through the render pipeline`() {
        val renderer = AnatomyRenderer()
        val neutral = FloatArray(MuscleGroup.entries.size)
        val angles = floatArrayOf(0f, 90f, 180f)

        MuscleGroup.entries.forEachIndexed { index, group ->
            var changed = false
            for (angle in angles) {
                renderer.updateLevels(neutral)
                val visibleNeutral = renderer.prepare(420f, 860f, angle)
                val neutralColors = renderer.debugColors(visibleNeutral)

                val levels = neutral.copyOf()
                levels[index] = 0.82f
                renderer.updateLevels(levels)
                val visibleTinted = renderer.prepare(420f, 860f, angle)
                val tintedColors = renderer.debugColors(visibleTinted)

                if (visibleNeutral != visibleTinted || !neutralColors.contentEquals(tintedColors)) {
                    changed = true
                }
            }
            assertTrue(
                "Grupa ${group.labelRo} nu primește culoare proprie în randare",
                changed
            )
        }
    }

    @Test
    fun `hit test resolves a visible group`() {
        val renderer = AnatomyRenderer()
        renderer.updateLevels(FloatArray(MuscleGroup.entries.size) { 0.4f })
        renderer.prepare(420f, 860f, 0f)
        // Centrul toracelui, la unghi frontal, trebuie să fie o grupă colorată.
        val hit = renderer.hitTest(210f, 340f)
        assertNotNull("Hit-test-ul nu a găsit nicio grupă în centrul figurii", hit)
    }
}
