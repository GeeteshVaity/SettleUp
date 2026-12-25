package com.gdevs.settleup.data

import com.gdevs.settleup.model.ExpenseGroup
import java.util.Locale

fun formatTripDaySummary(
    group: ExpenseGroup,
    dayNumber: Int,
    dateLabel: String
): String {
    val dayPayments = group.members.flatMap { person ->
        person.payments
            .filter { it.tripDay == dayNumber }
            .map { payment -> Triple(person.name, payment.description, payment.amount) }
    }
    val total = dayPayments.sumOf { it.third }

    return buildString {
        appendLine("TRIP DAY SUMMARY")
        appendLine(group.name)
        appendLine("Day $dayNumber — $dateLabel")
        appendLine()
        appendLine("EXPENSES")
        if (dayPayments.isEmpty()) {
            appendLine("No expenses recorded.")
        } else {
            dayPayments.forEachIndexed { index, (member, description, amount) ->
                appendLine(
                    "${index + 1}. $member paid ${formatAmount(amount)} for $description"
                )
            }
        }
        appendLine()
        appendLine("TOTAL SPENT: ${formatAmount(total)}")
        appendLine()
        appendLine("CONTRIBUTIONS BY MEMBER")
        group.members.forEach { member ->
            val memberTotal = member.payments
                .filter { it.tripDay == dayNumber }
                .sumOf { it.amount }
            appendLine("${member.name}: ${formatAmount(memberTotal)}")
        }
    }
}

private fun formatAmount(amount: Double): String =
    "₹${String.format(Locale.US, "%.2f", amount)}"
