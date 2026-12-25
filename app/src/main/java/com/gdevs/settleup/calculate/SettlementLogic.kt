package com.gdevs.settleup.calculate

import com.gdevs.settleup.model.Person
import com.gdevs.settleup.model.Transaction
import com.gdevs.settleup.model.TransactionAdjustment
import com.gdevs.settleup.model.TransactionExpenseBreakdown
import kotlin.math.min
import kotlin.math.roundToLong

data class ExpenseAllocation(
    val paymentId: Long,
    val payerId: String,
    val payer: String,
    val participantId: String,
    val participant: String,
    val description: String,
    val amountPaise: Long,
    val isPayer: Boolean
)

data class SettlementDebt(
    val paymentId: Long,
    val fromPersonId: String,
    val from: String,
    val toPersonId: String,
    val to: String,
    val description: String,
    val amountPaise: Long
)

data class MutualCancellation(
    val firstPerson: String,
    val secondPerson: String,
    val firstToSecondDebts: List<SettlementDebt>,
    val secondToFirstDebts: List<SettlementDebt>,
    val cancelledAmountPaise: Long,
    val finalFrom: String?,
    val finalTo: String?,
    val finalAmountPaise: Long
)

data class SettlementResult(
    val fairShare: Double,
    val transactions: List<Transaction>,
    val totalExpensesPaise: Long = 0L,
    val expenseAllocations: List<ExpenseAllocation> = emptyList(),
    val originalDebts: List<SettlementDebt> = emptyList(),
    val cancellations: List<MutualCancellation> = emptyList(),
    val hasCustomSplits: Boolean = false
)

private data class DebtDirection(val fromPersonId: String, val toPersonId: String)

