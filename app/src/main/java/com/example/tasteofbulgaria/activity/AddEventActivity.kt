package com.example.tasteofbulgaria.activity

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.tasteofbulgaria.R
import com.example.tasteofbulgaria.model.EventModel
import com.example.tasteofbulgaria.repository.FirebaseRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEventActivity : AppCompatActivity() {

    private lateinit var repository: FirebaseRepository
    private val calendar: Calendar = Calendar.getInstance()
    private var eventId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_event)

        repository = FirebaseRepository()

        val tvTitle = findViewById<TextView>(R.id.tvAddEventScreenTitle)
        val etTitle = findViewById<EditText>(R.id.etEventTitle)
        val etDescription = findViewById<EditText>(R.id.etEventDescription)
        val etCity = findViewById<EditText>(R.id.etEventCity)
        val etVenue = findViewById<EditText>(R.id.etEventVenue)
        val etDate = findViewById<EditText>(R.id.etEventDate)
        val etTime = findViewById<EditText>(R.id.etEventTime)
        val etPrice = findViewById<EditText>(R.id.etEventPrice)
        val etLatitude = findViewById<EditText>(R.id.etEventLatitude)
        val etLongitude = findViewById<EditText>(R.id.etEventLongitude)
        val etAvailableTickets = findViewById<EditText>(R.id.etEventAvailableTickets)
        val etImageUrl = findViewById<EditText>(R.id.etEventImageUrl)
        val btnPickDate = findViewById<Button>(R.id.btnPickDate)
        val btnPickTime = findViewById<Button>(R.id.btnPickTime)
        val btnSave = findViewById<Button>(R.id.btnSaveEvent)

        eventId = intent.getStringExtra("eventId") ?: ""

        if (eventId.isNotBlank()) {
            tvTitle.text = "Редакция на събитие"
            btnSave.text = "Запази промените"

            etTitle.setText(intent.getStringExtra("title") ?: "")
            etDescription.setText(intent.getStringExtra("description") ?: "")
            etCity.setText(intent.getStringExtra("city") ?: "")
            etVenue.setText(intent.getStringExtra("venue") ?: "")
            etPrice.setText(intent.getDoubleExtra("price", 0.0).toString())
            etLatitude.setText(intent.getDoubleExtra("latitude", 0.0).toString())
            etLongitude.setText(intent.getDoubleExtra("longitude", 0.0).toString())
            etAvailableTickets.setText(intent.getIntExtra("availableTickets", 0).toString())
            etImageUrl.setText(intent.getStringExtra("imageUrl") ?: "")

            val existingDateMillis = intent.getLongExtra("dateMillis", System.currentTimeMillis())
            calendar.timeInMillis = existingDateMillis
        }

        etDate.setText(formatDate())
        etTime.setText(formatTime())

        btnPickDate.setOnClickListener {
            showDatePicker(etDate)
        }

        btnPickTime.setOnClickListener {
            showTimePicker(etTime)
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val city = etCity.text.toString().trim()
            val venue = etVenue.text.toString().trim()
            val price = etPrice.text.toString().trim().toDoubleOrNull()
            val latitude = etLatitude.text.toString().trim().toDoubleOrNull()
            val longitude = etLongitude.text.toString().trim().toDoubleOrNull()
            val availableTickets = etAvailableTickets.text.toString().trim().toIntOrNull()
            val imageUrl = etImageUrl.text.toString().trim()

            if (title.isBlank() ||
                description.isBlank() ||
                city.isBlank() ||
                venue.isBlank() ||
                price == null ||
                latitude == null ||
                longitude == null ||
                availableTickets == null
            ) {
                Toast.makeText(
                    this,
                    "Моля, попълнете коректно всички задължителни полета.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val event = EventModel(
                id = eventId,
                title = title,
                description = description,
                city = city,
                venue = venue,
                dateMillis = calendar.timeInMillis,
                price = price,
                latitude = latitude,
                longitude = longitude,
                imageUrl = imageUrl,
                availableTickets = availableTickets
            )

            repository.createOrUpdateEvent(event) { success ->
                Toast.makeText(
                    this,
                    if (success) {
                        if (eventId.isBlank()) {
                            "Събитието беше добавено успешно."
                        } else {
                            "Събитието беше обновено успешно."
                        }
                    } else {
                        if (eventId.isBlank()) {
                            "Възникна проблем при добавянето на събитието."
                        } else {
                            "Възникна проблем при обновяването на събитието."
                        }
                    },
                    Toast.LENGTH_SHORT
                ).show()

                if (success) {
                    finish()
                }
            }
        }
    }

    private fun showDatePicker(etDate: EditText) {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            calendar.set(Calendar.YEAR, selectedYear)
            calendar.set(Calendar.MONTH, selectedMonth)
            calendar.set(Calendar.DAY_OF_MONTH, selectedDay)
            etDate.setText(formatDate())
        }, year, month, day).show()
    }

    private fun showTimePicker(etTime: EditText) {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(this, { _, selectedHour, selectedMinute ->
            calendar.set(Calendar.HOUR_OF_DAY, selectedHour)
            calendar.set(Calendar.MINUTE, selectedMinute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            etTime.setText(formatTime())
        }, hour, minute, true).show()
    }

    private fun formatDate(): String {
        return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(calendar.time)
    }

    private fun formatTime(): String {
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(calendar.time)
    }
}