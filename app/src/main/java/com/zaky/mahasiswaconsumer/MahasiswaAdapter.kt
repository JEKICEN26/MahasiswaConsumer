package com.zaky.mahasiswaconsumer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.zaky.mahasiswaconsumer.databinding.ItemMahasiswaBinding

class MahasiswaAdapter(
    private var list: List<Mahasiswa>,
    private val onClick: (Mahasiswa) -> Unit,
    private val onDelete: (Mahasiswa) -> Unit
) : RecyclerView.Adapter<MahasiswaAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemMahasiswaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(mahasiswa: Mahasiswa) {
            binding.tvNama.text = mahasiswa.nama
            binding.tvNim.text = "NIM: ${mahasiswa.nim}"
            binding.tvProdi.text = "Prodi: ${mahasiswa.prodi}"
            
            binding.root.setOnClickListener { onClick(mahasiswa) }
            binding.btnDelete.setOnClickListener { onDelete(mahasiswa) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMahasiswaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newList: List<Mahasiswa>) {
        list = newList
        notifyDataSetChanged()
    }
}
