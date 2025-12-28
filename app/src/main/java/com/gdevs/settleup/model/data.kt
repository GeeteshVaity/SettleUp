package com.gdevs.settleup.model

data class Payment(
    val id: Long = System.currentTimeMillis(),
    val amount: Double
)

data class Person(
    var name: String,
    val payments: MutableList<Payment> = mutableListOf()
) {
    fun totalPaid(): Double = payments.sumOf { it.amount }
}

data class Transaction(
    val from: String,
    val to: String,
    val amount: Double
)
