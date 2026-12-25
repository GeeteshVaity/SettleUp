package com.gdevs.settleup.calculate

import com.gdevs.settleup.model.Person
import com.gdevs.settleup.model.Transaction
import kotlin.math.abs
import kotlin.math.min

data class SettlementResult(
    val fairShare: Double,
    val transactions: List<Transaction>
)

fun calculateSettlements(people: List<Person>, tripDay: Int? = null): SettlementResult {
    val scopedPeople = if (tripDay == null) {
        people
    } else {
        people.map { person ->
            person.copy(
                payments = person.payments.filter { it.tripDay == tripDay }.toMutableList()
            )
        }
    }
    if (scopedPeople.isEmpty()) return SettlementResult(0.0, emptyList())

    val fairShare = scopedPeople.sumOf { it.totalPaid() } / scopedPeople.size
    val debtors = mutableListOf<Pair<String, Double>>()
    val creditors = mutableListOf<Pair<String, Double>>()

    scopedPeople.forEach { person ->
        val balance = person.totalPaid() - fairShare
        when {
            balance < -0.01 -> debtors.add(person.name to balance)
            balance > 0.01 -> creditors.add(person.name to balance)
        }
    }

    val transactions = mutableListOf<Transaction>()
    var debtorIndex = 0
    var creditorIndex = 0

    while (debtorIndex < debtors.size && creditorIndex < creditors.size) {
        val debtor = debtors[debtorIndex]
        val creditor = creditors[creditorIndex]
        val amount = min(abs(debtor.second), creditor.second)

        transactions.add(
            Transaction(
                from = debtor.first,
                to = creditor.first,
                amount = Math.round(amount * 100.0) / 100.0
            )
        )

        val remainingDebt = debtor.second + amount
        val remainingCredit = creditor.second - amount
        debtors[debtorIndex] = debtor.first to remainingDebt
        creditors[creditorIndex] = creditor.first to remainingCredit

        if (abs(remainingDebt) < 0.01) debtorIndex++
        if (remainingCredit < 0.01) creditorIndex++
    }

    return SettlementResult(fairShare, transactions)
}
