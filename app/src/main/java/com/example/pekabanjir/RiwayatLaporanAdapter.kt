package com.example.pekabanjir

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import models.Laporan

class RiwayatLaporanAdapter(
    private val laporanList: MutableList<Laporan>,
    private val onDelete: (String) -> Unit,
    private val onClick: (String) -> Unit):
    RecyclerView.Adapter<RiwayatLaporanAdapter.RiwayatViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RiwayatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.riwayat_laporan_item, parent, false)
        return RiwayatViewHolder(view)
    }

    override fun onBindViewHolder(holder: RiwayatViewHolder, position: Int) {
        val laporan = laporanList[position]
        holder.judul.text = laporan.judul
        holder.deskripsi.text = laporan.deskripsi

        // Handle Edit and Delete actions
        holder.edit.setOnClickListener {
            onClick(laporan.id)
        }

        holder.hapus.setOnClickListener {
            onDelete(laporan.id)
        }
    }

    override fun getItemCount(): Int {
        return laporanList.size
    }

    class RiwayatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val judul: TextView = itemView.findViewById(R.id.judulLaporan)
        val deskripsi: TextView = itemView.findViewById(R.id.deskripsiLaporan)
        val edit: TextView = itemView.findViewById(R.id.editLaporan)
        val hapus: ImageButton = itemView.findViewById(R.id.hapusLaporan)
    }
}
