package com.example.eventossya.data.repository

import com.example.eventossya.data.model.Event
import com.example.eventossya.data.model.TicketType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class EventRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val eventsCollection = firestore.collection("events")

    suspend fun getEvents(): Result<List<Event>> {
        return try {
            val snapshot = eventsCollection.get().await()
            val events = snapshot.toObjects(Event::class.java)
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createEvent(event: Event, ticketTypes: List<TicketType>): Result<String> {
        return try {
            // 1. Obtener referencia: Usar ID existente si lo tiene (Update), o generar uno nuevo (Create)
            val docRef = if (event.id.isNotEmpty()) {
                eventsCollection.document(event.id)
            } else {
                eventsCollection.document()
            }
            
            val eventWithId = event.copy(id = docRef.id)
            docRef.set(eventWithId).await()

            // 2. Manejar la subcolección de tipos de ticket
            val ticketTypesRef = docRef.collection("ticketTypes")
            
            // Opcional: Si es una actualización, podrías querer limpiar los tipos anteriores 
            // o simplemente sobreescribirlos. Aquí los sobreescribimos/añadimos:
            for (type in ticketTypes) {
                val typeRef = if (type.id.isNotEmpty()) {
                    ticketTypesRef.document(type.id)
                } else {
                    ticketTypesRef.document()
                }
                typeRef.set(type.copy(id = typeRef.id)).await()
            }

            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTicketTypes(eventId: String): Result<List<TicketType>> {
        return try {
            val snapshot = eventsCollection.document(eventId).collection("ticketTypes").get().await()
            val types = snapshot.toObjects(TicketType::class.java)
            Result.success(types)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(eventId: String): Result<Unit> {
        return try {
            eventsCollection.document(eventId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEvent(event: Event): Result<Unit> {
        return try {
            eventsCollection.document(event.id).set(event).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
