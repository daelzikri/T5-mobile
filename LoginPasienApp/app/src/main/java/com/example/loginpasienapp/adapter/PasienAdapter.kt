package com.example.loginpasienapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loginpasienapp.R
import com.example.loginpasienapp.model.Pasien

class PasienAdapter : RecyclerView.Adapter<PasienAdapter.PasienViewHolder>() {

    private val listPasien = mutableListOf<Pasien>()

    fun setData(data: List<Pasien>) {
        listPasien.clear()
        listPasien.addAll(data)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PasienViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pasien, parent, false)
        return PasienViewHolder(view)
    }

    override fun onBindViewHolder(holder: PasienViewHolder, position: Int) {
        holder.bind(listPasien[position])
    }

    override fun getItemCount(): Int = listPasien.size

    class PasienViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvInisial: TextView = itemView.findViewById(R.id.tvInisial)
        private val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        private val tvTanggalLahir: TextView = itemView.findViewById(R.id.tvTanggalLahir)
        private val tvJenisKelamin: TextView = itemView.findViewById(R.id.tvJenisKelamin)
        private val tvAlamat: TextView = itemView.findViewById(R.id.tvAlamat)
        private val tvNoTelepon: TextView = itemView.findViewById(R.id.tvNoTelepon)

        fun bind(pasien: Pasien) {
            // Ambil huruf pertama nama sebagai inisial
            tvInisial.text = pasien.nama.firstOrNull()?.uppercase() ?: "?"

            tvNama.text = pasien.nama
            tvTanggalLahir.text = "Tgl Lahir  : ${pasien.tanggal_lahir}"
            tvJenisKelamin.text = "Kelamin    : ${if (pasien.jenis_kelamin == "L") "Laki-laki" else "Perempuan"}"
            tvAlamat.text = "Alamat     : ${pasien.alamat}"
            tvNoTelepon.text = "No. Telp   : ${pasien.no_telepon}"
        }
    }
}
