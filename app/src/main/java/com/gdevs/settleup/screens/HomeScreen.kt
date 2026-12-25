package com.gdevs.settleup.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.data.formatTripDate
import com.gdevs.settleup.data.startOfLocalDay
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.components.PasswordGateDialog
import com.gdevs.settleup.viewmodel.SettleUpViewModel
import java.util.Calendar

@Composable
fun HomeScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val groups = viewModel.groups.filter { it.tripDurationDays == null }
    val trips = viewModel.groups.filter { it.tripDurationDays != null }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showCreateTripDialog by remember { mutableStateOf(false) }
    var groupToDelete by remember { mutableStateOf<ExpenseGroup?>(null) }
    var deleteConfirmation by remember { mutableStateOf("") }
    var protectedAction by remember { mutableStateOf<Pair<String, (String) -> Boolean>?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, top = 18.dp, bottom = 18.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "SettleUp",
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Your groups, trips, and contributions in one place.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                        IconButton(onClick = { navController.navigate("aboutDeveloper") }) {
                            Icon(Icons.Default.Info, contentDescription = "About the developer")
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardStat(
                        label = "Groups",
                        value = groups.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStat(
                        label = "Trips",
                        value = trips.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Button(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Create a group")
                }
            }

            item {
                OutlinedButton(
                    onClick = { showCreateTripDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Create a trip")
                }
            }

            viewModel.storageError?.let { message ->
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (groups.isEmpty() && trips.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 32.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No groups or trips yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Create a group to add members and track their contributions.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }
            } else {
                if (groups.isNotEmpty()) {
                    item { DashboardSectionHeading("Groups") }
                    items(groups, key = { it.id }) { group ->
                        GroupCard(
                            group = group,
                            onClick = {
                                if (viewModel.openGroup(group.id)) {
                                    navController.navigate("groupDetail")
                                }
                            },
                            onDelete = {
                                deleteConfirmation = ""
                                groupToDelete = group
                            }
                        )
                    }
                }
                if (trips.isNotEmpty()) {
                    item { DashboardSectionHeading("Trips") }
                    items(trips, key = { it.id }) { trip ->
                        GroupCard(
                            group = trip,
                            onClick = {
                                if (viewModel.openGroup(trip.id)) {
                                    navController.navigate("groupDetail")
                                }
                            },
                            onDelete = {
                                deleteConfirmation = ""
                                groupToDelete = trip
                            }
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCreateDialog) {
        CreateGroupDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name ->
                val groupId = viewModel.createGroup(name)
                if (groupId != null) {
                    showCreateDialog = false
                    viewModel.openGroup(groupId)
                    navController.navigate("groupDetail")
                }
            }
        )
    }

    if (showCreateTripDialog) {
        CreateTripDialog(
            onDismiss = { showCreateTripDialog = false },
            onCreate = { name, startDateMillis ->
                val tripId = viewModel.createTrip(name, startDateMillis)
                if (tripId != null) {
                    showCreateTripDialog = false
                    viewModel.openGroup(tripId)
                    navController.navigate("groupDetail")
                }
            }
        )
    }

    groupToDelete?.let { group ->
        val canConfirmDelete =
            deleteConfirmation.trim() == group.name ||
                deleteConfirmation.trim().equals("delete", ignoreCase = true)
        AlertDialog(
            onDismissRequest = {
                groupToDelete = null
                deleteConfirmation = ""
            },
            title = { Text("Delete ${group.name}?") },
            text = {
                Column {
                    Text(
                        "This will permanently remove the group and its contribution history. " +
                            "Type the group name or delete to confirm."
                    )
                    OutlinedTextField(
                        value = deleteConfirmation,
                        onValueChange = { deleteConfirmation = it },
                        label = { Text("Confirmation") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        groupToDelete = null
                        protectedAction = "Delete ${group.name}" to { password ->
                            val deleted = viewModel.deleteGroup(group.id, password)
                            if (deleted) {
                                groupToDelete = null
                                deleteConfirmation = ""
                            }
                            deleted
                        }
                    },
                    enabled = canConfirmDelete
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = {
                    groupToDelete = null
                    deleteConfirmation = ""
                }) { Text("Cancel") }
            }
        )
    }

    protectedAction?.let { (title, action) ->
        PasswordGateDialog(
            title = title,
            hasPassword = viewModel.hasPassword,
            onDismiss = { protectedAction = null },
            onOpenSettings = {
                protectedAction = null
                navController.navigate("settings")
            },
            onConfirm = action
        )
    }
}

@Composable
private fun DashboardStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun DashboardSectionHeading(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
    )
}

@Composable
private fun GroupCard(group: ExpenseGroup, onClick: () -> Unit, onDelete: () -> Unit) {
    val totalContributions = group.members.sumOf { it.totalPaid() }
    val groupDetails = if (group.tripDurationDays != null) {
        "${group.tripDurationDays}-day trip · ${group.members.size} members"
    } else {
        "${group.members.size} members"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(group.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    "$groupDetails · ₹${"%.2f".format(totalContributions)} contributed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete ${group.name}",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CreateTripDialog(
    onDismiss: () -> Unit,
    onCreate: (String, Long) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var startDateMillis by remember { mutableStateOf(startOfLocalDay(System.currentTimeMillis())) }
    val canCreate = name.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan a trip") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Trip name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Trips start with one day. You can add or remove days from the trip screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        val initialDate = Calendar.getInstance().apply {
                            timeInMillis = startDateMillis
                        }
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                val selectedDate = Calendar.getInstance().apply {
                                    set(year, month, dayOfMonth, 0, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                startDateMillis = selectedDate.timeInMillis
                            },
                            initialDate.get(Calendar.YEAR),
                            initialDate.get(Calendar.MONTH),
                            initialDate.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Starts ${formatTripDate(startDateMillis)}")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onCreate(name, startDateMillis)
                },
                enabled = canCreate
            ) { Text("Create trip") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateGroupDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a group") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Group name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name) },
                enabled = name.isNotBlank()
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
