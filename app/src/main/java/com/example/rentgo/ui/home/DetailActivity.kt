package com.example.rentgo.ui.home

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.rentgo.data.Car
import com.example.rentgo.databinding.ActivityDetailBinding
import java.io.File

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var detailViewModel: DetailViewModel
    private var currentCar: Car? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi ViewModel
        detailViewModel = ViewModelProvider(this).get(DetailViewModel::class.java)

        binding.btnBackContainer.setOnClickListener { finish() }

        // Ambil data dari Intent
        currentCar = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra("extra_car", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("extra_car")
        }

        setupView()
        setupDeleteButton()
        setupEditButton()
    }

    private fun setupView() {
        currentCar?.let { car ->
            binding.tvDetailBrand.text = "${car.brand} ${car.type}"
            val kategori = if (car.category.isNotEmpty()) car.category else "-"
            val transmisi = if (car.transmission.isNotEmpty()) car.transmission else "-"
            binding.tvDetailType.text = "$transmisi • $kategori"
            binding.tvDetailPrice.text = car.price
            binding.tvDetailDesc.text = car.description

            if (car.imageUri != null) {
                val imgFile = File(car.imageUri)
                if (imgFile.exists()) {
                    Glide.with(this).load(imgFile).centerCrop().into(binding.imgDetail)
                } else {
                    Glide.with(this).load(car.imageUri).centerCrop()
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(binding.imgDetail)
                }
            }
        }
    }

    private fun setupDeleteButton() {
        binding.fabDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Armada")
                .setMessage("Apakah anda yakin ingin menghapus ${currentCar?.brand} ${currentCar?.type}?")
                .setPositiveButton("Ya, Hapus") { _, _ ->
                    currentCar?.let { car ->
                        detailViewModel.delete(car)
                        Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    // TOMBOL EDIT
    private fun setupEditButton() {
        binding.fabEdit.setOnClickListener {
            currentCar?.let { car ->
                val intent = Intent(this, AddCarActivity::class.java)
                intent.putExtra("extra_car", car) // Kirim data mobil saat ini
                intent.putExtra("is_edit", true)  // Beri sinyal ini mode EDIT
                startActivity(intent)
                finish() // Tutup detail agar user kembali ke Home setelah edit
            }
        }
    }
}