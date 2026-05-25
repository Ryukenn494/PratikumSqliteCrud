package com.example.crudmahasiswasqlite

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MahasiswaAdapter(
    private var list: List<Mahasiswa>,
    private val onClick: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvId: TextView = view.findViewById(R.id.tvId)
        val tvNama: TextView = view.findViewById(R.id.tvNama)
        val tvNim: TextView = view.findViewById(R.id.tvNim)
        val tvProdi: TextView = view.findViewById(R.id.tvProdi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mahasiswa, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mhs = list[position]
        holder.tvId.text = "ID: ${mhs.id}"
        holder.tvNama.text = mhs.nama
        holder.tvNim.text = "NIM: ${mhs.nim}"
        holder.tvProdi.text = "Prodi: ${mhs.prodi}"
        holder.itemView.setOnClickListener { onClick(mhs) }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Mahasiswa>) {
        list = newList
        notifyDataSetChanged()
    }
}
