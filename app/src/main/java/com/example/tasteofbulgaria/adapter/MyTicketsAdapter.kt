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
import com.example.tasteofbulgaria.entity.PurchasedTicket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MyTicketsAdapter(
    private val context: Context,
    private val items: List<PurchasedTicket>,
    private val onOpenMapClick: (PurchasedTicket) -> Unit
) : BaseAdapter() {

    private val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_my_ticket, parent, false)

        val item = items[position]

        val ivImage = view.findViewById<ImageView>(R.id.ivMyTicketImage)
        val tvTitle = view.findViewById<TextView>(R.id.tvMyTicketTitle)
        val tvLocation = view.findViewById<TextView>(R.id.tvMyTicketLocation)
        val tvDate = view.findViewById<TextView>(R.id.tvMyTicketDate)
        val tvQuantity = view.findViewById<TextView>(R.id.tvMyTicketQuantity)
        val tvTotal = view.findViewById<TextView>(R.id.tvMyTicketTotal)
        val btnOpenMap = view.findViewById<Button>(R.id.btnMyTicketOpenMap)

        tvTitle.text = item.eventTitle
        tvLocation.text = "${item.city}, ${item.venue}"
        tvDate.text = formatter.format(Date(item.dateMillis))
        tvQuantity.text = "Брой билети: ${item.quantity}"
        tvTotal.text = String.format(
            Locale.getDefault(),
            "Обща сума: %.2f €",
            item.totalPrice
        )

        btnOpenMap.setOnClickListener {
            onOpenMapClick(item)
        }

        if (!item.imageUrl.isNullOrBlank()) {
            Glide.with(context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivImage)
        } else {
            ivImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        return view
    }
}