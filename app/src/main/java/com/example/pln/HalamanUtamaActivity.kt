package com.example.pln

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class HalamanUtamaActivity : AppCompatActivity() {

    private lateinit var cardAbsensi: CardView
    private lateinit var cardRiwayatAbsensi: CardView

    private lateinit var database: FirebaseDatabase
    private lateinit var absensiRef: DatabaseReference
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_halaman_utama)

        cardAbsensi = findViewById(R.id.cardViewAbsensi)
        cardRiwayatAbsensi = findViewById(R.id.cardViewRiwayatAbsensi)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        absensiRef = database.getReference("absensi")

        cardAbsensi.setOnClickListener {
            checkAbsensi()
        }

        cardRiwayatAbsensi.setOnClickListener {
            startActivity(Intent(this, RiwayatAbsensiActivity::class.java))
        }
    }

    private fun checkAbsensi() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            val userId = currentUser.uid
            val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())

            absensiRef.child(userId).child(currentDate)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            Toast.makeText(this@HalamanUtamaActivity, "Anda sudah melakukan absensi hari ini.", Toast.LENGTH_SHORT).show()
                        } else {
                            val intent = Intent(this@HalamanUtamaActivity, AbsensiActivity::class.java)
                            startActivity(intent)
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(this@HalamanUtamaActivity, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }
}