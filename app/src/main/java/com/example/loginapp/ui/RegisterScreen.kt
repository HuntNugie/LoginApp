package com.example.loginapp.ui

import android.util.Patterns
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.loginapp.data.AuthRepository

@Composable
fun RegisterScreen(
    authRepository: AuthRepository,
    onRegisterSuccess: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Register", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (minimal 6 karakter)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Konfirmasi Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val cleanEmail = email.trim()

                // Validasi di sisi aplikasi dulu, supaya tidak membuang permintaan internet
                if (cleanEmail.isEmpty() || password.isEmpty()) {
                    errorMessage = "Semua kolom wajib diisi"
                } else if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                    // Patterns.EMAIL_ADDRESS: pola format email bawaan Android
                    errorMessage = "Format email tidak valid"
                } else if (password.length < 6) {
                    errorMessage = "Password minimal 6 karakter"
                } else if (password != confirmPassword) {
                    errorMessage = "Konfirmasi password tidak sama"
                } else {
                    errorMessage = ""
                    isLoading = true

                    authRepository.register(cleanEmail, password) { error ->
                        isLoading = false
                        if (error == null) {
                            Toast.makeText(context, "Registrasi berhasil", Toast.LENGTH_SHORT).show()
                            // Firebase sudah otomatis login, jadi langsung ke Dashboard
                            onRegisterSuccess()
                        } else {
                            errorMessage = error
                        }
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Memproses..." else "Register")
        }

        TextButton(onClick = onGoToLogin) {
            Text("Sudah punya akun? Login")
        }
    }
}