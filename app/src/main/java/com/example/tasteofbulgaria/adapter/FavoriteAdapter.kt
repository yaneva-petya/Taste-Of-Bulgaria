package com.example.tasteofbulgaria.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.entity.FavoriteRecipe

class FavoriteAdapter(
    private val context: Context,
    private val items: List<FavoriteRecipe>,
    private val onRecipeClick: (FavoriteRecipe) -> Unit,
    private val onRemoveClick: (FavoriteRecipe) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_favorite, parent, false)

        val recipe = items[position]

        val ivImage = view.findViewById<ImageView>(R.id.ivFavoriteImage)
        val tvTitle = view.findViewById<TextView>(R.id.tvFavoriteTitle)
        val tvRegion = view.findViewById<TextView>(R.id.tvFavoriteRegion)
        val btnRemove = view.findViewById<Button>(R.id.btnRemoveFavorite)

        tvTitle.text = recipe.title
        tvRegion.text = recipe.region

        if (!recipe.imageUrl.isNullOrBlank()) {
            Glide.with(context)
                .load(recipe.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivImage)
        } else {
            ivImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        view.setOnClickListener {
            onRecipeClick(recipe)
        }

        btnRemove.setOnClickListener {
            onRemoveClick(recipe)
        }

        return view
    }
}