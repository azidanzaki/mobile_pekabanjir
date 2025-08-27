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
import models.Laporan

class Lapor : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var laporanList: MutableList<Laporan>
    private lateinit var laporanAdapter: RiwayatLaporanAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lapor)
        firebaseAuth = FirebaseAuth.getInstance()
        laporanList = mutableListOf()
        laporanAdapter = RiwayatLaporanAdapter(laporanList, { laporanId ->
            deleteLaporan(laporanId)
        }, { laporanId ->
            updateLaporan(laporanId)
        })

        val btnTambahLaporan = findViewById<Button>(R.id.btn_tambah_laporan)
        val btnBack = findViewById<ImageView>(R.id.back_to_first)
        val btnHome = findViewById<ImageView>(R.id.to_home)

        recyclerView = findViewById(R.id.scrollRiwayat)

        // Inisialisasi RecyclerView
        recyclerView.adapter = laporanAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Ambil laporan dari Firebase
        getLaporan()

        btnTambahLaporan.setOnClickListener {
            val intent = Intent(this, TambahLaporan::class.java)
            startActivity(intent)
        }
        btnBack.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }
        btnHome.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }
    }

    private fun getLaporan() {
        var userId = firebaseAuth.currentUser?.uid

        if (userId == null) {
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)// Jika tidak, coba ambil userId dari Realtime Database berdasarkan login manual
            userId = sharedPreferences.getString("id", null)
        }

        val laporanRef = FirebaseDatabase.getInstance().getReference("laporan")

        // Ambil laporan berdasarkan userId
        laporanRef.orderByChild("userId").equalTo(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    for (laporanSnapshot in snapshot.children) {
                        val laporan = laporanSnapshot.getValue(Laporan::class.java)
                        laporan?.let {
                            laporanList.add(0, it) // Menambahkan laporan ke dalam list
                        }
                    }
                    laporanAdapter.notifyDataSetChanged() // Menginformasikan adapter untuk memperbarui UI
                    checkLaporanKosong() // Cek apakah list laporan kosong
                } else {
                    Log.d("LaporActivity", "Tidak ada laporan untuk idakun: $userId")
                    checkLaporanKosong() // Menangani jika tidak ada laporan
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("LaporActivity", "Gagal mengambil data laporan: ${error.message}")
            }
        })
    }

    private fun checkLaporanKosong() {
        val laporanKosong = findViewById<TextView>(R.id.riwayat_laporan_kosong)
        if (laporanList.isEmpty()) {
            laporanKosong.visibility = View.VISIBLE
        } else {
            laporanKosong.visibility = View.GONE
        }
    }

    private fun deleteLaporan(laporanId: String) {
        val laporanRef = FirebaseDatabase.getInstance().getReference("laporan")
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Konfirmasi Hapus Laporan")
        builder.setMessage("Apakah Anda yakin ingin menghapus laporan?")

        // Tombol Ya untuk menghapus laporan
        builder.setPositiveButton("Ya") { _, _ ->
            laporanRef.child(laporanId).removeValue()
                .addOnSuccessListener {
                    Log.d("LaporActivity", "Laporan $laporanId berhasil dihapus")
                    // Hapus laporan dari daftar lokal dan perbarui RecyclerView
                    laporanList.removeIf { it.id == laporanId }
                    laporanAdapter.notifyDataSetChanged()
                    checkLaporanKosong()
                }
                .addOnFailureListener { error ->
                    Log.e("LaporActivity", "Gagal menghapus laporan $laporanId: ${error.message}")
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
        val intent = Intent(this, EditLaporan::class.java)
        intent.putExtra("LAPORAN_ID", laporanId) // Kirim ID ke halaman edit
        startActivity(intent)
    }



}
