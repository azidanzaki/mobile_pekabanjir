package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Response
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.example.pekabanjir.databinding.PrediksiBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import org.json.JSONException
import org.json.JSONObject
import models.Prediksi

class Prediksi : AppCompatActivity() {
    private lateinit var database: DatabaseReference
    private val url = "https://7c06-160-187-144-6.ngrok-free.app"
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var binding: PrediksiBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        firebaseAuth = FirebaseAuth.getInstance()
        super.onCreate(savedInstanceState)
        binding = PrediksiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil ID user dari session
        val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
        val idAkun = sharedPreferences.getString("id", null)

        // Cek apakah idAkun ada dan valid
        if (idAkun != null) {
            // Referensi ke Firebase Realtime Database
            database = FirebaseDatabase.getInstance().reference

            // Cek apakah idAkun ada di data stunting
            checkIfIdExistsInStunting(idAkun)

        } else {
            // Jika idAkun tidak ditemukan, tampilkan pesan error dan kembali ke Dashboard
            Toast.makeText(this, "ID akun tidak ditemukan", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, DashboardAdmin::class.java)
            startActivity(intent)
            finish()
        }


        binding.backToFirst.setOnClickListener{
            val HomeIntent = Intent(this, DashboardAdmin::class.java)
            startActivity(HomeIntent)
        }
        binding.toHome.setOnClickListener{
            val HomeIntent = Intent(this, DashboardAdmin::class.java)
            startActivity(HomeIntent)
        }
    }

    private fun checkIfIdExistsInStunting(idAkun: String) {
        database.child("Prediksi").orderByChild("idAkun").equalTo(idAkun)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {


                    // Referensi komponen dari layout
                    val btnPrediksi: Button = findViewById(R.id.btn_prediksi)
                    val etSuhu: EditText = findViewById(R.id.suhu)
                    val etKelembapan: EditText = findViewById(R.id.Kelembapan)
                    val etHujanHari: EditText = findViewById(R.id.hujan_hari)
                    val etHujanMinggu: EditText = findViewById(R.id.hujan_minggu)

                    // Tombol Hitung
                        btnPrediksi.setOnClickListener {
                            val suhuStr = etSuhu.text.toString()
                            val kelembapanStr = etKelembapan.text.toString()
                            val hujanhariStr = etHujanHari.text.toString()
                            val hujanmingguStr = etHujanMinggu.text.toString()

                            if (suhuStr.isNotEmpty() && kelembapanStr.isNotEmpty() && hujanmingguStr.isNotEmpty() && hujanhariStr.isNotEmpty()) {
                                val suhu = suhuStr.toDouble()
                                val kelembapan = kelembapanStr.toDouble()
                                val curah_hujan_perhari = hujanhariStr.toDouble()
                                val curah_hujan_perminggu = hujanmingguStr.toDouble()

                                // Membuat JSON untuk API
                                val jsonObject = JSONObject()
                                try {
                                    jsonObject.put("suhu", suhu)
                                    jsonObject.put("kelembapan", kelembapan)
                                    jsonObject.put("curah_hujan_perhari", curah_hujan_perhari)
                                    jsonObject.put("curah_hujan_perminggu", curah_hujan_perminggu)

                                } catch (e: JSONException) {
                                    e.printStackTrace()
                                }

                                val requestBody = jsonObject.toString()

                                val jsonObjectRequest = object : JsonObjectRequest(
                                    Method.POST, url, null,
                                    Response.Listener { response ->
                                        try {
                                            val data = response.getString("placement")
                                            val prediksi = when (data) {
                                                "0" -> "Tidak Banjir"
                                                "1" -> "Banjir"
                                                else -> "Tidak Diketahui"
                                            }

                                            // Simpan ke Firebase
                                            val id = database.child("Prediksi").push().key
                                            val Prediksi = Prediksi(
                                                id = id,
                                                suhu = suhu,
                                                kelembapan = kelembapan,
                                                curah_hujan_perhari = curah_hujan_perhari,
                                                curah_hujan_perminggu = curah_hujan_perminggu,
                                                prediksi = prediksi
                                            )

                                            if (id != null) {
                                                database.child("Prediksi").child(id).setValue(Prediksi)
                                                    .addOnSuccessListener {
                                                        Toast.makeText(
                                                            this@Prediksi,
                                                            "Data berhasil disimpan!",
                                                            Toast.LENGTH_SHORT
                                                        ).show()

                                                        // Pindah ke halaman hasil prediksi
                                                        if  (prediksi.equals("Banjir")){
                                                            val intent = Intent(this@Prediksi, PrediksiNo::class.java)
                                                            startActivity(intent)
                                                        }
                                                        else if(prediksi.equals("Tidak Banjir")){
                                                            val intent = Intent(this@Prediksi, PrediksiYes::class.java)
                                                            startActivity(intent)
                                                        }

                                                    }
                                                    .addOnFailureListener {
                                                        Toast.makeText(
                                                            this@Prediksi,
                                                            "Gagal menyimpan data!",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                            }
                                        } catch (e: JSONException) {
                                            e.printStackTrace()
                                            Toast.makeText(
                                                this@Prediksi,
                                                "Gagal memproses data!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    Response.ErrorListener { error ->
                                        Toast.makeText(
                                            this@Prediksi,
                                            "Gagal terhubung ke server: ${error.message}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                ) {
                                    override fun getBodyContentType(): String {
                                        return "application/json"
                                    }

                                    override fun getBody(): ByteArray {
                                        return requestBody.toByteArray(Charsets.UTF_8)
                                    }
                                }

                                val queue = Volley.newRequestQueue(this@Prediksi)
                                queue.add(jsonObjectRequest)
                            } else {
                                Toast.makeText(this@Prediksi, "Tolong isi semua kolom!", Toast.LENGTH_SHORT).show()
                            }
                        }

                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@Prediksi, "Gagal memeriksa data stunting!", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
