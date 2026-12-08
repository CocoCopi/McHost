package com.cococopi.mchost.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cococopi.mchost.data.Catalog
import com.cococopi.mchost.data.Repo
import com.cococopi.mchost.model.AppState
import com.cococopi.mchost.ui.theme.Gold
import com.cococopi.mchost.ui.theme.Green
import com.cococopi.mchost.ui.theme.GreenBright
import com.cococopi.mchost.ui.theme.GreenDim
import com.cococopi.mchost.ui.theme.GreenSoft
import com.cococopi.mchost.ui.theme.Line
import com.cococopi.mchost.ui.theme.Muted
import com.cococopi.mchost.ui.theme.Red
import com.cococopi.mchost.ui.theme.Surface
import com.cococopi.mchost.ui.theme.Surface2
import com.cococopi.mchost.ui.theme.Surface3
import com.cococopi.mchost.ui.theme.Text

@Composable
fun ShopScreen(state: AppState) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader(onInbox = { Repo.message("No new messages") })
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Shop", style = MaterialTheme.typography.displaySmall, color = Text)
            Spacer(Modifier.height(4.dp))
            Text("More time, more players, no ads.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Spacer(Modifier.height(14.dp))

            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF1D421B), Color(0xFF101A0F))))
                    .border(1.dp, GreenDim, RoundedCornerShape(18.dp)).padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("★", color = Gold, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.width(6.dp))
                        Text("MCHOST PREMIUM", style = MaterialTheme.typography.headlineSmall, color = GreenBright)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (state.premium) "Premium is active. Unlimited online time, up to 20 players and no ads."
                        else "Unlimited online time, up to 20 players, no ads and your own server address.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Text
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Pill("∞ Internet", Green, GreenSoft)
                        Pill("20 players", Green, GreenSoft)
                        Pill("No ads", Green, GreenSoft)
                    }
                    if (state.premium) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Renews on ${state.premiumUntil?.let { formatDate(it) } ?: "—"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Gold
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("Plans", style = MaterialTheme.typography.headlineSmall, color = Text)
            Spacer(Modifier.height(8.dp))
            PlanRow("Weekly", "7 days of Premium", "$1.99", "Popular") { Repo.activatePremium("Weekly", 7) }
            Spacer(Modifier.height(6.dp))
            PlanRow("Monthly", "30 days of Premium", "$4.99", null) { Repo.activatePremium("Monthly", 30) }
            Spacer(Modifier.height(6.dp))
            PlanRow("Yearly", "365 days of Premium", "$29.99", "Best value") { Repo.activatePremium("Yearly", 365) }

            Spacer(Modifier.height(18.dp))
            Text("Internet play time", style = MaterialTheme.typography.headlineSmall, color = Text)
            Spacer(Modifier.height(8.dp))
            SectionCard(border = GreenDim) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Server time left", style = MaterialTheme.typography.titleMedium, color = Text)
                        Text(
                            if (state.premium) "Unlimited with Premium" else formatClock(state.creditMs),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Green
                        )
                    }
                    Text("🕒", style = MaterialTheme.typography.headlineSmall)
                }
                Spacer(Modifier.height(10.dp))
                MCButton("▶  Watch a short ad · +2 hours", Modifier.fillMaxWidth()) { Repo.claimAdTime() }
                Spacer(Modifier.height(8.dp))
                MCGhostButton("Buy 10 hours without ads", Modifier.fillMaxWidth()) { Repo.addCredit(600) }
                Spacer(Modifier.height(6.dp))
                Text(
                    "Internet play is free for the first 2 hours. Home Wi-Fi play has no time limit.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
            }

            Spacer(Modifier.height(18.dp))
            Text("One-time passes", style = MaterialTheme.typography.headlineSmall, color = Text)
            Spacer(Modifier.height(8.dp))
            PlanRow("7-day pass", "A full week of Premium", "$1.49", null) { Repo.activatePremium("7-day pass", 7) }
            Spacer(Modifier.height(6.dp))
            PlanRow("30-day pass", "A full month of Premium", "$3.99", null) { Repo.activatePremium("30-day pass", 30) }

            Spacer(Modifier.height(18.dp))
            Text("Good to know", style = MaterialTheme.typography.headlineSmall, color = Text)
            Spacer(Modifier.height(8.dp))
            InfoBox(
                "Purchases in this build are activated on-device. Connect Google Play Billing in Play Console before publishing to production.",
                color = Gold
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PlanRow(title: String, subtitle: String, price: String, badge: String?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface)
            .border(1.dp, Line, RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = Text)
                if (badge != null) {
                    Spacer(Modifier.width(6.dp))
                    Pill(badge, Gold, Color(0xFF352B10))
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        MCButton(price, Modifier.width(96.dp)) { onClick() }
    }
}

