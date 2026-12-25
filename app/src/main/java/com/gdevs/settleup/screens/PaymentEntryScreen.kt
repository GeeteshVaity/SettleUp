package com.gdevs.settleup.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.components.AddPaymentDialog
import com.gdevs.settleup.components.MemberOption
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.PersonCard
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun PaymentEntryScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val people = viewModel.people
    val activeIndex = viewModel.selectedPersonIndex
    val memberNames = people.associate { it.id to it.name }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        ScreenHeading(
            title = "Add payments",
            subtitle = "Tap a person to add what they paid.",
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            itemsIndexed(people, key = { _, person -> person.id }) { index, person ->
                PersonCard(
                    name = person.name,
                    totalAmount = person.totalPaid(),
                    payments = person.payments,
                    memberNames = memberNames,
                    onCardClick = {
                        viewModel.openAddPaymentDialog(index)
                    },
                    canDeletePayments = false,
                    canEditPayments = false,
                    onDeletePaymentClick = {}
                )
            }
        }

        NeoButton(
            onClick = {
                viewModel.calculateSettlements(null)
                navController.navigate("settlement")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp)
                .height(52.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(text = "Settle up", maxLines = 1)
        }
    }

    if (activeIndex != null && activeIndex in people.indices) {
        AddPaymentDialog(
            personName = people[activeIndex].name,
            members = people.map { MemberOption(it.id, it.name) },
            onDismiss = { viewModel.closeAddPaymentDialog() },
            onConfirm = { amount, description, participants ->
                viewModel.addPayment(amount, description, participants)
            }
        )
    }
}
