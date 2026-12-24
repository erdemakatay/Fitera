package com.fitera.app.data.onboarding

import com.fitera.app.data.model.AboutYou
import com.fitera.app.data.model.BodyArea
import com.fitera.app.data.model.FitnessGoal
import com.fitera.app.data.model.FitnessLevel
import com.fitera.app.data.model.OnboardingAnswers
import com.fitera.app.data.model.Sex
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.model.TrainingPlace
import com.fitera.app.data.model.WeeklySchedule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryOnboardingRepositoryTest {

    private val aboutYou = AboutYou(sex = Sex.FEMALE, birthYear = 1998, heightCm = 168, weightKg = 61.5)
    private val trainingGoal = TrainingGoal(
        goal = FitnessGoal.GAIN_MUSCLE,
        level = FitnessLevel.BEGINNER,
        places = setOf(TrainingPlace.GYM, TrainingPlace.NO_EQUIPMENT),
    )
    private val weeklySchedule = WeeklySchedule(daysPerWeek = 7, minutesPerSession = 120)

    @Test
    fun `başlangıçta hiçbir adım yanıtlanmamıştır`() = runTest {
        val repository = InMemoryOnboardingRepository()

        assertEquals(OnboardingAnswers(), repository.answers.first())
        assertNull(repository.answers.first().limitedAreas)
    }

    @Test
    fun `her adımın cevabı saklanır ve diğer cevapları silmez`() = runTest {
        val repository = InMemoryOnboardingRepository()

        repository.saveAboutYou(aboutYou)
        repository.saveTrainingGoal(trainingGoal)
        repository.saveWeeklySchedule(weeklySchedule)
        repository.saveLimitedAreas(setOf(BodyArea.KNEE))

        assertEquals(
            OnboardingAnswers(aboutYou, trainingGoal, weeklySchedule, setOf(BodyArea.KNEE)),
            repository.answers.first(),
        )
    }

    @Test
    fun `aynı adım yeniden kaydedilince yeni cevap geçerlidir`() = runTest {
        val repository = InMemoryOnboardingRepository()
        repository.saveAboutYou(aboutYou)

        repository.saveAboutYou(aboutYou.copy(weightKg = 60.0))

        assertEquals(60.0, repository.answers.first().aboutYou?.weightKg)
    }

    @Test
    fun `hiçbiri cevabı boş küme olarak saklanır`() = runTest {
        val repository = InMemoryOnboardingRepository()

        repository.saveLimitedAreas(emptySet())

        assertEquals(emptySet<BodyArea>(), repository.answers.first().limitedAreas)
    }

    @Test
    fun `clear bütün cevapları siler`() = runTest {
        val repository = InMemoryOnboardingRepository()
        repository.saveAboutYou(aboutYou)
        repository.saveLimitedAreas(setOf(BodyArea.HIP))

        repository.clear()

        assertEquals(OnboardingAnswers(), repository.answers.first())
    }
}
