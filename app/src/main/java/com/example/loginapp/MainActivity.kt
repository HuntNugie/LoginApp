package com.example.loginapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.example.loginapp.navigation.AppNavigation

// MainActivity adalah pintu masuk aplikasi.
// Tugasnya hanya memasang tampilan. Semua logika halaman ada di AppNavigation.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent: menentukan tampilan yang dipasang pada activity ini
        setContent {
            // MaterialTheme memberi gaya (warna, font) bawaan Material Design
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}