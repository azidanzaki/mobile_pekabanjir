package com.example.pekabanjir

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.LoginBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class Login:AppCompatActivity(){
    private lateinit var binding: LoginBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firebaseRef: DatabaseReference
    //sesion pengguna
    private lateinit var sharedPreferences: SharedPreferences

    private lateinit var googleSignInClient:GoogleSignInClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        firebaseAuth = FirebaseAuth.getInstance()
        // Inisialisasi SharedPreferences
        sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE)

        // Inisialisasi Firebase Database
        firebaseRef = FirebaseDatabase.getInstance().getReference("akun")

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        binding.btnGoogle.setOnClickListener{
            signInWithGoogle()
        }

        binding.btnLogin.setOnClickListener {
            loginUser()
        }


        binding.textToRegister.setOnClickListener {
            val signupIntent = Intent(this, Register::class.java)
            startActivity(signupIntent)
        }
    }
    private fun signInWithGoogle()
    {
        val signInIntent = googleSignInClient.signInIntent
        launcher.launch(signInIntent)
    }
    private val launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult())
    {result->
        if (result.resultCode == Activity.RESULT_OK)
        {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            handleResult(task)
        }
    }

    private fun handleResult(task: Task<GoogleSignInAccount>){
        if (task.isSuccessful)
        {
            val account:GoogleSignInAccount? = task.result
            if (account!=null){
                updateUI(account)
            }
        }
        else
        {
            Toast.makeText(this, "Ups, Pendaftaran Gagal, Coba Lagi", Toast.LENGTH_SHORT).show()
        }
    }
    private fun updateUI(account: GoogleSignInAccount)
    {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener{
            if (it.isSuccessful){
                val intent = Intent(this, Welcome::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Email / Password Salah", Toast.LENGTH_SHORT).show()
            }
            }
        }

    private fun loginUser() {
        val username = binding.username.text.toString().trim()
        val password = binding.password.text.toString().trim()

        // Validasi input
        if (username.isEmpty()) {
            binding.username.error = "Nama wajib diisi"
            binding.username.requestFocus()
            return
        }

        if (password.isEmpty()) {
            binding.password.error = "Password wajib diisi"
            binding.password.requestFocus()
            return
        }

        // Cek data di Firebase
        firebaseRef.orderByChild("nama").equalTo(username)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        // Loop untuk mengecek data pengguna
                        for (userSnapshot in snapshot.children) {
                            val userPassword = userSnapshot.child("password").getValue(String::class.java)
                            val userId = userSnapshot.child("id").getValue(String::class.java) // Ambil jenis kelamin dari database
                            val userRole = userSnapshot.child("role").getValue(String::class.java) // Ambil role (admin/member) dari database

                            if (userPassword == password) {
                                val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
                                val editor = sharedPreferences.edit()
                                editor.putString("nama", username)
                                editor.putString("id", userId)
                                editor.putString("password", userPassword)
                                editor.putBoolean("is_logged_in", true)  // Tandai pengguna sudah login
                                editor.putString("role", userRole)  // Menyimpan role di SharedPreferences
                                editor.apply()

                                // Simpan riwayat login ke Firebase
                                saveLoginHistory(userId ?: "")

                                //pindah ke welcome
                                val intent = Intent(this@Login, Welcome::class.java)
                                startActivity(intent)
                                finish()

                            } else {
                                Toast.makeText(this@Login, "Password salah!", Toast.LENGTH_SHORT).show()
                                return
                            }
                        }
                    } else {
                        Toast.makeText(this@Login, "Pengguna tidak ditemukan!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@Login, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    Log.e("LoginError", "Firebase error: ${error.message}")
                }
            })
    }

    private fun saveLoginHistory(idakun: String) {
        val riwayatRef = FirebaseDatabase.getInstance().getReference("riwayat")
        val currentTime = System.currentTimeMillis() // Waktu saat ini dalam milidetik
        val formattedTime = android.text.format.DateFormat.format("HH:mm:ss dd-MM-yyyy", currentTime).toString()


        // Data yang akan disimpan
        val historyData = mapOf(
            "judul" to "Melakukan Login",
            "subjudul" to "",
            "time" to formattedTime,
            "idakun" to idakun
        )

        // Push data ke Firebase
        riwayatRef.push().setValue(historyData)
            .addOnSuccessListener {
                Log.d("LoginHistory", "Riwayat login berhasil disimpan.")
            }
            .addOnFailureListener { error ->
                Log.e("LoginHistory", "Gagal menyimpan riwayat login: ${error.message}")
            }
    }
    }

