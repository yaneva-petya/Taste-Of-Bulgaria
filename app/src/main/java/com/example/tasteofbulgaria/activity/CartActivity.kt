package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.activity.PaymentActivity
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.adapter.CartAdapter
import com.example.tasteofbulgaria.entity.TicketCartItem
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class CartActivity : AppCompatActivity() {

    private lateinit var appDatabase: AppDatabase
    private lateinit var listViewCart: ListView
    private lateinit var tvCartTotal: TextView
    private lateinit var tvCartEmpty: TextView
    private lateinit var btnCheckout: Button

    private var cartItems: MutableList<TicketCartItem> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        appDatabase = AppDatabase.getInstance(this)
        listViewCart = findViewById(R.id.listViewCart)
        tvCartTotal = findViewById(R.id.tvCartTotal)
        tvCartEmpty = findViewById(R.id.tvCartEmpty)
        btnCheckout = findViewById(R.id.btnCheckout)

        btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Количката е празна.", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, PaymentActivity::class.java))
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadCart()
    }

    private fun loadCart() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId.isNullOrBlank()) {
            cartItems = mutableListOf()
            bindCartAdapter()
            updateTotal()
            updateEmptyState()
            return
        }

        lifecycleScope.launch {
            val items = withContext(Dispatchers.IO) {
                appDatabase.ticketCartDao().getCartItemsByUser(userId)
            }
            cartItems = items.toMutableList()
            bindCartAdapter()
            updateTotal()
            updateEmptyState()
        }
    }

    private fun bindCartAdapter() {
        listViewCart.adapter = CartAdapter(
            context = this,
            items = cartItems,
            onDecrease = { item ->
                item.quantity -= 1
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        appDatabase.ticketCartDao().update(item)
                    }
                    loadCart()
                }
            },
            onIncrease = { item ->
                item.quantity += 1
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        appDatabase.ticketCartDao().update(item)
                    }
                    loadCart()
                }
            },
            onDelete = { item ->
                showDeleteDialog(item)
            }
        )
    }

    private fun updateTotal() {
        val total = cartItems.sumOf { it.pricePerTicket * it.quantity }
        tvCartTotal.text = String.format(Locale.getDefault(), "Обща сума: %.2f €", total)
    }

    private fun updateEmptyState() {
        if (cartItems.isEmpty()) {
            tvCartEmpty.visibility = View.VISIBLE
            listViewCart.visibility = View.GONE
            btnCheckout.isEnabled = false
            btnCheckout.alpha = 0.65f
        } else {
            tvCartEmpty.visibility = View.GONE
            listViewCart.visibility = View.VISIBLE
            btnCheckout.isEnabled = true
            btnCheckout.alpha = 1f
        }
    }

    private fun showDeleteDialog(item: TicketCartItem) {
        AlertDialog.Builder(this)
            .setTitle("Потвърждение за изтриване")
            .setMessage("Сигурна ли си, че желаеш да премахнеш събитието „${item.eventTitle}“ от количката?")
            .setPositiveButton("Изтрий") { _, _ ->
                val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@setPositiveButton
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        appDatabase.ticketCartDao().deleteByUserAndEventId(userId, item.eventId)
                    }
                    Toast.makeText(
                        this@CartActivity,
                        "Събитието беше премахнато от количката.",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadCart()
                }
            }
            .setNegativeButton("Отказ", null)
            .show()
    }
}