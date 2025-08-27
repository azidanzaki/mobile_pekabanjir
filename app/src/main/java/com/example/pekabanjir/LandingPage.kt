package com.example.pekabanjir

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.LandingPageBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class LandingPage : AppCompatActivity() {
    private lateinit var firebaseRef: DatabaseReference
    private lateinit var binding: LandingPageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
        val currentUser = FirebaseAuth.getInstance().currentUser
        firebaseRef = FirebaseDatabase.getInstance().getReference("akun")

        if (currentUser != null) {
            // Pengguna sudah login dengan Google
            Log.d("MainActivity", "Login Google berhasil. UID: ${currentUser.uid}")
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
            finish()
        } else if (isLoggedIn) {
            // Logika login manual Anda
            val userId = sharedPreferences.getString("id", "")
            if (userId.isNullOrEmpty()) {
                Log.d("MainActivity", "User ID tidak ditemukan.")
                return
            }

            firebaseRef.child(userId).get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val role = snapshot.child("role").getValue(String::class.java)

                    when (role) {
                        "admin" -> {
                            val intent = Intent(this, DashboardAdmin::class.java)
                            startActivity(intent)
                            finish()
                        }
                        "member" -> {
                            val intent = Intent(this, Dashboard::class.java)
                            startActivity(intent)
                            finish()
                        }
                        else -> {
                            Log.d("MainActivity", "Role tidak valid atau tidak ditemukan.")
                        }
                    }
                } else {
                    Log.d("MainActivity", "Data pengguna tidak ditemukan di database.")
                }
            }.addOnFailureListener { exception ->
                Log.e("MainActivity", "Gagal mendapatkan data pengguna: ${exception.message}")
            }
        } else {
            // Jika tidak login, tampilkan halaman landing
            binding = LandingPageBinding.inflate(layoutInflater)
            setContentView(binding.root)

            binding.btnlogin.setOnClickListener {
                val HomeIntent = Intent(this, Login::class.java)
                startActivity(HomeIntent)
            }
            binding.btnregis.setOnClickListener {
                val HomeIntent = Intent(this, Register::class.java)
                startActivity(HomeIntent)
            }
            binding.btnExit.setOnClickListener {
                finishAffinity()
            }
        }
    }
}
