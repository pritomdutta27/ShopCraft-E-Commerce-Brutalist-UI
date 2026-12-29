package site.pritom.network

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import java.net.SocketTimeoutException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import site.prito.dutta.core.common.NetworkError
import site.prito.dutta.core.common.NetworkResult
import site.pritom.network.interceptor.NoInternetException
import site.pritom.network.utils.safeApiCall

class SafeApiCallTest {

    @Test
    fun `successful response returns api body`() = runTest {
        val body = safeApiCall { Response.success("Success") }
        assertEquals(NetworkResult.Success("Success"), body)
    }

    @Test
    fun `empty response preserves status code`() = runTest {
        val emptyResponse = safeApiCall { Response.success<String>(204, null) }
        assertEquals(
            NetworkResult.Error(NetworkError.ServerError(204, "Empty response body")),
            emptyResponse,
        )
    }

    @Test
    fun `401 status code returns for unauthorize with response body`() = runTest {
        val unauthorized401 =
            safeApiCall { Response.error<String>(401, "expired".toResponseBody()) }
        assertEquals(NetworkResult.Error(NetworkError.Unauthorized("expired")), unauthorized401)
    }

    @Test
    fun `server failure preserves with response body and status code`() = runTest {
        val serverFailure = safeApiCall { Response.error<String>(503, "busy".toResponseBody()) }
        assertEquals(NetworkResult.Error(NetworkError.ServerError(503, "busy")), serverFailure)
    }

    @Test
    fun `throw HTTP 401 returns unauthorize`() = runTest {
        val failure = HttpException(Response.error<String>(401, "expired".toResponseBody()))
        val response = safeApiCall<String> { throw failure }
        assertEquals(NetworkResult.Error(NetworkError.Unauthorized(failure.message())), response)
    }

    @Test
    fun `offline interceptor returns no internet`() = runTest {
        val noInternet = safeApiCall<String> { throw NoInternetException() }
        assertEquals(NetworkResult.Error(NetworkError.NoInternet), noInternet)
    }

    @Test
    fun `socket timeout returns timeout message`() = runTest {
        val timeout = SocketTimeoutException("Socket timeout")
        val timeOutResponse = safeApiCall<String> { throw timeout }
        assertEquals(NetworkResult.Error(NetworkError.Timeout), timeOutResponse)
    }

    @Test
    fun `security exception returns security message`() = runTest {
        val securityException = SecurityException("Security issues please check you code")
        val errorResponse = safeApiCall<String> { throw securityException }
        assertEquals(
            NetworkResult.Error(NetworkError.Unauthorized("Security error: ${securityException.localizedMessage}")),
            errorResponse,
        )
    }

    @Test
    fun `propagates coroutine cancellation`() = runTest {
        val cancellation = CancellationException("Request cancelled")

        val thrown = try {
            safeApiCall<String> { throw cancellation }
            null
        } catch (e: CancellationException) {
            e
        }
        assertSame(cancellation, thrown)
    }

}