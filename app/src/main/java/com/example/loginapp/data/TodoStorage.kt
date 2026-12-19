package com.example.loginapp.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Kelas ini mengurus penyimpanan dan pembacaan daftar todo.
// Sama seperti UserStorage, tampilan tidak perlu tahu cara penyimpanannya.
class TodoStorage(context: Context) {

    private val prefs = context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)

    // Setiap user punya daftar todo sendiri, dibedakan lewat key.
    // Contoh: user "budi" memakai key "todos_budi".
    private fun keyFor(username: String) = "todos_$username"

    // READ: baca teks JSON dari penyimpanan, lalu ubah menjadi List<Todo>.
    fun getAll(username: String): List<Todo> {
        // getString() mengembalikan String? (null jika belum pernah ada data).
        // "?: return emptyList()" artinya: jika sebelah kiri null,
        // langsung keluar dari fungsi dan kembalikan list kosong.
        val json = prefs.getString(keyFor(username), null) ?: return emptyList()

        val array = JSONArray(json)
        val result = mutableListOf<Todo>()

        // 0 until array.length() = indeks 0 sampai (jumlah - 1)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Todo(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    isDone = obj.getBoolean("isDone")
                )
            )
        }
        return result
    }

    // Simpan seluruh daftar: ubah setiap Todo menjadi objek JSON,
    // kumpulkan dalam satu array, lalu simpan array itu sebagai String.
    fun saveAll(username: String, todos: List<Todo>) {
        val array = JSONArray()

        for (todo in todos) {
            val obj = JSONObject()
            obj.put("id", todo.id)
            obj.put("title", todo.title)
            obj.put("isDone", todo.isDone)
            array.put(obj)
        }

        // array.toString() menghasilkan teks JSON seperti contoh di atas
        prefs.edit().putString(keyFor(username), array.toString()).apply()
    }
}