package com.example.eventossya.network

import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.tasks.await

class FunctionsGateway {
    private val functions = FirebaseFunctions.getInstance()

    suspend fun getWalletSaveUrl(ticketId: String): Result<String> {
        val data = hashMapOf("ticketId" to ticketId)
        return call("getWalletSaveUrl", data, "saveUrl")
    }

    suspend fun scanTicket(code: String): Result<String> {
        val data = hashMapOf("code" to code)
        return call("scanTicket", data, "message")
    }

    private suspend fun call(name: String, data: Any, resultKey: String): Result<String> {
        return try {
            val result = functions.getHttpsCallable(name).call(data).await()
            val response = result.data as? Map<*, *>
            val value = response?.get(resultKey) as? String
            
            if (value != null) {
                Result.success(value)
            } else {
                Result.failure(Exception("La respuesta del servidor no contiene la clave: $resultKey"))
            }
        } catch (e: Exception) {
            val message = when (e) {
                is FirebaseFunctionsException -> {
                    "Error de Firebase [${e.code}]: ${e.message}"
                }
                else -> e.localizedMessage ?: "Error desconocido en la comunicación con el servidor"
            }
            Result.failure(Exception(message))
        }
    }
}
