package com.gdevs.settleup.components

import android.R.attr.name
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.model.Payment

@OptIn(ExperimentalMaterial3Api::class) // Needed for Card onClick
@Composable
fun PersonCard(
    name: String,
    totalAmount: Double,
    payments: List<Payment>,
    onCardClick: () -> Unit, // Opens Add Dialog
    onDeletePaymentClick: (Payment) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { onCardClick() }, // The whole card is the "Add" button now
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // --- MAIN ROW (Always Visible) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Name Section
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Tap to add payment", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }

                // Total & Expand Arrow
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₹$totalAmount",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    // The Arrow Button (Clicking this DOES NOT trigger the card click)
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "View History"
                        )
                    }
                }
            }

            // --- HISTORY SECTION (Hidden by default) ---
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))

                    if (payments.isEmpty()) {
                        Text(
                            "No payments yet.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp),
                            color = Color.Gray
                        )
                    } else {
                        payments.forEach { payment ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("+ ₹${payment.amount}", style = MaterialTheme.typography.bodyMedium)
                                IconButton(onClick = { onDeletePaymentClick(payment) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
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
    val payments = listOf(
        Payment(amount = 10.0),
        Payment(amount = 11.0) )
    PersonCard(
        name= "Geetesh",
        totalAmount = 122.2,
        payments =  payments,
    onCardClick = {}, // Opens Add Dialog
    onDeletePaymentClick = {}
    )
}