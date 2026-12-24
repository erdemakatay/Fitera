package com.fitera.app.ui.onboarding.aboutyou

import com.fitera.app.data.model.AboutYou
import com.fitera.app.data.model.OnboardingAnswers
import com.fitera.app.data.model.Sex
import com.fitera.app.data.model.WeeklySchedule
import com.fitera.app.data.onboarding.InMemoryOnboardingRepository
import com.fitera.app.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Calendar

private const val WeightTolerance = 0.001

@OptIn(ExperimentalCoroutinesApi::class)
class AboutYouViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = InMemoryOnboardingRepository()
    private val currentYear = Calendar.getInstance().get(Calendar.YEAR)

    @Test
    fun `önce cinsiyet sorulur, seçilmeden devam edilmez`() {
        val viewModel = AboutYouViewModel(repository)

        viewModel.onIntent(AboutYouIntent.ContinueClicked)

        val state = viewModel.uiState.value
        assertEquals(AboutYouQuestion.SEX, state.question)
        assertNull(state.sex)
        assertFalse(state.isContinueEnabled)

        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.FEMALE))
        assertTrue(viewModel.uiState.value.isContinueEnabled)
    }

    @Test
    fun `devam ettikçe sorular sırayla gelir`() {
        val viewModel = AboutYouViewModel(repository)
        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.MALE))

        val seen = List(3) {
            viewModel.onIntent(AboutYouIntent.ContinueClicked)
            viewModel.uiState.value.question
        }

        assertEquals(listOf(AboutYouQuestion.BIRTH_YEAR, AboutYouQuestion.HEIGHT, AboutYouQuestion.WEIGHT), seen)
        assertTrue(viewModel.uiState.value.isContinueEnabled)
    }

    @Test
    fun `geri önceki soruya döner, ilk soruda yerinde kalır`() {
        val viewModel = AboutYouViewModel(repository)
        viewModel.answerUntil(AboutYouQuestion.HEIGHT, Sex.MALE)

        viewModel.onIntent(AboutYouIntent.BackClicked)
        assertEquals(AboutYouQuestion.BIRTH_YEAR, viewModel.uiState.value.question)

        viewModel.onIntent(AboutYouIntent.BackClicked)
        viewModel.onIntent(AboutYouIntent.BackClicked)
        assertEquals(AboutYouQuestion.SEX, viewModel.uiState.value.question)
        assertEquals(Sex.MALE, viewModel.uiState.value.sex)
    }

    @Test
    fun `doğum yılı 90 ile 16 yaş arasından seçilir, 26 yaştan başlar`() {
        val state = AboutYouViewModel(repository).uiState.value

        assertEquals(currentYear - 90..currentYear - 16, state.birthYears)
        assertEquals(currentYear - 26, state.birthYear)
        assertEquals(26, state.age)
    }

    @Test
    fun `doğum yılı değişince yaş güncellenir`() {
        val viewModel = AboutYouViewModel(repository)

        viewModel.onIntent(AboutYouIntent.BirthYearChanged(currentYear - 40))

        assertEquals(currentYear - 40, viewModel.uiState.value.birthYear)
        assertEquals(40, viewModel.uiState.value.age)
    }

    @Test
    fun `boy ve kilo cinsiyetin orta değerinden başlar`() {
        val viewModel = AboutYouViewModel(repository)

        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.FEMALE))
        assertEquals(165, viewModel.uiState.value.heightCm)
        assertEquals(60.0, viewModel.uiState.value.weightKg, WeightTolerance)

        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.MALE))
        assertEquals(175, viewModel.uiState.value.heightCm)
        assertEquals(75.0, viewModel.uiState.value.weightKg, WeightTolerance)
    }

    @Test
    fun `kilo seçilene kadar başlangıç kilosu boyu izler`() {
        val viewModel = AboutYouViewModel(repository)
        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.MALE))

        viewModel.onIntent(AboutYouIntent.HeightChanged(195))
        assertEquals(93.0, viewModel.uiState.value.weightKg, WeightTolerance)

        viewModel.onIntent(AboutYouIntent.WeightChanged(101.5))
        viewModel.onIntent(AboutYouIntent.HeightChanged(190))
        assertEquals(101.5, viewModel.uiState.value.weightKg, WeightTolerance)
    }

    @Test
    fun `cinsiyet değişince seçilen boy ve kilo sıfırlanır, aynısı seçilince kalır`() {
        val viewModel = AboutYouViewModel(repository)
        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.MALE))
        viewModel.onIntent(AboutYouIntent.HeightChanged(188))
        viewModel.onIntent(AboutYouIntent.WeightChanged(90.0))

        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.MALE))
        assertEquals(188, viewModel.uiState.value.heightCm)
        assertEquals(90.0, viewModel.uiState.value.weightKg, WeightTolerance)

        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.FEMALE))
        assertEquals(165, viewModel.uiState.value.heightCm)
        assertEquals(60.0, viewModel.uiState.value.weightKg, WeightTolerance)
    }

    @Test
    fun `figür kilo seçilene kadar orta bedendir, sonra kiloyla genişler ve incelir`() {
        val viewModel = AboutYouViewModel(repository)
        viewModel.onIntent(AboutYouIntent.SexSelected(Sex.FEMALE))
        viewModel.onIntent(AboutYouIntent.HeightChanged(171))
        assertEquals(0f, viewModel.uiState.value.bodyMass, 0f)

        val masses = listOf(30.0, 45.0, 55.0, 80.0, 110.0, 300.0).map { weight ->
            viewModel.onIntent(AboutYouIntent.WeightChanged(weight))
            viewModel.uiState.value.bodyMass
        }

        assertEquals(masses.sorted(), masses)
        assertTrue("$masses", masses.first() >= -0.2f && masses[2] < 0f)
        assertTrue("$masses", masses[3] > 0f && masses.last() <= 1f)
    }

    @Test
    fun `son sorudan sonra cevaplar saklanır ve hedefe geçilir`() = runTest {
        val viewModel = AboutYouViewModel(repository)
        viewModel.answerUntil(AboutYouQuestion.WEIGHT, Sex.FEMALE)
        viewModel.onIntent(AboutYouIntent.BirthYearChanged(1998))
        viewModel.onIntent(AboutYouIntent.HeightChanged(168))
        viewModel.onIntent(AboutYouIntent.WeightChanged(61.5))

        viewModel.onIntent(AboutYouIntent.ContinueClicked)

        assertEquals(AboutYouEffect.NavigateToGoal, viewModel.effect.first())
        assertEquals(
            AboutYou(sex = Sex.FEMALE, birthYear = 1998, heightCm = 168, weightKg = 61.5),
            repository.answers.first().aboutYou,
        )
    }

    @Test
    fun `yeni ilk kurulum önceki cevapları siler`() = runTest {
        repository.saveWeeklySchedule(WeeklySchedule(daysPerWeek = 5, minutesPerSession = 90))

        AboutYouViewModel(repository)
        advanceUntilIdle()

        assertEquals(OnboardingAnswers(), repository.answers.first())
    }

    private fun AboutYouViewModel.answerUntil(question: AboutYouQuestion, sex: Sex) {
        onIntent(AboutYouIntent.SexSelected(sex))
        while (uiState.value.question != question) {
            val before = uiState.value.question
            onIntent(AboutYouIntent.ContinueClicked)
            check(uiState.value.question != before) { "$before sorusundan ilerlenemedi" }
        }
    }
}
