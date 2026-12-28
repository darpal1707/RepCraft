package com.repcraft.app.data

import android.content.Context
import app.talktofit.exerciseplayer.ExerciseLibrary
import com.repcraft.app.model.BodyPart
import com.repcraft.app.model.EquipmentType
import com.repcraft.app.model.ExerciseItem
import com.repcraft.app.model.TrainingStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CatalogSnapshot(
    val all: List<ExerciseItem>,
    val byId: Map<String, ExerciseItem>,
    val countsByBodyPart: Map<BodyPart, Int>,
    val countsByStyle: Map<TrainingStyle, Int>,
    val featured: List<ExerciseItem>,
)

class ExerciseRepository(private val context: Context) {
    val library: ExerciseLibrary = ExerciseLibrary(context.assets)

    suspend fun loadCatalog(): CatalogSnapshot = withContext(Dispatchers.IO) {
        val items = library.exercises().map(ExerciseItem::from)
        val byId = items.associateBy { it.id }
        val countsByBodyPart = BodyPart.entries.associateWith { part ->
            items.count { it.primaryBodyPart == part }
        }
        val countsByStyle = TrainingStyle.entries.associateWith { style ->
            items.count { it.style == style }
        }
        val featuredIds = listOf(
            "barbell-bench-press",
            "barbell-squat",
            "pull-ups",
            "barbell-deadlift",
            "dumbbell-lateral-raise",
            "barbell-curl",
            "v-up",
            "barbell-hip-thrust",
        )
        val featured = featuredIds.mapNotNull { byId[it] }.ifEmpty { items.take(8) }
        CatalogSnapshot(
            all = items,
            byId = byId,
            countsByBodyPart = countsByBodyPart,
            countsByStyle = countsByStyle,
            featured = featured,
        )
    }

    suspend fun loadGym3dLicense(): String = withContext(Dispatchers.IO) {
        runCatching {
            context.assets.open("equipment/gym3d-LICENSE.txt").bufferedReader().use { it.readText() }
        }.getOrDefault("MIT License — gym3d equipment models by devteamdrew.")
    }

    companion object {
        fun filter(
            items: List<ExerciseItem>,
            bodyPart: BodyPart? = null,
            muscle: String? = null,
            includeSecondary: Boolean = false,
            equipment: EquipmentType = EquipmentType.ALL,
            style: TrainingStyle? = null,
            favoritesOnly: Boolean = false,
            favorites: Set<String> = emptySet(),
            query: String = "",
        ): List<ExerciseItem> {
            val q = query.trim().lowercase()
            return items.filter { item ->
                if (favoritesOnly && item.id !in favorites) return@filter false
                if (style != null && item.style != style) return@filter false
                if (equipment != EquipmentType.ALL && item.equipment != equipment) return@filter false
                if (bodyPart != null) {
                    val matchesPart = if (includeSecondary) {
                        bodyPart in item.involvedBodyParts
                    } else {
                        item.primaryBodyPart == bodyPart
                    }
                    if (!matchesPart) return@filter false
                }
                if (muscle != null) {
                    val matchesMuscle = if (includeSecondary) {
                        item.exercise.muscles.any { it.name.equals(muscle, ignoreCase = true) }
                    } else {
                        item.primaryMuscle.equals(muscle, ignoreCase = true)
                    }
                    if (!matchesMuscle) return@filter false
                }
                if (q.isNotEmpty()) {
                    val inName = item.name.lowercase().contains(q)
                    val inMuscle = item.exercise.muscles.any { it.name.lowercase().contains(q) }
                    val inEquip = item.equipment.label.lowercase().contains(q)
                    val inPart = item.primaryBodyPart.title.lowercase().contains(q)
                    if (!inName && !inMuscle && !inEquip && !inPart) return@filter false
                }
                true
            }
        }
    }
}
