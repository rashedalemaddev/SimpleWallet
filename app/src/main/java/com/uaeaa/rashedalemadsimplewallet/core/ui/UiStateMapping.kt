package com.uaeaa.rashedalemadsimplewallet.core.ui

import com.uaeaa.rashedalemadsimplewallet.core.result.Outcome

/**
 * Converts a use-case [Outcome] into screen state the same way for every screen:
 * failure becomes [UiState.Error], an empty value [UiState.Empty], anything else
 * [UiState.Success] with the [transform]ed value.
 */
inline fun <T, E, R> Outcome<T, E>.toUiState(
    isEmpty: (T) -> Boolean,
    errorMessageRes: (E) -> Int,
    transform: (T) -> R,
): UiState<R> = when (this) {
    is Outcome.Failure -> UiState.Error(errorMessageRes(error))
    is Outcome.Success -> if (isEmpty(value)) UiState.Empty else UiState.Success(transform(value))
}
