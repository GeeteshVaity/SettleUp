package com.gdevs.settleup.calculate

import com.gdevs.settleup.data.formatTripDate
import com.gdevs.settleup.data.tripDayDateMillis
import com.gdevs.settleup.model.Person
import com.gdevs.settleup.model.SettledTransfer
import com.gdevs.settleup.model.Transaction

data class SettlementItem(
    val scopeDay: Int?,
    val transaction: Transaction,
    val carriedFromDay: Int? = null,
    val carriedFromDateLabel: String? = null
)

fun isTransferSettled(
    settled: List<SettledTransfer>,
    scopeDay: Int?,
    transaction: Transaction
): Boolean = settled.any { record ->
    record.scopeDay == scopeDay &&
        record.from == transaction.from &&
        record.to == transaction.to &&
        record.amountPaise == transaction.amountPaise
}

/**
 * Lists the payments to make for the selected settlement scope.
 * Day settlements also include pending payments from earlier trip days.
 * Cleared payments (marked as done) are left out.
 */
fun buildSettlementItems(
    people: List<Person>,
    day: Int?,
    settled: List<SettledTransfer>,
    tripStartDateMillis: Long?,
    currentResult: SettlementResult? = null,
    resultForDay: ((Int?) -> SettlementResult)? = null
): List<SettlementItem> {
    fun resultFor(targetDay: Int?): SettlementResult =
        resultForDay?.invoke(targetDay) ?: calculateSettlements(people, targetDay)

    if (day == null || tripStartDateMillis == null) {
        val transactions = currentResult?.transactions
            ?: resultFor(day).transactions
        return transactions
            .filterNot { isTransferSettled(settled, day, it) }
            .map { SettlementItem(scopeDay = day, transaction = it) }
    }

    val items = mutableListOf<SettlementItem>()
    for (earlierDay in 1 until day) {
        resultFor(earlierDay).transactions.forEach { transaction ->
            if (!isTransferSettled(settled, earlierDay, transaction)) {
                items.add(
                    SettlementItem(
                        scopeDay = earlierDay,
                        transaction = transaction,
                        carriedFromDay = earlierDay,
                        carriedFromDateLabel = formatTripDate(
                            tripDayDateMillis(tripStartDateMillis, earlierDay)
                        )
                    )
                )
            }
        }
    }
    val currentTransactions = currentResult?.transactions
        ?: resultFor(day).transactions
    currentTransactions.forEach { transaction ->
        if (!isTransferSettled(settled, day, transaction)) {
            items.add(SettlementItem(scopeDay = day, transaction = transaction))
        }
    }
    return items
}
