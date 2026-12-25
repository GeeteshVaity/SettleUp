package com.gdevs.settleup.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.gdevs.settleup.calculate.SettlementItem
import com.gdevs.settleup.calculate.SettlementResult
import com.gdevs.settleup.calculate.buildSettlementItems
import com.gdevs.settleup.calculate.calculateSettlements as calculateSettlementResult
import com.gdevs.settleup.data.LocalGroupRepository
import com.gdevs.settleup.data.LocalSecurityRepository
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.model.Person
import com.gdevs.settleup.model.SettledTransfer
import com.gdevs.settleup.model.Transaction
import org.json.JSONException

class SettleUpViewModel(application: Application) : AndroidViewModel(application) {
    private val groupRepository = LocalGroupRepository(application)
    private val securityRepository = LocalSecurityRepository(application)
    private val _groups = mutableStateListOf<ExpenseGroup>()
    val groups: List<ExpenseGroup> = _groups

    private val _people = mutableStateListOf<Person>()
    val people: List<Person> = _people

    var selectedGroupId by mutableStateOf<String?>(null)
        private set

    val selectedGroup: ExpenseGroup?
        get() = _groups.firstOrNull { it.id == selectedGroupId }

    var storageError by mutableStateOf<String?>(null)
        private set

    var hasPassword by mutableStateOf(securityRepository.hasPassword)
        private set

    var hasRecoveryKey by mutableStateOf(securityRepository.hasRecoveryKey)
        private set

    private var storageAvailable = true
    private var lastPaymentId = 0L
    private val dayResultCache = mutableMapOf<Int?, SettlementResult>()

    init {
        try {
            _groups.addAll(groupRepository.loadGroups())
        } catch (error: JSONException) {
            Log.e(TAG, "Unable to load locally saved groups", error)
            storageAvailable = false
            storageError = "Saved data could not be read. Changes will not be saved."
        }
    }

    var numberOfPeople by mutableStateOf("")
        private set

    var selectedPersonIndex by mutableStateOf<Int?>(null)
        private set

