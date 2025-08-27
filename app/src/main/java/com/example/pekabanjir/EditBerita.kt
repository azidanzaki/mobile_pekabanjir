package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.Dashboard
import com.example.pekabanjir.databinding.EditberitaBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import models.Berita

class EditBerita : AppCompatActivity() {

    private var beritaId: String? = null
    private var userId: String? = null
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: EditberitaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = EditberitaBinding.inflate(layoutInflater)
        setContentView(binding.root)


        beritaId = intent.getStringExtra("BERITA_ID")
        userId = firebaseAuth.currentUser?.uid
        if (userId == null) {
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)// Jika tidak, coba ambil userId dari Realtime Database berdasarkan login manual
            userId = sharedPreferences.getString("id", null)
        }

        if (beritaId != null) {
            loadBeritaData(beritaId!!)
        } else {
            Toast.makeText(this, "Berita tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish() // Kembali jika tidak ada ID
        }

        // Aksi klik kembali ke halaman berita
        binding.backToFirst.setOnClickListener {
            val intent = Intent(this, Berita::class.java)
            startActivity(intent)
        }

        // Tombol Simpan Perubahan
        binding.btnUpdate.setOnClickListener {
            val updatedJudul = binding.judulBerita.text.toString()
            val updatedTanggal = binding.tanggalBerita.text.toString()
            val updatedBulan = binding.bulanBulan.text.toString()
            val updatedTahun = binding.tahunTahun.text.toString()
            val updatedDeskripsi = binding.deskripsiBerita.text.toString()

            if (updatedJudul.isNotEmpty() && updatedTanggal.isNotEmpty() && updatedBulan.isNotEmpty() && updatedTahun.isNotEmpty() && updatedDeskripsi.isNotEmpty() && beritaId != null && userId != null) {

                saveBeritaChanges(beritaId!!, updatedJudul, updatedTanggal, updatedBulan, updatedTahun, updatedDeskripsi, userId!!)
            } else {
                Toast.makeText(this, "Tidak Boleh Ada Form Yang Kosong", Toast.LENGTH_SHORT).show()
            }
        }

        // Tombol batal
        binding.btnBatal.setOnClickListener {
            val intent = Intent(this, Berita::class.java)
            startActivity(intent)
        }
    }

    private fun loadBeritaData(articleId: String) {
        val database = FirebaseDatabase.getInstance()
        val articleRef = database.getReference("berita").child(articleId)

        articleRef.get().addOnSuccessListener { snapshot ->
            val berita = snapshot.getValue(Berita::class.java)
            if (berita != null) {
                // Tampilkan data artikel di form
                binding.judulBerita.setText(berita.judul)
                binding.tanggalBerita.setText(berita.tanggal)
                binding.bulanBulan.setText(berita.bulan)
                binding.tahunTahun.setText(berita.tahun)
                binding.deskripsiBerita.setText(berita.deskripsi)
            } else {
                Toast.makeText(this, "Berita tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal memuat artikel", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveBeritaChanges(beritaId: String, judul: String, tanggal: String, bulan: String, tahun: String, deskripsi: String, userId: String) {
        val database = FirebaseDatabase.getInstance()
        val articleRef = database.getReference("berita").child(beritaId)

        val updateBerita = Berita(beritaId, judul, tanggal, bulan, tahun, deskripsi, userId)
        articleRef.setValue(updateBerita)
            .addOnSuccessListener {
                val intent = Intent(this, Berita::class.java)
                startActivity(intent)
                Toast.makeText(this, "Berita berhasil diperbarui", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Gagal memperbarui berita", Toast.LENGTH_SHORT).show()
            }
    }
}
