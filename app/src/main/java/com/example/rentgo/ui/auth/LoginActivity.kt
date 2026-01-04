package com.example.rentgo.ui.auth

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.rentgo.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAction()
    }

    private fun setupAction() {
        binding.btnLogin.setOnClickListener {
            val email = binding.edEmail.text.toString()
            val password = binding.edPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                android.widget.Toast.makeText(this, "Email dan Password tidak boleh kosong", android.widget.Toast.LENGTH_SHORT).show()
            } else {
                // Tampilkan pesan Berhasil Login
                android.widget.Toast.makeText(this, "Login Berhasil! Selamat Datang.", android.widget.Toast.LENGTH_LONG).show()

                // Logika Pindah ke MainActivity
                val intent = android.content.Intent(this, com.example.rentgo.MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }
}