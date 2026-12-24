package com.fitera.app.data.model

enum class Sex { FEMALE, MALE }

enum class FitnessGoal { LOSE_WEIGHT, GAIN_MUSCLE, CONDITIONING, STAY_FIT }

enum class FitnessLevel { BEGINNER, INTERMEDIATE, ADVANCED }

enum class TrainingPlace { GYM, HOME_DUMBBELLS, NO_EQUIPMENT }

enum class BodyArea { SHOULDER, LOWER_BACK, KNEE, NECK, ELBOW, WRIST, HIP }

data class AboutYou(
    val sex: Sex,
    val birthYear: Int,
    val heightCm: Int,
    val weightKg: Double,
)

data class TrainingGoal(
    val goal: FitnessGoal,
    val level: FitnessLevel,
    val places: Set<TrainingPlace>,
)

data class WeeklySchedule(
    val daysPerWeek: Int,
    val minutesPerSession: Int,
)

data class OnboardingAnswers(
    val aboutYou: AboutYou? = null,
    val trainingGoal: TrainingGoal? = null,
    val weeklySchedule: WeeklySchedule? = null,
    val limitedAreas: Set<BodyArea>? = null,
)
