package com.example.eventossya.domain

import com.example.eventossya.data.repository.WalletRepository

class GetWalletSaveUrlUseCase(
    private val walletRepository: WalletRepository = WalletRepository()
) {
    suspend operator fun invoke(ticketId: String): Result<String> {
        return walletRepository.getWalletSaveUrl(ticketId)
    }
}
