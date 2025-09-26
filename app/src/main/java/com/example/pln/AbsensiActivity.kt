package com.example.pln

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*

class AbsensiActivity : AppCompatActivity() {

    private lateinit var namaStaffEditText: EditText
    private lateinit var namaKaryawanEditText: EditText
    private lateinit var poskoUnitEditText: EditText
    private lateinit var tanggalTextView: TextView
    private lateinit var timeTextView: TextView
    private lateinit var photoImageView: ImageView
    private lateinit var submitButton: Button
    private lateinit var takePhotoButton: Button
    private lateinit var backButton: AppCompatButton

    private var photoBitmap: Bitmap? = null
    private val REQUEST_IMAGE_CAPTURE = 1

    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var storage: FirebaseStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_absensi)

        namaStaffEditText = findViewById(R.id.namaStaffEditText)
        namaKaryawanEditText = findViewById(R.id.namaKaryawanEditText)
        poskoUnitEditText = findViewById(R.id.poskoUnitEditText)
        tanggalTextView = findViewById(R.id.tanggalTextView)
        timeTextView = findViewById(R.id.timeTextView)
        photoImageView = findViewById(R.id.photoImageView)
        submitButton = findViewById(R.id.submitButton)
        backButton = findViewById(R.id.appCompatButtonBack)
        takePhotoButton = findViewById(R.id.takePhotoButton)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        storage = FirebaseStorage.getInstance()

        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        val currentTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())

        tanggalTextView.text = currentDate
        timeTextView.text = currentTime

        takePhotoButton.setOnClickListener {
            dispatchTakePictureIntent()
        }

        submitButton.setOnClickListener {
            submitAbsensi()
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun dispatchTakePictureIntent() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            takePictureIntent.resolveActivity(packageManager)?.also {
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == Activity.RESULT_OK) {
            val imageBitmap = data?.extras?.get("data") as Bitmap
            photoBitmap = imageBitmap
            photoImageView.setImageBitmap(imageBitmap)
        }
    }

    private fun submitAbsensi() {
        val namaStaff = namaStaffEditText.text.toString().trim()
        val namaKaryawan = namaKaryawanEditText.text.toString().trim()
        val poskoUnit = poskoUnitEditText.text.toString().trim()
        val tanggal = tanggalTextView.text.toString()
        val waktu = timeTextView.text.toString()

        if (namaStaff.isEmpty() || namaKaryawan.isEmpty() || poskoUnit.isEmpty() || photoBitmap == null) {
            Toast.makeText(this, "Harap isi semua field dan ambil foto", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = auth.currentUser?.uid ?: return

        val storageRef = storage.reference.child("absensi_images/$userId/$tanggal.jpg")
        val baos = ByteArrayOutputStream()
        photoBitmap!!.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        val uploadTask = storageRef.putBytes(data)
        uploadTask.addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { uri ->
                val imageUrl = uri.toString()

                val absensiData = AbsensiData(namaStaff, namaKaryawan, poskoUnit, tanggal, waktu, imageUrl, userId)
                database.getReference("absensi").child(userId).child(tanggal).setValue(absensiData)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            Toast.makeText(this, "Absensi berhasil disimpan", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this, "Gagal menyimpan absensi: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Gagal mengunggah foto: ${it.message}", Toast.LENGTH_SHORT).show()
        }
    }

    data class AbsensiData(
        val namaStaff: String = "",
        val namaKaryawan: String = "",
        val poskoUnit: String = "",
        val tanggal: String = "",
        val waktu: String = "",
        val imageUrl: String = "",
        val userId: String = ""
    )
}
