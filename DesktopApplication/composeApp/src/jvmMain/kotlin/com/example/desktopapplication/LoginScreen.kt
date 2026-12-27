package com.example.desktopapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.desktopapplication.network.Session
import com.example.desktopapplication.network.extractApiErrorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun LoginScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(Session.notice) }
    var isLoggingIn by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit() {
        if (isLoggingIn) return
        if (email.isBlank() || password.isBlank()) {
            error = "E-pošta in geslo sta obvezna."
            return
        }
        isLoggingIn = true
        error = null
        scope.launch {
            try {
                Session.login(email.trim(), password)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = extractApiErrorMessage(e, "Napaka pri prijavi")
            } finally {
                isLoggingIn = false
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)),
        contentAlignment = Alignment.Center
    ) {
        Card(elevation = 4.dp, modifier = Modifier.width(400.dp)) {
            Column(Modifier.padding(32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Prijava", style = MaterialTheme.typography.h5, fontWeight = FontWeight.Bold)
                Text("Dostop imajo samo administratorji.", color = Color(0xFF6B7280))
                StyledTextField(email, { email = it }, "E-pošta")
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Geslo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() })
                )
                error?.let { Text(it, color = Color(0xFFC0392B)) }
                ActionButton(
                    text = if (isLoggingIn) "Prijavljam..." else "Prijava",
                    onClick = { submit() },
                    enabled = !isLoggingIn
                )
            }
        }
    }
}
