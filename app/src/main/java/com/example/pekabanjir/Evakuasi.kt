package com.example.pekabanjir
import android.content.Intent
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import com.example.pekabanjir.databinding.EvakuasiBinding

class Evakuasi : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var binding: EvakuasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = EvakuasiBinding.inflate(layoutInflater)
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

        // Memuat Google Slides menggunakan URL embed
        val slideUrl = "https://docs.google.com/presentation/d/e/2PACX-1vQhIgKGtF2FtGzGm_vya6RcLW_OYrQn7r76xjVXWprbTCeE4ULg9iPzOfJsQ4TZzKXPQSZ0BbQJFiRs/embed?start=false&loop=false&delayms=10"
        webView.loadUrl(slideUrl)
    }
}
