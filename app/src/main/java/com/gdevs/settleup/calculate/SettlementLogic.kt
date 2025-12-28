//package com.gdevs.settleup.calculate
//
//import androidx.compose.runtime.Composable
//import com.gdevs.settleup.model.Transaction
//import kotlin.collections.associate
//
//@Composable
//fun calculateSettlements(people: List<Person>): Pair<Double, List<Transaction>> {
//
//    val n = people.size
//    val totalExpense = people.sumOf { it.totalPaid() }
//    val fairShare = totalExpense / n
//
//    val balances = people.associate {
//        it.name to (it.totalPaid() - fairShare)
//    }
//
//    val creditors = balances.filter { it.value > 0 }.toMutableMap()
//    val debtors = balances.filter { it.value < 0 }.toMutableMap()
//
//    val transactions = mutableListOf<Transaction>()
//
//    val creditorIterator = creditors.iterator()
//    val debtorIterator = debtors.iterator()
//
//    var creditor = if (creditorIterator.hasNext()) creditorIterator.next() else null
//    var debtor = if (debtorIterator.hasNext()) debtorIterator.next() else null
//
//    while (creditor != null && debtor != null) {
//
//        val credit = creditor.value
//        val debt = -debtor.value
//        val amount = minOf(credit, debt)
//
//        transactions.add(
//            Transaction(
//                from = debtor.key,
//                to = creditor.key,
//                amount = amount
//            )
//        )
//
//        creditors[creditor.key] = credit - amount
//        debtors[debtor.key] = debtor.value + amount
//
//        if (creditors[creditor.key] == 0.0)
//            creditor = if (creditorIterator.hasNext()) creditorIterator.next() else null
//
//        if (debtors[debtor.key] == 0.0)
//            debtor = if (debtorIterator.hasNext()) debtorIterator.next() else null
//    }
//
//    return Pair(fairShare, transactions)
//}
