package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Welcome : AppCompatActivity() {

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firebaseRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        firebaseAuth = FirebaseAuth.getInstance()
        val user = firebaseAuth.currentUser

        if (user != null) {
            // Login menggunakan Google
            val email = user.email ?: ""
            val firstName = email.substringBefore("@")

            val welcomeTextView: TextView = findViewById(R.id.subTextView)
            welcomeTextView.text = "Selamat Datang, $firstName!"

            // Arahkan ke Dashboard setelah 2 detik
            Handler().postDelayed({
                val intent = Intent(this, Dashboard::class.java)
                startActivity(intent)
                finish()
            }, 2000)

        } else {
            // Login menggunakan Realtime Database
            firebaseRef = FirebaseDatabase.getInstance().getReference("akun")
            val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
            val username = sharedPreferences.getString("nama", "")

            if (username != null && username.isNotEmpty()) {
                firebaseRef.orderByChild("nama").equalTo(username).addListenerForSingleValueEvent(object :
                    ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            for (userSnapshot in snapshot.children) {
                                val userRole = userSnapshot.child("role").getValue(String::class.java)
                                val userName = userSnapshot.child("nama").getValue(String::class.java)

                                val welcomeTextView: TextView = findViewById(R.id.subTextView)
                                welcomeTextView.text = "Selamat Datang, $userName!"

                                // Arahkan berdasarkan role
                                if (userRole == "admin") {
                                    Handler().postDelayed({
                                        val intent = Intent(this@Welcome, DashboardAdmin::class.java)
                                        startActivity(intent)
                                        finish()
                                    }, 2000)
                                } else if (userRole == "member") {
                                    Handler().postDelayed({
                                        val intent = Intent(this@Welcome, Dashboard::class.java)
                                        startActivity(intent)
                                        finish()
                                    }, 2000)
                                }
                            }
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(this@Welcome, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
