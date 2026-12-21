package site.pritom.designsystems.model


sealed interface UiError {
    data object Offline : UiError
    data object Timeout : UiError
    data object SessionExpired : UiError
    data object ServerUnavailable : UiError
    data object Unexpected : UiError
}
