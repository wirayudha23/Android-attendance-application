package com.example.pln

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class onboarding : AppCompatActivity() {
    private lateinit var btnToLogin: AppCompatButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        btnToLogin = findViewById(R.id.btnToLogin)
        btnToLogin.setOnClickListener {
            val intent = Intent(this@onboarding, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}