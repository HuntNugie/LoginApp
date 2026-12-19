package com.example.loginapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.loginapp.data.AuthRepository

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    onLoginSuccess: () -> Unit,
    onGoToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    // BARU: true selama kita menunggu balasan dari Firebase.
    // Dipakai untuk menonaktifkan tombol agar tidak diklik berulang kali.
    var isLoading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Login", style = MaterialTheme.typography.headlineMedium)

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
            label = { Text("Password") },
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
                // trim() membuang spasi di awal dan akhir (sering terbawa saat copy-paste)
                val cleanEmail = email.trim()

                if (cleanEmail.isEmpty() || password.isEmpty()) {
                    errorMessage = "Email dan password wajib diisi"
                } else {
                    errorMessage = ""
                    isLoading = true

                    // Kirim ke Firebase. Blok di bawah dijalankan SETELAH Firebase membalas.
                    authRepository.login(cleanEmail, password) { error ->
                        isLoading = false
                        if (error == null) {
                            onLoginSuccess()
                        } else {
                            errorMessage = error
                        }
                    }
                }
            },
            enabled = !isLoading,   // tombol mati selama loading
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Memproses..." else "Login")
        }

        TextButton(onClick = onGoToRegister) {
            Text("Belum punya akun? Register")
        }
    }
}