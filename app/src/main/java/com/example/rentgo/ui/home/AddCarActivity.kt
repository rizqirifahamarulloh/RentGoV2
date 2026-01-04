package com.example.rentgo.ui.home

import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.rentgo.data.Car
import com.example.rentgo.databinding.ActivityAddCarBinding
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class AddCarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCarBinding
    private lateinit var addCarViewModel: AddCarViewModel

    private var currentImageUri: Uri? = null
    private var isEdit = false
    private var carData: Car? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        addCarViewModel = ViewModelProvider(this).get(AddCarViewModel::class.java)


        isEdit = intent.getBooleanExtra("is_edit", false)
        carData = if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra("extra_car", Car::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("extra_car")
        }

        setupCategorySpinner()
        setupPhotoPicker()
        setupForm()
        setupSaveButton()
    }

    private fun setupForm() {
        if (isEdit && carData != null) {
            binding.btnSave.text = "UPDATE ARMADA"

            val car = carData!!
            binding.edBrand.setText(car.brand)
            binding.edType.setText(car.type)


            val cleanPrice = car.price.replace("Rp ", "").replace(" / hari", "")
            binding.edPrice.setText(cleanPrice)

            binding.edDesc.setText(car.description)

            // Set Spinner Kategori
            val categories = listOf("MPV", "SUV", "Sedan", "Hatchback", "Commercial")
            val spinnerPosition = categories.indexOf(car.category)
            if (spinnerPosition >= 0) {
                binding.spinnerCategory.setSelection(spinnerPosition)
            }

            // Set Radio Button Transmisi
            if (car.transmission == "Automatic") {
                binding.rbMatic.isChecked = true
            } else {
                binding.rbManual.isChecked = true
            }

            // Load Gambar Lama
            if (car.imageUri != null) {
                // Simpan uri lama jaga-jaga user tidak ganti foto
                currentImageUri = Uri.parse(car.imageUri)

                val imgFile = File(car.imageUri!!)
                if (imgFile.exists()) {
                    Glide.with(this).load(imgFile).centerCrop().into(binding.imgPreview)
                } else {
                    Glide.with(this).load(car.imageUri).centerCrop().into(binding.imgPreview)
                }
                binding.imgPreview.setPadding(0, 0, 0, 0)
            }
        }
    }

    private fun setupCategorySpinner() {
        val categories = listOf("MPV", "SUV", "Sedan", "Hatchback", "Commercial")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupPhotoPicker() {
        val launcherIntentGallery = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                currentImageUri = uri
                binding.imgPreview.setImageURI(uri)
                binding.imgPreview.setPadding(0, 0, 0, 0)
            }
        }

        binding.btnAddImage.setOnClickListener {
            launcherIntentGallery.launch("image/*")
        }
    }

    private fun saveImageToInternalStorage(uri: Uri): String? {

        if (isEdit && carData != null && uri.toString() == carData!!.imageUri) {
            return carData!!.imageUri
        }

        return try {
            val fileName = "car_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            val brand = binding.edBrand.text.toString()
            val type = binding.edType.text.toString()
            val price = binding.edPrice.text.toString()
            val desc = binding.edDesc.text.toString()

            if (brand.isEmpty() || type.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Merk, Tipe, dan Harga wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Proses Gambar
            var finalImagePath: String? = null
            if (currentImageUri != null) {

                if (currentImageUri!!.scheme == "file") {
                    finalImagePath = currentImageUri!!.path
                } else {
                    finalImagePath = saveImageToInternalStorage(currentImageUri!!)
                }
            }

            val category = binding.spinnerCategory.selectedItem.toString()
            val selectedRadioId = binding.rgTransmission.checkedRadioButtonId
            val transmission = findViewById<RadioButton>(selectedRadioId).text.toString()

            val carId = if (isEdit) carData!!.id else 0

            val car = Car(
                id = carId,
                brand = brand,
                type = type,
                price = "Rp $price / hari",
                description = desc,
                category = category,
                transmission = transmission,
                imageUri = finalImagePath
            )

            if (isEdit) {
                addCarViewModel.update(car)
                Toast.makeText(this, "Data Berhasil Diupdate!", Toast.LENGTH_SHORT).show()
            } else {
                addCarViewModel.insert(car)
                Toast.makeText(this, "Data Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
            }

            finish()
        }
    }
}