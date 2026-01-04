package com.example.rentgo

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rentgo.data.Car
import com.example.rentgo.databinding.ActivityMainBinding
import com.example.rentgo.ui.home.AddCarActivity
import com.example.rentgo.ui.home.CarAdapter
import com.example.rentgo.ui.home.DetailActivity
import com.example.rentgo.ui.home.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var mainViewModel: MainViewModel

    // Variabel untuk menyimpan data asli dan status filter
    private var allCarsList: List<Car> = ArrayList()
    private var currentFilter = "Semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mainViewModel = ViewModelProvider(this).get(MainViewModel::class.java)
        binding.rvCars.layoutManager = LinearLayoutManager(this)

        // Panggil fungsi-fungsi logika UI baru
        setupSearch()
        setupFilters()
        setupBottomNav()
        observeData()
    }

    // 1. Logika Navbar Bawah (Pengganti FAB)
    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.nav_home -> true
                R.id.nav_add -> {
                    // Tombol (+) ditekan -> Buka Tambah Mobil
                    val intent = Intent(this, AddCarActivity::class.java)
                    startActivity(intent)
                    false // Return false agar icon tidak 'terpilih' statis
                }
                R.id.nav_history -> {
                    // HAPUS Toast lama, ganti dengan ini:
                    val intent = Intent(this, com.example.rentgo.ui.home.HistoryActivity::class.java)
                    startActivity(intent)
                    true
                }
                else -> false
            }
        }
    }

    // 2. Logika Pencarian (Search Bar)
    private fun setupSearch() {
        binding.edSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterList(s.toString()) // Filter otomatis saat mengetik
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    // 3. Logika Tombol Filter Kategori
    private fun setupFilters() {
        binding.btnFilterAll.setOnClickListener { updateFilterButton("Semua") }
        binding.btnFilterMPV.setOnClickListener { updateFilterButton("MPV") }
        binding.btnFilterSUV.setOnClickListener { updateFilterButton("SUV") }
        binding.btnFilterSedan.setOnClickListener { updateFilterButton("Sedan") }
    }

    private fun updateFilterButton(category: String) {
        currentFilter = category

        // Warna Tombol: Abu-abu (Tidak Aktif) vs Hitam (Aktif)
        val grayColor = ColorStateList.valueOf(Color.parseColor("#CCCCCC"))
        val blackColor = ColorStateList.valueOf(Color.BLACK)
        val whiteText = Color.WHITE
        val blackText = Color.BLACK

        // Reset semua ke abu-abu
        binding.btnFilterAll.backgroundTintList = grayColor; binding.btnFilterAll.setTextColor(blackText)
        binding.btnFilterMPV.backgroundTintList = grayColor; binding.btnFilterMPV.setTextColor(blackText)
        binding.btnFilterSUV.backgroundTintList = grayColor; binding.btnFilterSUV.setTextColor(blackText)
        binding.btnFilterSedan.backgroundTintList = grayColor; binding.btnFilterSedan.setTextColor(blackText)

        // Ubah tombol yang dipilih jadi Hitam
        val activeButton = when(category) {
            "MPV" -> binding.btnFilterMPV
            "SUV" -> binding.btnFilterSUV
            "Sedan" -> binding.btnFilterSedan
            else -> binding.btnFilterAll
        }
        activeButton.backgroundTintList = blackColor
        activeButton.setTextColor(whiteText)

        // Jalankan filter ulang
        filterList(binding.edSearch.text.toString())
    }

    // 4. Logika Pemantau Data Database
    private fun observeData() {
        mainViewModel.getAllCars().observe(this) { listCars ->
            if (listCars != null) {
                allCarsList = listCars // Simpan data asli ke variabel global

                updateDashboardStats(listCars) // Hitung statistik
                filterList(binding.edSearch.text.toString()) // Tampilkan data
            }
        }
    }

    // 5. Update Angka Statistik Dashboard
    private fun updateDashboardStats(cars: List<Car>) {
        binding.tvTotalCars.text = cars.size.toString()

        // Hitung manual vs matic berdasarkan teks di database
        val manualCount = cars.count { it.transmission.contains("Manual", ignoreCase = true) }
        val maticCount = cars.count { it.transmission.contains("Automatic", ignoreCase = true) || it.transmission.contains("Matic", ignoreCase = true) }

        binding.tvTotalManual.text = manualCount.toString()
        binding.tvTotalMatic.text = maticCount.toString()
    }

    // 6. Fungsi Utama Penyaring Data (Search + Kategori)
    private fun filterList(query: String) {
        val filteredList = ArrayList<Car>()

        for (car in allCarsList) {
            // Cek apakah nama/tipe cocok dengan Search Bar
            val matchesSearch = car.brand.lowercase().contains(query.lowercase()) ||
                    car.type.lowercase().contains(query.lowercase())

            // Cek apakah kategori cocok dengan Filter Tombol
            val matchesCategory = if (currentFilter == "Semua") true else car.category.equals(currentFilter, ignoreCase = true)

            // Jika KEDUANYA cocok, masukkan ke daftar tampil
            if (matchesSearch && matchesCategory) {
                filteredList.add(car)
            }
        }

        // Pasang ke Adapter
        val adapter = CarAdapter(filteredList) { car ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("extra_car", car)
            startActivity(intent)
        }
        binding.rvCars.adapter = adapter
    }
}