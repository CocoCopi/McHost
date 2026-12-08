package com.cococopi.mchost.model

import java.util.UUID

enum class ServerStatus { STOPPED, STARTING, ONLINE, STOPPING, CRASHED }

data class Player(val name: String, val joinedAt: Long = System.currentTimeMillis())

data class Plugin(
    val id: String,
    val name: String,
    val description: String,
    val category: String,
    val source: String,
    val downloads: Int,
    val tested: Boolean,
    val version: String,
    val icon: String
)

data class Modpack(
    val id: String,
    val name: String,
    val description: String,
    val source: String,
    val version: String,
    val loader: String,
    val tested: Boolean,
    val sizeMb: Int,
    val downloads: Int,
    val icon: String
)

data class Backup(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val sizeMb: Int,
    val drive: Boolean = false
)

data class Server(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val software: String,
    val version: String,
    val worldName: String,
    val seed: Long = System.currentTimeMillis(),
    val maxPlayers: Int = 10,
    val bedrock: Boolean = false,
    val onlineMode: Boolean = true,
    val viewDistance: Int = 8,
    val batterySaver: Boolean = true,
    val whitelistEnabled: Boolean = false,
    val whitelist: List<String> = emptyList(),
    val motd: String = "A McHost server",
    val iconHue: Int = 110,
    val plugins: List<Plugin> = emptyList(),
    val modpack: Modpack? = null,
    val backups: List<Backup> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val hostName: String = "",
    val port: Int = 19132,
    val inviteCode: String = "",
    val status: ServerStatus = ServerStatus.STOPPED,
    val stopReason: String? = null,
    val startedAt: Long? = null,
    val uptimeMs: Long = 0L,
    val players: List<Player> = emptyList(),
    val memoryMb: Int = 0,
    val phoneLoad: Float = 0f,
    val tps: Double = 20.0,
    val ping: Int = 0
) {
    val isOnline: Boolean get() = status == ServerStatus.ONLINE
    val isBusy: Boolean get() = status == ServerStatus.STARTING || status == ServerStatus.STOPPING
}

data class LogLine(val time: String, val text: String, val kind: Int = 0)

data class AppState(
    val servers: List<Server> = emptyList(),
    val selectedId: String? = null,
    val premium: Boolean = false,
    val premiumUntil: Long? = null,
    val creditMs: Long = 2L * 60L * 60L * 1000L,
    val accountName: String = "Steve",
    val signedIn: Boolean = false,
    val language: String = "English",
    val logs: Map<String, List<LogLine>> = emptyMap(),
    val totalPlayMs: Long = 0L
) {
    val selected: Server? get() = servers.firstOrNull { it.id == selectedId }
}
