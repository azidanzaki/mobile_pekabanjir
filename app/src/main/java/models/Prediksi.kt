package models

data class Prediksi(
    val id: String? = null,
    val suhu: Double? = null,
    val kelembapan: Double? = null,
    val curah_hujan_perhari: Double? = null,
    val curah_hujan_perminggu: Double? = null,
    val prediksi: String? = null
)