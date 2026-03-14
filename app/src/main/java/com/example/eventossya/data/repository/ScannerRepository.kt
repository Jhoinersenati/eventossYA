package com.example.eventossya.data.repository

import com.example.eventossya.network.FunctionsGateway

class ScannerRepository(
    private val functionsGateway: FunctionsGateway = FunctionsGateway()
) {
    suspend fun scanTicket(code: String): Result<String> {
        return functionsGateway.scanTicket(code)
    }
}
