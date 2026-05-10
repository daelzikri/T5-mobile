package com.example.loginpasienapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.loginpasienapp.model.LoginRequest
import com.example.loginpasienapp.network.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inisialisasi semua view
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)

        btnLogin.setOnClickListener {
            prosesLogin()
        }
    }

    private fun prosesLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Validasi input kosong
        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            etEmail.requestFocus()
            return
        }

        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            etPassword.requestFocus()
            return
        }

        // Sembunyikan error sebelumnya
        tvError.visibility = View.GONE

        // Kirim request login ke API
        lifecycleScope.launch {
            tampilkanLoading(true)

            try {
                val request = LoginRequest(email = email, password = password)
                val response = RetrofitClient.apiService.login(request)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body != null && body.success) {
                        val token = body.data?.token ?: ""
                        val namaUser = body.data?.user?.name ?: "User"

                        // Pindah ke PasienActivity, bawa token dan nama user
                        val intent = Intent(this@LoginActivity, PasienActivity::class.java)
                        intent.putExtra("TOKEN", token)
                        intent.putExtra("NAMA_USER", namaUser)
                        startActivity(intent)
                        finish() // tutup LoginActivity agar tidak bisa back
                    } else {
                        tampilkanError(body?.message ?: "Login gagal")
                    }
                } else {
                    tampilkanError("Email atau password salah")
                }

            } catch (e: Exception) {
                tampilkanError("Gagal terhubung ke server: ${e.message}")
            } finally {
                tampilkanLoading(false)
            }
        }
    }

    private fun tampilkanLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnLogin.isEnabled = !isLoading
    }

    private fun tampilkanError(pesan: String) {
        tvError.text = pesan
        tvError.visibility = View.VISIBLE
    }
}
