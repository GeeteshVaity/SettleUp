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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.data.ReceiptDay
import com.gdevs.settleup.data.buildTripReceiptBlocks
import com.gdevs.settleup.data.buildTripReceiptText
import com.gdevs.settleup.data.formatBillAmount
import com.gdevs.settleup.data.shareTripReceiptPdf
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoYellow
import kotlinx.coroutines.launch

private const val MAX_PREVIEW_PAYMENTS = 80

@Composable
fun TripReceiptDialog(
    groupName: String,
    startDateLabel: String,
    endDateLabel: String,
    days: List<ReceiptDay>,
    closingText: String,
    onViewSettlement: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }
    var shareFailed by remember { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    val grandTotal = days.sumOf { it.total }
    // The preview shows a limited number of payment rows. The PDF and copied text have all.
    val previewDays = remember(days) {
        var remaining = MAX_PREVIEW_PAYMENTS
        days.map { day ->
            val shown = day.payments.take(remaining)
            remaining -= shown.size
            day to shown
        }
    }
    val hiddenPaymentCount =
        days.sumOf { it.payments.size } - previewDays.sumOf { it.second.size }
    val receiptText = remember(groupName, startDateLabel, endDateLabel, days, closingText) {
        buildTripReceiptText(groupName, startDateLabel, endDateLabel, days, closingText)
    }
    val receiptBlocks = remember(groupName, startDateLabel, endDateLabel, days, closingText) {
        buildTripReceiptBlocks(groupName, startDateLabel, endDateLabel, days, closingText)
    }

    NeoAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trip receipt", color = NeoInk) },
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
                    "$startDateLabel to $endDateLabel · ${days.size} " +
                        (if (days.size == 1) "day" else "days"),
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoMuted
                )
                NeoDivider(Modifier.padding(vertical = 2.dp))
                Text(
                    "DAY WISE TOTAL EXPENSES",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoInk
                )
                days.forEach { day ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Day ${day.dayNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeoInk
                            )
                            Text(
                                day.dateLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeoMuted
                            )
                        }
                        Text(
                            formatBillAmount(day.total),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = NeoInk
                        )
                    }
                }
                NeoDivider(Modifier.padding(vertical = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "TOTAL TRIP EXPENSES",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeoInk,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        formatBillAmount(grandTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeoInk
                    )
                }
                NeoDivider(Modifier.padding(vertical = 2.dp))
                Text(
                    "WHO PAID WHAT, FOR WHOM",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoInk
                )
                previewDays.forEach { (day, dayPreviewPayments) ->
                    Text(
                        "Day ${day.dayNumber} · ${day.dateLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeoInk
                    )
                    if (day.payments.isEmpty()) {
                        Text(
                            "No payments recorded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoMuted
                        )
                    } else {
                        dayPreviewPayments.forEachIndexed { index, payment ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp),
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
                }
                if (hiddenPaymentCount > 0) {
                    Text(
                        "…and $hiddenPaymentCount more payments are listed in the PDF " +
                            "and copied receipt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeoMuted
                    )
                }
                NeoCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    background = NeoYellow,
                    shadowOffset = 3.dp
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Trip ended",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeoInk
                        )
                        Text(
                            closingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = NeoInk
                        )
                    }
                }
                if (shareFailed) {
                    Text(
                        "Could not share the PDF. Try Copy receipt instead.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            NeoButton(
                onClick = {
                    if (isSharing) return@NeoButton
                    isSharing = true
                    shareFailed = false
                    scope.launch {
                        val shared = shareTripReceiptPdf(
                            context = context,
                            blocks = receiptBlocks,
                            fileName = "settleup_trip_receipt_${System.currentTimeMillis()}.pdf"
                        )
                        isSharing = false
                        shareFailed = !shared
                    }
                },
                enabled = !isSharing,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isSharing) "Making PDF..." else "Share PDF", maxLines = 1) }
        },
        dismissButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeoTextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(receiptText))
                        copied = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (copied) "Receipt copied" else "Copy receipt", maxLines = 1) }
                NeoTextButton(
                    onClick = onViewSettlement,
                    background = NeoYellow,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("View final settlement", maxLines = 1) }
                NeoTextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Close", maxLines = 1) }
            }
        }
    )
}
