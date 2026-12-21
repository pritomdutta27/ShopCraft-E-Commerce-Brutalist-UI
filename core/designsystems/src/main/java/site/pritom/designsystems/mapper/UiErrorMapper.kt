package site.pritom.designsystems.mapper

import site.prito.dutta.core.common.NetworkError
import site.prito.dutta.core.common.NetworkException
import site.pritom.designsystems.model.UiError
import kotlin.coroutines.cancellation.CancellationException

fun Throwable.toUiError(): UiError {
    if (this is CancellationException) throw this

    val error = (this as? NetworkException)?.error
        ?: return UiError.Unexpected

    return when (error) {
        NetworkError.NoInternet -> UiError.Offline
        NetworkError.Timeout -> UiError.Timeout
        is NetworkError.Unauthorized -> UiError.SessionExpired
        is NetworkError.ServerError -> UiError.ServerUnavailable
        is NetworkError.Unknown -> UiError.Unexpected
    }
}