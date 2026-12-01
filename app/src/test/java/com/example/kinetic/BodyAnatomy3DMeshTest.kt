package com.example.kinetic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BodyAnatomy3DMeshTest {

    @Test
    fun `mesh has a separately addressable triangle set for every muscle group`() {
        val mesh = AnatomyMeshFactory.build()
        val counts = IntArray(MuscleGroup.entries.size)
        for (tri in 0 until mesh.triangleCount) {
            val group = mesh.groups[tri]
            if (group >= 0) counts[group]++
        }
        MuscleGroup.entries.forEach { group ->
            assertTrue(
                "Grupa ${group.labelRo} nu are niciun triunghi propriu",
                counts[group.ordinal] > 0
            )
        }
        assertTrue(
            "Mesh-ul are triunghiuri fără grupă (nucleul neutru)",
            mesh.groups.take(mesh.triangleCount).contains(NO_GROUP)
        )
    }

    @Test
    fun `mesh stays inside the 60 fps triangle budget`() {
        val mesh = AnatomyMeshFactory.build()
        println("Anatomy triangle count: ${mesh.triangleCount}")
        assertTrue(
            "Mesh prea dens pentru bugetul de 60 fps: ${mesh.triangleCount} triunghiuri",
            mesh.triangleCount <= 6_500
        )
        assertEquals(mesh.triangleCount * 9, mesh.positions.size)
        assertEquals(mesh.triangleCount * 9, mesh.normals.size)
        assertEquals(mesh.triangleCount * 3, mesh.ambientOcclusion.size)
    }

    @Test
    fun `recovery levels map from the existing catalog keys`() {
        val map = mapOf(
            "Piept" to 0.8,
            "Picioare" to 0.4,
            "Spate" to 0.2,
            "Gat & Trapezi" to 0.6,
            "Fese" to 0.1,
            "Gambe" to 0.05,
            "Antebrate" to 0.35
        )
        assertEquals(0.8f, MuscleGroup.CHEST.levelIn(map), 0.001f)
        assertEquals(0.4f, MuscleGroup.QUADS.levelIn(map), 0.001f)
        assertEquals(0.4f, MuscleGroup.HAMSTRINGS.levelIn(map), 0.001f)
        assertEquals(0.6f, MuscleGroup.UPPER_BACK.levelIn(map), 0.001f)
        assertEquals(0.2f, MuscleGroup.LOWER_BACK.levelIn(map), 0.001f)
        assertEquals(0.1f, MuscleGroup.GLUTES.levelIn(map), 0.001f)
        assertEquals(0.05f, MuscleGroup.CALVES.levelIn(map), 0.001f)
        assertEquals(0.35f, MuscleGroup.FOREARMS.levelIn(map), 0.001f)
        assertEquals(0f, MuscleGroup.BICEPS.levelIn(map), 0.001f)
        assertEquals(0f, MuscleGroup.OBLIQUES.levelIn(map), 0.001f)
    }

    @Test
    fun `upper back takes the worst of lats and traps`() {
        val map = mapOf("Spate" to 0.8, "Gat & Trapezi" to 0.2)
        assertEquals(0.8f, MuscleGroup.UPPER_BACK.levelIn(map), 0.001f)
    }

    @Test
    fun `more specific keys win over their catalog fallback`() {
        val map = mapOf(
            "Picioare" to 0.7,
            "Cvadricepși" to 0.2,
            "Femurali" to 0.5
        )
        assertEquals(0.2f, MuscleGroup.QUADS.levelIn(map), 0.001f)
        assertEquals(0.5f, MuscleGroup.HAMSTRINGS.levelIn(map), 0.001f)
    }
}
