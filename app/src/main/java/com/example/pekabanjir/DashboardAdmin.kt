package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle

import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.AdminBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

class DashboardAdmin:AppCompatActivity(){
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: AdminBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = AdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toPrediksi.setOnClickListener {
            val signupIntent = Intent(this, Prediksi::class.java)
            startActivity(signupIntent)
        }
        binding.toBerita.setOnClickListener {
            val signupIntent = Intent(this, BeritaAdmin::class.java)
            startActivity(signupIntent)
        }
        binding.logodshb.setOnClickListener {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val builder = android.app.AlertDialog.Builder(this)
            builder.setTitle("Konfirmasi Logout")
            builder.setMessage("Apakah Anda yakin ingin keluar?")
            builder.setPositiveButton("Ya") { _, _ ->
                logoutUser()
            }
            builder.setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }
            builder.show()
        }
    }
    private fun logoutUser() {
        val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.clear()
        editor.apply()
        val intent = Intent(this, LandingPage::class.java)
        startActivity(intent)
        finish()
    }
}