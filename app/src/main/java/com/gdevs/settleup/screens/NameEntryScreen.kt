package com.gdevs.settleup.screens

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.NeoTextField
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun NameEntryScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        ScreenHeading(
            title = "Add people",
            subtitle = "Enter the name of each person in the group.",
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            itemsIndexed(viewModel.people) { index, person ->
                NeoTextField(
                    value = person.name,
                    onValueChange = { newName ->
                        viewModel.onPersonNameChanged(index, newName)
                    },
                    label = { Text("Person ${index + 1}") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        NeoButton(
            onClick = {
                val allNamesEntered =
                    viewModel.people.all { it.name.trim().isNotEmpty() }

                if (allNamesEntered) {
                    navController.navigate("paymentEntry")
                } else {
                    Toast
                        .makeText(
                            context,
                            "Please enter everyone’s name",
                            Toast.LENGTH_SHORT
                        )
                        .show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp)
                .height(52.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = "Continue",
                maxLines = 1
            )
        }
    }
}
