package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.TambahlaporanBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import models.Laporan

class TambahLaporan : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: TambahlaporanBinding
    private lateinit var database: FirebaseDatabase
    private lateinit var laporanRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = TambahlaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi Firebase
        database = FirebaseDatabase.getInstance()
        laporanRef = database.getReference("laporan")

        binding.btnTambah.setOnClickListener {
            saveLaporan()
        }

        binding.backToFirst.setOnClickListener {
            val HomeIntent = Intent(this, Lapor::class.java)
            startActivity(HomeIntent)
        }
        binding.btnBatal.setOnClickListener {
            val batal = Intent(this, Lapor::class.java)
            startActivity(batal)
        }
    }

    private fun saveLaporan() {
        // Ambil data dari EditText
        val judul = binding.judulLaporan.text.toString().trim()
        val tanggal = binding.tanggalLaporan.text.toString().trim()
        val bulan = binding.bulanLaporan.text.toString().trim()
        val tahun = binding.tahunLaporan.text.toString().trim()
        val deskripsi = binding.deskripsiLaporan.text.toString().trim()

        // Validasi input
        if (judul.isEmpty() || deskripsi.isEmpty() || tanggal.isEmpty() || bulan.isEmpty() || tahun.isEmpty()) {
            Toast.makeText(this, "Semua Data Harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        // Cek apakah user terautentikasi menggunakan Google
        var userId = firebaseAuth.currentUser?.uid

        if (userId == null) {
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)// Jika tidak, coba ambil userId dari Realtime Database berdasarkan login manual
            userId = sharedPreferences.getString("id", null)
        }


        // Membuat ID unik untuk laporan baru
        val id = laporanRef.push().key ?: return

        // Membuat objek laporan
        val laporan = Laporan(id, judul, tanggal, bulan, tahun, deskripsi, userId.toString())

        // Menyimpan laporan ke Firebase Realtime Database
        laporanRef.child(id).setValue(laporan)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Laporan berhasil disimpan", Toast.LENGTH_SHORT).show()
                    // Kosongkan input fields setelah berhasil disimpan
                    val intent = Intent(this, Lapor::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Gagal menyimpan laporan", Toast.LENGTH_SHORT).show()
                }
            }
    }

}
