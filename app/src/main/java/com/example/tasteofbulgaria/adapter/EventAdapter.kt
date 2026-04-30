package com.example.tasteofbulgaria.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.model.EventModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventAdapter(
    private val context: Context,
    private val items: List<EventModel>
) : BaseAdapter() {

    private val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_event, parent, false)

        val event = items[position]

        val ivEventItem = view.findViewById<ImageView>(R.id.ivEventItem)
        val tvEventItemTitle = view.findViewById<TextView>(R.id.tvEventItemTitle)
        val tvEventItemLocation = view.findViewById<TextView>(R.id.tvEventItemLocation)
        val tvEventItemDate = view.findViewById<TextView>(R.id.tvEventItemDate)
        val tvEventItemPrice = view.findViewById<TextView>(R.id.tvEventItemPrice)
        val tvEventItemDescription = view.findViewById<TextView>(R.id.tvEventItemDescription)

        tvEventItemTitle.text = if (event.title.isBlank()) "Без име" else event.title
        tvEventItemLocation.text = "${event.city}, ${event.venue}"
        tvEventItemDate.text = formatter.format(Date(event.dateMillis))
        tvEventItemPrice.text = String.format(
            Locale.getDefault(),
            "Цена: %.2f €",
            event.price
        )
        tvEventItemDescription.text = shortText(event.description)

        if (event.imageUrl.isNotBlank()) {
            Glide.with(context)
                .load(event.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivEventItem)
        } else {
            ivEventItem.setImageResource(R.drawable.ic_launcher_foreground)
        }

        return view
    }

    private fun shortText(text: String?, maxLength: Int = 90): String {
        val safeText = text ?: ""
        return if (safeText.length > maxLength) {
            safeText.take(maxLength) + "..."
        } else {
            safeText
        }
    }
}