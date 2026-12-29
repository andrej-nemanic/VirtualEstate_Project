package si.feri.virtualestate.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val isAuthEndpoint = path.endsWith("/users/login") || path.endsWith("/users/register")

        val token = if (isAuthEndpoint) null else sessionManager.currentToken
        val request = if (token != null && originalRequest.header("Authorization") == null) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(request)

        if (!isAuthEndpoint && token != null && response.code == 401) {
            sessionManager.expireSession(token)
        }

        return response
    }
}
