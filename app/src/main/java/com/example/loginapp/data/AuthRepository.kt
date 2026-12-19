package com.example.loginapp.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

// Repository = kelas yang menjadi "pintu" ke sumber data.
// Tampilan (ui) cukup memanggil fungsi di sini dan tidak perlu tahu
// bahwa di belakangnya ada Firebase.
class AuthRepository {

    // FirebaseAuth.getInstance() mengambil objek Firebase Auth milik aplikasi ini.
    private val auth = FirebaseAuth.getInstance()

    // Firebase menyimpan sesi login di perangkat.
    // Selama pengguna belum logout, currentUser tetap terisi walaupun aplikasi ditutup.
    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun currentUid(): String? = auth.currentUser?.uid

    fun currentEmail(): String? = auth.currentUser?.email

    // Permintaan ke Firebase berjalan lewat internet, jadi hasilnya TIDAK langsung ada.
    // Karena itu hasilnya dikirim lewat callback onResult:
    // - null          : berhasil
    // - berisi String : pesan error untuk ditampilkan
    fun register(email: String, password: String, onResult: (String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Setelah akun dibuat, Firebase otomatis langsung login
                    onResult(null)
                } else {
                    onResult(errorMessage(task.exception))
                }
            }
    }

    fun login(email: String, password: String, onResult: (String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(null)
                } else {
                    onResult(errorMessage(task.exception))
                }
            }
    }

    fun signOut() {
        auth.signOut()
    }

    // Mengubah error Firebase menjadi pesan yang mudah dibaca.
    // "is" mengecek jenis (tipe) dari exception tersebut.
    private fun errorMessage(e: Exception?): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Password terlalu lemah (minimal 6 karakter)"
        is FirebaseAuthUserCollisionException -> "Email sudah terdaftar"
        is FirebaseAuthInvalidCredentialsException -> "Email atau password salah"
        is FirebaseAuthInvalidUserException -> "Email atau password salah"
        is FirebaseNetworkException -> "Tidak ada koneksi internet"
        else -> "Terjadi kesalahan: ${e?.localizedMessage}"
    }
}