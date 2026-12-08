package com.cococopi.mchost.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cococopi.mchost.data.Catalog
import com.cococopi.mchost.data.Repo
import com.cococopi.mchost.model.AppState
import com.cococopi.mchost.model.Backup
import com.cococopi.mchost.model.Modpack
import com.cococopi.mchost.model.Plugin
import com.cococopi.mchost.model.Server
import com.cococopi.mchost.model.ServerStatus
import com.cococopi.mchost.ui.theme.Gold
import com.cococopi.mchost.ui.theme.Green
import com.cococopi.mchost.ui.theme.GreenDim
import com.cococopi.mchost.ui.theme.GreenSoft
import com.cococopi.mchost.ui.theme.Line
import com.cococopi.mchost.ui.theme.Muted
import com.cococopi.mchost.ui.theme.Red
import com.cococopi.mchost.ui.theme.Surface
import com.cococopi.mchost.ui.theme.Surface2
import com.cococopi.mchost.ui.theme.Surface3
import com.cococopi.mchost.ui.theme.Text

private val tabs = listOf("Console", "Players", "Plugins", "Modpacks", "Backups", "Settings", "Map")

@Composable
fun ServerDetailScreen(server: Server, state: AppState, onBack: () -> Unit) {
    var tab by remember(server.id) { mutableIntStateOf(0) }
    var showInvite by remember { mutableStateOf(false) }
    val online = server.status == ServerStatus.ONLINE

    Column(Modifier.fillMaxSize()) {
        HeaderBar(title = server.name, subtitle = "${server.software} ${server.version} · ${server.worldName}", onBack = onBack)

        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(server.status)
            Spacer(Modifier.width(8.dp))
            Text(
                "${server.players.size} / ${server.maxPlayers} players · ${formatDuration(server.uptimeMs)}",
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
            Spacer(Modifier.weight(1f))
            if (server.onlineMode) Text("🌐 Online", style = MaterialTheme.typography.labelSmall, color = Green)
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                online -> {
                    MCButton("⏹ Stop", Modifier.weight(1f), color = Red, textColor = Color.White) { Repo.stopServer(server.id) }
                    MCGhostButton("↻ Restart", Modifier.weight(1f)) { Repo.restartServer(server.id) }
                    MCGhostButton("Invite", Modifier.weight(1f)) { showInvite = true }
                }
                server.isBusy -> MCGhostButton("Working…", Modifier.weight(1f), color = Gold) {}
                else -> {
                    MCButton("▶ Start", Modifier.weight(1f)) { Repo.startServer(server.id) }
                    MCGhostButton("Invite", Modifier.weight(1f)) { showInvite = true }
                }
            }
        }

        if (server.stopReason != null && !online) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.padding(horizontal = 16.dp)) {
                InfoBox(server.stopReason, color = if (server.status == ServerStatus.CRASHED) Red else Gold)
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { index, label ->
                SelectableChip(label, tab == index) { tab = index }
            }
        }
        Spacer(Modifier.height(12.dp))

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                0 -> ConsolePanel(server, Modifier.fillMaxSize().padding(horizontal = 16.dp))
                1 -> PlayersTab(server)
                2 -> PluginsTab(server)
                3 -> ModpacksTab(server)
                4 -> BackupsTab(server)
                5 -> SettingsTab(server)
                else -> MapTabContent(server)
            }
        }
    }

    if (showInvite) InviteDialog(server, onDismiss = { showInvite = false })
}

