package com.example.loginapp.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.loginapp.data.AuthRepository
import com.example.loginapp.data.TodoRepository
import com.example.loginapp.ui.DashboardScreen
import com.example.loginapp.ui.LoginScreen
import com.example.loginapp.ui.RegisterScreen

enum class Screen {
    LOGIN, REGISTER, DASHBOARD
}

@Composable
fun AppNavigation() {
    val authRepository = remember { AuthRepository() }
    val todoRepository = remember { TodoRepository() }

    var currentScreen by rememberSaveable {
        mutableStateOf(
            if (authRepository.isLoggedIn()) Screen.DASHBOARD else Screen.LOGIN
        )
    }

    // Dashboard butuh uid. Jika karena suatu hal uid kosong (tidak ada sesi),
    // paksa tampilkan Login agar aplikasi tidak crash.
    val uid = authRepository.currentUid()
    val screenToShow =
        if (currentScreen == Screen.DASHBOARD && uid == null) Screen.LOGIN else currentScreen

    Surface(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        when (screenToShow) {
            Screen.LOGIN -> LoginScreen(
                authRepository = authRepository,
                onLoginSuccess = { currentScreen = Screen.DASHBOARD },
                onGoToRegister = { currentScreen = Screen.REGISTER }
            )

            Screen.REGISTER -> RegisterScreen(
                authRepository = authRepository,
                onRegisterSuccess = { currentScreen = Screen.DASHBOARD },
                onGoToLogin = { currentScreen = Screen.LOGIN }
            )

            Screen.DASHBOARD -> DashboardScreen(
                uid = uid ?: "",
                email = authRepository.currentEmail() ?: "",
                todoRepository = todoRepository,
                onLogout = {
                    authRepository.signOut()
                    currentScreen = Screen.LOGIN
                }
            )
        }
    }
}