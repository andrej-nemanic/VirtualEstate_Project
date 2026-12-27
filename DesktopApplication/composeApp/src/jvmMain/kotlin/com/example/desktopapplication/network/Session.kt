package com.example.desktopapplication.network

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.desktopapplication.models.LoginRequestDto

data class AdminSession(val token: String, val name: String)

// Prijava velja samo, dokler aplikacija teče; žeton se ne zapisuje na disk.
object Session {
    var current by mutableStateOf<AdminSession?>(null)
        private set
    var notice by mutableStateOf<String?>(null)
        private set

    suspend fun login(email: String, password: String) {
        val response = ApiClient.users.login(LoginRequestDto(email, password))
        val token = response.token
        if (token.isNullOrBlank()) throw IllegalStateException("Strežnik ni vrnil žetona.")
        if (response.user?.isAdmin != true) {
            throw IllegalStateException("Dostop dovoljen samo administratorjem.")
        }
        notice = null
        current = AdminSession(token, response.user.name.orEmpty())
    }

    fun logout() {
        notice = null
        current = null
    }

    // Preverimo žeton, da zapoznel odgovor stare seje ne odjavi nove.
    fun expire(token: String) {
        if (current?.token != token) return
        notice = "Seja je potekla, prijavi se znova."
        current = null
    }
}
