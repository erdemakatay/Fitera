package com.fitera.app.ui.onboarding.goal

import com.fitera.app.data.model.FitnessGoal
import com.fitera.app.data.model.FitnessLevel
import com.fitera.app.data.model.TrainingGoal
import com.fitera.app.data.model.TrainingPlace
import com.fitera.app.data.onboarding.InMemoryOnboardingRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GoalViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = InMemoryOnboardingRepository()

    @Test
    fun `hedef, seviye ve en az bir yer seçilmeden devam edilmez`() = runTest {
        val viewModel = GoalViewModel(repository)

        viewModel.onIntent(GoalIntent.GoalSelected(FitnessGoal.LOSE_WEIGHT))
        assertFalse(viewModel.uiState.value.isContinueEnabled)

        viewModel.onIntent(GoalIntent.LevelSelected(FitnessLevel.BEGINNER))
        assertFalse(viewModel.uiState.value.isContinueEnabled)

        viewModel.onIntent(GoalIntent.ContinueClicked)
        advanceUntilIdle()
        assertEquals(null, repository.answers.first().trainingGoal)

        viewModel.onIntent(GoalIntent.PlaceToggled(TrainingPlace.GYM))
        assertTrue(viewModel.uiState.value.isContinueEnabled)
    }

    @Test
    fun `hedef ve seviye tek seçilir`() {
        val viewModel = GoalViewModel(repository)

        viewModel.onIntent(GoalIntent.GoalSelected(FitnessGoal.LOSE_WEIGHT))
        viewModel.onIntent(GoalIntent.GoalSelected(FitnessGoal.STAY_FIT))
        viewModel.onIntent(GoalIntent.LevelSelected(FitnessLevel.ADVANCED))
        viewModel.onIntent(GoalIntent.LevelSelected(FitnessLevel.INTERMEDIATE))

        assertEquals(FitnessGoal.STAY_FIT, viewModel.uiState.value.goal)
        assertEquals(FitnessLevel.INTERMEDIATE, viewModel.uiState.value.level)
    }

    @Test
    fun `çalışma yeri çoklu seçilir, ikinci dokunuş kaldırır`() {
        val viewModel = GoalViewModel(repository)

        viewModel.onIntent(GoalIntent.PlaceToggled(TrainingPlace.GYM))
        viewModel.onIntent(GoalIntent.PlaceToggled(TrainingPlace.NO_EQUIPMENT))
        assertEquals(setOf(TrainingPlace.GYM, TrainingPlace.NO_EQUIPMENT), viewModel.uiState.value.places)

        viewModel.onIntent(GoalIntent.PlaceToggled(TrainingPlace.GYM))
        assertEquals(setOf(TrainingPlace.NO_EQUIPMENT), viewModel.uiState.value.places)
    }

    @Test
    fun `devam edince cevap saklanır ve plana geçilir`() = runTest {
        val viewModel = GoalViewModel(repository)
        viewModel.onIntent(GoalIntent.GoalSelected(FitnessGoal.GAIN_MUSCLE))
        viewModel.onIntent(GoalIntent.LevelSelected(FitnessLevel.INTERMEDIATE))
        viewModel.onIntent(GoalIntent.PlaceToggled(TrainingPlace.HOME_DUMBBELLS))

        viewModel.onIntent(GoalIntent.ContinueClicked)

        assertEquals(GoalEffect.NavigateToSchedule, viewModel.effect.first())
        assertEquals(
            TrainingGoal(FitnessGoal.GAIN_MUSCLE, FitnessLevel.INTERMEDIATE, setOf(TrainingPlace.HOME_DUMBBELLS)),
            repository.answers.first().trainingGoal,
        )
    }

    @Test
    fun `önceki cevap ekrana geri gelir`() = runTest {
        repository.saveTrainingGoal(
            TrainingGoal(FitnessGoal.CONDITIONING, FitnessLevel.BEGINNER, setOf(TrainingPlace.GYM)),
        )

        val viewModel = GoalViewModel(repository)
        advanceUntilIdle()

        assertEquals(
            GoalUiState(
                goal = FitnessGoal.CONDITIONING,
                level = FitnessLevel.BEGINNER,
                places = setOf(TrainingPlace.GYM),
                isContinueEnabled = true,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `geri dönerken verilmiş cevap da saklanır`() = runTest {
        val viewModel = GoalViewModel(repository)
        viewModel.onIntent(GoalIntent.GoalSelected(FitnessGoal.STAY_FIT))
        viewModel.onIntent(GoalIntent.LevelSelected(FitnessLevel.ADVANCED))
        viewModel.onIntent(GoalIntent.PlaceToggled(TrainingPlace.GYM))

        viewModel.onIntent(GoalIntent.BackClicked)
        advanceUntilIdle()

        assertEquals(
            TrainingGoal(FitnessGoal.STAY_FIT, FitnessLevel.ADVANCED, setOf(TrainingPlace.GYM)),
            repository.answers.first().trainingGoal,
        )
    }

    @Test
    fun `geri önceki adıma döner`() = runTest {
        val viewModel = GoalViewModel(repository)

        viewModel.onIntent(GoalIntent.BackClicked)

        assertEquals(GoalEffect.NavigateBack, viewModel.effect.first())
    }
}
