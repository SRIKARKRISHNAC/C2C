package com.c2c.repository

import com.c2c.model.*
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class SupabaseEconomyRepository : EconomyRepository {
    private val client = SupabaseModule.client

    private val _userGems = MutableStateFlow(2450)
    private val _creatorEarnings = MutableStateFlow(
        CreatorEarnings(
            creatorId = "current_user",
            totalGemsReceived = 125000,
            totalInrEarned = 87500.0,
            pendingPayout = 12500.0
        )
    )
    private val _gemPackages = MutableStateFlow(
        listOf(
            GemPackage("p1", "Starter", 99, 100),
            GemPackage("p2", "Popular", 249, 260, 10, true),
            GemPackage("p3", "Pro", 499, 550, 50),
            GemPackage("p4", "Legend", 999, 1200, 200)
        )
    )

    override val userGems: StateFlow<Int> = _userGems.asStateFlow()
    override val creatorEarnings: StateFlow<CreatorEarnings> = _creatorEarnings.asStateFlow()
    override val gemPackages: StateFlow<List<GemPackage>> = _gemPackages.asStateFlow()

    override suspend fun purchaseGems(packageId: String): Result<GemTransaction> = withContext(Dispatchers.IO) {
        val pkg = _gemPackages.value.find { it.id == packageId }
            ?: return@withContext Result.failure(IllegalArgumentException("Package not found"))

        val userId = client.auth.currentUserOrNull()?.id ?: "current_user"
        val txn = GemTransaction(
            id = "txn_${System.currentTimeMillis()}",
            userId = userId,
            creatorId = null,
            type = TransactionType.Purchase,
            amount = pkg.totalGems,
            priceInr = pkg.priceInr,
            status = TransactionStatus.Completed
        )

        _userGems.value += pkg.totalGems

        try {
            client.postgrest["gem_transactions"].insert(
                mapOf(
                    "user_id" to userId,
                    "type" to "Purchase",
                    "amount" to pkg.totalGems,
                    "price_inr" to pkg.priceInr
                )
            )
        } catch (e: Exception) {
            println("Gem transaction insert fallback: ${e.message}")
        }

        Result.success(txn)
    }

    override suspend fun giftGems(creatorId: String, amount: Int): Result<GemTransaction> = withContext(Dispatchers.IO) {
        if (_userGems.value < amount) {
            return@withContext Result.failure(IllegalArgumentException("Insufficient gem balance"))
        }

        val userId = client.auth.currentUserOrNull()?.id ?: "current_user"
        val txn = GemTransaction(
            id = "txn_${System.currentTimeMillis()}",
            userId = userId,
            creatorId = creatorId,
            type = TransactionType.Gift,
            amount = amount,
            priceInr = amount,
            status = TransactionStatus.Completed
        )

        _userGems.value -= amount

        try {
            client.postgrest["gem_transactions"].insert(
                mapOf(
                    "user_id" to userId,
                    "creator_id" to creatorId,
                    "type" to "Gift",
                    "amount" to amount
                )
            )
        } catch (e: Exception) {
            println("Gift transaction fallback: ${e.message}")
        }

        Result.success(txn)
    }

    override suspend fun requestPayout(amount: Double): Result<PayoutRecord> = withContext(Dispatchers.IO) {
        val record = PayoutRecord(
            id = "payout_${System.currentTimeMillis()}",
            amountInr = amount,
            gemsConverted = amount.toLong(),
            status = PayoutStatus.Processing
        )
        Result.success(record)
    }

    override fun getTransactionHistory(): Result<List<GemTransaction>> {
        return Result.success(emptyList())
    }
}
