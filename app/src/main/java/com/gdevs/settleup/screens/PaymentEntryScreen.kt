package com.gdevs.settleup.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable


import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.navigation.NavController
import com.gdevs.settleup.components.AddPaymentDialog
import com.gdevs.settleup.components.PersonCard
import com.gdevs.settleup.model.Payment
import com.gdevs.settleup.viewmodel.SettleUpViewModel
import com.gdevs.settleup.components.ScreenHeading


@Composable
fun PaymentEntryScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val people = viewModel.people
    val activeIndex = viewModel.selectedPersonIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {

        ScreenHeading(
            title = "Add payments",
            subtitle = "Tap a person to add how much they paid",
            modifier = Modifier.padding(top = 24.dp, bottom = 20.dp)
        )

        // 🔹 People list (adjustable height)
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp), // ⭐ KEY FIX
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(people) { index, person ->
                PersonCard(
                    name = person.name,
                    totalAmount = person.totalPaid(),
                    payments = person.payments,
                    onCardClick = {
                        viewModel.openAddPaymentDialog(index)
                    },
                    canDeletePayments = false,
                    onDeletePaymentClick = {}
                )
            }
        }

        // 🔹 Primary action (now hugs the list)
        Button(
            onClick = {
                viewModel.calculateSettlements(null)
                navController.navigate("settlement")
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, bottom = 24.dp)
                .height(54.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = "Settle up",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    // 🔹 Dialog (unchanged logic)
    if (activeIndex != null) {
        AddPaymentDialog(
            personName = people[activeIndex].name,
            onDismiss = { viewModel.closeAddPaymentDialog() },
            onConfirm = { amount, description ->
                viewModel.addPayment(amount, description)
            }
        )
    }
}
