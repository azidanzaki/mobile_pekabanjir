package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.NotifikasiyesBinding
import com.google.firebase.auth.FirebaseAuth

class PrediksiYes : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: NotifikasiyesBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = NotifikasiyesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toHome.setOnClickListener{
            val HomeIntent = Intent(this, DashboardAdmin::class.java)
            startActivity(HomeIntent)
        }

        binding.toKelolaPrediksi.setOnClickListener{
            val intent = Intent(this, Berita::class.java)
            startActivity(intent)
        }
    }
}
