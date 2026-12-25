package com.gdevs.settleup.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.calculate.MutualCancellation
import com.gdevs.settleup.calculate.SettlementDebt
import com.gdevs.settleup.calculate.SettlementItem
import com.gdevs.settleup.calculate.SettlementResult
import com.gdevs.settleup.calculate.buildSettlementItems
import com.gdevs.settleup.components.NeoAlertDialog
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.NeoCard
import com.gdevs.settleup.components.NeoDivider
import com.gdevs.settleup.components.NeoIconButton
import com.gdevs.settleup.components.NeoTextButton
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.model.Transaction
import com.gdevs.settleup.ui.theme.NeoCoral
import com.gdevs.settleup.ui.theme.NeoCream
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoStatNumberStyle
import com.gdevs.settleup.ui.theme.NeoYellow
import com.gdevs.settleup.viewmodel.SettleUpViewModel
import java.util.Locale

@Composable
fun SettlementScreen(viewModel: SettleUpViewModel, onBack: () -> Unit = {}) {
    LaunchedEffect(viewModel.selectedGroupId, viewModel.settlementTripDay) {
        viewModel.calculateSettlements(viewModel.settlementTripDay)
    }

    val result = viewModel.settlementResult
    val groupSnapshot = viewModel.selectedGroup
    val settledTransfers = groupSnapshot?.settledTransfers.orEmpty()
    val tripStartDate = groupSnapshot?.tripStartDateMillis
    val isTrip = groupSnapshot?.tripDurationDays != null
    val settlementDay = viewModel.settlementTripDay
    val items = remember(result, groupSnapshot, settlementDay) {
        buildSettlementItems(
            people = viewModel.people,
            day = settlementDay,
            settled = settledTransfers,
            tripStartDateMillis = tripStartDate,
            currentResult = result
        )
    }
    var pendingDone by remember { mutableStateOf<SettlementItem?>(null) }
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
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeoIconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            ScreenHeading(
                title = title,
                subtitle = subtitle,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 20.dp)
        ) {
            item {
                SettlementSummary(result, hasPending = items.isNotEmpty())
            }

            item {
                SectionHeading("Cancelled debts")
            }
            if (result.cancellations.isEmpty()) {
                item {
                    Text(
                        "No debts between the same pair of people cancel each other out.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeoInk
                    )
                }
            } else {
                itemsIndexed(
                    items = result.cancellations,
                    key = { index, cancellation ->
                        cancellationListKey(
                            index,
                            cancellation.firstPerson,
                            cancellation.secondPerson
                        )
                    }
                ) { _, cancellation ->
                    MutualCancellationCard(cancellation)
                }
            }

            item {
                SectionHeading("Payments to make")
            }
            if (items.isEmpty()) {
                item {
                    EmptySettlementState(hasContributions = result.totalExpensesPaise > 0L)
                }
            } else {
                itemsIndexed(
                    items = items,
                    key = { index, item ->
                        "item:$index:${item.scopeDay}:${item.carriedFromDay}:" +
                            "${item.transaction.from}:${item.transaction.to}:" +
                            "${item.transaction.amountPaise}"
                    }
                ) { _, item ->
                    SettlementTransferCard(
                        item = item,
                        onDone = { pendingDone = item }
                    )
                }
            }
        }
    }

    pendingDone?.let { item ->
        val transaction = item.transaction
        NeoAlertDialog(
            onDismissRequest = { pendingDone = null },
            title = { Text("Done settlement?", color = NeoInk) },
            text = {
                Text(
                    "Mark ${transaction.from} pays ${transaction.to} " +
                        "₹${formatRupees(transaction.amountPaise)} as done? " +
                        "This clears this payment from the list."
                )
            },
            confirmButton = {
                NeoButton(
                    onClick = {
                        viewModel.markTransferSettled(
                            scopeDay = item.scopeDay,
                            from = transaction.from,
                            to = transaction.to,
                            amountPaise = transaction.amountPaise
                        )
                        pendingDone = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Yes") }
            },
            dismissButton = {
                NeoTextButton(
                    onClick = { pendingDone = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("No") }
            }
        )
    }
}

@Composable
private fun SettlementSummary(result: SettlementResult, hasPending: Boolean) {
    val status = when {
        hasPending -> "Needs settling"
        result.totalExpensesPaise > 0L -> "All clear"
        else -> "No expenses yet"
    }
    NeoCard(
        modifier = Modifier.fillMaxWidth(),
        background = NeoCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryRow("Total expenses", "₹${formatRupees(result.totalExpensesPaise)}")
            NeoDivider()
            if (result.hasCustomSplits) {
                SummaryRow("Fair share", "Split by selected people")
            } else {
                SummaryRow("Fair share per person", "₹${formatRupees(result.fairShare)}")
            }
            NeoDivider()
            SummaryRow("Status", status)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = NeoMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = NeoInk,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun MutualCancellationCard(cancellation: MutualCancellation) {
    var expanded by remember(cancellation) { mutableStateOf(false) }

    NeoCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription =
                    "Mutual debts between ${cancellation.firstPerson} and ${cancellation.secondPerson}"
                stateDescription = if (expanded) "Expanded" else "Collapsed"
            },
        background = NeoCream,
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${cancellation.firstPerson} ↔ ${cancellation.secondPerson}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoInk,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (expanded) "Hide" else "Details",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeoInk,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Text(
                "₹${formatRupees(cancellation.cancelledAmountPaise)} cancelled",
                style = MaterialTheme.typography.bodyLarge,
                color = NeoInk
            )

            if (expanded) {
                DebtDirection(
                    title = "${cancellation.firstPerson} → ${cancellation.secondPerson}",
                    debts = cancellation.firstToSecondDebts
                )
                DebtDirection(
                    title = "${cancellation.secondPerson} → ${cancellation.firstPerson}",
                    debts = cancellation.secondToFirstDebts
                )
                Text(
                    "Cancelled against each other: ₹${formatRupees(cancellation.cancelledAmountPaise)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeoInk
                )
                Text(
                    text = if (cancellation.finalAmountPaise > 0L) {
                        "Final: ${cancellation.finalFrom} pays ${cancellation.finalTo} " +
                            "₹${formatRupees(cancellation.finalAmountPaise)}"
                    } else {
                        "Final: these debts cancel completely; no payment is needed between them."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun DebtDirection(title: String, debts: List<SettlementDebt>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        debts.forEach { debt ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    expenseLabel(debt.description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "₹${formatRupees(debt.amountPaise)}",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun SettlementTransferCard(item: SettlementItem, onDone: () -> Unit) {
    val transaction = item.transaction
    var expanded by remember(item.scopeDay, item.carriedFromDay, transaction.from, transaction.to) {
        mutableStateOf(false)
    }
    val adjustmentPaise = transaction.adjustments.sumOf { it.amountPaise }
    val adjustmentReasons = transaction.adjustments
        .map { expenseLabel(it.description) }
        .distinct()
    val reason = if (transaction.breakdown.size > 1) {
        "Multiple expenses"
    } else {
        transaction.breakdown.firstOrNull()?.description
            ?.let(::expenseLabel)
            ?: "Expense details unavailable"
    }

    NeoCard(
        modifier = Modifier.fillMaxWidth(),
        background = NeoCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (item.carriedFromDay != null) {
                Text(
                    "Carried from Day ${item.carriedFromDay}" +
                        (item.carriedFromDateLabel?.let { " · $it" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = NeoMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Text(
                reason,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NeoInk,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    transaction.from,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeoInk,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "  →  ",
                    style = MaterialTheme.typography.headlineSmall,
                    color = NeoInk
                )
                Text(
                    transaction.to,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeoInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                "₹${formatRupees(transaction.amountPaise)}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NeoInk,
                modifier = Modifier.padding(top = 8.dp)
            )

            if (adjustmentPaise > 0L) {
                val adjustmentReason = when (adjustmentReasons.size) {
                    1 -> "${adjustmentReasons.single()} adjustment"
                    else -> "mutual expense adjustments"
                }
                Text(
                    "After ₹${formatRupees(adjustmentPaise)} $adjustmentReason",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeoMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (transaction.breakdown.size > 1) {
                NeoTextButton(
                    onClick = { expanded = !expanded },
                    background = NeoYellow,
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text(if (expanded) "Hide breakdown" else "Show breakdown")
                }
            }

            if (expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    transaction.breakdown.forEach { line ->
                        Column {
                            Text(
                                expenseLabel(line.description),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = NeoInk
                            )
                            Text(
                                if (line.offsetPaise > 0L) {
                                    "Originally ₹${formatRupees(line.originalAmountPaise)}; " +
                                        "₹${formatRupees(line.amountPaise)} remains after " +
                                        "₹${formatRupees(line.offsetPaise)} mutual offset."
                                } else {
                                    "Original share: ₹${formatRupees(line.originalAmountPaise)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = NeoMuted
                            )
                        }
                    }
                }
            }

            NeoButton(
                onClick = onDone,
                background = NeoYellow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
            ) {
                Text("Done settlement", maxLines = 1)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = NeoInk
    )
}

@Composable
fun EmptySettlementState(hasContributions: Boolean = true) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (hasContributions) "🎉 All settled!" else "No expenses yet",
            style = MaterialTheme.typography.titleMedium,
            color = NeoInk
        )
        Text(
            text = if (hasContributions) {
                "No payments are needed. Everyone is square."
            } else {
                "Add an expense to see how the group can settle up."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = NeoInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

private fun expenseLabel(description: String): String =
    description.ifBlank { "Expense name not available" }

private fun formatRupees(amountPaise: Long): String =
    formatRupees(amountPaise / 100.0)

private fun formatRupees(amount: Double): String =
    String.format(Locale.US, "%.2f", amount)

internal fun cancellationListKey(index: Int, firstPerson: String, secondPerson: String): String =
    "cancellation:$index:$firstPerson:$secondPerson"

internal fun transferListKey(index: Int, from: String, to: String): String =
    "transfer:$index:$from:$to"
