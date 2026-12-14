package com.uaeaa.rashedalemadsimplewallet.core.result

import kotlin.coroutines.cancellation.CancellationException

/**
 * Result of an operation that can fail with a typed, expected error [E].
 * Unexpected exceptions are converted to an [E] at the data layer boundary.
 */
sealed interface Outcome<out T, out E> {
    data class Success<out T>(val value: T) : Outcome<T, Nothing>
    data class Failure<out E>(val error: E) : Outcome<Nothing, E>
}

/**
 * Runs [block] and wraps its result, converting any exception (except coroutine cancellation,
 * which must propagate) into a typed error with [mapError].
 */
inline fun <T, E> outcomeOf(mapError: (Exception) -> E, block: () -> T): Outcome<T, E> =
    try {
        Outcome.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Outcome.Failure(mapError(e))
    }
