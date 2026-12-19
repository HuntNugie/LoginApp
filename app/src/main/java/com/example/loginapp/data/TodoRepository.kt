package com.example.loginapp.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class TodoRepository {

    // Objek untuk berbicara dengan Firestore
    private val db = FirebaseFirestore.getInstance()

    // Alamat collection todo milik satu pengguna: users/{uid}/todos
    private fun todosOf(uid: String) =
        db.collection("users").document(uid).collection("todos")

    // ===== CREATE =====
    // Satu dokumen = satu Map berisi field dan nilainya.
    // Dokumen baru mendapat id acak otomatis dari Firestore.
    fun add(uid: String, title: String, onError: (String) -> Unit) {
        val data = hashMapOf<String, Any>(
            "title" to title,
            "isDone" to false,
            "createdAt" to System.currentTimeMillis()
        )

        todosOf(uid)
            .add(data)
            .addOnFailureListener { e ->
                onError(e.localizedMessage ?: "Gagal menambah tugas")
            }
    }

    // ===== READ (realtime) =====
    // Berbeda dengan SharedPreferences yang dibaca sekali,
    // addSnapshotListener "berlangganan" ke data. Setiap kali isi collection
    // berubah (dari aplikasi ini, perangkat lain, atau console),
    // blok di bawah dijalankan lagi dengan data terbaru.
    //
    // Mengembalikan ListenerRegistration, yaitu "tiket langganan"
    // yang harus dibatalkan (remove) saat tidak dibutuhkan lagi.
    fun listen(
        uid: String,
        onChange: (List<Todo>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration {
        return todosOf(uid)
            .orderBy("createdAt")   // urutkan dari yang terlama
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Gagal memuat data")
                } else if (snapshot != null) {
                    // Ubah setiap dokumen Firestore menjadi objek Todo.
                    // "?:" memberi nilai cadangan jika field tidak ada.
                    val list = snapshot.documents.map { doc ->
                        Todo(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            isDone = doc.getBoolean("isDone") ?: false,
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    }
                    onChange(list)
                }
            }
    }
}