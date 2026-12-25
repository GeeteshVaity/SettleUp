package com.gdevs.settleup.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.ui.theme.NeoCoral
import com.gdevs.settleup.ui.theme.NeoCyan
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoYellow
import com.gdevs.settleup.ui.theme.SettleUpTheme
import java.util.Locale

@Composable
fun PersonCard(
    name: String,
    totalAmount: Double,
    payments: List<Payment>,
    memberNames: Map<String, String> = emptyMap(),
    onCardClick: () -> Unit, // Opens Add Dialog
    onEditPaymentClick: (Payment) -> Unit = {},
    onDeletePaymentClick: (Payment) -> Unit,
    canAddPayment: Boolean = true,
    canEditPayments: Boolean = true,
    canDeletePayments: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    NeoCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onCardClick() },
        enabled = canAddPayment
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            // --- MAIN ROW (Always Visible) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = NeoInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "₹${"%.2f".format(Locale.US, totalAmount)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeoInk,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(
                        text = if (canAddPayment) "Tap to add a payment" else "Payments are final",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeoMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                NeoIconButton(
                    onClick = { expanded = !expanded },
                    background = NeoYellow,
                    size = 44.dp
                ) {
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = if (expanded) "Hide payments" else "Show payments"
                    )
                }
            }

            // --- HISTORY SECTION (Hidden by default) ---
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    NeoDivider()

                    if (payments.isEmpty()) {
                        Text(
                            "No payments yet.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp),
                            color = NeoMuted
                        )
                    } else {
                        payments.forEach { payment ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "+ ₹${"%.2f".format(Locale.US, payment.amount)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = NeoInk,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (payment.description.isNotBlank()) {
                                        Text(
                                            payment.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeoMuted
                                        )
                                    }
                                    if (payment.participantIds.isNotEmpty()) {
                                        val names = payment.participantIds.mapNotNull { memberNames[it] }
                                        if (names.isNotEmpty()) {
                                            Text(
                                                "For ${names.joinToString(", ")}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = NeoMuted
                                            )
                                        }
                                    }
                                }
                                if (canEditPayments) {
                                    NeoIconButton(
                                        onClick = { onEditPaymentClick(payment) },
                                        background = NeoCyan,
                                        size = 40.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit payment",
                                            tint = NeoInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (canDeletePayments) {
                                    NeoIconButton(
                                        onClick = { onDeletePaymentClick(payment) },
                                        background = NeoCoral,
                                        size = 40.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete payment",
                                            tint = NeoInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                } else if (!canEditPayments) {
                                    Text(
                                        "Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeoMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
@Preview
fun PersonCardPreview() {
    SettleUpTheme {
        val payments = listOf(
            Payment(amount = 10.0),
            Payment(amount = 11.0)
        )
        PersonCard(
            name = "Geetesh",
            totalAmount = 122.2,
            payments = payments,
            onCardClick = {},
            onDeletePaymentClick = {}
        )
    }
}
