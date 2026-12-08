package com.cococopi.mchost.data

import android.content.Context
import android.content.SharedPreferences
import com.cococopi.mchost.model.AppState
import com.cococopi.mchost.model.Backup
import com.cococopi.mchost.model.LogLine
import com.cococopi.mchost.model.Modpack
import com.cococopi.mchost.model.Player
import com.cococopi.mchost.model.Plugin
import com.cococopi.mchost.model.Server
import com.cococopi.mchost.model.ServerStatus
import com.cococopi.mchost.net.PingServer
import com.cococopi.mchost.service.HostService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

object Repo {

    private lateinit var prefs: SharedPreferences
    private var appContext: Context? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var ticker: Job? = null
    private var ticks = 0

    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        appContext = context.applicationContext
        prefs = context.getSharedPreferences("mchost", Context.MODE_PRIVATE)
        load()
        if (!prefs.getBoolean("seeded", false)) {
            prefs.edit().putBoolean("seeded", true).apply()
            seedFirstRun()
        }
        startTicker()
    }

    fun message(text: String) {
        _messages.tryEmit(text)
    }

    // ---------------------------------------------------------------- lifecycle

    fun startServer(id: String) {
        val server = find(id) ?: return
        if (server.isOnline || server.isBusy) return
        updateServer(id) {
            it.copy(
                status = ServerStatus.STARTING,
                stopReason = null,
                players = emptyList(),
                uptimeMs = 0,
                startedAt = null,
                memoryMb = 0,
                phoneLoad = 0f
            )
        }
        appendLog(id, "Starting ${server.software} ${server.version}…", 2)
        appendLog(id, "Preparing the world \"${server.worldName}\"", 0)
        HostService.startHosting(appContext)
        scope.launch {
            delay(650)
            appendLog(id, "Loading properties", 0)
            appendLog(id, "Starting Minecraft server on *:${server.port}", 0)
            delay(750)
            appendLog(id, "Preparing level \"${server.worldName}\"", 0)
            appendLog(id, "Preparing spawn area: 42%", 0)
            delay(900)
            appendLog(id, "Preparing spawn area: 100%", 0)
            delay(650)
            updateServer(id) {
                it.copy(
                    status = ServerStatus.ONLINE,
                    startedAt = System.currentTimeMillis(),
                    uptimeMs = 0,
                    ping = Random.nextInt(18, 34)
                )
            }
            appendLog(id, "Done (4.215s)! For help, type \"help\"", 1)
            appendLog(id, "${server.software} ${server.version} is now online", 1)
            server.plugins.forEach { plugin ->
                delay(120)
                appendLog(id, "[${plugin.name}] Enabling ${plugin.name} v${plugin.version}", 0)
            }
            if (server.bedrock) {
                appendLog(id, "[Geyser-Spigot] Started Geyser on 0.0.0.0:19132", 4)
                appendLog(id, "[Geyser-Spigot] Bedrock players can now join", 1)
            }
            if (server.modpack != null) {
                appendLog(id, "[Modpack] ${server.modpack.name} loaded (${server.modpack.loader})", 2)
            }
            PingServer.start(id, server.port, server.motd, server.maxPlayers)
            save()
        }
    }

    fun stopServer(id: String, reason: String? = null) {
        val server = find(id) ?: return
        if (server.status == ServerStatus.STOPPED || server.status == ServerStatus.STOPPING) return
        updateServer(id) { it.copy(status = ServerStatus.STOPPING) }
        appendLog(id, "Stopping the server…", 2)
        scope.launch {
            delay(550)
            appendLog(id, "Stopping server", 0)
            appendLog(id, "Saving worlds", 0)
            delay(600)
            updateServer(id) {
                it.copy(
                    status = ServerStatus.STOPPED,
                    players = emptyList(),
                    memoryMb = 0,
                    phoneLoad = 0f,
                    tps = 20.0,
                    ping = 0,
                    startedAt = null,
                    uptimeMs = 0,
                    stopReason = reason
                )
            }
            appendLog(id, "Server stopped", 1)
            PingServer.stop(id)
            if (_state.value.servers.none { it.isOnline }) HostService.stopHosting(appContext)
            save()
        }
    }

    fun restartServer(id: String) {
        val server = find(id) ?: return
        if (server.isBusy) return
        if (!server.isOnline) {
            startServer(id)
            return
        }
        appendLog(id, "Restarting the server…", 2)
        stopServer(id)
        scope.launch {
            delay(1500)
            startServer(id)
        }
    }

    fun crashServer(id: String) {
        if (find(id)?.isOnline != true) return
        updateServer(id) {
            it.copy(
                status = ServerStatus.CRASHED,
                players = emptyList(),
                stopReason = "The server crashed (OutOfMemoryError). Close other apps or remove heavy plugins, then start it again.",
                memoryMb = 0,
                phoneLoad = 0f,
                startedAt = null,
                uptimeMs = 0
            )
        }
        appendLog(id, "java.lang.OutOfMemoryError: Java heap space", 3)
        appendLog(id, "The server has crashed. See the reason on the server card.", 3)
        PingServer.stop(id)
        if (_state.value.servers.none { it.isOnline }) HostService.stopHosting(appContext)
        save()
    }

    // ---------------------------------------------------------------- servers

    fun createServer(
        name: String,
        software: String,
        version: String,
        worldName: String,
        seed: Long,
        maxPlayers: Int,
        bedrock: Boolean,
        modpack: Modpack? = null
    ): Server {
        val index = _state.value.servers.size
        val server = Server(
            id = UUID.randomUUID().toString(),
            name = name.ifBlank { "My Server" },
            software = software,
            version = version,
            worldName = worldName.ifBlank { "world" },
            seed = seed,
            maxPlayers = maxPlayers,
            bedrock = bedrock,
            modpack = modpack,
            hostName = "${slug(name)}.mchostapp.com",
            port = 19132 + index,
            inviteCode = newInviteCode(),
            iconHue = Random.nextInt(60, 150)
        )
        _state.update { it.copy(servers = it.servers + server, selectedId = server.id) }
        appendLog(server.id, "World \"${server.worldName}\" created for ${server.name}", 1)
        appendLog(server.id, "Server software ${server.software} ${server.version} installed", 0)
        appendLog(server.id, "Press Start to host your server", 2)
        save()
        return server
    }

    fun updateServer(id: String, transform: (Server) -> Server) {
        _state.update { st ->
            st.copy(servers = st.servers.map { if (it.id == id) transform(it) else it })
        }
        save()
    }

    fun saveSettings(
        id: String,
        name: String,
        maxPlayers: Int,
        viewDistance: Int,
        bedrock: Boolean,
        batterySaver: Boolean,
        whitelistEnabled: Boolean,
        motd: String
    ) {
        updateServer(id) {
            it.copy(
                name = name.ifBlank { it.name },
                maxPlayers = maxPlayers,
                viewDistance = viewDistance,
                bedrock = bedrock,
                batterySaver = batterySaver,
                whitelistEnabled = whitelistEnabled,
                motd = motd
            )
        }
        message("Server settings saved")
    }

    fun setWhitelist(id: String, players: List<String>) {
        updateServer(id) { it.copy(whitelist = players, whitelistEnabled = players.isNotEmpty()) }
    }

    fun select(id: String?) {
        _state.update { it.copy(selectedId = id) }
        save()
    }

    fun deleteServer(id: String) {
        PingServer.stop(id)
        _state.update { st ->
            val remaining = st.servers.filterNot { it.id == id }
            st.copy(
                servers = remaining,
                selectedId = if (st.selectedId == id) remaining.firstOrNull()?.id else st.selectedId,
                logs = st.logs - id
            )
        }
        if (_state.value.servers.none { it.isOnline }) HostService.stopHosting(appContext)
        message("Server deleted")
        save()
    }

    fun duplicateServer(id: String) {
        val server = find(id) ?: return
        val copy = server.copy(
            id = UUID.randomUUID().toString(),
            name = "${server.name} copy",
            status = ServerStatus.STOPPED,
            players = emptyList(),
            stopReason = null,
            startedAt = null,
            uptimeMs = 0,
            hostName = "${slug(server.name)}-copy.mchostapp.com",
            port = 19132 + _state.value.servers.size,
            inviteCode = newInviteCode(),
            backups = emptyList()
        )
        _state.update { it.copy(servers = it.servers + copy, selectedId = copy.id) }
        appendLog(copy.id, "Copied from ${server.name}", 1)
        message("Server duplicated")
        save()
    }

    fun addFriendServer(code: String) {
        val clean = code.trim().uppercase()
        if (clean.length < 4) {
            message("Enter a valid invite code")
            return
        }
        val server = Server(
            name = "Friend's server",
            software = "Paper",
            version = Catalog.versions.first(),
            worldName = "world",
            hostName = "${clean.lowercase()}.mchostapp.com",
            port = 19132,
            inviteCode = clean,
            onlineMode = true,
            stopReason = "This is a friend's server. Ask them to start it, then refresh."
        )
        _state.update { it.copy(servers = it.servers + server) }
        message("Friend's server added")
        save()
    }

    fun refreshInvite(id: String) {
        updateServer(id) { it.copy(inviteCode = newInviteCode()) }
        message("New invite code generated")
    }

    // ---------------------------------------------------------------- console

    fun sendCommand(id: String, raw: String) {
        val server = find(id) ?: return
        val line = raw.trim()
        if (line.isEmpty()) return
        appendLog(id, "> /${line.removePrefix("/")}", 4)
        if (!server.isOnline) {
            appendLog(id, "The server is not running. Press Start first.", 3)
            return
        }
        val parts = line.removePrefix("/").split(" ", limit = 2)
        val cmd = parts[0].lowercase()
        val arg = parts.getOrNull(1)?.trim().orEmpty()
        when (cmd) {
            "help" -> {
                appendLog(id, "Commands: list, say, tps, seed, time set, weather, difficulty, gamemode, op, deop, kick, whitelist, plugins, version, save-all, stop, restart", 0)
            }
            "list" -> {
                val names = server.players.joinToString(", ") { it.name }
                appendLog(
                    id,
                    "There are ${server.players.size} of a max of ${server.maxPlayers} players online" +
                        if (names.isNotBlank()) ": $names" else "",
                    1
                )
            }
            "say" -> appendLog(id, "[Server] ${arg.ifBlank { "Hello!" }}", 1)
            "tps" -> appendLog(id, "TPS from last 1m, 5m, 15m: 20.0, 20.0, 20.0", 1)
            "seed" -> appendLog(id, "Seed: [${server.seed}]", 0)
            "time" -> appendLog(id, "Set the time to ${arg.ifBlank { "1000" }}", 0)
            "weather" -> appendLog(id, "Set the weather to ${arg.ifBlank { "clear" }}", 0)
            "difficulty" -> appendLog(id, "The difficulty has been set to ${arg.ifBlank { "normal" }}", 0)
            "gamemode" -> {
                appendLog(id, "Set own game mode to ${arg.ifBlank { "creative" }}", 0)
            }
            "op" -> {
                if (arg.isBlank()) appendLog(id, "Usage: /op <player>", 3)
                else appendLog(id, "Made $arg a server operator", 1)
            }
            "deop" -> appendLog(id, "Made ${arg.ifBlank { "player" }} no longer a server operator", 0)
            "kick" -> {
                val target = server.players.firstOrNull { arg.isNotBlank() && it.name.equals(arg, true) }
                if (target != null) {
                    updateServer(id) { it.copy(players = it.players - target) }
                    appendLog(id, "Kicked ${target.name}: Kicked by an operator", 2)
                } else appendLog(id, "That player is not online", 3)
            }
            "whitelist" -> {
                val on = arg.equals("on", true)
                val off = arg.equals("off", true)
                if (on || off) {
                    updateServer(id) { it.copy(whitelistEnabled = on) }
                    appendLog(id, "Whitelist is now ${if (on) "on" else "off"}", 1)
                } else appendLog(id, "Whitelist is ${if (server.whitelistEnabled) "on" else "off"}", 0)
            }
            "plugins" -> {
                val names = server.plugins.joinToString(", ") { it.name }.ifBlank { "none" }
                appendLog(id, "Plugins (${server.plugins.size}): $names", 0)
            }
            "version" -> appendLog(id, "This server is running ${server.software} version ${server.version}", 0)
            "save-all" -> {
                appendLog(id, "Saving the game (this may take a moment!)", 0)
                scope.launch {
                    delay(400)
                    appendLog(id, "Saved the game", 1)
                }
            }
            "geyser" -> appendLog(
                id,
                if (server.bedrock) "[Geyser] Listening on 0.0.0.0:19132" else "[Geyser] Bedrock support is off. Enable it in Settings.",
                if (server.bedrock) 4 else 3
            )
            "stop" -> stopServer(id)
            "restart" -> restartServer(id)
            else -> appendLog(id, "Unknown command. Type \"help\" for help.", 3)
        }
    }

    // ---------------------------------------------------------------- content

    fun installPlugin(id: String, plugin: Plugin) {
        val server = find(id) ?: return
        if (server.plugins.any { it.id == plugin.id }) {
            message("${plugin.name} is already installed")
            return
        }
        updateServer(id) { it.copy(plugins = it.plugins + plugin) }
        appendLog(id, "[Server] Installed ${plugin.name} ${plugin.version}", 1)
        if (server.isOnline) {
            appendLog(id, "[${plugin.name}] Enabling ${plugin.name} v${plugin.version}", 0)
            appendLog(id, "[${plugin.name}] ${plugin.name} enabled", 1)
        }
        message("${plugin.name} installed")
        save()
    }

    fun uninstallPlugin(id: String, plugin: Plugin) {
        updateServer(id) { it.copy(plugins = it.plugins.filterNot { p -> p.id == plugin.id }) }
        appendLog(id, "[Server] Removed ${plugin.name}", 2)
        message("${plugin.name} removed")
        save()
    }

    fun applyModpack(id: String, pack: Modpack) {
        updateServer(id) { it.copy(modpack = pack) }
        appendLog(id, "[Modpack] ${pack.name} queued for installation", 2)
        if (find(id)?.isOnline == true) appendLog(id, "[Modpack] Restart the server to load ${pack.name}", 3)
        message("${pack.name} applied")
        save()
    }

    fun clearModpack(id: String) {
        updateServer(id) { it.copy(modpack = null) }
        message("Modpack removed")
        save()
    }

    fun createBackup(id: String, toDrive: Boolean = false) {
        val server = find(id) ?: return
        val size = 120 + server.players.size * 25 + Random.nextInt(20, 260)
        val backup = Backup(
            id = UUID.randomUUID().toString(),
            name = "Backup ${server.backups.size + 1}",
            sizeMb = size,
            drive = toDrive
        )
        updateServer(id) { it.copy(backups = listOf(backup) + it.backups) }
        appendLog(id, "Backup created (${size} MB)${if (toDrive) " and copied to Google Drive" else ""}", 1)
        message("Backup created")
        save()
    }

    fun restoreBackup(id: String, backup: Backup) {
        appendLog(id, "Restoring ${backup.name}…", 2)
        scope.launch {
            delay(1200)
            appendLog(id, "World restored from ${backup.name}", 1)
            message("${backup.name} restored")
        }
    }

    fun deleteBackup(id: String, backup: Backup) {
        updateServer(id) { it.copy(backups = it.backups.filterNot { b -> b.id == backup.id }) }
        message("Backup deleted")
        save()
    }

    // ---------------------------------------------------------------- account, plans

    fun signIn(name: String) {
        val clean = name.ifBlank { "Steve" }
        _state.update { it.copy(signedIn = true, accountName = clean) }
        message("Signed in as $clean")
        save()
    }

    fun signOut() {
        _state.update { it.copy(signedIn = false, accountName = "Steve") }
        message("Signed out")
        save()
    }

    fun setLanguage(language: String) {
        _state.update { it.copy(language = language) }
        message("Language set to $language")
        save()
    }

    fun addCredit(minutes: Int = 120) {
        _state.update { it.copy(creditMs = it.creditMs + minutes * 60_000L) }
        message("+${minutes / 60} hours of internet play added")
        save()
    }

    fun activatePremium(plan: String, days: Int) {
        val until = System.currentTimeMillis() + days.toLong() * 24 * 60 * 60 * 1000
        _state.update {
            it.copy(
                premium = true,
                premiumUntil = until,
                creditMs = it.creditMs + 6 * 60 * 60 * 1000L
            )
        }
        message("Premium activated: $plan")
        save()
    }

    fun cancelPremium() {
        _state.update { it.copy(premium = false, premiumUntil = null) }
        message("Premium cancelled")
        save()
    }

    fun claimAdTime() {
        addCredit(120)
    }

    // ---------------------------------------------------------------- helpers

    fun find(id: String?): Server? = _state.value.servers.firstOrNull { it.id == id }

    fun logsFor(id: String): List<LogLine> = _state.value.logs[id].orEmpty()

    private fun appendLog(id: String, text: String, kind: Int = 0) {
        _state.update { st ->
            val list = (st.logs[id].orEmpty() + LogLine(now(), text, kind)).takeLast(500)
            st.copy(logs = st.logs + (id to list))
        }
    }

    private fun now(): String = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

    private fun startTicker() {
        if (ticker != null) return
        ticker = scope.launch {
            while (isActive) {
                delay(1000)
                tick()
            }
        }
    }

    private fun tick() {
        val st = _state.value
        var credit = st.creditMs
        var total = st.totalPlayMs
        val pending = mutableListOf<Triple<String, String, Int>>()

        val servers = st.servers.map { s ->
            if (!s.isOnline) return@map s
            var ns = s.copy(uptimeMs = s.uptimeMs + 1000)
            total += 1000
            if (s.onlineMode && !st.premium) credit = (credit - 1000).coerceAtLeast(0)
            ns = ns.copy(
                memoryMb = 320 + ns.players.size * 85 + Random.nextInt(0, 70),
                phoneLoad = (2.5f + ns.players.size * 1.7f + Random.nextFloat() * 2f),
                ping = Random.nextInt(18, 55),
                tps = (20.0 - ns.players.size * 0.03).coerceAtLeast(19.2)
            )
            if (ns.players.size < ns.maxPlayers && Random.nextInt(100) < 9) {
                val candidates = Catalog.playerNames.filter { n -> ns.players.none { it.name == n } }
                if (candidates.isNotEmpty()) {
                    val name = candidates.random()
                    ns = ns.copy(players = ns.players + Player(name))
                    pending += Triple(ns.id, "$name joined the game", 1)
                    if (Random.nextInt(100) < 35) {
                        pending += Triple(ns.id, "$name has made the advancement [${Catalog.advancements.random()}]", 2)
                    }
                }
            }
            if (ns.players.isNotEmpty() && Random.nextInt(100) < 4) {
                val player = ns.players.random()
                ns = ns.copy(players = ns.players - player)
                pending += Triple(ns.id, "${player.name} left the game", 0)
            }
            if (ns.players.isNotEmpty() && Random.nextInt(100) < 10) {
                val player = ns.players.random()
                pending += Triple(ns.id, "<${player.name}> ${Catalog.chats.random()}", 0)
            }
            if (ns.players.size == ns.maxPlayers && Random.nextInt(1000) < 2) {
                pending += Triple(ns.id, "Can't keep up! Is the server overloaded?", 3)
            }
            PingServer.update(ns.id, ns.players.size, ns.motd, ns.maxPlayers)
            ns
        }

        val logs = st.logs.toMutableMap()
        pending.forEach { (id, text, kind) ->
            logs[id] = (logs[id].orEmpty() + LogLine(now(), text, kind)).takeLast(500)
        }

        _state.value = st.copy(servers = servers, creditMs = credit, totalPlayMs = total, logs = logs)
        ticks++
        if (ticks % 10 == 0) save()

        if (_state.value.premium && (_state.value.premiumUntil ?: 0L) < System.currentTimeMillis()) {
            _state.update { it.copy(premium = false, premiumUntil = null) }
        }
        if (credit <= 0L && !_state.value.premium) {
            servers.filter { it.onlineMode && it.isOnline }.forEach {
                stopServer(it.id, "Internet play time ended. Watch a short ad for 2 more hours.")
            }
        }
    }

    private fun seedFirstRun() {
        val server = Server(
            id = UUID.randomUUID().toString(),
            name = "My First Server",
            software = "Paper",
            version = Catalog.versions.first(),
            worldName = "world",
            seed = 4172934861L,
            maxPlayers = 10,
            hostName = "my-first-server.mchostapp.com",
            port = 19132,
            inviteCode = newInviteCode(),
            iconHue = 108,
            plugins = Catalog.plugins.filter { it.id == "essentialsx" || it.id == "luckperms" }
        )
        _state.update {
            it.copy(
                servers = listOf(server),
                selectedId = server.id,
                logs = mapOf(
                    server.id to listOf(
                        LogLine(now(), "Welcome to McHost", 1),
                        LogLine(now(), "Your first world is ready. Press Start to host it.", 0),
                        LogLine(now(), "Friends on the same Wi-Fi can join for free.", 0)
                    )
                )
            )
        }
        save()
    }

    private fun newInviteCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return (1..8).joinToString("") { chars.random().toString() }.chunked(4).joinToString("-")
    }

    private fun slug(name: String): String {
        val s = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')
        return s.ifBlank { "server" }
    }

    // ---------------------------------------------------------------- persistence

    private fun save() {
        if (!::prefs.isInitialized) return
        val st = _state.value
        val root = JSONObject()
        root.put("selectedId", st.selectedId ?: "")
        root.put("premium", st.premium)
        root.put("premiumUntil", st.premiumUntil ?: 0L)
        root.put("creditMs", st.creditMs)
        root.put("accountName", st.accountName)
        root.put("signedIn", st.signedIn)
        root.put("language", st.language)
        root.put("totalPlayMs", st.totalPlayMs)
        val arr = JSONArray()
        st.servers.forEach { arr.put(serverToJson(it)) }
        root.put("servers", arr)
        prefs.edit().putString("db", root.toString()).apply()
    }

    private fun load() {
        val raw = prefs.getString("db", null) ?: return
        try {
            val root = JSONObject(raw)
            val list = mutableListOf<Server>()
            val arr = root.optJSONArray("servers") ?: JSONArray()
            for (i in 0 until arr.length()) list += serverFromJson(arr.getJSONObject(i))
            val storedSelection = root.optString("selectedId")
            _state.value = AppState(
                servers = list,
                selectedId = if (storedSelection.isBlank()) list.firstOrNull()?.id else storedSelection,
                premium = root.optBoolean("premium", false),
                premiumUntil = root.optLong("premiumUntil", 0L).takeIf { it > 0L },
                creditMs = root.optLong("creditMs", 2L * 60 * 60 * 1000),
                accountName = root.optString("accountName", "Steve"),
                signedIn = root.optBoolean("signedIn", false),
                language = root.optString("language", "English"),
                totalPlayMs = root.optLong("totalPlayMs", 0L)
            )
        } catch (_: Exception) {
            _state.value = AppState()
        }
    }

    private fun serverToJson(s: Server): JSONObject = JSONObject().apply {
        put("id", s.id)
        put("name", s.name)
        put("software", s.software)
        put("version", s.version)
        put("worldName", s.worldName)
        put("seed", s.seed)
        put("maxPlayers", s.maxPlayers)
        put("bedrock", s.bedrock)
        put("onlineMode", s.onlineMode)
        put("viewDistance", s.viewDistance)
        put("batterySaver", s.batterySaver)
        put("whitelistEnabled", s.whitelistEnabled)
        put("motd", s.motd)
        put("iconHue", s.iconHue)
        put("createdAt", s.createdAt)
        put("hostName", s.hostName)
        put("port", s.port)
        put("inviteCode", s.inviteCode)
        put("whitelist", JSONArray(s.whitelist))
        put("plugins", JSONArray().apply { s.plugins.forEach { put(pluginToJson(it)) } })
        put("backups", JSONArray().apply { s.backups.forEach { put(backupToJson(it)) } })
        s.modpack?.let { put("modpack", modpackToJson(it)) }
    }

    private fun serverFromJson(o: JSONObject): Server {
        val plugins = mutableListOf<Plugin>()
        o.optJSONArray("plugins")?.let { arr ->
            for (i in 0 until arr.length()) plugins += pluginFromJson(arr.getJSONObject(i))
        }
        val backups = mutableListOf<Backup>()
        o.optJSONArray("backups")?.let { arr ->
            for (i in 0 until arr.length()) backups += backupFromJson(arr.getJSONObject(i))
        }
        val whitelist = mutableListOf<String>()
        o.optJSONArray("whitelist")?.let { arr ->
            for (i in 0 until arr.length()) whitelist += arr.optString(i)
        }
        return Server(
            id = o.optString("id", UUID.randomUUID().toString()),
            name = o.optString("name", "My Server"),
            software = o.optString("software", "Paper"),
            version = o.optString("version", Catalog.versions.first()),
            worldName = o.optString("worldName", "world"),
            seed = o.optLong("seed", 0L),
            maxPlayers = o.optInt("maxPlayers", 10),
            bedrock = o.optBoolean("bedrock", false),
            onlineMode = o.optBoolean("onlineMode", true),
            viewDistance = o.optInt("viewDistance", 8),
            batterySaver = o.optBoolean("batterySaver", true),
            whitelistEnabled = o.optBoolean("whitelistEnabled", false),
            whitelist = whitelist,
            motd = o.optString("motd", "A McHost server"),
            iconHue = o.optInt("iconHue", 110),
            plugins = plugins,
            modpack = o.optJSONObject("modpack")?.let { modpackFromJson(it) },
            backups = backups,
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            hostName = o.optString("hostName", "server.mchostapp.com"),
            port = o.optInt("port", 19132),
            inviteCode = o.optString("inviteCode", "K7M2Q-X9P4A"),
            status = ServerStatus.STOPPED
        )
    }

    private fun pluginToJson(p: Plugin): JSONObject = JSONObject().apply {
        put("id", p.id); put("name", p.name); put("description", p.description)
        put("category", p.category); put("source", p.source); put("downloads", p.downloads)
        put("tested", p.tested); put("version", p.version); put("icon", p.icon)
    }

    private fun pluginFromJson(o: JSONObject): Plugin = Plugin(
        id = o.optString("id"), name = o.optString("name"), description = o.optString("description"),
        category = o.optString("category"), source = o.optString("source"),
        downloads = o.optInt("downloads"), tested = o.optBoolean("tested"),
        version = o.optString("version"), icon = o.optString("icon")
    )

    private fun modpackToJson(m: Modpack): JSONObject = JSONObject().apply {
        put("id", m.id); put("name", m.name); put("description", m.description)
        put("source", m.source); put("version", m.version); put("loader", m.loader)
        put("tested", m.tested); put("sizeMb", m.sizeMb); put("downloads", m.downloads)
        put("icon", m.icon)
    }

    private fun modpackFromJson(o: JSONObject): Modpack = Modpack(
        id = o.optString("id"), name = o.optString("name"), description = o.optString("description"),
        source = o.optString("source"), version = o.optString("version"), loader = o.optString("loader"),
        tested = o.optBoolean("tested"), sizeMb = o.optInt("sizeMb"),
        downloads = o.optInt("downloads"), icon = o.optString("icon")
    )

    private fun backupToJson(b: Backup): JSONObject = JSONObject().apply {
        put("id", b.id); put("name", b.name); put("createdAt", b.createdAt)
        put("sizeMb", b.sizeMb); put("drive", b.drive)
    }

    private fun backupFromJson(o: JSONObject): Backup = Backup(
        id = o.optString("id"), name = o.optString("name"),
        createdAt = o.optLong("createdAt"), sizeMb = o.optInt("sizeMb"),
        drive = o.optBoolean("drive")
    )
}
