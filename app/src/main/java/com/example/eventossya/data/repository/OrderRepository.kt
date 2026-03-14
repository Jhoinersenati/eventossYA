package com.example.eventossya.data.repository

import com.example.eventossya.data.model.*
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.*

class OrderRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun createOrderAndTicket(event: Event, ticketType: TicketType): Result<String> {
        val userId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no identificado"))
        
        return try {
            val batch = firestore.batch()

            // 1. Crear la Orden
            val orderRef = firestore.collection("orders").document()
            val order = Order(
                id = orderRef.id,
                userId = userId,
                eventId = event.id,
                eventTitle = event.title,
                totalAmount = ticketType.price,
                createdAt = Timestamp(Date()),
                status = OrderStatus.CONFIRMED
            )
            batch.set(orderRef, order)

            // 2. Crear el Ticket automáticamente (Lo que pedías)
            val ticketRef = firestore.collection("tickets").document()
            val ticket = Ticket(
                id = ticketRef.id,
                orderId = orderRef.id,
                eventId = event.id,
                userId = userId,
                ticketTypeName = ticketType.name,
                eventTitle = event.title,
                code = UUID.randomUUID().toString().substring(0, 8).uppercase(), // Genera código QR auto
                status = TicketStatus.ISSUED
            )
            batch.set(ticketRef, ticket)

            // 3. Ejecutar todo en un solo paso
            batch.commit().await()
            Result.success(ticketRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
