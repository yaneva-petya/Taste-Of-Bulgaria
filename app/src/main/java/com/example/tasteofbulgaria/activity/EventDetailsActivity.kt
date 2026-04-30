package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.entity.TicketCartItem
import com.example.tasteofbulgaria.model.EventModel
import com.example.tasteofbulgaria.util.SessionManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventDetailsActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var appDatabase: AppDatabase

    private var selectedQuantity = 1
    private lateinit var event: EventModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_details)

        sessionManager = SessionManager(this)
        appDatabase = AppDatabase.getInstance(this)

        event = EventModel(
            id = intent.getStringExtra("eventId") ?: "",
            title = intent.getStringExtra("title") ?: "",
            description = intent.getStringExtra("description") ?: "",
            city = intent.getStringExtra("city") ?: "",
            venue = intent.getStringExtra("venue") ?: "",
            dateMillis = intent.getLongExtra("dateMillis", 0L),
            price = intent.getDoubleExtra("price", 0.0),
            latitude = intent.getDoubleExtra("latitude", 0.0),
            longitude = intent.getDoubleExtra("longitude", 0.0),
            availableTickets = intent.getIntExtra("availableTickets", 0),
            imageUrl = intent.getStringExtra("imageUrl") ?: ""
        )

        val ivEventImage = findViewById<ImageView>(R.id.ivEventImage)
        val tvTitle = findViewById<TextView>(R.id.tvEventTitle)
        val tvDescription = findViewById<TextView>(R.id.tvEventDescription)
        val tvLocation = findViewById<TextView>(R.id.tvEventLocation)
        val tvDate = findViewById<TextView>(R.id.tvEventDate)
        val tvPrice = findViewById<TextView>(R.id.tvEventPrice)
        val tvAvailable = findViewById<TextView>(R.id.tvAvailableTickets)
        val tvTicketQuantity = findViewById<TextView>(R.id.tvTicketQuantity)
        val tvAdminInfo = findViewById<TextView>(R.id.tvAdminInfo)

        val btnDecrease = findViewById<Button>(R.id.btnDecreaseTicket)
        val btnIncrease = findViewById<Button>(R.id.btnIncreaseTicket)
        val btnAddToCart = findViewById<Button>(R.id.btnAddToCart)
        val btnOpenMap = findViewById<Button>(R.id.btnOpenMap)
        val layoutTicketControls = findViewById<LinearLayout>(R.id.layoutTicketControls)

        tvTitle.text = event.title
        tvDescription.text = event.description
        tvLocation.text = "${event.city}, ${event.venue}"
        tvDate.text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(event.dateMillis))
        tvPrice.text = String.format(Locale.getDefault(), "Цена: %.2f €", event.price)
        tvAvailable.text = "Налични билети: ${event.availableTickets}"
        tvTicketQuantity.text = selectedQuantity.toString()

        if (event.imageUrl.isNotBlank()) {
            Glide.with(this)
                .load(event.imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivEventImage)
        } else {
            ivEventImage.setImageResource(R.drawable.ic_launcher_foreground)
        }

        val isAdmin = sessionManager.getUserRole() == "ADMIN"
        if (isAdmin) {
            layoutTicketControls.visibility = View.GONE
            btnAddToCart.visibility = View.GONE
            tvAdminInfo.visibility = View.VISIBLE
        } else {
            layoutTicketControls.visibility = View.VISIBLE
            btnAddToCart.visibility = View.VISIBLE
            tvAdminInfo.visibility = View.GONE
        }

        btnDecrease.setOnClickListener {
            if (selectedQuantity > 1) {
                selectedQuantity--
                tvTicketQuantity.text = selectedQuantity.toString()
            }
        }

        btnIncrease.setOnClickListener {
            if (selectedQuantity < event.availableTickets) {
                selectedQuantity++
                tvTicketQuantity.text = selectedQuantity.toString()
            } else {
                Toast.makeText(
                    this,
                    "Не може да изберете повече билети от наличните.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnAddToCart.setOnClickListener {
            val userId = FirebaseAuth.getInstance().currentUser?.uid
            if (userId.isNullOrBlank()) {
                Toast.makeText(this, "Няма активен потребител.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (event.availableTickets <= 0) {
                Toast.makeText(this, "Няма налични билети за това събитие.", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val existing = withContext(Dispatchers.IO) {
                    appDatabase.ticketCartDao().getByUserAndEventId(userId, event.id)
                }

                if (existing == null) {
                    val item = TicketCartItem(
                        "${userId}_${event.id}",
                        userId,
                        event.id,
                        event.title,
                        event.city,
                        event.venue,
                        event.dateMillis,
                        event.price,
                        selectedQuantity,
                        event.availableTickets,
                        event.imageUrl
                    )

                    withContext(Dispatchers.IO) {
                        appDatabase.ticketCartDao().insert(item)
                    }

                    Toast.makeText(
                        this@EventDetailsActivity,
                        "Събитието беше добавено в количката.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val newQuantity = existing.quantity + selectedQuantity
                    if (newQuantity > event.availableTickets) {
                        Toast.makeText(
                            this@EventDetailsActivity,
                            "Няма достатъчно налични билети за избраното количество.",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@launch
                    }

                    existing.quantity = newQuantity
                    existing.availableTickets = event.availableTickets
                    existing.pricePerTicket = event.price
                    existing.imageUrl = event.imageUrl

                    withContext(Dispatchers.IO) {
                        appDatabase.ticketCartDao().update(existing)
                    }

                    Toast.makeText(
                        this@EventDetailsActivity,
                        "Количеството в количката беше обновено.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        if (event.availableTickets == 0) {
            btnAddToCart.isEnabled = false
            btnIncrease.isEnabled = false
            btnDecrease.isEnabled = false
        }

        btnOpenMap.setOnClickListener {
            openLocationInGoogleMaps(
                city = event.city,
                venue = event.venue,
                latitude = event.latitude,
                longitude = event.longitude
            )
        }
    }

    private fun openLocationInGoogleMaps(
        city: String,
        venue: String,
        latitude: Double,
        longitude: Double
    ) {
        val placeQuery = listOf(venue, city)
            .filter { it.isNotBlank() }
            .joinToString(", ")

        val gmmIntentUri = when {
            placeQuery.isNotBlank() -> Uri.parse("geo:0,0?q=${Uri.encode(placeQuery)}")
            latitude != 0.0 && longitude != 0.0 -> Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
            else -> {
                Toast.makeText(this, "Няма налична локация за това събитие.", Toast.LENGTH_SHORT)
                    .show()
                return
            }
        }

        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val browserUri = when {
                placeQuery.isNotBlank() ->
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(placeQuery)}")
                latitude != 0.0 && longitude != 0.0 ->
                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
                else -> return
            }
            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        }
    }
}