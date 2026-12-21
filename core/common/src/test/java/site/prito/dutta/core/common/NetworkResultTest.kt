package site.prito.dutta.core.common

import org.junit.Test

import org.junit.Assert.*
import java.net.SocketTimeoutException

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */

class NetworkResultTest {

    @Test
    fun `getOrThrow preserves structured network error`() {
        val result: NetworkResult<String> = NetworkResult.Error(NetworkError.NoInternet)

        val exception = assertThrows(
            NetworkException::class.java
        ) {
            result.getOrThrow()
        }

        assertEquals(
            NetworkError.NoInternet,
            exception.error
        )
    }

    @Test
    fun `getOrThrow preserves original exception`() {
        val original = SocketTimeoutException("Timeout")

        val result: NetworkResult<String> =
            NetworkResult.Error(
                error = NetworkError.Timeout,
                cause = original
            )

        val exception = assertThrows(
            NetworkException::class.java
        ) {
            result.getOrThrow()
        }

        assertSame(original, exception.cause)
        assertEquals(NetworkError.Timeout, exception.error)
    }


}