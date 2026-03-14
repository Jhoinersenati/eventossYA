package com.example.eventossya.data.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "USER" // ADMIN, STAFF, USER
)

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val startAt: Timestamp? = null,
    val venueName: String = "",
    val venueAddress: String = "",
    val imageUrl: String = "",
    val status: EventStatus = EventStatus.ACTIVE,
    val walletClassId: String? = null
)

enum class EventStatus {
    ACTIVE, CANCELLED, COMPLETED
}

data class TicketType(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val currency: String = "USD",
    val capacity: Int = 0,
    val sold: Int = 0
)

data class Order(
    val id: String = "",
    val userId: String = "",
    val eventId: String = "",
    val eventTitle: String = "",
    val totalAmount: Double = 0.0,
    val createdAt: Timestamp? = null,
    val status: OrderStatus = OrderStatus.CONFIRMED
)

enum class OrderStatus {
    PENDING, CONFIRMED, CANCELLED
}

data class Ticket(
    val id: String = "",
    val orderId: String = "",
    val eventId: String = "",
    val userId: String = "",
    val ticketTypeName: String = "",
    val eventTitle: String = "",
    val code: String = "",
    val status: TicketStatus = TicketStatus.ISSUED,
    val walletObjectId: String? = null
)

enum class TicketStatus {
    ISSUED, USED, REFUNDED
}
