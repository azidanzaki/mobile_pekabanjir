package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.DetailbanjirBinding
import com.google.firebase.auth.FirebaseAuth

class DetailBanjir : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: DetailbanjirBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = DetailbanjirBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backToFirst.setOnClickListener{
            val HomeIntent = Intent(this, Berita::class.java)
            startActivity(HomeIntent)
        }
        binding.toHome.setOnClickListener{
            val HomeIntent = Intent(this, Dashboard::class.java)
            startActivity(HomeIntent)
        }

    }
}
