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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cococopi.mchost.data.Catalog
import com.cococopi.mchost.data.Repo
import com.cococopi.mchost.model.Server
import com.cococopi.mchost.ui.theme.Gold
import com.cococopi.mchost.ui.theme.Green
import com.cococopi.mchost.ui.theme.GreenDim
import com.cococopi.mchost.ui.theme.GreenSoft
import com.cococopi.mchost.ui.theme.Line
import com.cococopi.mchost.ui.theme.Muted
import com.cococopi.mchost.ui.theme.Surface
import com.cococopi.mchost.ui.theme.Surface2
import com.cococopi.mchost.ui.theme.Surface3
import com.cococopi.mchost.ui.theme.Text

@Composable
fun CreateServerScreen(premium: Boolean, onCancel: () -> Unit, onCreate: (Server) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var world by remember { mutableStateOf("world") }
    var seed by remember { mutableStateOf("") }
    var software by remember { mutableStateOf("Paper") }
    var version by remember { mutableStateOf(Catalog.versions.first()) }
    var maxPlayers by remember { mutableIntStateOf(10) }
    var bedrock by remember { mutableStateOf(false) }
    var eula by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        HeaderBar(
            title = if (step == 0) "Create a server" else "New server",
            subtitle = "Step ${step + 1} of 3",
            onBack = { if (step == 0) onCancel() else step-- }
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            ProgressSteps(step, 3)
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            when (step) {
                0 -> {
                    Text("Name your world", style = MaterialTheme.typography.headlineSmall, color = Text)
                    Spacer(Modifier.height(4.dp))
                    Text("You can change this later in the server settings.", style = MaterialTheme.typography.bodySmall, color = Muted)
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Server name") },
                        placeholder = { Text("My First Server") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = world,
                        onValueChange = { world = it },
                        label = { Text("World name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = seed,
                        onValueChange = { seed = it.filter { c -> c.isDigit() || c == '-' } },
                        label = { Text("Seed (optional)") },
                        placeholder = { Text("Leave empty for a random world") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    InfoBox("Tip: a memorable name makes the invite code easier to share.", color = Green, bg = GreenSoft, icon = "✦")
                }
                1 -> {
                    Text("Choose server software", style = MaterialTheme.typography.headlineSmall, color = Text)
                    Spacer(Modifier.height(4.dp))
                    Text("Paper is the best pick for most players and plugins.", style = MaterialTheme.typography.bodySmall, color = Muted)
                    Spacer(Modifier.height(12.dp))
                    Catalog.software.forEach { item ->
                        val selected = software == item.name
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) GreenSoft else Surface2)
                                .border(1.dp, if (selected) GreenDim else Surface3, RoundedCornerShape(10.dp))
                                .clickable { software = item.name }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.icon, fontSize = 20.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium, color = if (selected) Green else Text)
                                Text(item.tagline, style = MaterialTheme.typography.bodySmall, color = Muted)
                            }
                            if (selected) Text("✓", color = Green, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Minecraft version", style = MaterialTheme.typography.headlineSmall, color = Text)
                    Spacer(Modifier.height(8.dp))
                    Catalog.versions.chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { v ->
                                SelectableChip(v, version == v, Modifier.weight(1f)) { version = v }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    InfoBox("Plugins work on Paper and Purpur. Modpacks use Fabric, Forge, NeoForge or Quilt.", color = Green, bg = GreenSoft, icon = "🧩")
                }
                else -> {
                    Text("Players and options", style = MaterialTheme.typography.headlineSmall, color = Text)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("How many people can play", style = MaterialTheme.typography.titleMedium, color = Text)
                            Text("More players need more power from the phone", style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        Stepper(maxPlayers, 1, if (premium) 20 else 10) { maxPlayers = it }
                    }
                    if (!premium) {
                        Spacer(Modifier.height(6.dp))
                        InfoBox("With Premium: up to 20 players (depends on phone performance).", color = Gold)
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Surface).padding(12.dp)) {
                        ToggleRow(
                            title = "Bedrock support",
                            subtitle = "Phone and tablet players join through Geyser",
                            checked = bedrock,
                            onCheckedChange = { bedrock = it }
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    SectionCard {
                        Text("Summary", style = MaterialTheme.typography.titleLarge, color = Text)
                        Spacer(Modifier.height(8.dp))
                        KeyValueRow("Name", name.ifBlank { "My Server" })
                        KeyValueRow("Software", "$software $version")
                        KeyValueRow("World", world.ifBlank { "world" })
                        KeyValueRow("Players", maxPlayers.toString())
                        KeyValueRow("Bedrock", if (bedrock) "Yes" else "No", if (bedrock) Green else Muted)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier.fillMaxWidth().clickable { eula = !eula }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = eula,
                            onCheckedChange = { eula = it },
                            colors = CheckboxDefaults.colors(checkedColor = Green, uncheckedColor = Muted)
                        )
                        Text(
                            "I accept the Minecraft EULA and understand that Minecraft is not included.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (step > 0) {
                MCGhostButton("Back", modifier = Modifier.weight(1f)) { step-- }
            }
            val nextLabel = if (step < 2) "Continue" else "Create server"
            MCButton(
                nextLabel,
                modifier = Modifier.weight(if (step > 0) 1.6f else 1f),
                color = if (step == 2 && !eula) Surface3 else Green,
                textColor = if (step == 2 && !eula) Muted else androidx.compose.ui.graphics.Color(0xFF07200A)
            ) {
                when {
                    step == 0 && name.isBlank() -> Repo.message("Give your server a name first")
                    step < 2 -> step++
                    !eula -> Repo.message("Accept the Minecraft EULA to continue")
                    else -> {
                        val server = Repo.createServer(
                            name = name,
                            software = software,
                            version = version,
                            worldName = world,
                            seed = seed.toLongOrNull() ?: System.currentTimeMillis(),
                            maxPlayers = maxPlayers,
                            bedrock = bedrock
                        )
                        onCreate(server)
                    }
                }
            }
        }
    }
}
