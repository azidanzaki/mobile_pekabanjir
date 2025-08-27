package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pekabanjir.EditLaporan
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import models.Berita

class BeritaAdmin : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var beritaList: MutableList<Berita>
    private lateinit var beritaAdapter: RiwayatBeritaAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.berita_admin)
        firebaseAuth = FirebaseAuth.getInstance()
        beritaList = mutableListOf()
        beritaAdapter = RiwayatBeritaAdapter(beritaList, { beritaId ->
            deleteBerita(beritaId)
        }, { beritaId ->
            updateLaporan(beritaId)
        })

        val btnTambahLaporan = findViewById<Button>(R.id.btn_tambah_berita)
        val btnBack = findViewById<ImageView>(R.id.back_to_first)
        val btnHome = findViewById<ImageView>(R.id.to_home)

        recyclerView = findViewById(R.id.scrollRiwayat)

        // Inisialisasi RecyclerView
        recyclerView.adapter = beritaAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Ambil berita dari Firebase
        getBerita()

        btnTambahLaporan.setOnClickListener {
            val intent = Intent(this, TambahBerita::class.java)
            startActivity(intent)
        }
        btnBack.setOnClickListener {
            val intent = Intent(this, DashboardAdmin::class.java)
            startActivity(intent)
        }
        btnHome.setOnClickListener {
            val intent = Intent(this, DashboardAdmin::class.java)
            startActivity(intent)
        }
    }

    private fun getBerita() {
        var userId = firebaseAuth.currentUser?.uid

        if (userId == null) {
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)// Jika tidak, coba ambil userId dari Realtime Database berdasarkan login manual
            userId = sharedPreferences.getString("id", null)
        }

        val beritaRef = FirebaseDatabase.getInstance().getReference("berita")

        // Ambil laporan berdasarkan userId
        beritaRef.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (beritaSnapshot in snapshot.children) {
                        val laporan = beritaSnapshot.getValue(Berita::class.java)
                        laporan?.let {
                            beritaList.add(0, it) // Menambahkan berita ke dalam list
                        }
                    }
                    beritaAdapter.notifyDataSetChanged() // Menginformasikan adapter untuk memperbarui UI
                    checkBeritaKosong() // Cek apakah list laporan kosong
                } else {
                    Log.d("BeritaAdmin", "Tidak ada laporan untuk idakun: $userId")
                    checkBeritaKosong() // Menangani jika tidak ada laporan
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("BeritaAdmin", "Gagal mengambil data laporan: ${error.message}")
            }
        })
    }

    private fun checkBeritaKosong() {
        val beritaKosong = findViewById<TextView>(R.id.riwayat_berita_kosong)
        if (beritaList.isEmpty()) {
            beritaKosong.visibility = View.VISIBLE
        } else {
            beritaKosong.visibility = View.GONE
        }
    }

    private fun deleteBerita(beritaId: String) {
        val beritaRef = FirebaseDatabase.getInstance().getReference("berita")
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Konfirmasi Hapus Berita")
        builder.setMessage("Apakah Anda yakin ingin menghapus berita ini?")

        // Tombol Ya untuk menghapus laporan
        builder.setPositiveButton("Ya") { _, _ ->
            beritaRef.child(beritaId).removeValue()
                .addOnSuccessListener {
                    Log.d("BeritaAdmin", "Laporan $beritaId berhasil dihapus")
                    // Hapus laporan dari daftar lokal dan perbarui RecyclerView
                    beritaList.removeIf { it.id == beritaId }
                    beritaAdapter.notifyDataSetChanged()
                    checkBeritaKosong()
                }
                .addOnFailureListener { error ->
                    Log.e("BeritaAdmin", "Gagal menghapus berita $beritaId: ${error.message}")
                }
        }

        // Tombol Tidak untuk membatalkan
        builder.setNegativeButton("Tidak") { dialog, _ ->
            dialog.dismiss()
        }

        // Tampilkan dialog
        builder.show()
    }
    private fun updateLaporan(laporanId: String) {
        val intent = Intent(this, EditBerita::class.java)
        intent.putExtra("BERITA_ID", laporanId) // Kirim ID ke halaman edit
        startActivity(intent)
    }



}
