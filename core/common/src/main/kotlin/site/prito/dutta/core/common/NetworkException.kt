package site.prito.dutta.core.common

class NetworkException(
    val error: NetworkError,
    cause: Throwable? = null
) : Exception(error.toString(), cause)