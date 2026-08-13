package com.c2c.model

import kotlinx.serialization.Serializable

@Serializable
data class GemPackage(
    val id: String,
    val name: String,
    val priceInr: Int,
    val gems: Int,
    val bonusGems: Int = 0,
    val isPopular: Boolean = false,
) {
    val totalGems: Int
        get() = gems + bonusGems
    
    val pricePerGem: Float
        get() = priceInr.toFloat() / totalGems
}

@Serializable
data class GemTransaction(
    val id: String,
    val userId: String, // buyer
    val creatorId: String?, // recipient if gifting
    val type: TransactionType,
    val amount: Int, // gems
    val priceInr: Int,
    val status: TransactionStatus = TransactionStatus.Pending,
    val paymentGatewayRef: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0,
)

@Serializable
enum class TransactionType {
    Purchase,      // Buying gems
    Gift,          // Gifting gems to creator
    Refund,        // Refund
    Payout,        // Creator withdrawal
    PlatformFee,   // Platform fee deduction
}

@Serializable
enum class TransactionStatus {
    Pending,
    Processing,
    Completed,
    Failed,
    Refunded,
    Cancelled,
}

@Serializable
data class CreatorEarnings(
    val creatorId: String,
    val totalGemsReceived: Long = 0,
    val totalInrEarned: Double = 0.0,
    val pendingPayout: Double = 0.0,
    val totalPaidOut: Double = 0.0,
    val lastPayoutAt: Long = 0,
    val payoutHistory: List<PayoutRecord> = emptyList(),
)

@Serializable
data class PayoutRecord(
    val id: String,
    val amountInr: Double,
    val gemsConverted: Long,
    val status: PayoutStatus = PayoutStatus.Pending,
    val initiatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long = 0,
    val bankRef: String? = null,
)

@Serializable
enum class PayoutStatus {
    Pending,
    Processing,
    Completed,
    Failed,
    Rejected,
}

@Serializable
data class PlatformConfig(
    val platformFeePercent: Int = 30,
    val gemToInrRate: Double = 1.0, // 1 gem = 1 INR before fees
    val minPayoutInr: Double = 100.0,
    val gstRate: Double = 0.18,
    val paymentGatewayFeePercent: Double = 0.02,
) {
    fun calculateCreatorShare(gems: Int): Double {
        val grossInr = gems * gemToInrRate
        val afterGst = grossInr * (1 - gstRate)
        val afterGateway = afterGst * (1 - paymentGatewayFeePercent)
        return afterGateway * (1 - platformFeePercent / 100.0)
    }
}