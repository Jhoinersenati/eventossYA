package com.example.eventossya.data.repository

import com.example.eventossya.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun registerWithEmail(name: String, email: String, password: String): Result<User> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw Exception("Error al crear usuario")
            
            // AUTOMATIZACIÓN: Crear el perfil en Firestore inmediatamente
            val user = User(
                uid = uid, 
                name = name, 
                email = email, 
                role = if (email == "velascohilariojhoiner@gmail.com") "ADMIN" else "USER"
            )
            
            firestore.collection("users").document(uid).set(user).await()
            
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
