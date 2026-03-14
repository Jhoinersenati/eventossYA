package com.example.eventossya.data.repository

import com.example.eventossya.data.model.Ticket
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class TicketRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun getTicketsForUser(): Result<List<Ticket>> {
        val userId = auth.currentUser?.uid ?: return Result.failure(Exception("Usuario no autenticado"))
        
        return try {
            val snapshot = firestore.collection("tickets")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            
            val tickets = snapshot.toObjects(Ticket::class.java)
            Result.success(tickets)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
