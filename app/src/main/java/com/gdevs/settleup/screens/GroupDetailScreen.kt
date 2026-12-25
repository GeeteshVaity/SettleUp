package com.gdevs.settleup.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.calculate.calculateSettlements
import com.gdevs.settleup.calculate.isTransferSettled
import com.gdevs.settleup.components.AddPaymentDialog
import com.gdevs.settleup.components.DayBillDialog
import com.gdevs.settleup.components.MemberOption
import com.gdevs.settleup.components.NeoAlertDialog
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.NeoCard
import com.gdevs.settleup.components.NeoChip
import com.gdevs.settleup.components.NeoIconButton
import com.gdevs.settleup.components.NeoOutlinedButton
import com.gdevs.settleup.components.NeoTextButton
import com.gdevs.settleup.components.NeoTextField
import com.gdevs.settleup.components.ParticipantsSelector
import com.gdevs.settleup.components.PasswordGateDialog
import com.gdevs.settleup.components.PersonCard
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.components.TripReceiptDialog
import com.gdevs.settleup.components.toggleParticipant
import com.gdevs.settleup.data.BillPayment
import com.gdevs.settleup.data.BillTransfer
import com.gdevs.settleup.data.ReceiptDay
import com.gdevs.settleup.data.ReceiptPayment
import com.gdevs.settleup.data.currentTripDay
import com.gdevs.settleup.data.formatTripDate
import com.gdevs.settleup.data.tripClosingText
import com.gdevs.settleup.data.tripDayDateMillis
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.ui.theme.NeoCream
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoYellow
import com.gdevs.settleup.viewmodel.SettleUpViewModel
import java.util.Locale

