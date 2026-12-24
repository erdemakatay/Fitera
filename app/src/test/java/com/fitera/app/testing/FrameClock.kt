package com.fitera.app.testing

import androidx.compose.runtime.BroadcastFrameClock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime

private const val FrameMillis = 16L

@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.frameClock(): BroadcastFrameClock {
    val clock = BroadcastFrameClock()
    backgroundScope.launch {
        while (true) {
            delay(FrameMillis)
            clock.sendFrame(currentTime * 1_000_000L)
        }
    }
    return clock
}
