package si.feri.virtualestate.network

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val isAdmin: Boolean = false
)

data class UserSession(
    val token: String,
    val user: UserDto
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class ApiErrorResponse(
    val message: String? = null
)

data class HealthResponse(
    val status: String? = null,
    val database: String? = null,
    val uptime: Double? = null,
    val timestamp: String? = null
)

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val isNetworkError: Boolean = false
    ) : ApiResult<Nothing>()
}