@Composable
fun ConsolePanel(server: Server, modifier: Modifier = Modifier) {
    val appState by Repo.state.collectAsState()
    val logs = appState.logs[server.id].orEmpty()
    var command by remember(server.id) { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) listState.animateScrollToItem(logs.lastIndex)
    }
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(PanelBg).border(1.dp, Surface3, RoundedCornerShape(14.dp))) {
        Row(
            Modifier.fillMaxWidth().background(Surface).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(if (server.isOnline) Green else Muted))
            Spacer(Modifier.width(7.dp))
            Text("CONSOLE · LIVE", style = MaterialTheme.typography.labelMedium, color = if (server.isOnline) Green else Muted)
            Spacer(Modifier.weight(1f))
            Text(
                if (server.isOnline) "●" else "○",
                color = if (server.isOnline) Green else Muted,
                modifier = Modifier.clickable { Repo.sendCommand(server.id, "/list") }
            )
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), state = listState) {
            items(logs) { line ->
                ConsoleLineText(line.time, line.text, line.kind)
            }
            if (logs.isEmpty()) {
                item {
                    Text(
                        "The console will appear here when the server starts.",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("/list", "/tps", "/say Hello", "/time set day", "/save-all").forEach { quick ->
                Text(
                    quick,
                    style = MaterialTheme.typography.labelSmall,
                    color = Green,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(GreenSoft)
                        .clickable { Repo.sendCommand(server.id, quick) }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                placeholder = { Text("Type command, e.g. /op PlayerName", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send)
            )
            Box(
                Modifier.size(46.dp).clip(RoundedCornerShape(9.dp)).background(Green)
                    .clickable {
                        if (command.isNotBlank()) {
                            Repo.sendCommand(server.id, command)
                            command = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) { Text("➤", color = Color(0xFF07200A), fontSize = 18.sp) }
        }
    }
}

@Composable
private fun PlayersTab(server: Server) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        if (server.players.isEmpty()) {
            EmptyState("👥", "Nobody is playing yet", "Start the server and share the invite to fill this world.")
        } else {
            server.players.forEach { player ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(10.dp))
                        .background(Surface).padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).clip(RoundedCornerShape(7.dp)).background(GreenSoft),
                        contentAlignment = Alignment.Center
                    ) { Text(player.name.take(1).uppercase(), color = Green, style = MaterialTheme.typography.titleMedium) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(player.name, style = MaterialTheme.typography.titleMedium, color = Text)
                        Text("Playing now", style = MaterialTheme.typography.bodySmall, color = Green)
                    }
                    Text(
                        "Kick",
                        style = MaterialTheme.typography.labelSmall,
                        color = Red,
                        modifier = Modifier.clickable { Repo.sendCommand(server.id, "/kick ${player.name}") }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Text("Whitelist", style = MaterialTheme.typography.titleMedium, color = Text)
            Spacer(Modifier.height(4.dp))
            Text(
                if (server.whitelistEnabled) "Only whitelisted players can join." else "Whitelist is off. Anyone with the address can join.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
            Spacer(Modifier.height(8.dp))
            MCGhostButton(
                if (server.whitelistEnabled) "Turn whitelist off" else "Turn whitelist on",
                modifier = Modifier.fillMaxWidth()
            ) { Repo.sendCommand(server.id, if (server.whitelistEnabled) "/whitelist off" else "/whitelist on") }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PluginsTab(server: Server) {
    var query by remember { mutableStateOf("") }
    var testedOnly by remember { mutableStateOf(false) }
    val installedIds = server.plugins.map { it.id }.toSet()
    val results = Catalog.plugins.filter { p ->
        (!testedOnly || p.tested) && (query.isBlank() || p.name.contains(query, true) || p.description.contains(query, true))
    }.sortedByDescending { p -> p.downloads }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search plugins") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SelectableChip("All plugins", !testedOnly) { testedOnly = false }
            SelectableChip("✓ Tested on McHost", testedOnly) { testedOnly = true }
        }
        Spacer(Modifier.height(10.dp))
        if (server.plugins.isNotEmpty()) {
            Text("Installed (${server.plugins.size})", style = MaterialTheme.typography.titleMedium, color = Green)
            Spacer(Modifier.height(6.dp))
            server.plugins.forEach { plugin ->
                PluginRow(plugin, installed = true) { Repo.uninstallPlugin(server.id, plugin) }
            }
            Spacer(Modifier.height(14.dp))
        }
        Text("Browse", style = MaterialTheme.typography.titleMedium, color = Green)
        Spacer(Modifier.height(6.dp))
        results.forEach { plugin ->
            if (plugin.id !in installedIds) {
                PluginRow(plugin, installed = false) { Repo.installPlugin(server.id, plugin) }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun PluginRow(plugin: Plugin, installed: Boolean, onAction: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(10.dp)).background(Surface)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(Surface2),
            contentAlignment = Alignment.Center
        ) { Text(plugin.icon, fontSize = 18.sp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(plugin.name, style = MaterialTheme.typography.titleMedium, color = Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (plugin.tested) {
                    Spacer(Modifier.width(5.dp))
                    Pill("✓", Green, GreenSoft)
                }
            }
            Text(
                "${plugin.source} · ${compactNumber(plugin.downloads)} downloads",
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
        }
        Text(
            if (installed) "Remove" else "Install",
            style = MaterialTheme.typography.labelMedium,
            color = if (installed) Red else Green,
            modifier = Modifier.clickable(onClick = onAction).padding(6.dp)
        )
    }
}

@Composable
private fun ModpacksTab(server: Server) {
    var source by remember { mutableStateOf("All") }
    val packs = Catalog.modpacks.filter { source == "All" || it.source == source }.sortedByDescending { it.downloads }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        if (server.modpack != null) {
            SectionCard(border = GreenDim) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(server.modpack.icon, fontSize = 24.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(server.modpack.name, style = MaterialTheme.typography.titleLarge, color = Text)
                        Text("${server.modpack.loader} · ${server.modpack.version} · ${server.modpack.sizeMb} MB", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                    Text("Remove", style = MaterialTheme.typography.labelSmall, color = Red, modifier = Modifier.clickable { Repo.clearModpack(server.id) })
                }
                Spacer(Modifier.height(8.dp))
                InfoBox("Restart the server after changing the modpack.", color = Green, bg = GreenSoft, icon = "ℹ")
            }
            Spacer(Modifier.height(14.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("All", "Modrinth", "CurseForge").forEach {
                SelectableChip(it, source == it) { source = it }
            }
        }
        Spacer(Modifier.height(10.dp))
        packs.forEach { pack ->
            ModpackRow(pack, installed = server.modpack?.id == pack.id) { Repo.applyModpack(server.id, pack) }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun ModpackRow(pack: Modpack, installed: Boolean, onApply: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(10.dp)).background(Surface)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(Surface2),
            contentAlignment = Alignment.Center
        ) { Text(pack.icon, fontSize = 19.sp) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(pack.name, style = MaterialTheme.typography.titleMedium, color = Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (pack.tested) {
                    Spacer(Modifier.width(5.dp))
                    Pill("✓", Green, GreenSoft)
                }
            }
            Text(
                "${pack.loader} · ${pack.version} · ${pack.sizeMb} MB",
                style = MaterialTheme.typography.labelSmall,
                color = Muted
            )
        }
        Text(
            if (installed) "Active" else "Apply",
            style = MaterialTheme.typography.labelMedium,
            color = if (installed) Green else Green,
            modifier = Modifier.clickable(enabled = !installed, onClick = onApply).padding(6.dp)
        )
    }
}

@Composable
private fun BackupsTab(server: Server) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        SectionCard {
            Text("Automatic backups", style = MaterialTheme.typography.titleMedium, color = Text)
            Spacer(Modifier.height(4.dp))
            Text(
                "A copy of this world is kept on your phone and can be restored at any time.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MCButton("Create backup", Modifier.weight(1f)) { Repo.createBackup(server.id) }
                if (Repo.state.value.premium) {
                    MCGhostButton("+ Drive", Modifier.weight(1f)) { Repo.createBackup(server.id, toDrive = true) }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        if (server.backups.isEmpty()) {
            EmptyState("💾", "No backups yet", "Create one before installing a big plugin or modpack.")
        } else {
            server.backups.forEach { backup ->
                BackupRow(server, backup)
                Spacer(Modifier.height(6.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun BackupRow(server: Server, backup: Backup) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Surface).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(if (backup.drive) "☁" else "💾", fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(backup.name, style = MaterialTheme.typography.titleMedium, color = Text)
            Text("${formatDate(backup.createdAt)} · ${backup.sizeMb} MB", style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Text(
            "Restore",
            style = MaterialTheme.typography.labelSmall,
            color = Green,
            modifier = Modifier.clickable { Repo.restoreBackup(server.id, backup) }.padding(5.dp)
        )
        Text(
            "✕",
            style = MaterialTheme.typography.labelSmall,
            color = Red,
            modifier = Modifier.clickable { Repo.deleteBackup(server.id, backup) }.padding(5.dp)
        )
    }
}

@Composable
private fun SettingsTab(server: Server) {
    var name by remember(server.id) { mutableStateOf(server.name) }
    var maxPlayers by remember(server.id) { mutableIntStateOf(server.maxPlayers) }
    var viewDistance by remember(server.id) { mutableIntStateOf(server.viewDistance) }
    var bedrock by remember(server.id) { mutableStateOf(server.bedrock) }
    var batterySaver by remember(server.id) { mutableStateOf(server.batterySaver) }
    var whitelist by remember(server.id) { mutableStateOf(server.whitelistEnabled) }
    var motd by remember(server.id) { mutableStateOf(server.motd) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Server name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = motd,
            onValueChange = { motd = it },
            label = { Text("Message of the day") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        SectionCard {
            ToggleRow("Bedrock players", "Phone, tablet and Windows players join with Geyser", bedrock) { bedrock = it }
            ToggleRow("Stop when empty", "Save battery after 15 minutes with nobody playing", batterySaver) { batterySaver = it }
            ToggleRow("Whitelist", if (whitelist) "Only whitelisted players can join" else "Whitelist is off", whitelist) { whitelist = it }
        }
        Spacer(Modifier.height(12.dp))
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Player limit", style = MaterialTheme.typography.titleMedium, color = Text)
                    Text("More players need more power", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                Stepper(maxPlayers, 1, 20) { maxPlayers = it }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("View distance", style = MaterialTheme.typography.titleMedium, color = Text)
                    Text("Higher looks better but uses more RAM", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                Stepper(viewDistance, 4, 16) { viewDistance = it }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Invite code", style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.weight(1f))
            Text(server.inviteCode, style = MaterialTheme.typography.titleMedium, color = Green)
        }
        Spacer(Modifier.height(14.dp))
        MCButton("Save settings", Modifier.fillMaxWidth()) {
            Repo.saveSettings(server.id, name, maxPlayers, viewDistance, bedrock, batterySaver, whitelist, motd)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun MapTabContent(server: Server) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        MinecraftMap(server, Modifier.fillMaxWidth().height(360.dp))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("🟩 Plains", style = MaterialTheme.typography.labelSmall, color = Muted)
            Text("🟦 Water", style = MaterialTheme.typography.labelSmall, color = Muted)
            Text("🟨 Players", style = MaterialTheme.typography.labelSmall, color = Muted)
        }
        Spacer(Modifier.height(10.dp))
        if (server.players.isEmpty()) {
            InfoBox("Start the server to see players move on the live map.", color = Green, bg = GreenSoft, icon = "🗺")
        } else {
            server.players.forEach { p ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(Gold))
                    Spacer(Modifier.width(8.dp))
                    Text(p.name, style = MaterialTheme.typography.bodyMedium, color = Text, modifier = Modifier.weight(1f))
                    Text("Overworld", style = MaterialTheme.typography.labelSmall, color = Muted)
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

