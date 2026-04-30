package com.example.tasteofbulgaria.model

data class TicketModel(
    var id: String = "",
    var eventId: String = "",
    var userId: String = "",
    var eventTitle: String = "",
    var quantity: Int = 1,
    var totalPrice: Double = 0.0,
    var purchasedAt: Long = 0L
)