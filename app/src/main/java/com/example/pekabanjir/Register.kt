package com.example.pekabanjir

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import models.Akun

class Register:AppCompatActivity() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var firebaseRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.regis)

        sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        firebaseRef = FirebaseDatabase.getInstance().getReference("akun")

        // Pembuatan variabel
        val tvlogin: TextView = findViewById(R.id.text_to_login)
        val btnregis: Button = findViewById(R.id.btn_regist)
        val btnback: ImageView = findViewById(R.id.back_to_login)

        // Aksi klik TextView untuk berpindah halaman
        tvlogin.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }

        // Cek apakah user sudah login
        if (isUserLoggedIn()) {
            // Jika sudah login, arahkan ke halaman utama atau dashboard
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
            finish() // Tutup MainActivity
        }

        btnregis.setOnClickListener {
            saveData()
        }

        // Aksi button ketika klik tombol back
        btnback.setOnClickListener {
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
        }
    }

    private fun saveData() {

        // Pembuatan variabel
        val reg_nama: EditText = findViewById(R.id.name)
        val reg_email: EditText = findViewById(R.id.email)
        val reg_password: EditText = findViewById(R.id.r_password)
        val reg_confirmpassword: EditText = findViewById(R.id.confirm_password)

        // Mengambil nilai input dari EditText
        val nama = reg_nama.text.toString().trim()
        val email = reg_email.text.toString().trim()
        val password = reg_password.text.toString().trim()
        val confirmpassword = reg_confirmpassword.text.toString().trim()

        // Debugging log untuk memeriksa input
        Log.d("FirebaseDebug", "Nama: $nama, email: $email, Password: $password")

        // Validasi input
        var isValid = true

        if (nama.isEmpty()) {
            reg_nama.error = "Nama wajib diisi"
            isValid = false
        }

        if (email.isEmpty()) {
            reg_email.error = "Email wajib diisi"
            isValid = false
        }

        // Validasi password
        if (password.isEmpty()) {
            reg_password.error = "Password wajib diisi"
            isValid = false
        }

        // Validasi confirm password
        if (confirmpassword.isEmpty()) {
            reg_confirmpassword.error = "Konfirmasi password wajib diisi"
            isValid = false
        } else if (password != confirmpassword) {
            reg_confirmpassword.error = "Password dan konfirmasi password tidak sama"
            isValid = false
        }

        if (!isValid) {
            Toast.makeText(this, "Harap lengkapi data dengan benar", Toast.LENGTH_SHORT).show()
            return
        }

        // Periksa apakah nama sudah digunakan di Firebase
//        firebaseRef.orderByChild("nama").equalTo(nama).addListenerForSingleValueEvent(object :
//            ValueEventListener {
//            override fun onDataChange(snapshot: DataSnapshot) {
//                if (snapshot.exists()) {
//                    // Jika nama sudah ada, beri tahu pengguna dan hentikan proses pendaftaran
//                    reg_nama.error = "Nama sudah digunakan"
//                    Toast.makeText(this@Register, "Nama sudah digunakan, coba nama lain", Toast.LENGTH_SHORT).show()
//                } else {
//                    // Buat ID akun baru menggunakan Firebase push()
//                    val idakun = firebaseRef.push().key
//                    if (idakun == null) {
////                        Toast.makeText(this@Register, "Gagal membuat ID akun", Toast.LENGTH_SHORT).show()
//                        Log.e("RegisterActivity", "Gagal membuat ID akun")
//
//                        return
//                    }
//                    Log.d("FirebaseDebug", "ID Akun: $idakun")
//
//                    val role = "member"
//                    // Buat objek Akun dengan data yang diambil
//                    val akun = Akun(idakun, nama, email, password, role)
//
//                    // Simpan data ke Firebase
//                    firebaseRef.child(idakun).setValue(akun)
//                        .addOnCompleteListener { task ->
//                            if (task.isSuccessful) {
//                                // Data berhasil disimpan
//                                Toast.makeText(this@Register, "Berhasil membuat akun", Toast.LENGTH_SHORT).show()
//                                // Alihkan ke halaman login
//                                val intent = Intent(this@Register, Login::class.java)
//                                startActivity(intent)
//                                finish() // Tutup aktivitas saat ini agar pengguna tidak bisa kembali ke halaman register
//                            } else {
////                                Toast.makeText(this@Register, "Gagal menyimpan data: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
//                                Log.e("RegisterActivity", "Gagal menyimpan data: ${task.exception?.message}")
//
//                            }
//                        }
//                        .addOnFailureListener { exception ->
//                            Toast.makeText(this@Register, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
//                            Log.e("FirebaseError", "Error saving data", exception)
//                        }
//
//                }
//            }

        firebaseRef.push().key?.let { idakun ->
            Log.d("FirebaseDebug", "ID Akun: $idakun")

            val role = "member"
            // Buat objek Akun dengan data yang diambil
            val akun = Akun(idakun, nama, email, password, role)

            // Simpan data ke Firebase
            firebaseRef.child(idakun).setValue(akun)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Data berhasil disimpan
                        Toast.makeText(this@Register, "Berhasil membuat akun", Toast.LENGTH_SHORT).show()
                        // Alihkan ke halaman login
                        val intent = Intent(this@Register, Login::class.java)
                        startActivity(intent)
                        finish() // Tutup aktivitas saat ini agar pengguna tidak bisa kembali ke halaman register
                    } else {
                        Log.e("RegisterActivity", "Gagal menyimpan data: ${task.exception?.message}")
                    }
                }
                .addOnFailureListener { exception ->
                    Toast.makeText(this@Register, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
                    Log.e("FirebaseError", "Error saving data", exception)
                }
        }


    }

    private fun isUserLoggedIn(): Boolean {
        val isLoggedIn = sharedPreferences.getBoolean("is_logged_in", false)
        return isLoggedIn
    }

}
