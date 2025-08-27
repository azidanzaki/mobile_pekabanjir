package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.NotifikasinoBinding
import com.google.firebase.auth.FirebaseAuth

class PrediksiNo : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: NotifikasinoBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = NotifikasinoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toHome.setOnClickListener{
            val HomeIntent = Intent(this, DashboardAdmin::class.java)
            startActivity(HomeIntent)
        }

        binding.btnPrediksiLagiNo.setOnClickListener{
            val HomeIntent = Intent(this, Prediksi::class.java)
            startActivity(HomeIntent)
        }
        binding.toKelolaPrediksi.setOnClickListener{
            val intent = Intent(this, Berita::class.java)
            startActivity(intent)
        }
    }
}
