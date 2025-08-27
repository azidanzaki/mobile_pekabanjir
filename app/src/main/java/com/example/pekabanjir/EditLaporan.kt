package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.Dashboard
import com.example.pekabanjir.Lapor
import com.example.pekabanjir.databinding.EditlaporanBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import models.Laporan

class EditLaporan : AppCompatActivity() {

    private var laporanId: String? = null
    private var userId: String? = null
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: EditlaporanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = EditlaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)


        laporanId = intent.getStringExtra("LAPORAN_ID")
        userId = firebaseAuth.currentUser?.uid
        if (userId == null) {
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)// Jika tidak, coba ambil userId dari Realtime Database berdasarkan login manual
            userId = sharedPreferences.getString("id", null)
        }

        if (laporanId != null) {
            loadLaporanData(laporanId!!)
        } else {
            Toast.makeText(this, "Laporan tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish() // Kembali jika tidak ada ID
        }

        // Aksi klik kembali ke halaman laporan
        binding.backToFirst.setOnClickListener {
            val intent = Intent(this, Lapor::class.java)
            startActivity(intent)
        }

        // Tombol Simpan Perubahan
        binding.btnUpdate.setOnClickListener {
            val updatedJudul = binding.judulLaporan.text.toString()
            val updatedTanggal = binding.tanggalLaporan.text.toString()
            val updatedBulan = binding.bulanLaporan.text.toString()
            val updatedTahun = binding.tahunLaporan.text.toString()
            val updatedDeskripsi = binding.deskripsiLaporan.text.toString()

            if (updatedJudul.isNotEmpty() && updatedTanggal.isNotEmpty() && updatedBulan.isNotEmpty() && updatedTahun.isNotEmpty() && updatedDeskripsi.isNotEmpty() && laporanId != null && userId != null) {

                saveLaporanChanges(laporanId!!, updatedJudul, updatedTanggal, updatedBulan, updatedTahun, updatedDeskripsi, userId!!)
            } else {
                Toast.makeText(this, "Tidak Boleh Ada Form Yang Kosong", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol batal
        binding.btnBatal.setOnClickListener {
            val intent = Intent(this, Lapor::class.java)
            startActivity(intent)
        }
    }

    private fun loadLaporanData(articleId: String) {
        val database = FirebaseDatabase.getInstance()
        val articleRef = database.getReference("laporan").child(articleId)

        articleRef.get().addOnSuccessListener { snapshot ->
            val laporan = snapshot.getValue(Laporan::class.java)
            if (laporan != null) {
                // Tampilkan data artikel di form
                binding.judulLaporan.setText(laporan.judul)
                binding.tanggalLaporan.setText(laporan.tanggal)
                binding.bulanLaporan.setText(laporan.bulan)
                binding.tahunLaporan.setText(laporan.tahun)
                binding.deskripsiLaporan.setText(laporan.deskripsi)
            } else {
                Toast.makeText(this, "Laporan tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal memuat artikel", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveLaporanChanges(laporanId: String, judul: String, tanggal: String, bulan: String, tahun: String, deskripsi: String, userId: String) {
        val database = FirebaseDatabase.getInstance()
        val articleRef = database.getReference("laporan").child(laporanId)

        val updatedLaporan = Laporan(laporanId, judul, tanggal, bulan, tahun, deskripsi, userId) // Update artikel dengan data baru
        articleRef.setValue(updatedLaporan)
            .addOnSuccessListener {
                val intent = Intent(this, Lapor::class.java)
                startActivity(intent)
                Toast.makeText(this, "Laporan berhasil diperbarui", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memperbarui laporan", Toast.LENGTH_SHORT).show()
            }
    }
}
