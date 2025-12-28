package com.gdevs.settleup.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person
import com.gdevs.settleup.model.Transaction
import kotlin.math.abs
import kotlin.math.min

class SettleUpViewModel : ViewModel() {

    // --- SCREEN 2: ENTER NAMES ---
    var numberOfPeople by mutableStateOf("")
        private set

    // Using mutableStateListOf so Compose sees updates to individual items
    private val _people = mutableStateListOf<Person>()
    val people: List<Person> = _people

    // --- SCREEN 3: PAYMENTS ---
    // Tracks WHICH person (index 0, 1, 2...) needs the dialog open.
    // If null, no dialog is shown.
    var selectedPersonIndex by mutableStateOf<Int?>(null)
        private set

    // --- LOGIC ---

    fun onPeopleCountChanged(newCount: String) {
        if (newCount.all { it.isDigit() }) {
            numberOfPeople = newCount
            val count = newCount.toIntOrNull() ?: 0

            // Optimization: If user increases count, keep existing names.
            // If decreases, trim the list.
            if (count > _people.size) {
                val toAdd = count - _people.size
                repeat(toAdd) { _people.add(Person(name = "")) }
            } else if (count < _people.size) {
                // Remove from the end
                val toRemove = _people.size - count
                repeat(toRemove) { _people.removeAt(_people.lastIndex) }
            }
        } else if (newCount.isEmpty()){
            numberOfPeople = newCount
            _people.clear()
        }
    }

    fun onPersonNameChanged(index: Int, newName: String) {
        if (index >= 0 && index < _people.size) {
            _people[index] = _people[index].copy(name = newName)
        }
    }

    // --- PAYMENT LOGIC ---

    fun openAddPaymentDialog(index: Int) {
        selectedPersonIndex = index
    }

    fun closeAddPaymentDialog() {
        selectedPersonIndex = null
    }

    fun addPayment(amount: Double) {
        val index = selectedPersonIndex ?: return // Guard clause

        if (index >= 0 && index < _people.size) {
            val person = _people[index]

            // 1. Create a NEW MutableList with the old data + new payment
            val updatedPayments = person.payments.toMutableList().apply {
                add(Payment(amount = amount))
            }

            // 2. Update the person in the list with the new data
            _people[index] = person.copy(payments = updatedPayments)

            // 3. Close dialog
            closeAddPaymentDialog()
        }
    }

    fun deletePayment(personIndex: Int, paymentToDelete: Payment) {
        if (personIndex >= 0 && personIndex < _people.size) {
            val person = _people[personIndex]

            // 1. Create NEW list without that payment
            val updatedPayments = person.payments.toMutableList().apply {
                remove(paymentToDelete)
            }

            // 2. Update person
            _people[personIndex] = person.copy(payments = updatedPayments)
        }
    }



    // --- SCREEN 4: SETTLEMENTS ---

    // State to hold the final calculations
    var transactions by mutableStateOf(listOf<Transaction>())
        private set

    var fairShare by mutableStateOf(0.0)
        private set

    /**
     * Call this when the user clicks "Proceed" or "Calculate"
     */
    fun calculateSettlements() {
        val peopleList = _people
        val n = peopleList.size
        if (n == 0) return

        // 1. Calculate Fair Share
        val totalExpense = peopleList.sumOf { it.totalPaid() }
        val share = totalExpense / n
        fairShare = share // Update state

        // 2. Calculate Net Balances (Who owes what?)
        // Positive = Creditor (Needs to receive money)
        // Negative = Debtor (Needs to pay money)
        val balances = peopleList.associate {
            it.name to (it.totalPaid() - share)
        }

        // 3. Separate into two lists for the greedy algorithm
        val debtors = mutableListOf<Pair<String, Double>>()
        val creditors = mutableListOf<Pair<String, Double>>()

        balances.forEach { (name, balance) ->
            if (balance < -0.01) { // Floating point tolerance
                debtors.add(name to balance)
            } else if (balance > 0.01) {
                creditors.add(name to balance)
            }
        }

        // 4. The "Greedy" Settlement Algorithm
        val calculatedTransactions = mutableListOf<Transaction>()

        var i = 0 // Debtor pointer
        var j = 0 // Creditor pointer

        while (i < debtors.size && j < creditors.size) {
            val debtor = debtors[i]
            val creditor = creditors[j]

            // The amount to settle is the minimum of what the debtor owes
            // and what the creditor is owed.
            val amount = min(abs(debtor.second), creditor.second)

            // Round to 2 decimals for cleaner UI
            val roundedAmount = Math.round(amount * 100.0) / 100.0

            calculatedTransactions.add(
                Transaction(
                    from = debtor.first,
                    to = creditor.first,
                    amount = roundedAmount
                )
            )

            // Adjust remaining balances
            val remainingDebt = debtor.second + amount
            val remainingCredit = creditor.second - amount

            // Update the lists with new values
            debtors[i] = debtor.first to remainingDebt
            creditors[j] = creditor.first to remainingCredit

            // If settled (close to 0), move to next person
            if (abs(remainingDebt) < 0.01) {
                i++
            }
            if (remainingCredit < 0.01) {
                j++
            }
        }

        transactions = calculatedTransactions // Update state
    }
}