@Composable
fun ProfileScreen(state: AppState) {
    var showSignIn by remember { mutableStateOf(false) }
    var showLanguage by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    val totalBackups = state.servers.sumOf { it.backups.size }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        AppHeader(onInbox = { Repo.message("No new messages") })
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Profile", style = MaterialTheme.typography.displaySmall, color = Text)
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface)
                    .border(1.dp, if (state.signedIn) GreenDim else Line, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BlockAvatar(54.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.accountName, style = MaterialTheme.typography.headlineSmall, color = Text)
                    Text(
                        if (state.signedIn) "Google account connected · online play enabled" else "Playing on home Wi-Fi · no account needed",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                    if (state.premium) {
                        Spacer(Modifier.height(4.dp))
                        Pill("★ PREMIUM", Gold, Color(0xFF352B10))
                    }
                }
                MCGhostButton(if (state.signedIn) "Sign out" else "Sign in", Modifier.width(96.dp)) {
                    if (state.signedIn) Repo.signOut() else showSignIn = true
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricCell("Servers", state.servers.size.toString(), Modifier.weight(1f))
                MetricCell("Play time", formatDuration(state.totalPlayMs), Modifier.weight(1f))
                MetricCell("Backups", totalBackups.toString(), Modifier.weight(1f))
            }

            Spacer(Modifier.height(18.dp))
            Text("Preferences", style = MaterialTheme.typography.headlineSmall, color = Text)
            Spacer(Modifier.height(8.dp))
            SectionCard {
                ProfileRow("🌍", "Language", state.language) { showLanguage = true }
                ProfileRow("🕒", "Server time", if (state.premium) "Unlimited" else formatClock(state.creditMs)) { Repo.message("Open the Shop tab to add time") }
                ProfileRow("☁", "Google Drive backups", if (state.premium) "10 per server" else "3 per server") { Repo.message("Backups are stored on your phone") }
                ProfileRow("↺", "Restore purchases", "Tap to refresh") { Repo.message("Purchases restored") }
            }

            Spacer(Modifier.height(14.dp))
            Text("About", style = MaterialTheme.typography.headlineSmall, color = Text)
            Spacer(Modifier.height(8.dp))
            SectionCard {
                ProfileRow("📄", "Minecraft EULA", "Required before first start") { Repo.message("You must accept the Minecraft EULA to host a server") }
                ProfileRow("🔒", "Privacy policy", "Your worlds stay on your phone") { Repo.message("Worlds and backups never leave your device unless you copy them to Drive") }
                ProfileRow("ℹ", "About McHost", "Version 1.0.0 (1)") { showAbout = true }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "McHost is an independent app. Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft. Minecraft is a trademark of Mojang AB.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showSignIn) {
        AlertDialog(
            onDismissRequest = { showSignIn = false },
            containerColor = Surface,
            title = { Text("Sign in with Google", style = MaterialTheme.typography.titleLarge, color = Text) },
            text = {
                Column {
                    Text(
                        "Online play uses a free Google account so friends can find your server. Home Wi-Fi play needs no account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your player name") },
                        placeholder = { Text("Steve") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    Repo.signIn(name)
                    name = ""
                    showSignIn = false
                }) { Text("Sign in", color = Green) }
            },
            dismissButton = { TextButton(onClick = { showSignIn = false }) { Text("Cancel", color = Muted) } }
        )
    }

    if (showLanguage) {
        AlertDialog(
            onDismissRequest = { showLanguage = false },
            containerColor = Surface,
            title = { Text("Language", style = MaterialTheme.typography.titleLarge, color = Text) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Catalog.languages.forEach { language ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                Repo.setLanguage(language)
                                showLanguage = false
                            }.padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(language, style = MaterialTheme.typography.bodyLarge, color = if (language == state.language) Green else Text, modifier = Modifier.weight(1f))
                            if (language == state.language) Text("✓", color = Green)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguage = false }) { Text("Done", color = Green) } }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = Surface,
            title = { Text("About McHost", style = MaterialTheme.typography.titleLarge, color = Text) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CubeLogo(42.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("McHost", style = MaterialTheme.typography.titleLarge, color = Text)
                            Text("Version 1.0.0 (1)", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Host a Minecraft Java & Bedrock server on your Android phone. Create a world, install plugins or a modpack, and invite friends with one address.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Text
                    )
                    Spacer(Modifier.height(10.dp))
                    KeyValueRow("Package", "com.cococopi.mchost")
                    KeyValueRow("Build", "Release")
                    KeyValueRow("Min Android", "8.0 (API 26)")
                }
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("Close", color = Green) } }
        )
    }
}

@Composable
private fun ProfileRow(icon: String, title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 16.sp, modifier = Modifier.width(30.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Text)
            Text(value, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Text("›", style = MaterialTheme.typography.titleLarge, color = Muted)
    }
}
