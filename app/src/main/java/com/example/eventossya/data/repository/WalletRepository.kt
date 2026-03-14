package com.example.eventossya.data.repository

import com.example.eventossya.network.FunctionsGateway

class WalletRepository(
    private val functionsGateway: FunctionsGateway = FunctionsGateway()
) {
    suspend fun getWalletSaveUrl(ticketId: String): Result<String> {
        return functionsGateway.getWalletSaveUrl(ticketId)
    }
}
