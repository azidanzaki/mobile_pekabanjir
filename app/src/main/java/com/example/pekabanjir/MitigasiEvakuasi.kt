package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.MitigasidanevakuasiBinding
import com.google.firebase.auth.FirebaseAuth

class MitigasiEvakuasi : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: MitigasidanevakuasiBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = MitigasidanevakuasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backToFirst.setOnClickListener{
            val HomeIntent = Intent(this, Dashboard::class.java)
            startActivity(HomeIntent)
        }
        binding.toHome.setOnClickListener{
            val HomeIntent = Intent(this, Dashboard::class.java)
            startActivity(HomeIntent)
        }
        binding.toMitigasi.setOnClickListener{
            val Intent = Intent(this, Mitigasi::class.java)
            startActivity(Intent)
        }
        binding.toEvakuasi.setOnClickListener{
            val Intent = Intent(this, Evakuasi::class.java)
            startActivity(Intent)
        }

    }
}
