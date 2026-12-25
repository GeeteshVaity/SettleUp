package com.gdevs.settleup.model

import java.util.UUID

data class Payment(
    val id: Long = System.currentTimeMillis(),
    val amount: Double,
    val description: String = "",
    val tripDay: Int? = null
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
    val dailySummaries: Map<Int, String> = emptyMap()
)

data class Transaction(
    val from: String,
    val to: String,
    val amount: Double
)
