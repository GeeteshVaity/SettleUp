package com.gdevs.settleup.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.viewmodel.SettleUpViewModel
import com.gdevs.settleup.components.ScreenHeading



// =========================
// MAIN SCREEN (REAL)
// =========================

@Composable
fun SettlementScreen(viewModel: SettleUpViewModel, onBack: () -> Unit = {}) {

    LaunchedEffect(Unit) {
        viewModel.calculateSettlements(viewModel.settlementTripDay)
    }

    val transactions = viewModel.transactions
    val fairShare = viewModel.fairShare
    val isTrip = viewModel.selectedGroup?.tripDurationDays != null
    val settlementDay = viewModel.settlementTripDay
    val title = when {
        isTrip && settlementDay != null -> "Day $settlementDay settlement"
        isTrip -> "Final trip settlement"
        else -> "Settlement Summary"
    }
    val subtitle = when {
        isTrip && settlementDay != null -> "Settlement for Day $settlementDay only"
        isTrip -> "All recorded trip days are included"
        else -> "Here’s how to settle everything fairly"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {

        TextButton(onClick = onBack, modifier = Modifier.padding(top = 8.dp)) {
            Text("← Back to group")
        }
        ScreenHeading(
            title = title,
            subtitle = subtitle,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        SettlementStatsCards(fairShare = fairShare)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Who pays whom",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (transactions.isEmpty()) {
            EmptySettlementState(hasContributions = fairShare > 0)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(transactions) { transaction ->
                    TransactionCard(
                        from = transaction.from,
                        to = transaction.to,
                        amount = transaction.amount
                    )
                }
            }
        }
    }
}

// =========================
// SUB COMPONENTS
// =========================

@Composable
fun SettlementStatsCards(fairShare: Double) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Fair share",
            value = "₹${"%.2f".format(fairShare)}",
            valueColor = MaterialTheme.colorScheme.primary
        )

        StatCard(
            modifier = Modifier.weight(1f),
            title = "Status",
            value = "All clear",
            valueColor = MaterialTheme.colorScheme.tertiary
        )
    }
}


@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    valueColor: Color
) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = valueColor
            )
        }
    }
}


@Composable
fun EmptySettlementState(hasContributions: Boolean = true) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (hasContributions) "🎉 All settled!" else "No contributions yet",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = if (hasContributions) {
                "No payments needed. Everyone is square."
            } else {
                "There are no recorded expenses for this settlement."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
fun TransactionCard(from: String, to: String, amount: Double) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "$from → $to",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = "₹${"%.2f".format(amount)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// =========================
// PREVIEWS (MOCK DATA)
// =========================

@Preview(showBackground = true)
@Composable
fun PreviewStatCard() {
    MaterialTheme {
        StatCard(
            title = "Fair share",
            value = "₹450.00",
            valueColor = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewStatsCards() {
    MaterialTheme {
        SettlementStatsCards(fairShare = 450.0)
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTransactionCard() {
    MaterialTheme {
        TransactionCard(
            from = "Alice",
            to = "Bob",
            amount = 120.0
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewEmptySettlement() {
    MaterialTheme {
        EmptySettlementState()
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSettlementScreen_Mock() {
    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Text(
                "Settlement Summary",
                style = MaterialTheme.typography.headlineSmall
            )

            SettlementStatsCards(fairShare = 450.0)

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(
                    listOf(
                        Triple("Alice", "Bob", 120.0),
                        Triple("Charlie", "Alice", 80.0),
                        Triple("Bob", "Charlie", 50.0)
                    )
                ) { (from, to, amount) ->
                    TransactionCard(from, to, amount)
                }
            }
        }
    }
}
