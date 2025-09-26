package com.example.pln

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import java.util.Locale

class AbsensiAdapter(
    private var absensiList: List<RiwayatAbsensiActivity.AbsensiData>) :
    RecyclerView.Adapter<AbsensiAdapter.AbsensiViewHolder>() {

    private var filteredAbsensiList = absensiList.toMutableList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AbsensiViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_absensi, parent, false)
        return AbsensiViewHolder(view)
    }

    override fun onBindViewHolder(holder: AbsensiViewHolder, position: Int) {
        val absensi = filteredAbsensiList[position]
        holder.namaStaffTextView.text = absensi.namaStaff
        holder.namaKaryawanTextView.text = absensi.namaKaryawan
        holder.poskoUnitTextView.text = absensi.poskoUnit
        holder.tanggalTextView.text = absensi.tanggal
        holder.waktuTextView.text = absensi.waktu
        Picasso.get().load(absensi.imageUrl).into(holder.imageView)
    }

    override fun getItemCount(): Int {
        return filteredAbsensiList.size
    }

    fun filter(query: String) {
        val lowerCaseQuery = query.lowercase(Locale.getDefault())
        filteredAbsensiList = if (lowerCaseQuery.isEmpty()) {
            absensiList.toMutableList()
        } else {
            absensiList.filter { absensi ->
                absensi.namaStaff.lowercase(Locale.getDefault()).contains(lowerCaseQuery) ||
                        absensi.namaKaryawan.lowercase(Locale.getDefault()).contains(lowerCaseQuery) ||
                        absensi.poskoUnit.lowercase(Locale.getDefault()).contains(lowerCaseQuery) ||
                        absensi.tanggal.lowercase(Locale.getDefault()).contains(lowerCaseQuery)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun setData(newData: List<RiwayatAbsensiActivity.AbsensiData>) {
        absensiList = newData
        filteredAbsensiList = newData.toMutableList()
        notifyDataSetChanged()
    }

    class AbsensiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val namaStaffTextView: TextView = itemView.findViewById(R.id.namaStaffTextView)
        val namaKaryawanTextView: TextView = itemView.findViewById(R.id.namaKaryawanTextView)
        val poskoUnitTextView: TextView = itemView.findViewById(R.id.poskoUnitTextView)
        val tanggalTextView: TextView = itemView.findViewById(R.id.tanggalTextView)
        val waktuTextView: TextView = itemView.findViewById(R.id.waktuTextView)
        val imageView: ImageView = itemView.findViewById(R.id.imageView)
    }
}