@Composable
fun GroupDetailScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val group = viewModel.selectedGroup
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var memberError by remember { mutableStateOf<String?>(null) }
    var paymentToEdit by remember { mutableStateOf<Pair<Int, Payment>?>(null) }
    var protectedAction by remember { mutableStateOf<ProtectedAction?>(null) }
    var pendingEdit by remember { mutableStateOf<PendingPaymentEdit?>(null) }
    var confirmEndTrip by remember { mutableStateOf(false) }
    var billDay by remember { mutableStateOf<Int?>(null) }
    var showTripReceipt by remember { mutableStateOf(false) }
    val activeIndex = viewModel.selectedPersonIndex

    val durationDays = group?.tripDurationDays
    val tripStartDate = group?.tripStartDateMillis
    val isTrip = durationDays != null && tripStartDate != null
    var selectedTripDay by remember(group?.id) {
        mutableStateOf(
            if (durationDays != null && tripStartDate != null) {
                currentTripDay(tripStartDate, durationDays, System.currentTimeMillis()) ?: 1
            } else {
                1
            }
        )
    }

    if (group == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Group not found", style = MaterialTheme.typography.titleLarge, color = NeoInk)
            NeoTextButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.padding(top = 10.dp)
            ) { Text("Back to home") }
        }
        return
    }

    val dayDateMillis = if (isTrip) {
        tripDayDateMillis(requireNotNull(tripStartDate), selectedTripDay)
    } else {
        0L
    }
    val dayDateLabel = if (isTrip) formatTripDate(dayDateMillis) else ""
    val dayTotal = viewModel.people.sumOf { person ->
        if (isTrip) {
            person.payments.filter { it.tripDay == selectedTripDay }.sumOf { it.amount }
        } else {
            person.totalPaid()
        }
    }
    val memberCount = viewModel.people.size
    val memberLabel = if (memberCount == 1) "1 member" else "$memberCount members"

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeoIconButton(onClick = {
                viewModel.closeGroup()
                navController.popBackStack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to home")
            }
            ScreenHeading(
                title = group.name,
                subtitle = if (isTrip) "Trip · $durationDays days · $memberLabel" else memberLabel,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        }

        viewModel.storageError?.let { message ->
            NeoCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                background = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    message,
                    color = NeoInk,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (isTrip) {
            val tripDays = requireNotNull(durationDays)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (1..tripDays).forEach { day ->
                    NeoChip(
                        selected = selectedTripDay == day,
                        onClick = { selectedTripDay = day },
                        label = "Day $day"
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeoOutlinedButton(
                    onClick = {
                        protectedAction = ProtectedAction("Remove trip day") { password ->
                            val removed = viewModel.removeTripDay(password)
                            if (removed) {
                                selectedTripDay = minOf(selectedTripDay, tripDays - 1)
                            }
                            removed
                        }
                    },
                    enabled = tripDays > 1,
                    modifier = Modifier.weight(1f)
                ) { Text("Remove day", maxLines = 1) }
                NeoOutlinedButton(
                    onClick = {
                        protectedAction = ProtectedAction("Add trip day") { password ->
                            viewModel.addTripDay(password)
                        }
                    },
                    enabled = tripDays < 365,
                    modifier = Modifier.weight(1f)
                ) { Text("Add day", maxLines = 1) }
            }
        }

        NeoCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            shape = MaterialTheme.shapes.large,
            background = NeoYellow,
            onClick = if (isTrip) ({ billDay = selectedTripDay }) else null
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        if (isTrip) "Day $selectedTripDay total" else "Total paid",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeoInk
                    )
                    Text(
                        "₹${"%.2f".format(Locale.US, dayTotal)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NeoInk,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    if (isTrip) {
                        Text(
                            "Tap for day bill",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoInk,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
                if (isTrip) {
                    Text(
                        dayDateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = NeoInk,
                        textAlign = TextAlign.End,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (isTrip) "Day $selectedTripDay members" else "Members",
                style = MaterialTheme.typography.titleLarge,
                color = NeoInk,
                modifier = Modifier.weight(1f)
            )
            NeoTextButton(
                onClick = {
                    memberError = null
                    showAddMemberDialog = true
                },
                background = NeoYellow
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add member", maxLines = 1)
            }
        }

        if (viewModel.people.isEmpty()) {
            NeoCard(
                modifier = Modifier.fillMaxWidth(),
                background = NeoCream
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "No members yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeoInk
                    )
                    Text(
                        "Tap Add member to add people. Then tap a person to record what they paid.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeoMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 8.dp)
            ) {
                itemsIndexed(viewModel.people, key = { _, person -> person.id }) { index, person ->
                    val displayedPayments = if (isTrip) {
                        person.payments.filter { it.tripDay == selectedTripDay }
                    } else {
                        person.payments
                    }
                    PersonCard(
                        name = person.name,
                        totalAmount = displayedPayments.sumOf { it.amount },
                        payments = displayedPayments,
                        memberNames = viewModel.people.associate { it.id to it.name },
                        onCardClick = { viewModel.openAddPaymentDialog(index) },
                        onEditPaymentClick = { payment ->
                            paymentToEdit = index to payment
                        },
                        onDeletePaymentClick = { payment ->
                            protectedAction = ProtectedAction("Delete payment") { password ->
                                viewModel.deletePayment(index, payment, password)
                            }
                        }
                    )
                }
            }
        }

        if (viewModel.people.size < 2) {
            Text(
                "Add at least 2 members to settle up.",
                style = MaterialTheme.typography.bodySmall,
                color = NeoInk,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
        }

        if (isTrip) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NeoButton(
                    onClick = {
                        viewModel.calculateSettlements(selectedTripDay)
                        navController.navigate("settlement")
                    },
                    enabled = viewModel.people.size >= 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Settle Day $selectedTripDay", maxLines = 1)
                }
                NeoOutlinedButton(
                    onClick = { confirmEndTrip = true },
                    enabled = viewModel.people.size >= 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("End trip and settle all days", maxLines = 1)
                }
            }
        } else {
            NeoButton(
                onClick = {
                    viewModel.calculateSettlements(null)
                    navController.navigate("settlement")
                },
                enabled = viewModel.people.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp)
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Settle up", maxLines = 1)
            }
        }
    }

    if (showAddMemberDialog) {
        AddMemberDialog(
            error = memberError,
            onDismiss = { showAddMemberDialog = false },
            onAdd = { name ->
                if (viewModel.addMember(name)) {
                    memberError = null
                    showAddMemberDialog = false
                } else {
                    memberError = "Enter a unique member name."
                }
            }
        )
    }

    if (activeIndex != null && activeIndex in viewModel.people.indices) {
        if (isTrip) {
            TripExpenseDialog(
                personName = viewModel.people[activeIndex].name,
                members = viewModel.people.map { MemberOption(it.id, it.name) },
                dayNumber = selectedTripDay,
                dateLabel = dayDateLabel,
                onDismiss = { viewModel.closeAddPaymentDialog() },
                onConfirm = { amount, description, participants ->
                    viewModel.addTripPayment(amount, description, selectedTripDay, participants)
                }
            )
        } else {
            AddPaymentDialog(
                personName = viewModel.people[activeIndex].name,
                members = viewModel.people.map { MemberOption(it.id, it.name) },
                onDismiss = { viewModel.closeAddPaymentDialog() },
                onConfirm = { amount, description, participants ->
                    viewModel.addPayment(amount, description, participants)
                }
            )
        }
    }

    if (confirmEndTrip) {
        NeoAlertDialog(
            onDismissRequest = { confirmEndTrip = false },
            title = { Text("End trip and settle up?", color = NeoInk) },
            text = {
                Text(
                    "This settles all trip days together. " +
                        "Your recorded payments stay the same."
                )
            },
            confirmButton = {
                NeoButton(
                    onClick = {
                        confirmEndTrip = false
                        viewModel.calculateSettlements(null)
                        showTripReceipt = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("End trip and view receipt") }
            },
            dismissButton = {
                NeoTextButton(
                    onClick = { confirmEndTrip = false },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Cancel") }
            }
        )
    }

    paymentToEdit?.let { (personIndex, payment) ->
        EditContributionDialog(
            payment = payment,
            onDismiss = { paymentToEdit = null },
            onSave = { amount, description ->
                pendingEdit = PendingPaymentEdit(personIndex, payment, amount, description)
                paymentToEdit = null
                protectedAction = ProtectedAction("Save payment changes") { password ->
                    pendingEdit?.let { edit ->
                        val updated = viewModel.updatePayment(
                            edit.personIndex,
                            edit.payment,
                            edit.amount,
                            edit.description,
                            password
                        )
                        if (updated) pendingEdit = null
                        updated
                    } ?: false
                }
            }
        )
    }

    protectedAction?.let { action ->
        PasswordGateDialog(
            title = action.title,
            hasPassword = viewModel.hasPassword,
            onDismiss = {
                protectedAction = null
                pendingEdit = null
            },
            onOpenSettings = {
                protectedAction = null
                pendingEdit = null
                navController.navigate("settings")
            },
            onConfirm = action.run
        )
    }

    billDay?.let { day ->
        val start = tripStartDate
        if (start != null) {
            val billDateLabel = formatTripDate(tripDayDateMillis(start, day))
            val billPayments = viewModel.people.flatMap { person ->
                person.payments
                    .filter { it.tripDay == day }
                    .map { payment ->
                        BillPayment(
                            payer = person.name,
                            description = payment.description.ifBlank { "Expense" },
                            amount = payment.amount,
                            participants = if (payment.participantIds.isEmpty()) {
                                emptyList()
                            } else {
                                payment.participantIds.mapNotNull { id ->
                                    viewModel.people.firstOrNull { it.id == id }?.name
                                }
                            }
                        )
                    }
            }
            val settled = group.settledTransfers
            val billTransfers = calculateSettlements(viewModel.people, day).transactions
                .filterNot { isTransferSettled(settled, day, it) }
                .map { transaction ->
                    val reasons = transaction.breakdown
                        .map { it.description.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                    BillTransfer(
                        from = transaction.from,
                        to = transaction.to,
                        amountPaise = transaction.amountPaise,
                        reason = when {
                            reasons.isEmpty() -> "Shared expenses"
                            reasons.size == 1 -> reasons.single()
                            else -> reasons.joinToString(", ")
                        }
                    )
                }
            DayBillDialog(
                groupName = group.name,
                dayNumber = day,
                dateLabel = billDateLabel,
                payments = billPayments,
                transfers = billTransfers,
                onDismiss = { billDay = null }
            )
        }
    }

    if (showTripReceipt) {
        val start = tripStartDate
        val duration = durationDays
        if (start != null && duration != null) {
            val namesById = viewModel.people.associate { it.id to it.name }
            val allNames = viewModel.people.map { it.name }
            val receiptDays = (1..duration).map { day ->
                val receipts = viewModel.people.flatMap { person ->
                    person.payments
                        .filter { it.tripDay == day }
                        .map { payment ->
                            val chosenNames = payment.participantIds.mapNotNull { namesById[it] }
                            ReceiptPayment(
                                payer = person.name,
                                description = payment.description.ifBlank { "Expense" },
                                amount = payment.amount,
                                participants = if (payment.participantIds.isEmpty()) {
                                    emptyList()
                                } else {
                                    chosenNames.ifEmpty { allNames }
                                }
                            )
                        }
                }
                ReceiptDay(
                    dayNumber = day,
                    dateLabel = formatTripDate(tripDayDateMillis(start, day)),
                    payments = receipts
                )
            }
            TripReceiptDialog(
                groupName = group.name,
                startDateLabel = formatTripDate(start),
                endDateLabel = formatTripDate(tripDayDateMillis(start, duration)),
                days = receiptDays,
                closingText = tripClosingText(group.name),
                onViewSettlement = {
                    showTripReceipt = false
                    viewModel.calculateSettlements(null)
                    navController.navigate("settlement")
                },
                onDismiss = { showTripReceipt = false }
            )
        }
    }
}

private data class ProtectedAction(
    val title: String,
    val run: (String) -> Boolean
)

private data class PendingPaymentEdit(
    val personIndex: Int,
    val payment: Payment,
    val amount: Double,
    val description: String
)

@Composable
private fun EditContributionDialog(
    payment: Payment,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var amountText by remember(payment.id) { mutableStateOf(payment.amount.toString()) }
    var description by remember(payment.id) { mutableStateOf(payment.description) }
    val amount = amountText.toDoubleOrNull()

    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit payment", color = NeoInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NeoTextField(
                    value = amountText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() || it == '.' }) amountText = value
                    },
                    label = { Text("Amount") },
                    prefix = { Text("₹") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                NeoTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Reason") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "You need your password to save this change.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoMuted
                )
            }
        },
        confirmButton = {
            NeoButton(
                onClick = {
                    val validAmount = amount
                    if (validAmount != null && validAmount > 0 && description.isNotBlank()) {
                        onSave(validAmount, description)
                    }
                },
                enabled = amount != null && amount > 0 && description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Save changes") }
        },
        dismissButton = {
            NeoTextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AddMemberDialog(
    error: String?,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a member", color = NeoInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NeoTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Member name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        },
        confirmButton = {
            NeoButton(
                onClick = { onAdd(name) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add member") }
        },
        dismissButton = {
            NeoTextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun TripExpenseDialog(
    personName: String,
    members: List<MemberOption> = emptyList(),
    dayNumber: Int,
    dateLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, List<String>) -> Boolean
) {
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedIds by remember(members) {
        mutableStateOf(members.map { it.id }.toSet())
    }
    val amount = amountText.toDoubleOrNull()
    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add trip payment", color = NeoInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "$personName · Day $dayNumber · $dateLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoInk
                )
                NeoTextField(
                    value = amountText,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() || it == '.' }) amountText = value
                    },
                    label = { Text("Amount") },
                    prefix = { Text("₹") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                NeoTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Reason") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ParticipantsSelector(
                    members = members,
                    selectedIds = selectedIds,
                    onToggle = { id -> selectedIds = toggleParticipant(selectedIds, id) },
                    onSelectAll = { selectedIds = members.map { it.id }.toSet() }
                )
                error?.let {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            NeoButton(
                onClick = {
                    val validAmount = amount
                    if (validAmount != null && validAmount > 0 && description.isNotBlank()) {
                        if (!onConfirm(validAmount, description, selectedIds.toList())) {
                            error = "Could not add this payment. Check the day and try again."
                        }
                    }
                },
                enabled = amount != null && amount > 0 && description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Add payment") }
        },
        dismissButton = {
            NeoTextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}
