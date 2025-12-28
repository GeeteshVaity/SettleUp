package com.gdevs.settleup.screens

import android.util.Log.v
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun NameEntryScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {


        Text(
            text = "Add people",
            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(top = 32.dp)
        )

        Text(
            text = "Enter names of everyone in the group",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        androidx.compose.material3.Surface(
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(viewModel.people) { index, person ->
                    OutlinedTextField(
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
        }


        Button(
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
                .padding(top = 20.dp, bottom = 24.dp)
                .height(52.dp),
            shape = androidx.compose.material3.MaterialTheme.shapes.large
        ) {
            Text(
                text = "Continue",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge
            )
        }
    }
}
