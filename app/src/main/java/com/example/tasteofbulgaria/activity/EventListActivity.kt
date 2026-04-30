package com.example.tasteofbulgaria.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.adapter.EventAdapter
import com.example.tasteofbulgaria.model.EventModel
import com.example.tasteofbulgaria.repository.FirebaseRepository
import java.util.Locale

class EventListActivity : AppCompatActivity() {

    private lateinit var repository: FirebaseRepository
    private lateinit var listViewEvents: ListView
    private lateinit var etSearchEvent: EditText

    private var allEvents: List<EventModel> = emptyList()
    private var filteredEvents: List<EventModel> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_event_list)

        repository = FirebaseRepository()
        listViewEvents = findViewById(R.id.listViewEvents)
        etSearchEvent = findViewById(R.id.etSearchEvent)

        loadEvents()
        setupSearch()
        setupItemClick()
    }

    private fun loadEvents() {
        repository.loadEvents { events ->
            allEvents = events
            filteredEvents = events
            showEvents(filteredEvents)
        }
    }

    private fun setupSearch() {
        etSearchEvent.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterEvents(s?.toString().orEmpty())
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun setupItemClick() {
        listViewEvents.setOnItemClickListener { _, _, position, _ ->
            val event = filteredEvents[position]

            val intent = Intent(this, EventDetailsActivity::class.java).apply {
                putExtra("eventId", event.id)
                putExtra("title", event.title)
                putExtra("description", event.description)
                putExtra("city", event.city)
                putExtra("venue", event.venue)
                putExtra("dateMillis", event.dateMillis)
                putExtra("price", event.price)
                putExtra("latitude", event.latitude)
                putExtra("longitude", event.longitude)
                putExtra("availableTickets", event.availableTickets)
                putExtra("imageUrl", event.imageUrl)
            }

            startActivity(intent)
        }
    }

    private fun filterEvents(query: String) {
        val searchText = query.trim().lowercase(Locale.getDefault())

        filteredEvents = if (searchText.isBlank()) {
            allEvents
        } else {
            allEvents.filter { event ->
                event.title.lowercase(Locale.getDefault()).contains(searchText) ||
                event.city.lowercase(Locale.getDefault()).contains(searchText) ||
                event.venue.lowercase(Locale.getDefault()).contains(searchText)
            }
        }

        showEvents(filteredEvents)
    }

    private fun showEvents(events: List<EventModel>) {
        listViewEvents.adapter = EventAdapter(this, events)
    }
}