package com.gdevs.settleup.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gdevs.settleup.R
import com.gdevs.settleup.components.NeoButton
import com.gdevs.settleup.components.NeoCard
import com.gdevs.settleup.components.NeoDivider
import com.gdevs.settleup.components.NeoIconButton
import com.gdevs.settleup.components.ScreenHeading
import com.gdevs.settleup.ui.theme.NeoCream
import com.gdevs.settleup.ui.theme.NeoInk
import com.gdevs.settleup.ui.theme.NeoMuted
import com.gdevs.settleup.ui.theme.NeoYellow

private const val PORTFOLIO_URL = "https://geeteshvaity-portfolio.vercel.app"
private const val LAST_UPDATED = "Last updated: December 2026"

@Composable
fun AboutDeveloperScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current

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
                title = "About the developer",
                subtitle = "Developer, support, terms, and privacy",
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DeveloperCard()

            NeoCard(
                modifier = Modifier.fillMaxWidth(),
                background = NeoYellow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Links & Support",
                        style = MaterialTheme.typography.titleLarge,
                        color = NeoInk
                    )
                    Text(
                        "Found a bug, have feedback, or want to see what else I'm building?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeoInk
                    )
                    Text(
                        "Portfolio: geeteshvaity-portfolio.vercel.app",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = NeoInk
                    )
                    NeoButton(
                        onClick = {
                            runCatching { uriHandler.openUri(PORTFOLIO_URL) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        background = NeoCream
                    ) {
                        Text("Open portfolio", maxLines = 1)
                    }
                }
            }

            PolicyCard(title = "Terms & Conditions") {
                PolicyItem(
                    "What SettleUp does",
                    "SettleUp helps you record shared expenses and shows how group members can settle up."
                )
                PolicyItem(
                    "Estimates only",
                    "Every result is calculated from the entries you add. Check each result before you send money."
                )
                PolicyItem(
                    "No payment service",
                    "SettleUp does not process payments, hold money, or give financial advice."
                )
                PolicyItem(
                    "Your responsibility",
                    "You are responsible for the data you enter and for keeping your password and recovery key safe."
                )
                PolicyItem(
                    "Local data",
                    "Your records are stored only on this device. If you clear app data or uninstall the app, the records are removed and cannot be restored."
                )
                PolicyItem(
                    "No warranty",
                    "The app is provided as is, without warranties. The developer is not liable for losses, missed payments, or disputes that result from using the app."
                )
                PolicyItem(
                    "Acceptable use",
                    "Do not use the app for unlawful purposes."
                )
                PolicyItem(
                    "Changes",
                    "These terms may change with future updates. If you keep using the app, you accept the updated terms."
                )
            }

            PolicyCard(title = "Privacy Policy") {
                PolicyItem(
                    "Data stays on your device",
                    "Group names, member names, payment amounts, notes, trip dates, and trip summaries are stored only on this device. The app does not upload them to a server."
                )
                PolicyItem(
                    "No personal details needed",
                    "The app does not ask for your name, email address, phone number, contacts, or location."
                )
                PolicyItem(
                    "No ads or tracking",
                    "There are no ads, analytics, or crash-reporting tools. The app has no internet permission, so it cannot send your data to the developer or to anyone else."
                )
                PolicyItem(
                    "Password protection",
                    "Your password and recovery key are stored only as salted one-way hashes on this device. The app does not keep or send them as plain text."
                )
                PolicyItem(
                    "System backups",
                    "If Android backup is on, your device settings may copy app data to your Google account backup. You can turn this off in Android settings."
                )
                PolicyItem(
                    "Delete your data",
                    "Delete a group in the app to remove it. Clear the app's storage or uninstall the app to remove all data from this device. Deleted data cannot be recovered."
                )
                PolicyItem(
                    "Your rights",
                    "Under India's Digital Personal Data Protection Act, 2023 and other applicable privacy laws, you can access, correct, and erase your personal data. Because all data is on your device, you can do this directly in the app."
                )
                PolicyItem(
                    "Changes to this policy",
                    "If this policy changes, the new version appears on this screen with a new date."
                )
            }
        }
    }
}

@Composable
private fun DeveloperCard() {
    NeoCard(
        modifier = Modifier.fillMaxWidth(),
        background = NeoCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.settleuplogo),
                    contentDescription = "SettleUp logo",
                    modifier = Modifier.size(64.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Geetesh Vaity",
                        style = MaterialTheme.typography.titleLarge,
                        color = NeoInk
                    )
                    Text(
                        "Full-stack mobile developer",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeoMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
            Text(
                "Built and maintained by Geetesh Vaity, a B.Tech IT student and full-stack mobile developer based in Mumbai, India. I focus on building clean, reliable, and practical apps powered by Android (Kotlin/Compose), Flutter, Spring Boot, and AWS—turning everyday friction into simple software.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeoInk
            )
        }
    }
}

@Composable
private fun PolicyCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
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
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = NeoInk
            )
            Text(
                LAST_UPDATED,
                style = MaterialTheme.typography.labelSmall,
                color = NeoMuted
            )
            NeoDivider()
            content()
        }
    }
}

@Composable
private fun PolicyItem(title: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            "•",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = NeoInk
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = NeoInk
            )
            Text(
                text,
                style = MaterialTheme.typography.bodySmall,
                color = NeoInk,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
