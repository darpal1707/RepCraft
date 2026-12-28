package com.repcraft.app

import app.talktofit.exerciseplayer.ExerciseLibrary
import com.repcraft.app.data.ExerciseRepository
import com.repcraft.app.model.BodyPart
import com.repcraft.app.model.EquipmentType
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.TrainingStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CatalogTaxonomyTest {
    private val library = ExerciseLibrary(File("../data"))
    private val items: List<ExerciseItem> by lazy { library.exercises().map(ExerciseItem::from) }

    @Test
    fun all680ExercisesMapToBodyPartsWithZeroUnmappedMuscles() {
        assertEquals(680, items.size)

        val knownMuscles = BodyPart.entries.flatMap { it.muscles }.map { it.lowercase() }.toSet()
        val unmapped = items
            .flatMap { it.exercise.muscles }
            .map { it.name }
            .filter { it.lowercase() !in knownMuscles }
            .distinct()
        assertEquals(emptyList<String>(), unmapped)

        val totalPartitioned = BodyPart.entries.sumOf { part ->
            items.count { it.primaryBodyPart == part }
        }
        assertEquals(680, totalPartitioned)

        // Every body part must be well populated
        BodyPart.entries.forEach { part ->
            assertTrue("Expected exercises for $part", items.any { it.primaryBodyPart == part })
        }
    }

    @Test
    fun primaryAndSecondaryFilteringWorkProperly() {
        val chestPrimary = ExerciseRepository.filter(items, bodyPart = BodyPart.CHEST, includeSecondary = false)
        val chestWithSecondary = ExerciseRepository.filter(items, bodyPart = BodyPart.CHEST, includeSecondary = true)

        assertEquals(60, chestPrimary.size)
        assertTrue(chestWithSecondary.size > chestPrimary.size)
        assertTrue(chestPrimary.any { it.id == "barbell-bench-press" })
    }

    @Test
    fun equipmentAndStyleAndSearchFiltersReturnExpectedMatches() {
        val barbellBench = ExerciseRepository.filter(
            items = items,
            bodyPart = BodyPart.CHEST,
            equipment = EquipmentType.BARBELL,
            query = "bench press",
        )
        assertTrue(barbellBench.any { it.id == "barbell-bench-press" })

        val mobility = ExerciseRepository.filter(items, style = TrainingStyle.MOBILITY)
        val cardio = ExerciseRepository.filter(items, style = TrainingStyle.CARDIO)
        val power = ExerciseRepository.filter(items, style = TrainingStyle.POWER)

        assertTrue(mobility.size >= 30)
        assertTrue(cardio.size >= 30)
        assertTrue(power.size >= 30)
    }
}
