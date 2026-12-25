package com.gdevs.settleup.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.R
import com.gdevs.settleup.components.NeoAlertDialog
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.NeoCard
import com.gdevs.settleup.components.NeoIconButton
import com.gdevs.settleup.components.NeoOutlinedButton
import com.gdevs.settleup.components.NeoTextButton
import com.gdevs.settleup.components.NeoTextField
import com.gdevs.settleup.components.PasswordGateDialog
import com.gdevs.settleup.data.formatTripDate
import com.gdevs.settleup.data.startOfLocalDay
import com.gdevs.settleup.model.ExpenseGroup
import com.gdevs.settleup.ui.theme.NeoCoral
import com.gdevs.settleup.ui.theme.NeoCream
import com.gdevs.settleup.ui.theme.NeoCyan
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoStatNumberStyle
import com.gdevs.settleup.viewmodel.SettleUpViewModel
import java.util.Calendar
import java.util.Locale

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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                NeoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    background = NeoCream
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.settleuplogo),
                                contentDescription = "SettleUp logo",
                                modifier = Modifier.size(46.dp)
                            )
                            Text(
                                "SettleUp",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NeoInk,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp)
                            )
                            NeoIconButton(onClick = { navController.navigate("settings") }) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            NeoIconButton(onClick = { navController.navigate("aboutDeveloper") }) {
                                Icon(Icons.Default.Info, contentDescription = "About the developer")
                            }
                        }
                        Text(
                            "Track who paid. Settle up fairly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeoMuted,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStat(
                        label = "Groups",
                        value = groups.size.toString(),
                        background = NeoCyan,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStat(
                        label = "Trips",
                        value = trips.size.toString(),
                        background = NeoCoral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeoButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            "New group",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    NeoOutlinedButton(
                        onClick = { showCreateTripDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(
                            "New trip",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            viewModel.storageError?.let { message ->
                item {
                    NeoCard(
                        modifier = Modifier.fillMaxWidth(),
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
            }

            if (groups.isEmpty() && trips.isEmpty()) {
                item {
                    NeoCard(
                        modifier = Modifier.fillMaxWidth(),
                        background = NeoCream
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp, horizontal = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Nothing here yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = NeoInk,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Tap New group for everyday expenses, or New trip for a trip with days.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeoMuted,
                                textAlign = TextAlign.Center,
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
        NeoAlertDialog(
            onDismissRequest = {
                groupToDelete = null
                deleteConfirmation = ""
            },
            title = { Text("Delete ${group.name}?", color = NeoInk) },
            text = {
                Column {
                    Text(
                        "This removes the group and all its history. " +
                            "Type the group name or delete to confirm."
                    )
                    NeoTextField(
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
                NeoButton(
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
                    enabled = canConfirmDelete,
                    background = NeoCoral,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Delete group") }
            },
            dismissButton = {
                NeoTextButton(
                    onClick = {
                        groupToDelete = null
                        deleteConfirmation = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Keep group") }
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
private fun DashboardStat(
    label: String,
    value: String,
    background: Color,
    modifier: Modifier = Modifier
) {
    NeoCard(modifier = modifier, background = background) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = NeoInk)
            Text(
                value,
                style = NeoStatNumberStyle,
                color = NeoInk,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun DashboardSectionHeading(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        color = NeoInk,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun GroupCard(group: ExpenseGroup, onClick: () -> Unit, onDelete: () -> Unit) {
    val totalContributions = group.members.sumOf { it.totalPaid() }
    val membersLabel = if (group.members.size == 1) "1 member" else "${group.members.size} members"
    val details = if (group.tripDurationDays != null) {
        "${group.tripDurationDays}-day trip · $membersLabel"
    } else {
        membersLabel
    }
    NeoCard(
        modifier = Modifier.fillMaxWidth(),
        background = NeoCream,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    group.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = NeoInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    details,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoMuted,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Text(
                    "₹${"%.2f".format(Locale.US, totalContributions)} contributed",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoInk,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            NeoIconButton(
                onClick = onDelete,
                background = NeoCream,
                size = 44.dp
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete ${group.name}",
                    tint = NeoInk,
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

    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plan a trip", color = NeoInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                NeoTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Trip name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "A trip starts with one day. You can add more days later.",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoMuted
                )
                NeoOutlinedButton(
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
                    Text(
                        "Starts ${formatTripDate(startDateMillis)}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        confirmButton = {
            NeoButton(
                onClick = {
                    onCreate(name, startDateMillis)
                },
                enabled = canCreate,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create trip") }
        },
        dismissButton = {
            NeoTextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CreateGroupDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a group", color = NeoInk) },
        text = {
            NeoTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Group name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            NeoButton(
                onClick = { onCreate(name) },
                enabled = name.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Create group") }
        },
        dismissButton = {
            NeoTextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}
