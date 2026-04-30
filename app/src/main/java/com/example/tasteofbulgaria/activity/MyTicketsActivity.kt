package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tasteofbulgaria.AppDatabase
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.adapter.MyTicketsAdapter
import com.example.tasteofbulgaria.entity.PurchasedTicket
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyTicketsActivity : AppCompatActivity() {

    private lateinit var appDatabase: AppDatabase
    private lateinit var listViewMyTickets: ListView

    private var purchasedTickets: List<PurchasedTicket> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_tickets)

        appDatabase = AppDatabase.getInstance(this)
        listViewMyTickets = findViewById(R.id.listViewMyTickets)
    }

    override fun onResume() {
        super.onResume()
        loadTickets()
    }

    private fun loadTickets() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        lifecycleScope.launch {
            purchasedTickets = withContext(Dispatchers.IO) {
                appDatabase.purchasedTicketDao().getPurchasedTicketsByUser(userId)
            }

            listViewMyTickets.adapter = MyTicketsAdapter(
                context = this@MyTicketsActivity,
                items = purchasedTickets,
                onOpenMapClick = { ticket ->
                    openLocationInGoogleMaps(
                        city = ticket.city,
                        venue = ticket.venue,
                        title = ticket.eventTitle
                    )
                }
            )
        }
    }

    private fun openLocationInGoogleMaps(city: String, venue: String, title: String) {
        val query = listOf(venue, city, title)
            .filter { it.isNotBlank() }
            .joinToString(", ")

        val mapIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("geo:0,0?q=${Uri.encode(query)}")
        ).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (mapIntent.resolveActivity(packageManager) != null) {
            startActivity(mapIntent)
        } else {
            val browserIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(query)}")
            )
            startActivity(browserIntent)
        }
    }
}