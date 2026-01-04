package com.example.rentgo.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rentgo.data.Car
import com.example.rentgo.databinding.ItemCarBinding
import java.io.File

class CarAdapter(
    private val listCar: List<Car>,
    private val onClick: (Car) -> Unit
) : RecyclerView.Adapter<CarAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCarBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCarBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val car = listCar[position]

        holder.binding.tvBrand.text = car.brand
        holder.binding.tvType.text = car.type
        holder.binding.tvPrice.text = car.price

        if (car.imageUri != null) {
            val imgFile = File(car.imageUri)

            if (imgFile.exists()) {
                Glide.with(holder.itemView.context)
                    .load(imgFile)
                    .centerCrop()
                    .into(holder.binding.imgCar)
            } else {
                Glide.with(holder.itemView.context)
                    .load(car.imageUri)
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_camera)
                    .error(android.R.drawable.ic_menu_camera)
                    .into(holder.binding.imgCar)
            }
        } else {
            holder.binding.imgCar.setImageResource(android.R.drawable.ic_menu_camera)
        }

        holder.itemView.setOnClickListener {
            onClick(car)
        }
    }

    override fun getItemCount(): Int = listCar.size
}