package com.example.pekabanjir

import android.content.Intent
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.MitigasiBinding

class Mitigasi : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var binding: MitigasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MitigasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toHome.setOnClickListener{
            val HomeIntent = Intent(this, Dashboard::class.java)
            startActivity(HomeIntent)
        }
        binding.backToFirst.setOnClickListener{
            val Intent = Intent(this, MitigasiEvakuasi::class.java)
            startActivity(Intent)
        }
        // Mendapatkan referensi ke WebView
        webView = binding.webView

        // Mengaktifkan JavaScript di WebView (opsional)
        val webSettings: WebSettings = webView.settings
        webSettings.javaScriptEnabled = true

        // URL untuk file PDF di Google Drive
        val pdfUrl = "https://drive.google.com/uc?export=view&id=1WDq50_vwIODgY-omGzrJbtels5rM7rDi"
        val embeddedUrl = "https://docs.google.com/gview?embedded=true&url=$pdfUrl"

        // Memuat file PDF ke dalam WebView
        webView.loadUrl(embeddedUrl)
    }
}
