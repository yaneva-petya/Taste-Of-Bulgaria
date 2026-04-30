package com.example.tasteofbulgaria.model

data class EventModel(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var city: String = "",
    var venue: String = "",
    var dateMillis: Long = 0L,
    var price: Double = 0.0,
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var imageUrl: String = "",
    var availableTickets: Int = 0
)