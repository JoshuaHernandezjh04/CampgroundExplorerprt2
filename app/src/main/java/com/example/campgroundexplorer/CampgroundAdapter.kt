package com.example.campgroundexplorer

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class CampgroundAdapter(private val campgrounds: List<Campground>) :
    RecyclerView.Adapter<CampgroundAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.campground_name)
        val descriptionTextView: TextView = itemView.findViewById(R.id.campground_description)
        val imageView: ImageView = itemView.findViewById(R.id.campground_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_campground, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val campground = campgrounds[position]
        holder.nameTextView.text = campground.name
        holder.descriptionTextView.text = campground.description
        Glide.with(holder.itemView.context)
            .load(campground.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(holder.imageView)
    }

    override fun getItemCount() = campgrounds.size
}
