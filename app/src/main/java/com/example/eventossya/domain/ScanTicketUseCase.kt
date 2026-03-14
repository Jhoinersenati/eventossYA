package com.example.eventossya.domain

import com.example.eventossya.data.repository.ScannerRepository

class ScanTicketUseCase(
    private val scannerRepository: ScannerRepository = ScannerRepository()
) {
    suspend operator fun invoke(code: String): Result<String> {
        return scannerRepository.scanTicket(code)
    }
}
