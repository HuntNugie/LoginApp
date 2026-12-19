package com.example.loginapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.loginapp.data.Todo
import com.example.loginapp.data.TodoRepository

@Composable
fun DashboardScreen(
    uid: String,
    email: String,
    todoRepository: TodoRepository,
    onLogout: () -> Unit
) {
    // PERUBAHAN PENTING dibanding versi lokal:
    // dulu kita memegang mutableStateListOf dan mengubahnya sendiri.
    // Sekarang sumber kebenaran ada di Firestore. Kita cukup menampung
    // kiriman terbaru dari listener, dalam bentuk List biasa.
    var todos by remember { mutableStateOf<List<Todo>>(emptyList()) }

    // false sampai data pertama datang dari server (untuk teks "Memuat...")
    var isLoaded by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }
    var newTitle by rememberSaveable { mutableStateOf("") }

    // DisposableEffect: kode "efek samping" yang terikat pada siklus hidup tampilan.
    // - Blok utama berjalan saat tampilan MUNCUL  -> mulai berlangganan data.
    // - onDispose berjalan saat tampilan HILANG   -> batalkan langganan.
    // Tanpa onDispose, listener tetap hidup setelah logout dan menimbulkan error.
    // (uid) = kunci: jika uid berganti, efek dijalankan ulang.
    DisposableEffect(uid) {
        val registration = todoRepository.listen(
            uid = uid,
            onChange = { list ->
                todos = list          // ganti isi dengan data terbaru
                isLoaded = true
                errorMessage = ""
            },
            onError = { message ->
                errorMessage = message
                isLoaded = true
            }
        )

        onDispose { registration.remove() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Selamat datang, $email!",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onLogout) {
                Text("Logout")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${todos.size} tugas",
            style = MaterialTheme.typography.bodyMedium
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMessage, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== CREATE =====
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Tugas baru") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    if (newTitle.isNotBlank()) {
                        // Kita TIDAK menambah ke list sendiri.
                        // Cukup kirim ke Firestore, lalu listener di atas
                        // otomatis mengirim list terbaru (termasuk tugas ini).
                        todoRepository.add(uid, newTitle.trim()) { message ->
                            errorMessage = message
                        }
                        newTitle = ""
                    }
                }
            ) {
                Text("Tambah")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== READ =====
        // when tanpa argumen: kondisi diperiksa dari atas, yang pertama benar dipakai
        when {
            !isLoaded -> Text("Memuat data...")
            todos.isEmpty() -> Text("Belum ada tugas. Tambahkan tugas pertamamu!")
            else -> LazyColumn {
                items(todos, key = { it.id }) { todo ->
                    TodoItem(todo = todo)
                }
            }
        }
    }
}

@Composable
fun TodoItem(todo: Todo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = todo.title,
            modifier = Modifier.padding(16.dp)
        )
    }
}