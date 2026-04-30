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
import com.example.tasteofbulgaria.model.RecipeModel

class RecipeAdapter(
    private val context: Context,
    private val items: List<RecipeModel>,
    private val favoriteRecipeIds: Set<String>,
    private val isAdmin: Boolean,
    private val onFavoriteClick: (RecipeModel) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_recipe, parent, false)

        val recipe = items[position]

        val ivRecipeItem = view.findViewById<ImageView>(R.id.ivRecipeItem)
        val tvRecipeItemTitle = view.findViewById<TextView>(R.id.tvRecipeItemTitle)
        val tvRecipeItemRegion = view.findViewById<TextView>(R.id.tvRecipeItemRegion)
        val tvRecipeItemHistory = view.findViewById<TextView>(R.id.tvRecipeItemHistory)
        val btnFavoriteFromList = view.findViewById<Button>(R.id.btnFavoriteFromList)

        tvRecipeItemTitle.text = recipe.title.ifBlank { "Без заглавие" }
        tvRecipeItemRegion.text = recipe.region.ifBlank { "Неизвестен регион" }
        tvRecipeItemHistory.text = shortText(recipe.history)

        if (!recipe.imageUrl.isNullOrBlank()) {
            Glide.with(context)
                .load(recipe.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivRecipeItem)
        } else {
            ivRecipeItem.setImageResource(R.drawable.ic_launcher_foreground)
        }

        if (isAdmin) {
            btnFavoriteFromList.visibility = View.GONE
            btnFavoriteFromList.setOnClickListener(null)
        } else {
            btnFavoriteFromList.visibility = View.VISIBLE

            val isFavorite = favoriteRecipeIds.contains(recipe.id)
            btnFavoriteFromList.text = if (isFavorite) "♥" else "♡"

            btnFavoriteFromList.setOnClickListener {
                onFavoriteClick(recipe)
            }
        }

        return view
    }

    private fun shortText(value: String?, max: Int = 120): String {
        val text = value ?: ""
        return if (text.length > max) text.take(max) + "..." else text
    }
}