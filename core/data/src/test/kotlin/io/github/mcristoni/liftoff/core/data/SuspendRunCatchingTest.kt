package io.github.mcristoni.liftoff.core.data

import io.github.mcristoni.liftoff.core.data.util.suspendRunCatching
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SuspendRunCatchingTest {

    @Test
    fun `wraps the value on success`() = runTest {
        assertEquals(Result.success(42), suspendRunCatching { 42 })
    }

    @Test
    fun `wraps exceptions on failure`() = runTest {
        val result = suspendRunCatching { error("boom") }

        assertTrue(result.exceptionOrNull() is IllegalStateException)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows cancellation`() = runTest {
        suspendRunCatching { throw CancellationException("cancelled") }
    }
}
