package com.fitera.app.data.onboarding

import com.fitera.app.data.model.AboutYou
import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.OnboardingAnswers
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.model.WeeklySchedule
import kotlinx.coroutines.flow.Flow

interface OnboardingRepository {

    val answers: Flow<OnboardingAnswers>

    suspend fun clear()

    suspend fun saveAboutYou(aboutYou: AboutYou)

    suspend fun saveTrainingGoal(trainingGoal: TrainingGoal)

    suspend fun saveWeeklySchedule(weeklySchedule: WeeklySchedule)

    suspend fun saveLimitedAreas(areas: Set<BodyArea>)
}
