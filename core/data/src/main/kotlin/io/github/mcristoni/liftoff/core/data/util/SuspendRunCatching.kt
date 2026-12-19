package io.github.mcristoni.liftoff.core.data.util

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching], but lets [CancellationException] through so that
 * cancelling the calling coroutine still works.
 */
suspend inline fun <T> suspendRunCatching(crossinline block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (@Suppress("TooGenericExceptionCaught") throwable: Throwable) {
    Result.failure(throwable)
}
