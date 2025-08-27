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

class Berita : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var beritaList: MutableList<Berita>
    private lateinit var beritaAdapter: BeritaAdapter
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.berita)
        firebaseAuth = FirebaseAuth.getInstance()
        beritaList = mutableListOf()
        beritaAdapter = BeritaAdapter(beritaList)

        val btnBack = findViewById<ImageView>(R.id.back_to_first)
        val btnHome = findViewById<ImageView>(R.id.to_home)

        recyclerView = findViewById(R.id.scrollRiwayat)

        // Inisialisasi RecyclerView
        recyclerView.adapter = beritaAdapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Ambil berita dari Firebase
        getBerita()

        btnBack.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }
        btnHome.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }
    }

    private fun getBerita() {
        val beritaRef = FirebaseDatabase.getInstance().getReference("berita")

        // Ambil semua berita tanpa memfilter userId
        beritaRef.addListenerForSingleValueEvent(object : ValueEventListener {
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
                    Log.d("BeritaAdmin", "Tidak ada berita yang tersedia")
                    checkBeritaKosong() // Menangani jika tidak ada berita
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("BeritaAdmin", "Gagal mengambil data berita: ${error.message}")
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
}
