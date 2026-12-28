package com.repcraft.app.model

import app.talktofit.exerciseplayer.Exercise
import kotlin.math.roundToInt

enum class BodyPart(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val muscles: List<String>,
) {
    CHEST(
        title = "Chest",
        shortTitle = "Chest",
        subtitle = "Presses, flyes & push-ups",
        muscles = listOf("Chest"),
    ),
    BACK(
        title = "Back",
        shortTitle = "Back",
        subtitle = "Lats, upper back, traps & lower back",
        muscles = listOf("Lats", "Upper Back", "Traps", "Lower Back"),
    ),
    SHOULDERS(
        title = "Shoulders & Neck",
        shortTitle = "Shoulders",
        subtitle = "Front, side, rear delts & neck",
        muscles = listOf("Front Delts", "Side Delts", "Rear Delts", "Neck"),
    ),
    ARMS(
        title = "Arms",
        shortTitle = "Arms",
        subtitle = "Biceps, triceps & forearms",
        muscles = listOf("Biceps", "Triceps", "Forearms"),
    ),
    CORE(
        title = "Core & Abs",
        shortTitle = "Core",
        subtitle = "Abdominals & obliques",
        muscles = listOf("Core", "Obliques"),
    ),
    GLUTES(
        title = "Glutes & Hips",
        shortTitle = "Glutes",
        subtitle = "Glutes, adductors, abductors & flexors",
        muscles = listOf("Glutes", "Adductors", "Abductors", "Hip Flexors"),
    ),
    LEGS(
        title = "Legs & Calves",
        shortTitle = "Legs",
        subtitle = "Quads, hamstrings, calves & tibialis",
        muscles = listOf("Quads", "Hamstrings", "Calves", "Tibialis"),
    );

    companion object {
        private val muscleToPart: Map<String, BodyPart> = entries
            .flatMap { part -> part.muscles.map { muscle -> muscle.lowercase() to part } }
            .toMap()

        fun fromMuscle(muscleName: String): BodyPart =
            muscleToPart[muscleName.trim().lowercase()] ?: CORE
    }
}

enum class EquipmentType(val label: String) {
    ALL("All"),
    BODYWEIGHT("Bodyweight"),
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    MACHINE("Machine"),
    CABLE("Cable"),
    BAND("Band"),
    KETTLEBELL("Kettlebell"),
    STRAPS("Straps / TRX"),
    CARDIO("Cardio"),
    OTHER("Specialty");

    companion object {
        fun infer(exercise: Exercise): EquipmentType {
            val text = "${exercise.name} ${exercise.id}".lowercase()
            return when {
                exercise.set == "p_straps" || "suspension" in text || "ring " in text || "rings" in text || "trx" in text -> STRAPS
                exercise.set == "r_cardio" && listOf("treadmill", "bike", "rower", "erg", "elliptical", "stair", "trainer", "ski", "swim").any { it in text } -> CARDIO
                "barbell" in text || "ez-bar" in text || "ez bar" in text || "trap bar" in text || "hex bar" in text || "landmine" in text || "smith" in text -> BARBELL
                "dumbbell" in text || "goblet" in text || "arnold" in text || "zottman" in text -> DUMBBELL
                "kettlebell" in text -> KETTLEBELL
                "cable" in text || "pulley" in text || "lat pulldown" in text || "face pull" in text || "rope " in text -> CABLE
                "band" in text || "banded" in text -> BAND
                "machine" in text || "lever" in text || "sled" in text || "hack squat" in text || "pec deck" in text || "leg press" in text || "leg extension" in text || "leg curl" in text -> MACHINE
                "medicine ball" in text || "med ball" in text || "slam ball" in text || "swiss ball" in text || "stability ball" in text || "bosu" in text || "plate" in text || "backpack" in text || "sled" in text || "sandbag" in text || "battle rope" in text || "foam roller" in text -> OTHER
                else -> BODYWEIGHT
            }
        }
    }
}

enum class TrainingStyle(val label: String, val subtitle: String) {
    STRENGTH("Strength", "Hypertrophy & compound lifts"),
    MOBILITY("Mobility", "Stretches & joint range"),
    CARDIO("Cardio", "Conditioning & endurance"),
    POWER("Power", "Explosive & Olympic lifts");

    companion object {
        fun fromSet(set: String): TrainingStyle = when (set) {
            "q_mobility" -> MOBILITY
            "r_cardio" -> CARDIO
            "n_power" -> POWER
            else -> STRENGTH
        }
    }
}

data class ExerciseItem(
    val exercise: Exercise,
    val primaryBodyPart: BodyPart,
    val involvedBodyParts: Set<BodyPart>,
    val primaryMuscle: String,
    val equipment: EquipmentType,
    val style: TrainingStyle,
) {
    val id: String get() = exercise.id
    val name: String get() = exercise.name
    val durationSeconds: Float get() = if (exercise.fps > 0) exercise.frames.toFloat() / exercise.fps else 0f
    val primarySharePercent: Int get() = ((exercise.muscles.firstOrNull()?.share ?: 1f) * 100f).roundToInt()

    companion object {
        fun from(exercise: Exercise): ExerciseItem {
            val primaryMuscle = exercise.muscles.firstOrNull()?.name ?: "Core"
            val primaryPart = BodyPart.fromMuscle(primaryMuscle)
            val involved = exercise.muscles.map { BodyPart.fromMuscle(it.name) }.toSet().ifEmpty { setOf(primaryPart) }
            return ExerciseItem(
                exercise = exercise,
                primaryBodyPart = primaryPart,
                involvedBodyParts = involved,
                primaryMuscle = primaryMuscle,
                equipment = EquipmentType.infer(exercise),
                style = TrainingStyle.fromSet(exercise.set),
            )
        }
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

enum class StageBackdropMode(val label: String) {
    MATERIAL_YOU("Material You"),
    SOFT_BLUE("Studio Blue"),
    SOFT_PINK("Rose Mist"),
    SILVER("Clean Silver"),
    DARK("Midnight"),
    DARKEST("Obsidian"),
}
