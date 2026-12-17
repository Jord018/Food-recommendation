package com.foodrec.assistant.core

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertSame
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppDispatchersTest {
    @Test
    fun `dispatchers can be replaced for tests`() {
        val test = StandardTestDispatcher()
        val d = AppDispatchers(io = test, default = test, main = test)
        assertSame(test, d.io)
        assertSame(test, d.main)
    }
}