fun calculateSettlements(
    people: List<Person>,
    tripDay: Int? = null
): SettlementResult {
    val scopedPeople = if (tripDay == null) {
        people
    } else {
        people.map { person ->
            person.copy(
                payments = person.payments
                    .filter { it.tripDay == tripDay }
                    .toMutableList()
            )
        }
    }

    if (scopedPeople.isEmpty()) return SettlementResult(0.0, emptyList())

    val allocations = mutableListOf<ExpenseAllocation>()
    val originalDebts = mutableListOf<SettlementDebt>()
    var totalExpensesPaise = 0L
    var hasCustomSplits = false
    val memberCount = scopedPeople.size
    val allMembers = scopedPeople.withIndex().toList()

    scopedPeople.forEachIndexed { payerIndex, payer ->
        payer.payments.forEach { payment ->
            val paymentPaise = payment.amount.toPaise()
            totalExpensesPaise = Math.addExact(totalExpensesPaise, paymentPaise)
            if (paymentPaise == 0L) return@forEach

            // A payment is shared only by the chosen people. An empty list means everyone.
            val chosenIds = payment.participantIds.toSet()
            val participants = if (chosenIds.isEmpty()) {
                allMembers
            } else {
                val chosen = allMembers.filter { it.value.id in chosenIds }
                if (chosen.size < memberCount) hasCustomSplits = true
                chosen.ifEmpty { allMembers }
            }
            if (chosenIds.isNotEmpty() && scopedPeople.any { it.id !in chosenIds }) {
                hasCustomSplits = true
            }
            val participantCount = participants.size
            if (participantCount == 0) return@forEach

            val baseShare = paymentPaise / participantCount
            val remainder = paymentPaise % participantCount
            val payerPosition = participants.indexOfFirst { it.index == payerIndex }

            participants.forEachIndexed { order, entry ->
                val participantIndex = entry.index
                val participant = entry.value
                // Rotate the leftover paise from the payer so the payer is included deterministically.
                val distanceFromPayer = if (payerPosition >= 0) {
                    (order - payerPosition + participantCount) % participantCount
                } else {
                    order
                }
                val sharePaise = baseShare +
                    if (distanceFromPayer.toLong() < remainder) 1L else 0L

                allocations.add(
                    ExpenseAllocation(
                        paymentId = payment.id,
                        payerId = payer.id,
                        payer = payer.name,
                        participantId = participant.id,
                        participant = participant.name,
                        description = payment.description,
                        amountPaise = sharePaise,
                        isPayer = participantIndex == payerIndex
                    )
                )

                if (participantIndex != payerIndex && sharePaise > 0L) {
                    originalDebts.add(
                        SettlementDebt(
                            paymentId = payment.id,
                            fromPersonId = participant.id,
                            from = participant.name,
                            toPersonId = payer.id,
                            to = payer.name,
                            description = payment.description,
                            amountPaise = sharePaise
                        )
                    )
                }
            }
        }
    }

    val debtsByDirection = originalDebts.groupBy {
        DebtDirection(it.fromPersonId, it.toPersonId)
    }
    val transactions = mutableListOf<Transaction>()
    val cancellations = mutableListOf<MutualCancellation>()

    for (firstIndex in 0 until memberCount) {
        for (secondIndex in firstIndex + 1 until memberCount) {
            val first = scopedPeople[firstIndex]
            val second = scopedPeople[secondIndex]
            val firstToSecond = debtsByDirection[
                DebtDirection(first.id, second.id)
            ].orEmpty()
            val secondToFirst = debtsByDirection[
                DebtDirection(second.id, first.id)
            ].orEmpty()

            val firstToSecondTotal = firstToSecond.sumPaise()
            val secondToFirstTotal = secondToFirst.sumPaise()
            if (firstToSecondTotal == 0L && secondToFirstTotal == 0L) continue

            val cancelledAmount = min(firstToSecondTotal, secondToFirstTotal)
            val finalAmount = kotlin.math.abs(firstToSecondTotal - secondToFirstTotal)
            val finalFrom: String?
            val finalTo: String?
            val remainingDebts: List<SettlementDebt>
            val debtsCancelledAgainst: List<SettlementDebt>

            when {
                firstToSecondTotal > secondToFirstTotal -> {
                    finalFrom = first.name
                    finalTo = second.name
                    remainingDebts = firstToSecond
                    debtsCancelledAgainst = secondToFirst
                }

                secondToFirstTotal > firstToSecondTotal -> {
                    finalFrom = second.name
                    finalTo = first.name
                    remainingDebts = secondToFirst
                    debtsCancelledAgainst = firstToSecond
                }

                else -> {
                    finalFrom = null
                    finalTo = null
                    remainingDebts = emptyList()
                    debtsCancelledAgainst = emptyList()
                }
            }

            if (firstToSecond.isNotEmpty() && secondToFirst.isNotEmpty()) {
                cancellations.add(
                    MutualCancellation(
                        firstPerson = first.name,
                        secondPerson = second.name,
                        firstToSecondDebts = firstToSecond,
                        secondToFirstDebts = secondToFirst,
                        cancelledAmountPaise = cancelledAmount,
                        finalFrom = finalFrom,
                        finalTo = finalTo,
                        finalAmountPaise = finalAmount
                    )
                )
            }

            if (finalAmount > 0L) {
                val transactionBreakdown = remainingDebts.afterOffset(cancelledAmount)
                transactions.add(
                    Transaction(
                        from = requireNotNull(finalFrom),
                        to = requireNotNull(finalTo),
                        amount = finalAmount / 100.0,
                        amountPaise = finalAmount,
                        breakdown = transactionBreakdown,
                        adjustments = debtsCancelledAgainst.map {
                            TransactionAdjustment(
                                paymentId = it.paymentId,
                                description = it.description,
                                amountPaise = it.amountPaise
                            )
                        }
                    )
                )
            }
        }
    }

    return SettlementResult(
        fairShare = totalExpensesPaise / 100.0 / memberCount,
        transactions = transactions,
        totalExpensesPaise = totalExpensesPaise,
        expenseAllocations = allocations,
        originalDebts = originalDebts,
        cancellations = cancellations,
        hasCustomSplits = hasCustomSplits
    )
}

private fun List<SettlementDebt>.sumPaise(): Long =
    fold(0L) { total, debt -> Math.addExact(total, debt.amountPaise) }

private fun List<SettlementDebt>.afterOffset(
    offsetPaise: Long
): List<TransactionExpenseBreakdown> {
    var remainingOffset = offsetPaise
    return mapNotNull { debt ->
        val offset = min(debt.amountPaise, remainingOffset)
        remainingOffset -= offset
        val remainingAmount = debt.amountPaise - offset
        if (remainingAmount == 0L) {
            null
        } else {
            TransactionExpenseBreakdown(
                paymentId = debt.paymentId,
                description = debt.description,
                amountPaise = remainingAmount,
                originalAmountPaise = debt.amountPaise,
                offsetPaise = offset
            )
        }
    }
}

private fun Double.toPaise(): Long {
    require(isFinite() && this >= 0.0) { "Payment amounts must be finite and non-negative." }
    require(this <= Long.MAX_VALUE / 100.0) { "Payment amount is too large to settle." }
    return (this * 100.0).roundToLong()
}
