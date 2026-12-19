package com.example.loginapp.data

// id sekarang String karena dibuat otomatis oleh Firestore.
// createdAt dipakai untuk mengurutkan: tugas terlama di atas.
data class Todo(
    val id: String = "",
    val title: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = 0L
)