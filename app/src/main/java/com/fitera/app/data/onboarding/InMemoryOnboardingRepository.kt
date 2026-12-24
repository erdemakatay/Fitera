package com.fitera.app.data.onboarding

import com.fitera.app.data.model.AboutYou
import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.OnboardingAnswers
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.model.WeeklySchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class InMemoryOnboardingRepository @Inject constructor() : OnboardingRepository {

    private val _answers = MutableStateFlow(OnboardingAnswers())
    override val answers: Flow<OnboardingAnswers> = _answers.asStateFlow()

    override suspend fun clear() {
        _answers.value = OnboardingAnswers()
    }

    override suspend fun saveAboutYou(aboutYou: AboutYou) {
        _answers.update { it.copy(aboutYou = aboutYou) }
    }

    override suspend fun saveTrainingGoal(trainingGoal: TrainingGoal) {
        _answers.update { it.copy(trainingGoal = trainingGoal) }
    }

    override suspend fun saveWeeklySchedule(weeklySchedule: WeeklySchedule) {
        _answers.update { it.copy(weeklySchedule = weeklySchedule) }
    }

    override suspend fun saveLimitedAreas(areas: Set<BodyArea>) {
        _answers.update { it.copy(limitedAreas = areas) }
    }
}
