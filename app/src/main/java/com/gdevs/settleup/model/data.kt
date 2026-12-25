package com.gdevs.settleup.model

import java.util.UUID
import kotlin.math.roundToLong

data class Payment(
    val id: Long = System.currentTimeMillis(),
    val amount: Double,
    val description: String = "",
    val tripDay: Int? = null,
    // Empty means the payment is shared by every member of the group or trip.
    val participantIds: List<String> = emptyList()
)

data class Person(
    var name: String,
    val payments: MutableList<Payment> = mutableListOf(),
    val id: String = UUID.randomUUID().toString()
) {
    fun totalPaid(): Double = payments.sumOf { it.amount }
}

data class ExpenseGroup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val members: List<Person> = emptyList(),
    val tripDurationDays: Int? = null,
    val tripStartDateMillis: Long? = null,
    val dailySummaries: Map<Int, String> = emptyMap(),
    val settledTransfers: List<SettledTransfer> = emptyList()
)

data class SettledTransfer(
    val scopeDay: Int?,
    val from: String,
    val to: String,
    val amountPaise: Long,
    val settledAt: Long = System.currentTimeMillis()
)

data class Transaction(
    val from: String,
    val to: String,
    val amount: Double,
    val amountPaise: Long = (amount * 100.0).roundToLong(),
    val breakdown: List<TransactionExpenseBreakdown> = emptyList(),
    val adjustments: List<TransactionAdjustment> = emptyList()
)

data class TransactionExpenseBreakdown(
    val paymentId: Long,
    val description: String,
    val amountPaise: Long,
    val originalAmountPaise: Long,
    val offsetPaise: Long
)

data class TransactionAdjustment(
    val paymentId: Long,
    val description: String,
    val amountPaise: Long
)
