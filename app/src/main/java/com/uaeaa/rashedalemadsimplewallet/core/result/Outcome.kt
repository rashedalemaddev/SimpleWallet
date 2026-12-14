package com.uaeaa.rashedalemadsimplewallet.core.result

/**
 * Result of an operation that can fail with a typed, expected error [E].
 * Unexpected exceptions are converted to an [E] at the data layer boundary.
 */
sealed interface Outcome<out T, out E> {
    data class Success<out T>(val value: T) : Outcome<T, Nothing>
    data class Failure<out E>(val error: E) : Outcome<Nothing, E>
}
