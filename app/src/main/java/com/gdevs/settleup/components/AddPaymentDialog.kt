package com.gdevs.settleup.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.ui.theme.NeoInk

@Composable
fun AddPaymentDialog(
    personName: String,
    members: List<MemberOption> = emptyList(),
    onDismiss: () -> Unit,
    onConfirm: (Double, String, List<String>) -> Boolean
) {
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedIds by remember(members) {
        mutableStateOf(members.map { it.id }.toSet())
    }
    // The button is enabled only when the amount and the reason are valid.
    val isValidAmount = amountText.toDoubleOrNull() != null && amountText.toDouble() > 0

    // Auto-focus the amount field when the dialog opens.
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    fun submit() {
        val amount = amountText.toDoubleOrNull()
        if (amount != null && amount > 0 && description.isNotBlank()) {
            if (!onConfirm(amount, description, selectedIds.toList())) {
                error = "Could not add this payment."
            }
        }
    }

    NeoAlertDialog(
        onDismissRequest = { onDismiss() },
        title = {
            Text(text = "Add payment", color = NeoInk)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Who paid? $personName",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                NeoTextField(
                    value = amountText,
                    onValueChange = {
                        // Only digits and one decimal point.
                        if (it.all { char -> char.isDigit() || char == '.' }) {
                            amountText = it
                        }
                    },
                    label = { Text("Amount") },
                    singleLine = true,
                    prefix = { Text("₹") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    )
                )

                NeoTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Reason") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() })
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
                onClick = { submit() },
                enabled = isValidAmount && description.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add payment")
            }
        },
        dismissButton = {
            NeoTextButton(onClick = { onDismiss() }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}
