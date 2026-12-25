package com.gdevs.settleup.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoYellow

data class MemberOption(val id: String, val name: String)

/**
 * Lets the user choose who shares a payment.
 * The chosen people split the amount equally; the people not chosen pay nothing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParticipantsSelector(
    members: List<MemberOption>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    onSelectAll: () -> Unit
) {
    if (members.size <= 1) return
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Paid for",
                style = MaterialTheme.typography.labelLarge,
                color = NeoInk,
                modifier = Modifier.weight(1f)
            )
            if (selectedIds.size < members.size) {
                NeoTextButton(
                    onClick = onSelectAll,
                    background = NeoYellow
                ) { Text("Everyone", maxLines = 1) }
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            members.forEach { member ->
                NeoChip(
                    selected = member.id in selectedIds,
                    onClick = { onToggle(member.id) },
                    label = member.name.ifBlank { "Member" },
                    modifier = Modifier.widthIn(max = 240.dp)
                )
            }
        }
        Text(
            if (selectedIds.size == members.size) {
                "Split equally between everyone."
            } else {
                "Split equally between the ${selectedIds.size} selected " +
                    if (selectedIds.size == 1) "person only." else "people only."
            },
            style = MaterialTheme.typography.bodySmall,
            color = NeoMuted
        )
    }
}

/** Keeps at least one person selected. */
fun toggleParticipant(selectedIds: Set<String>, id: String): Set<String> =
    if (id in selectedIds) {
        if (selectedIds.size > 1) selectedIds - id else selectedIds
    } else {
        selectedIds + id
    }
