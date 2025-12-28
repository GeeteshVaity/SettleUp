package com.gdevs.settleup.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun HomeScreen(viewModel: SettleUpViewModel, navController: NavController) {
    val context = LocalContext.current

    androidx.compose.animation.AnimatedVisibility(
        visible = true,
        enter = androidx.compose.animation.fadeIn() +
                androidx.compose.animation.slideInVertically(initialOffsetY = { it / 4 })
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // 🔹 Hero Title
            Text(
                text = "SettleUp",
                style = androidx.compose.material3.MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Split expenses fairly, without stress",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 🔹 Input Card
            androidx.compose.material3.Surface(
                shape = androidx.compose.material3.MaterialTheme.shapes.large,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "Group size",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = viewModel.numberOfPeople,
                        onValueChange = { newValue ->
                            viewModel.onPeopleCountChanged(newValue)
                        },
                        label = { Text("Number of people") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Minimum 2 people required",
                        style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🔹 Primary Action
            Button(
                onClick = {
                    val input = viewModel.numberOfPeople.trim()

                    if (input.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Please enter number of people",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    val peopleCount = input.toIntOrNull()

                    if (peopleCount == null) {
                        Toast.makeText(
                            context,
                            "Enter a valid number",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (peopleCount < 2) {
                        Toast.makeText(
                            context,
                            "Number of people should be at least 2",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        navController.navigate("nameEntry")
                    }
                }
                ,
                modifier = Modifier
                    .fillMaxWidth()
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
}
