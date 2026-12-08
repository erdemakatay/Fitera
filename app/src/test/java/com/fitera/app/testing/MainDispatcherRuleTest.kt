package com.fitera.app.testing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRuleTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `Main uzerinde baslatilan is test zamanlayicisiyla ilerletilir`() = runTest {
        var ran = false
        // viewModelScope ile aynı dispatcher: Dispatchers.Main.immediate.
        CoroutineScope(Dispatchers.Main.immediate).launch { ran = true }

        assertFalse("StandardTestDispatcher işi kuyrukta tutmalı", ran)
        advanceUntilIdle()
        assertTrue("advanceUntilIdle sonrası iş çalışmış olmalı", ran)
    }
}
