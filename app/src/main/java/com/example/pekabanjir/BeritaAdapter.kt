package com.example.pekabanjir

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import models.Berita

class BeritaAdapter(
    private val beritaList: MutableList<Berita>):
    RecyclerView.Adapter<BeritaAdapter.RiwayatViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.berita_item, parent, false)
        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val berita = beritaList[position]
        holder.judul.text = berita.judul
        holder.deskripsi.text = berita.deskripsi
    }

    override fun getItemCount(): Int {
        return beritaList.size
    }

    class RiwayatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val judul: TextView = itemView.findViewById(R.id.judulberita)
        val deskripsi: TextView = itemView.findViewById(R.id.deskripsiBerita)
    }
}
