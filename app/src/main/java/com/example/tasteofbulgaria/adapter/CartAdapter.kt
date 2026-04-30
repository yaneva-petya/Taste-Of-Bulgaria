package com.example.tasteofbulgaria.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.entity.TicketCartItem
import java.util.Locale

class CartAdapter(
    private val context: Context,
    private val items: MutableList<TicketCartItem>,
    private val onDecrease: (TicketCartItem) -> Unit,
    private val onIncrease: (TicketCartItem) -> Unit,
    private val onDelete: (TicketCartItem) -> Unit
) : BaseAdapter() {

    private var visibleDeleteButton: ImageButton? = null

    override fun getCount(): Int = items.size

    override fun getItem(position: Int): Any = items[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_cart_event, parent, false)

        val item = items[position]

        val ivImage = view.findViewById<ImageView>(R.id.ivCartEventImage)
        val tvTitle = view.findViewById<TextView>(R.id.tvCartEventTitle)
        val tvLocation = view.findViewById<TextView>(R.id.tvCartEventLocation)
        val tvPrice = view.findViewById<TextView>(R.id.tvCartEventPrice)
        val tvAvailable = view.findViewById<TextView>(R.id.tvCartAvailable)
        val tvQuantity = view.findViewById<TextView>(R.id.tvCartQuantity)
        val btnDecrease = view.findViewById<Button>(R.id.btnCartDecrease)
        val btnIncrease = view.findViewById<Button>(R.id.btnCartIncrease)
        val btnDelete = view.findViewById<ImageButton>(R.id.btnDeleteCartItem)

        tvTitle.text = item.eventTitle
        tvLocation.text = "${item.city}, ${item.venue}"
        tvPrice.text = String.format(
            Locale.getDefault(),
            "Цена: %.2f €",
            item.pricePerTicket * item.quantity
        )
        tvAvailable.text = "Налични билети: ${item.availableTickets}"
        tvQuantity.text = item.quantity.toString()

        if (!item.imageUrl.isNullOrBlank()) {
            Glide.with(context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivImage)
        } else {
            ivImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        view.setOnLongClickListener {
            visibleDeleteButton?.visibility = View.GONE
            btnDelete.visibility = View.VISIBLE
            visibleDeleteButton = btnDelete
            true
        }

        view.setOnClickListener {
            if (btnDelete.visibility == View.VISIBLE) {
                btnDelete.visibility = View.GONE
                if (visibleDeleteButton == btnDelete) {
                    visibleDeleteButton = null
                }
            }
        }

        btnDelete.setOnClickListener {
            onDelete(item)
        }

        btnDecrease.setOnClickListener {
            if (item.quantity > 1) {
                onDecrease(item)
            }
        }

        btnIncrease.setOnClickListener {
            if (item.quantity < item.availableTickets) {
                onIncrease(item)
            } else {
                Toast.makeText(
                    context,
                    "Не може да изберете повече билети от наличните.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        return view
    }
}