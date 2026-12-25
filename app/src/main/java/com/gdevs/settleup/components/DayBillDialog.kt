package com.gdevs.settleup.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.data.BillPayment
import com.gdevs.settleup.data.BillTransfer
import com.gdevs.settleup.data.buildDayBillText
import com.gdevs.settleup.data.formatBillAmount
import com.gdevs.settleup.data.renderDayBillBitmap
import com.gdevs.settleup.data.shareBillPng
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted

@Composable
fun DayBillDialog(
    groupName: String,
    dayNumber: Int,
    dateLabel: String,
    payments: List<BillPayment>,
    transfers: List<BillTransfer>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    var shareFailed by remember { mutableStateOf(false) }
    val total = payments.sumOf { it.amount }
    val billText = remember(groupName, dayNumber, dateLabel, payments, transfers) {
        buildDayBillText(groupName, dayNumber, dateLabel, payments, transfers)
    }

    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Day $dayNumber bill", color = NeoInk) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    groupName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoInk
                )
                Text(
                    "Day $dayNumber · $dateLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoMuted
                )
                NeoDivider(Modifier.padding(vertical = 2.dp))
                Text(
                    "WHO PAID FOR WHAT",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoInk
                )
                if (payments.isEmpty()) {
                    Text(
                        "No payments recorded for this day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeoMuted
                    )
                } else {
                    payments.forEachIndexed { index, payment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${index + 1}. ${payment.payer}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeoInk
                                )
                                Text(
                                    "for ${payment.description}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeoMuted
                                )
                                if (payment.participants.isNotEmpty()) {
                                    Text(
                                        "For: ${payment.participants.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeoMuted
                                    )
                                }
                            }
                            Text(
                                formatBillAmount(payment.amount),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeoInk
                            )
                        }
                    }
                }
                NeoDivider(Modifier.padding(vertical = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "TOTAL PAID",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeoInk,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatBillAmount(total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeoInk
                    )
                }
                NeoDivider(Modifier.padding(vertical = 2.dp))
                Text(
                    "PAYMENTS TO MAKE (PENDING)",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoInk
                )
                if (transfers.isEmpty()) {
                    Text(
                        "All settled for this day.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeoMuted
                    )
                } else {
                    transfers.forEach { transfer ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${transfer.from} → ${transfer.to}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NeoInk
                                )
                                Text(
                                    "for ${transfer.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeoMuted
                                )
                                if (transfer.carriedFromDay != null) {
                                    Text(
                                        "Carried from Day ${transfer.carriedFromDay}" +
                                            (transfer.carriedFromDate?.takeIf { it.isNotBlank() }
                                                ?.let { " · $it" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeoMuted
                                    )
                                }
                            }
                            Text(
                                formatBillAmount(transfer.amountPaise),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeoInk
                            )
                        }
                    }
                }
                if (shareFailed) {
                    Text(
                        "Could not open the share sheet. Try Copy summary instead.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            NeoButton(
                onClick = {
                    val bitmap = renderDayBillBitmap(
                        groupName = groupName,
                        dayNumber = dayNumber,
                        dateLabel = dateLabel,
                        payments = payments,
                        transfers = transfers
                    )
                    shareFailed = !shareBillPng(
                        context = context,
                        bitmap = bitmap,
                        fileName = "settleup_bill_day_${dayNumber}_${System.currentTimeMillis()}.png"
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Share PNG", maxLines = 1) }
        },
        dismissButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeoTextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(billText))
                        copied = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (copied) "Summary copied" else "Copy summary", maxLines = 1) }
                NeoTextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Close", maxLines = 1) }
            }
        }
    )
}
