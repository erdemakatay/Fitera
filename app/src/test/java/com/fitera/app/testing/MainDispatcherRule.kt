package com.fitera.app.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * ViewModel testlerinde `Dispatchers.Main`'i [testDispatcher] ile değiştirir
 * (bkz. docs/mvi/mvi-viewmodel-rules.md §8).
 *
 * Kullanım:
 * ```
 * @get:Rule val mainDispatcherRule = MainDispatcherRule()
 *
 * @Test fun ornek() = runTest { ... }
 * ```
 * `runTest`, Main'e kurulmuş [TestDispatcher]'ın zamanlayıcısını kullanır; böylece
 * `viewModelScope` içindeki işler `advanceUntilIdle()` ile ilerletilebilir.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val testDispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {

    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
