package com.gdevs.settleup.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.NeoCard
import com.gdevs.settleup.components.NeoIconButton
import com.gdevs.settleup.components.NeoTextField
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.ui.theme.NeoCream
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.viewmodel.SettleUpViewModel

@Composable
fun SettingsScreen(
    viewModel: SettleUpViewModel,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit = {}
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var recoveryKey by remember { mutableStateOf("") }
    var confirmRecoveryKey by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var resetKey by remember { mutableStateOf("") }
    var resetPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        NeoIconButton(onClick = onBack, modifier = Modifier.padding(top = 12.dp)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        ScreenHeading(
            title = "Settings",
            subtitle = "Your password is required to edit or remove saved contributions and adjust trip length.",
            modifier = Modifier.padding(top = 14.dp, bottom = 16.dp)
        )
        message?.let {
            Text(
                it,
                color = if (isError) MaterialTheme.colorScheme.error else NeoInk,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        if (!viewModel.hasPassword || !viewModel.hasRecoveryKey) {
            SettingsCard(title = "Set up password protection") {
                Text(
                    "Choose a password and a secret recovery key. Both must be at least 6 characters. " +
                        "The recovery key is stored as a one-way hash and cannot be viewed later."
                )
                SecretField("New password", password) { password = it }
                SecretField("Confirm password", confirmPassword) { confirmPassword = it }
                SecretField("Recovery key", recoveryKey) { recoveryKey = it }
                SecretField("Confirm recovery key", confirmRecoveryKey) {
                    confirmRecoveryKey = it
                }
                                NeoButton(
                    onClick = {
                        if (password != confirmPassword || recoveryKey != confirmRecoveryKey) {
                            message = "The password or recovery key confirmations do not match."
                            isError = true
                        } else if (viewModel.configurePassword(password, recoveryKey)) {
                            message = "Password protection is set up."
                            isError = false
                            password = ""
                            confirmPassword = ""
                            recoveryKey = ""
                            confirmRecoveryKey = ""
                        } else {
                            message = "Use at least 6 characters for both values and try again."
                            isError = true
                        }
                    },
                    enabled = password.length >= 6 && recoveryKey.length >= 6,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save password and recovery key") }
            }
        } else {
            SettingsCard(title = "Update password") {
                SecretField("Current password", currentPassword) { currentPassword = it }
                SecretField("New password", newPassword) { newPassword = it }
                                NeoButton(
                    onClick = {
                        if (viewModel.updatePassword(currentPassword, newPassword)) {
                            message = "Password updated."
                            isError = false
                            currentPassword = ""
                            newPassword = ""
                        } else {
                            message = "Current password is incorrect or the new password is too short."
                            isError = true
                        }
                    },
                    enabled = currentPassword.isNotEmpty() && newPassword.length >= 6,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Update password") }
            }

            SettingsCard(title = "Reset password with recovery key") {
                Text("Use the secret recovery key you set during initial setup.")
                SecretField("Recovery key", resetKey) { resetKey = it }
                SecretField("New password", resetPassword) { resetPassword = it }
                                NeoButton(
                    onClick = {
                        if (viewModel.resetPassword(resetKey, resetPassword)) {
                            message = "Password reset."
                            isError = false
                            resetKey = ""
                            resetPassword = ""
                        } else {
                            message = "Recovery key is incorrect or the new password is too short."
                            isError = true
                        }
                    },
                    enabled = resetKey.isNotEmpty() && resetPassword.length >= 6,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Reset password") }
            }
        }

        SettingsCard(title = "Privacy & data") {
            Text(
                "Your groups, payments, and password hashes stay on this device. Read the terms and privacy policy to see how your data is handled.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeoInk
            )
            NeoButton(
                onClick = onOpenAbout,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Terms & privacy policy", maxLines = 1) }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    NeoCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        background = NeoCream
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = NeoInk)
            content()
        }
    }
}

@Composable
private fun SecretField(label: String, value: String, onValueChange: (String) -> Unit) {
    NeoTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
