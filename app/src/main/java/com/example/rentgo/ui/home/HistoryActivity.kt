package com.example.rentgo.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rentgo.MainActivity
import com.example.rentgo.R
import com.example.rentgo.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var mainViewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        mainViewModel = ViewModelProvider(this).get(MainViewModel::class.java)

        setupRecyclerView()
        setupBottomNav()
    }

    private fun setupRecyclerView() {
        binding.rvHistory.layoutManager = LinearLayoutManager(this)

        mainViewModel.getAllCars().observe(this) { listCars ->
            if (listCars != null) {
                val adapter = CarAdapter(listCars) { car ->
                    val intent = Intent(this, DetailActivity::class.java)
                    intent.putExtra("extra_car", car)
                    startActivity(intent)
                }
                binding.rvHistory.adapter = adapter
            }
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.selectedItemId = R.id.nav_history

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                    true
                }
                R.id.nav_add -> {
                    startActivity(Intent(this, AddCarActivity::class.java))
                    false
                }
                R.id.nav_history -> {
                    true
                }
                else -> false
            }
        }
    }
}