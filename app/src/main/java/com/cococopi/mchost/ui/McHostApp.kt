package com.cococopi.mchost.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cococopi.mchost.data.Repo
import com.cococopi.mchost.model.AppState
import com.cococopi.mchost.model.Server
import com.cococopi.mchost.model.ServerStatus
import com.cococopi.mchost.ui.theme.Bg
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

sealed interface Dest {
    data object Servers : Dest
    data object Map : Dest
    data object Console : Dest
    data object Shop : Dest
    data object Profile : Dest
    data object Create : Dest
    data class Detail(val id: String) : Dest
}

private data class NavItem(val label: String, val icon: String, val dest: Dest)

private val navItems = listOf(
    NavItem("Servers", "▦", Dest.Servers),
    NavItem("Map", "🗺", Dest.Map),
    NavItem("Console", ">_", Dest.Console),
    NavItem("Shop", "🛒", Dest.Shop),
    NavItem("Profile", "👤", Dest.Profile)
)

@Composable
fun McHostApp() {
    val state by Repo.state.collectAsState()
    var dest by remember { mutableStateOf<Dest>(Dest.Servers) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        Repo.messages.collect { snackbar.showSnackbar(it) }
    }

    BackHandler(enabled = dest !is Dest.Servers) {
        dest = Dest.Servers
    }

    Box(Modifier.fillMaxSize().background(Bg)) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                val showBar = dest is Dest.Servers || dest is Dest.Map || dest is Dest.Console ||
                    dest is Dest.Shop || dest is Dest.Profile
                if (showBar) {
                    BottomBar(dest) { dest = it }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (val d = dest) {
                    Dest.Servers -> ServersScreen(
                        state = state,
                        onCreate = { dest = Dest.Create },
                        onOpen = { dest = Dest.Detail(it) },
                        onOpenShop = { dest = Dest.Shop }
                    )
                    Dest.Map -> MapTabScreen(state, onOpenServers = { dest = Dest.Servers })
                    Dest.Console -> ConsoleTabScreen(state, onOpenServers = { dest = Dest.Servers })
                    Dest.Shop -> ShopScreen(state)
                    Dest.Profile -> ProfileScreen(state)
                    Dest.Create -> CreateServerScreen(
                        premium = state.premium,
                        onCancel = { dest = Dest.Servers },
                        onCreate = { server -> dest = Dest.Detail(server.id) }
                    )
                    is Dest.Detail -> {
                        val server = state.servers.firstOrNull { it.id == d.id }
                        if (server == null) {
                            LaunchedEffect(d.id) { dest = Dest.Servers }
                        } else {
                            ServerDetailScreen(
                                server = server,
                                state = state,
                                onBack = { dest = Dest.Servers }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(current: Dest, onSelect: (Dest) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF0A0C0A))
            .border(1.dp, Line, RoundedCornerShape(0.dp))
            .navigationBarsPadding()
            .padding(vertical = 6.dp)
    ) {
        navItems.forEach { item ->
            val selected = when (item.dest) {
                is Dest.Servers -> current is Dest.Servers
                is Dest.Map -> current is Dest.Map
                is Dest.Console -> current is Dest.Console
                is Dest.Shop -> current is Dest.Shop
                is Dest.Profile -> current is Dest.Profile
                else -> false
            }
            Column(
                Modifier.weight(1f).clickable { onSelect(item.dest) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(width = 40.dp, height = 28.dp).clip(RoundedCornerShape(7.dp))
                        .background(if (selected) GreenSoft else Color.Transparent)
                        .border(if (selected) 1.dp else 0.dp, if (selected) GreenDim else Color.Transparent, RoundedCornerShape(7.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.icon, fontSize = if (item.icon == ">_") 13.sp else 17.sp, color = if (selected) Green else Muted)
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    item.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) Green else Muted,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun AppHeader(onInbox: () -> Unit, onLogo: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.clickable(onClick = onLogo), verticalAlignment = Alignment.CenterVertically) {
            CubeLogo(30.dp)
            Spacer(Modifier.width(8.dp))
            Text("McHost", style = MaterialTheme.typography.headlineMedium, color = Text, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.weight(1f))
        Row(
            Modifier.clip(RoundedCornerShape(8.dp)).background(GreenSoft).padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🌐", fontSize = 10.sp)
            Spacer(Modifier.width(4.dp))
            Text("Auto EU1", style = MaterialTheme.typography.labelSmall, color = Green)
            Spacer(Modifier.width(5.dp))
            Text("43 ms", style = MaterialTheme.typography.labelSmall, color = Green.copy(alpha = 0.65f))
        }
        Spacer(Modifier.width(10.dp))
        Icon(
            Icons.Filled.Email,
            contentDescription = "Inbox",
            tint = Green,
            modifier = Modifier.size(22.dp).clickable(onClick = onInbox)
        )
    }
}

@Composable
fun TimeBanner(creditMs: Long, premium: Boolean, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(11.dp)).background(Color(0xFF0A0D0A))
            .border(1.dp, GreenDim.copy(alpha = 0.55f), RoundedCornerShape(11.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🕒", fontSize = 15.sp)
        Spacer(Modifier.width(8.dp))
        Text("Server time:", style = MaterialTheme.typography.labelMedium, color = Text)
        Spacer(Modifier.width(8.dp))
        Text(
            if (premium) "∞ PREMIUM" else formatClock(creditMs),
            style = MaterialTheme.typography.titleLarge,
            color = Green,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(Green).clickable(onClick = onAdd),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add time", tint = Color(0xFF07200A), modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun ServersScreen(state: AppState, onCreate: () -> Unit, onOpen: (String) -> Unit, onOpenShop: () -> Unit) {
    var inviteFor by remember { mutableStateOf<Server?>(null) }
    var showAddFriend by remember { mutableStateOf(false) }
    var friendCode by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp)) {
        AppHeader(onInbox = { Repo.message("No new messages. Your inbox is empty.") })
        TimeBanner(state.creditMs, state.premium, onAdd = onOpenShop)
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.Bottom) {
            Text("My servers", style = MaterialTheme.typography.displaySmall, color = Text)
            Spacer(Modifier.weight(1f))
            if (state.premium) Pill("PREMIUM", Gold, Color(0xFF352B10))
        }
        Spacer(Modifier.height(10.dp))

        if (state.servers.isEmpty()) {
            EmptyState(
                emoji = "🧱",
                title = "No servers yet",
                subtitle = "Create a world and invite your friends in a few minutes.",
                action = {
                    MCButton("Create a server", modifier = Modifier.width(210.dp), onClick = onCreate)
                }
            )
        } else {
            state.servers.forEach { server ->
                ServerCard(
                    server = server,
                    onOpen = { onOpen(server.id) },
                    onInvite = { inviteFor = server },
                    onOpenShop = onOpenShop
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(2.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Color(0xFF1A1E1A))
                    .clickable(onClick = onCreate).padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("＋  Create another server", style = MaterialTheme.typography.titleMedium, color = Text)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(Surface2)
                    .border(1.dp, Surface3, RoundedCornerShape(10.dp)).clickable { showAddFriend = true }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("👥  Add a friend's server", style = MaterialTheme.typography.titleMedium, color = Text)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Friends on the same Wi-Fi play for free. Internet play uses Server time or Premium.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }

    inviteFor?.let { server ->
        InviteDialog(server = server, onDismiss = { inviteFor = null })
    }

    if (showAddFriend) {
        AlertDialog(
            onDismissRequest = { showAddFriend = false },
            containerColor = Surface,
            title = { Text("Add a friend's server", style = MaterialTheme.typography.titleLarge, color = Text) },
            text = {
                Column {
                    Text("Enter the invite code your friend shared with you.", style = MaterialTheme.typography.bodyMedium, color = Muted)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = friendCode,
                        onValueChange = { friendCode = it.uppercase() },
                        singleLine = true,
                        label = { Text("Invite code") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    Repo.addFriendServer(friendCode)
                    friendCode = ""
                    showAddFriend = false
                }) { Text("Add server", color = Green) }
            },
            dismissButton = {
                TextButton(onClick = { showAddFriend = false }) { Text("Cancel", color = Muted) }
            }
        )
    }
}

@Composable
fun ServerCard(server: Server, onOpen: () -> Unit, onInvite: () -> Unit, onOpenShop: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    val online = server.status == ServerStatus.ONLINE
    val address = if (server.onlineMode) server.hostName else fakeLanAddress(server.seed)

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp)).background(Surface)
            .border(1.dp, if (online) GreenDim else Line, RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BlockAvatar(46.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).clickable(onClick = onOpen)) {
                Text(server.name, style = MaterialTheme.typography.titleLarge, color = Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(server.status)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "${server.software} ${server.version} · ${server.players.size}/${server.maxPlayers} online",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = "More",
                    tint = Muted,
                    modifier = Modifier.size(24.dp).clickable { menuOpen = true }
                )
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text("Open server") }, onClick = { menuOpen = false; onOpen() })
                    DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menuOpen = false; Repo.duplicateServer(server.id) })
                    if (online) {
                        DropdownMenuItem(text = { Text("Simulate crash") }, onClick = { menuOpen = false; Repo.crashServer(server.id) })
                    }
                    DropdownMenuItem(text = { Text("Delete", color = Red) }, onClick = { menuOpen = false; Repo.deleteServer(server.id) })
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(Color(0xFF0C0F0C))
                .border(1.dp, Surface3, RoundedCornerShape(9.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (server.onlineMode) "Server address" else "Home Wi-Fi address",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted
                )
                Text(
                    if (server.onlineMode) address else fakeLanAddress(server.seed),
                    style = MaterialTheme.typography.titleMedium,
                    color = Green,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Port: ${server.port}", style = MaterialTheme.typography.labelSmall, color = Muted)
            }
            Text(
                "⧉",
                fontSize = 18.sp,
                color = Muted,
                modifier = Modifier.padding(6.dp).clickable {
                    clipboard.setText(AnnotatedString(if (server.onlineMode) "$address:${server.port}" else "${fakeLanAddress(server.seed)}:${server.port}"))
                    Repo.message("Address copied")
                }
            )
            Text(
                "↗",
                fontSize = 18.sp,
                color = Muted,
                modifier = Modifier.padding(6.dp).clickable {
                    val text = if (server.onlineMode) "Join ${server.name}: $address:${server.port}" else "Join ${server.name} on Wi-Fi: ${fakeLanAddress(server.seed)}:${server.port}"
                    val intent = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
                    context.startActivity(Intent.createChooser(intent, "Share address"))
                }
            )
            Text(
                "Invite",
                style = MaterialTheme.typography.labelMedium,
                color = Green,
                modifier = Modifier.padding(start = 4.dp, end = 2.dp).clickable(onClick = onInvite)
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (server.status) {
                ServerStatus.ONLINE -> {
                    MCButton("⏹  Stop", modifier = Modifier.weight(1f), color = Red, textColor = Color.White) {
                        Repo.stopServer(server.id)
                    }
                    MCGhostButton("↻  Restart", modifier = Modifier.weight(1f)) { Repo.restartServer(server.id) }
                }
                ServerStatus.STARTING -> {
                    MCGhostButton("Starting…", modifier = Modifier.weight(1f), color = Gold) {}
                    MCGhostButton("Open console", modifier = Modifier.weight(1f)) { onOpen() }
                }
                ServerStatus.STOPPING -> {
                    MCGhostButton("Stopping…", modifier = Modifier.weight(1f), color = Gold) {}
                }
                else -> {
                    MCButton("▶  Start", modifier = Modifier.weight(1f)) { Repo.startServer(server.id) }
                    MCGhostButton("Settings", modifier = Modifier.weight(1f)) { onOpen() }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MetricCell("Ping", if (online) "${server.ping} ms" else "--", Modifier.weight(1f))
            MetricCell("Memory", if (online) "${server.memoryMb} MB" else "--", Modifier.weight(1f))
            MetricCell("Phone load", if (online) String.format(java.util.Locale.US, "%.1f%%", server.phoneLoad) else "--", Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MetricCell("Running for", if (online) formatDuration(server.uptimeMs) else "--", Modifier.weight(1f))
            MetricCell("Smoothness", if (online) String.format(java.util.Locale.US, "%.0f/20", server.tps) else "--", Modifier.weight(1f))
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(Surface2).clickable { showDetails = true }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text("More ▾", style = MaterialTheme.typography.titleMedium, color = Muted)
            }
        }

        if (server.stopReason != null && !online) {
            Spacer(Modifier.height(10.dp))
            InfoBox(server.stopReason, color = if (server.status == ServerStatus.CRASHED) Red else Gold)
        }

        if (!server.onlineMode) {
            Spacer(Modifier.height(8.dp))
            InfoBox("Internet play is off. Friends on the same Wi-Fi can join for free.", color = Green, bg = GreenSoft, icon = "📶")
        }
    }

    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            containerColor = Surface,
            title = { Text(server.name, style = MaterialTheme.typography.titleLarge, color = Text) },
            text = {
                Column {
                    KeyValueRow("Software", "${server.software} ${server.version}")
                    KeyValueRow("World", server.worldName)
                    KeyValueRow("Seed", server.seed.toString(), Green)
                    KeyValueRow("Players", "${server.players.size} / ${server.maxPlayers}")
                    KeyValueRow("Bedrock", if (server.bedrock) "Enabled" else "Off", if (server.bedrock) Green else Muted)
                    KeyValueRow("View distance", "${server.viewDistance} chunks")
                    KeyValueRow("Plugins", server.plugins.size.toString())
                    KeyValueRow("Backups", server.backups.size.toString())
                    KeyValueRow("Uptime", formatDuration(server.uptimeMs))
                }
            },
            confirmButton = {
                TextButton(onClick = { showDetails = false }) { Text("Close", color = Green) }
            }
        )
    }
}

@Composable
fun ConsoleTabScreen(state: AppState, onOpenServers: () -> Unit) {
    val selected = state.selected
    Column(Modifier.fillMaxSize()) {
        AppHeader(onInbox = { Repo.message("No new messages") })
        if (selected == null) {
            EmptyState("🖥", "No server selected", "Create a server to see its live console.", action = {
                MCButton("Go to servers", modifier = Modifier.width(180.dp), onClick = onOpenServers)
            })
        } else {
            ConsolePanel(selected, Modifier.fillMaxSize().padding(16.dp))
        }
    }
}
