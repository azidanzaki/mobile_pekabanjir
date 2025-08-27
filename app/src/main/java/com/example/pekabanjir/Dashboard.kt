package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.util.Log

import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.DashboardBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

class Dashboard:AppCompatActivity(){
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: DashboardBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = DashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toBerita.setOnClickListener {
            val signupIntent = Intent(this, Berita::class.java)
            startActivity(signupIntent)
        }
        binding.toLapor.setOnClickListener {
            val signupIntent = Intent(this, Lapor::class.java)
            startActivity(signupIntent)
        }
        binding.toMitigasi.setOnClickListener {
            val signupIntent = Intent(this, MitigasiEvakuasi::class.java)
            startActivity(signupIntent)
        }
        binding.logodshb.setOnClickListener {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val builder = android.app.AlertDialog.Builder(this)
            builder.setTitle("Konfirmasi Logout")
            builder.setMessage("Apakah Anda yakin ingin keluar?")

            // Tombol Ya untuk menghapus laporan
            builder.setPositiveButton("Ya") { _, _ ->
                if (currentUser != null) {
                    // Logout dari Firebase Authentication
                    FirebaseAuth.getInstance().signOut()

                    // Logout dari Google Sign-In
                    val googleSignInClient = GoogleSignIn.getClient(this, GoogleSignInOptions.DEFAULT_SIGN_IN)
                    googleSignInClient.signOut().addOnCompleteListener { task ->
                        // Arahkan ke halaman LandingPage setelah logout
                        val intent = Intent(this, LandingPage::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    }
                } else {
                    // Jika login manual (bukan Google)
                    logoutUser()
                }
            }

            // Tombol Tidak untuk membatalkan
            builder.setNegativeButton("Tidak") { dialog, _ ->
                dialog.dismiss()
            }

            // Tampilkan dialog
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