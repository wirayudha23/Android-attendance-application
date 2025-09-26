package com.example.pln

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class RiwayatAbsensiActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AbsensiAdapter
    private lateinit var absensiList: MutableList<AbsensiData>
    private lateinit var searchView: android.widget.SearchView
    private lateinit var appCompatButtonBack: AppCompatButton

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var absensiRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_riwayat_absensi)

        recyclerView = findViewById(R.id.recyclerView)
        searchView = findViewById(R.id.searchView)
        appCompatButtonBack = findViewById(R.id.appCompatButtonBack)

        recyclerView.layoutManager = LinearLayoutManager(this)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        absensiRef = database.getReference("absensi")

        absensiList = mutableListOf()
        adapter = AbsensiAdapter(absensiList)
        recyclerView.adapter = adapter

        // Mendapatkan userId dari SharedPreferences
        val userId = getSharedPreferences("my_preferences", MODE_PRIVATE).getString("userId", null)
        if (userId != null) {
            loadAbsensiData(userId)
        }

        searchView.setOnQueryTextListener(object : android.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (query != null) {
                    adapter.filter(query)
                }
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText != null) {
                    adapter.filter(newText)
                }
                return false
            }
        })

        appCompatButtonBack.setOnClickListener {
            finish()
        }
    }

    private fun loadAbsensiData(userId: String) {
        absensiRef.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                absensiList.clear()
                for (absensiSnapshot in snapshot.children) {
                    val absensi = absensiSnapshot.getValue(AbsensiData::class.java)
                    absensi?.let {
                        absensiList.add(it)
                    }
                }
                adapter.setData(absensiList) // Mengisi data ke adapter
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@RiwayatAbsensiActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    data class AbsensiData(
        val userId: String = "",
        val namaStaff: String = "",
        val namaKaryawan: String = "",
        val poskoUnit: String = "",
        val tanggal: String = "",
        val waktu: String = "",
        val imageUrl: String = ""
    )
}