    fun createGroup(name: String): String? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return null
        val group = ExpenseGroup(name = cleanName)
        _groups.add(group)
        persistGroups()
        return group.id
    }

    fun createTrip(name: String, startDateMillis: Long): String? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return null
        val trip = ExpenseGroup(
            name = cleanName,
            tripDurationDays = 1,
            tripStartDateMillis = startDateMillis
        )
        _groups.add(trip)
        persistGroups()
        return trip.id
    }

    fun openGroup(groupId: String): Boolean {
        val group = _groups.firstOrNull { it.id == groupId } ?: return false
        selectedGroupId = groupId
        _people.clear()
        _people.addAll(group.members)
        selectedPersonIndex = null
        lastPaymentId = _people.flatMap { it.payments }.maxOfOrNull { it.id } ?: 0L
        dayResultCache.clear()
        return true
    }

    fun closeGroup() {
        selectedGroupId = null
        _people.clear()
        selectedPersonIndex = null
        dayResultCache.clear()
    }

    // Payment ids must be unique, even when two payments are added in the same millisecond.
    private fun nextPaymentId(): Long {
        lastPaymentId = maxOf(System.currentTimeMillis(), lastPaymentId + 1L)
        return lastPaymentId
    }

    private fun isValidAmount(amount: Double): Boolean =
        amount.isFinite() && amount > 0.0 && amount <= MAX_PAYMENT_AMOUNT

    fun deleteGroup(groupId: String, password: String): Boolean {
        if (!securityRepository.verifyPassword(password)) return false
        _groups.removeAll { it.id == groupId }
        if (selectedGroupId == groupId) closeGroup()
        persistGroups()
        return true
    }

    fun addMember(name: String): Boolean {
        val cleanName = name.trim()
        if (cleanName.isEmpty() || selectedGroup == null) return false
        if (_people.any { it.name.equals(cleanName, ignoreCase = true) }) return false
        _people.add(Person(name = cleanName))
        persistSelectedGroup()
        return true
    }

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
            persistSelectedGroup()
        }
    }

    fun openAddPaymentDialog(index: Int) {
        selectedPersonIndex = index
    }

    fun closeAddPaymentDialog() {
        selectedPersonIndex = null
    }

    fun addPayment(
        amount: Double,
        description: String,
        participantIds: List<String>
    ): Boolean {
        if (selectedGroup?.tripDurationDays != null) return false
        val index = selectedPersonIndex ?: return false
        val cleanDescription = description.trim()
        if (!isValidAmount(amount) || cleanDescription.isEmpty()) return false

        if (index >= 0 && index < _people.size) {
            val person = _people[index]
            val participants = normalizeParticipantIds(participantIds)

            val updatedPayments = person.payments.toMutableList().apply {
                add(
                    Payment(
                        id = nextPaymentId(),
                        amount = amount,
                        description = cleanDescription,
                        participantIds = participants
                    )
                )
            }

            _people[index] = person.copy(payments = updatedPayments)
            persistSelectedGroup()
            closeAddPaymentDialog()
            return true
        }
        return false
    }

    fun addTripPayment(
        amount: Double,
        description: String,
        dayNumber: Int,
        participantIds: List<String>
    ): Boolean {
        val index = selectedPersonIndex ?: return false
        val group = selectedGroup ?: return false
        val duration = group.tripDurationDays ?: return false
        val cleanDescription = description.trim()
        if (!isValidAmount(amount) || cleanDescription.isEmpty() || dayNumber !in 1..duration) {
            return false
        }
        if (index !in _people.indices) return false

        val person = _people[index]
        val participants = normalizeParticipantIds(participantIds)
        val updatedPayments = person.payments.toMutableList().apply {
            add(
                Payment(
                    id = nextPaymentId(),
                    amount = amount,
                    description = cleanDescription,
                    tripDay = dayNumber,
                    participantIds = participants
                )
            )
        }
        _people[index] = person.copy(payments = updatedPayments)
        persistSelectedGroup()
        closeAddPaymentDialog()
        return true
    }

    // An empty or unchanged full list means the payment is shared by everyone.
    private fun normalizeParticipantIds(participantIds: List<String>): List<String> {
        val memberIds = _people.map { it.id }.toSet()
        val selected = participantIds.filter { it in memberIds }.distinct()
        if (selected.isEmpty()) return emptyList()
        return if (selected.size == memberIds.size) emptyList() else selected
    }

    fun updatePayment(
        personIndex: Int,
        paymentToUpdate: Payment,
        amount: Double,
        description: String,
        password: String
    ): Boolean {
        if (!securityRepository.verifyPassword(password) ||
            !isValidAmount(amount) || description.isBlank() ||
            personIndex !in _people.indices
        ) {
            return false
        }
        val person = _people[personIndex]
        val paymentIndex = person.payments.indexOfFirst { it.id == paymentToUpdate.id }
        if (paymentIndex < 0) return false
        val updatedPayments = person.payments.toMutableList().apply {
            this[paymentIndex] = paymentToUpdate.copy(
                amount = amount,
                description = description.trim()
            )
        }
        _people[personIndex] = person.copy(payments = updatedPayments)
        persistSelectedGroup()
        return true
    }

    fun deletePayment(personIndex: Int, paymentToDelete: Payment, password: String): Boolean {
        if (!securityRepository.verifyPassword(password)) return false
        if (personIndex >= 0 && personIndex < _people.size) {
            val person = _people[personIndex]
            if (person.payments.none { it.id == paymentToDelete.id }) return false
            val updatedPayments = person.payments.toMutableList().apply {
                removeAll { it.id == paymentToDelete.id }
            }
            _people[personIndex] = person.copy(payments = updatedPayments)
            persistSelectedGroup()
            return true
        }
        return false
    }

    fun markTransferSettled(
        scopeDay: Int?,
        from: String,
        to: String,
        amountPaise: Long
    ): Boolean {
        val group = selectedGroup ?: return false
        val alreadySettled = group.settledTransfers.any { record ->
            record.scopeDay == scopeDay &&
                record.from == from &&
                record.to == to &&
                record.amountPaise == amountPaise
        }
        if (alreadySettled) return true
        updateSelectedGroup(
            group.copy(
                settledTransfers = group.settledTransfers + SettledTransfer(
                    scopeDay = scopeDay,
                    from = from,
                    to = to,
                    amountPaise = amountPaise
                )
            )
        )
        return true
    }

    fun addTripDay(password: String): Boolean {
        val group = selectedGroup ?: return false
        val duration = group.tripDurationDays ?: return false
        if (!securityRepository.verifyPassword(password) || duration >= MAX_TRIP_DAYS) {
            return false
        }
        updateSelectedGroup(group.copy(tripDurationDays = duration + 1))
        return true
    }

    fun removeTripDay(password: String): Boolean {
        val group = selectedGroup ?: return false
        val duration = group.tripDurationDays ?: return false
        if (!securityRepository.verifyPassword(password) || duration <= 1 ||
            _people.any { person -> person.payments.any { it.tripDay == duration } }
        ) {
            return false
        }
        updateSelectedGroup(
            group.copy(
                tripDurationDays = duration - 1,
                dailySummaries = group.dailySummaries - duration,
                settledTransfers = group.settledTransfers.filterNot { it.scopeDay == duration }
            )
        )
        return true
    }

    private fun updateSelectedGroup(group: ExpenseGroup) {
        val groupIndex = _groups.indexOfFirst { it.id == group.id }
        if (groupIndex < 0) return
        _groups[groupIndex] = group.copy(members = _people.toList())
        persistGroups()
    }

    fun configurePassword(password: String, recoveryKey: String): Boolean {
        val configured = securityRepository.configure(password, recoveryKey)
        hasPassword = securityRepository.hasPassword
        hasRecoveryKey = securityRepository.hasRecoveryKey
        return configured
    }

    fun updatePassword(currentPassword: String, newPassword: String): Boolean =
        securityRepository.updatePassword(currentPassword, newPassword)

    fun resetPassword(recoveryKey: String, newPassword: String): Boolean =
        securityRepository.resetPassword(recoveryKey, newPassword)

    fun verifyPassword(password: String): Boolean =
        securityRepository.verifyPassword(password)

    private companion object {
        const val MAX_TRIP_DAYS = 365
        const val MAX_PAYMENT_AMOUNT = 1_000_000_000.0
        const val TAG = "SettleUpViewModel"
    }

    var settlementResult by mutableStateOf(SettlementResult(0.0, emptyList()))
        private set

    val transactions: List<Transaction>
        get() = settlementResult.transactions

    val fairShare: Double
        get() = settlementResult.fairShare

    var settlementTripDay by mutableStateOf<Int?>(null)
        private set

    fun calculateSettlements(tripDay: Int? = settlementTripDay) {
        settlementTripDay = tripDay
        settlementResult = settlementResultFor(tripDay)
    }

    private fun settlementResultFor(tripDay: Int?): SettlementResult =
        dayResultCache.getOrPut(tripDay) { calculateSettlementResult(_people, tripDay) }

    // Uses cached day results, so marking payments done does not recalculate every trip day.
    fun settlementItems(tripDay: Int? = settlementTripDay): List<SettlementItem> {
        val group = selectedGroup ?: return emptyList()
        return buildSettlementItems(
            people = _people,
            day = tripDay,
            settled = group.settledTransfers,
            tripStartDateMillis = group.tripStartDateMillis,
            currentResult = settlementResultFor(tripDay),
            resultForDay = { day -> settlementResultFor(day) }
        )
    }

    private fun persistSelectedGroup() {
        val selectedIndex = _groups.indexOfFirst { it.id == selectedGroupId }
        if (selectedIndex < 0) return
        _groups[selectedIndex] = _groups[selectedIndex].copy(members = _people.toList())
        dayResultCache.clear()
        persistGroups()
    }

    private fun persistGroups() {
        if (!storageAvailable) return
        if (!groupRepository.saveGroups(_groups)) {
            Log.e(TAG, "Unable to save groups to local storage")
            storageAvailable = false
            storageError = "Changes could not be saved to this device."
        }
    }

}