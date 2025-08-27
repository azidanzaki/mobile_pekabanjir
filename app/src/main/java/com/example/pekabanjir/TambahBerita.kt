package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.TambahberitaBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import models.Berita

class TambahBerita : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: TambahberitaBinding
    private lateinit var database: FirebaseDatabase
    private lateinit var beritaRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = TambahberitaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi Firebase
        database = FirebaseDatabase.getInstance()
        beritaRef = database.getReference("berita")

        binding.btnTambah.setOnClickListener {
            saveBerita()
        }

        binding.backToFirst.setOnClickListener {
            val HomeIntent = Intent(this, BeritaAdmin::class.java)
            startActivity(HomeIntent)
        }
        binding.btnBatal.setOnClickListener {
            val batal = Intent(this, BeritaAdmin::class.java)
            startActivity(batal)
        }
    }

    private fun saveBerita() {
        // Ambil data dari EditText
        val judul = binding.judulBerita.text.toString().trim()
        val tanggal = binding.tanggalBerita.text.toString().trim()
        val bulan = binding.bulanBulan.text.toString().trim()
        val tahun = binding.tahunTahun.text.toString().trim()
        val deskripsi = binding.deskripsiBerita.text.toString().trim()

        // Validasi input
        if (judul.isEmpty() || deskripsi.isEmpty() || tanggal.isEmpty() || bulan.isEmpty() || tahun.isEmpty()) {
            Toast.makeText(this, "Semua Data Harus diisi", Toast.LENGTH_SHORT).show()
            return
        }

        // Cek apakah user terautentikasi menggunakan Google
        var userId = firebaseAuth.currentUser?.uid

        if (userId == null) {
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
            userId = sharedPreferences.getString("id", null)
        }


        // Membuat ID unik untuk berita baru
        val id = beritaRef.push().key ?: return

        // Membuat objek berita
        val berita = Berita(id, judul, tanggal, bulan, tahun, deskripsi, userId.toString())

        // Menyimpan berita ke Firebase Realtime Database
        beritaRef.child(id).setValue(berita)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, "Berita berhasil disimpan", Toast.LENGTH_SHORT).show()
                    // Kosongkan input fields setelah berhasil disimpan
                    val intent = Intent(this, Berita::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Gagal menyimpan berita", Toast.LENGTH_SHORT).show()
                }
            }
    }

}
