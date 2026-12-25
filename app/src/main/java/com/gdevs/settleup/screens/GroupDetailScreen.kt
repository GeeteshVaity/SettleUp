package com.gdevs.settleup.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.components.AddPaymentDialog
import com.gdevs.settleup.components.PersonCard
import com.gdevs.settleup.components.PasswordGateDialog
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.data.currentTripDay
import com.gdevs.settleup.data.formatTripDate
import com.gdevs.settleup.data.tripDayDateMillis
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun GroupDetailScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val group = viewModel.selectedGroup
    var showAddMemberDialog by remember { mutableStateOf(false) }
    var memberError by remember { mutableStateOf<String?>(null) }
    var paymentToEdit by remember { mutableStateOf<Pair<Int, Payment>?>(null) }
    var protectedAction by remember { mutableStateOf<ProtectedAction?>(null) }
    var pendingEdit by remember { mutableStateOf<PendingPaymentEdit?>(null) }
    var confirmEndTrip by remember { mutableStateOf(false) }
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
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Group not found", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = { navController.popBackStack() }) { Text("Back to dashboard") }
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

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                viewModel.closeGroup()
                navController.popBackStack()
            }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to dashboard")
            }
            ScreenHeading(
                title = group.name,
                subtitle = if (isTrip) "Trip · $durationDays days" else "${viewModel.people.size} members",
                modifier = Modifier.weight(1f)
            )
        }

        viewModel.storageError?.let { message ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Text(
                    message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (isTrip) {
            val tripDays = requireNotNull(durationDays)
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..tripDays).forEach { day ->
                        FilterChip(
                            selected = selectedTripDay == day,
                            onClick = { selectedTripDay = day },
                            label = { Text("Day $day") }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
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
                    ) { Text("− Remove day") }
                    OutlinedButton(
                        onClick = {
                            protectedAction = ProtectedAction("Add trip day") { password ->
                                viewModel.addTripDay(password)
                            }
                        },
                        enabled = tripDays < 365,
                        modifier = Modifier.weight(1f)
                    ) { Text("+ Add day") }
                }
                Text(
                    dayDateLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    if (isTrip) "Day $selectedTripDay contributions" else "Total contributions",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "₹${"%.2f".format(dayTotal)}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(if (isTrip) "Day $selectedTripDay expenses" else "Members", style = MaterialTheme.typography.titleLarge)
            }
            TextButton(
                onClick = {
                    memberError = null
                    showAddMemberDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(" Add member")
            }
        }

        if (viewModel.people.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Text(
                    "Add members to start recording contributions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(18.dp)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        onCardClick = { viewModel.openAddPaymentDialog(index) },
                        onEditPaymentClick = { payment ->
                            paymentToEdit = index to payment
                        },
                        onDeletePaymentClick = { payment ->
                            protectedAction = ProtectedAction("Delete contribution") { password ->
                                viewModel.deletePayment(index, payment, password)
                            }
                        }
                    )
                }
            }
        }

        if (isTrip) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.calculateSettlements(selectedTripDay)
                        navController.navigate("settlement")
                    },
                    enabled = viewModel.people.size >= 2,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Settle Day $selectedTripDay")
                }
                Button(
                    onClick = { confirmEndTrip = true },
                    enabled = viewModel.people.size >= 2,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("End trip")
                }
            }
        } else {
            Button(
                onClick = {
                    viewModel.calculateSettlements(null)
                    navController.navigate("settlement")
                },
                enabled = viewModel.people.size >= 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 20.dp)
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Settle up")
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
                dayNumber = selectedTripDay,
                dateLabel = dayDateLabel,
                onDismiss = { viewModel.closeAddPaymentDialog() },
                onConfirm = { amount, description ->
                    viewModel.addTripPayment(amount, description, selectedTripDay)
                }
            )
        } else {
            AddPaymentDialog(
                personName = viewModel.people[activeIndex].name,
                onDismiss = { viewModel.closeAddPaymentDialog() },
                onConfirm = { amount, description ->
                    viewModel.addPayment(amount, description)
                }
            )
        }
    }

    if (confirmEndTrip) {
        AlertDialog(
            onDismissRequest = { confirmEndTrip = false },
            title = { Text("End trip and settle up?") },
            text = {
                Text(
                    "This calculates the final settlement using contributions from every trip day. " +
                        "Your recorded expenses will not be changed."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.calculateSettlements(null)
                    confirmEndTrip = false
                    navController.navigate("settlement")
                }) { Text("End trip & settle") }
            },
            dismissButton = {
                TextButton(onClick = { confirmEndTrip = false }) { Text("Cancel") }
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
                protectedAction = ProtectedAction("Save contribution changes") { password ->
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit contribution") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Reason for contribution") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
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
                Text("You’ll need your password to save these changes.")
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val validAmount = amount
                    if (validAmount != null && validAmount > 0 && description.isNotBlank()) {
                        onSave(validAmount, description)
                    }
                },
                enabled = amount != null && amount > 0 && description.isNotBlank()
            ) { Text("Continue") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddMemberDialog(
    error: String?,
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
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
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(name) }, enabled = name.isNotBlank()) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TripExpenseDialog(
    personName: String,
    dayNumber: Int,
    dateLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Boolean
) {
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val amount = amountText.toDoubleOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add trip expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "$personName · Day $dayNumber · $dateLabel",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("What was it for?") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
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
                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val validAmount = amount
                    if (validAmount != null && validAmount > 0 && description.isNotBlank()) {
                        if (!onConfirm(validAmount, description)) {
                            error = "Could not add this expense. Check the day and try again."
                        }
                    }
                },
                enabled = amount != null && amount > 0 && description.isNotBlank()
            ) { Text("Add expense") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

