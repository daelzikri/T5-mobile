package com.example.loginpasienapp

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loginpasienapp.adapter.PasienAdapter
import com.example.loginpasienapp.network.RetrofitClient
import kotlinx.coroutines.launch

class PasienActivity : AppCompatActivity() {

    private lateinit var tvNamaUser: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var rvPasien: RecyclerView
    private lateinit var adapter: PasienAdapter

    private var token: String = ""
    private var namaUser: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pasien)

        // Ambil data dari Intent (dikirim dari LoginActivity)
        token = intent.getStringExtra("TOKEN") ?: ""
        namaUser = intent.getStringExtra("NAMA_USER") ?: "User"

        // Inisialisasi view
        tvNamaUser = findViewById(R.id.tvNamaUser)
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        rvPasien = findViewById(R.id.rvPasien)

        // Tampilkan nama user di header
        tvNamaUser.text = "Selamat datang, $namaUser"

        // Setup RecyclerView
        adapter = PasienAdapter()
        rvPasien.layoutManager = LinearLayoutManager(this)
        rvPasien.adapter = adapter

        // Validasi token sebelum request
        if (token.isEmpty()) {
            tampilkanError("Token tidak valid, silakan login ulang")
            return
        }

        // Ambil data pasien dari API
        muatDataPasien()
    }

    private fun muatDataPasien() {
        lifecycleScope.launch {
            tampilkanLoading(true)
            tvError.visibility = View.GONE

            try {
                // Token dikirim dalam format "Bearer {token}"
                val bearerToken = "Bearer $token"
                val response = RetrofitClient.apiService.getPasien(bearerToken)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body != null && body.success) {
                        val listPasien = body.data ?: emptyList()

                        if (listPasien.isEmpty()) {
                            tampilkanError("Belum ada data pasien")
                        } else {
                            adapter.setData(listPasien)
                        }
                    } else {
                        tampilkanError(body?.message ?: "Gagal mengambil data pasien")
                    }
                } else if (response.code() == 401) {
                    tampilkanError("Sesi habis, silakan login ulang")
                } else {
                    tampilkanError("Error: ${response.code()}")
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
    }

    private fun tampilkanError(pesan: String) {
        tvError.text = pesan
        tvError.visibility = View.VISIBLE
    }
}
