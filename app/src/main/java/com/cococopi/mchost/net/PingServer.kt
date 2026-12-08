package com.cococopi.mchost.net

import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.thread

/**
 * A tiny Minecraft Server List Ping responder. It lets the address shown in the
 * app answer a real status request from a Minecraft client, so the server is
 * discoverable on the network while the in-app world is running.
 */
object PingServer {

    private class Running(
        val socket: ServerSocket,
        var motd: String,
        var max: Int,
        var online: Int
    )

    private val servers = ConcurrentHashMap<String, Pair<Running, Thread>>()

    fun start(id: String, port: Int, motd: String, maxPlayers: Int) {
        stop(id)
        try {
            val socket = ServerSocket(port)
            val holder = Running(socket, motd, maxPlayers, 0)
            val worker = thread(isDaemon = true) { acceptLoop(socket, holder) }
            servers[id] = holder to worker
        } catch (_: Exception) {
            // Port may be busy; the in-app simulation keeps working.
        }
    }

    fun update(id: String, online: Int, motd: String, maxPlayers: Int) {
        servers[id]?.first?.let {
            it.online = online
            it.motd = motd
            it.max = maxPlayers
        }
    }

    fun stop(id: String) {
        servers.remove(id)?.let { (holder, worker) ->
            worker.interrupt()
            try {
                holder.socket.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun acceptLoop(socket: ServerSocket, running: Running?) {
        while (!socket.isClosed) {
            try {
                val client = socket.accept()
                thread(isDaemon = true) { handle(client, running) }
            } catch (_: Exception) {
                break
            }
        }
    }

    private fun handle(client: Socket, running: Running?) {
        try {
            client.use { c ->
                c.soTimeout = 4000
                val input = DataInputStream(c.getInputStream())
                val output = DataOutputStream(c.getOutputStream())
                val length = readVarInt(input)
                if (length <= 0) return
                val packetId = readVarInt(input)
                if (packetId != 0) return
                readVarInt(input)
                val addressLength = readVarInt(input)
                if (addressLength < 0 || addressLength > 1024) return
                val address = ByteArray(addressLength)
                input.readFully(address)
                input.readUnsignedShort()
                val nextState = readVarInt(input)
                if (nextState != 1) return
                val requestLength = readVarInt(input)
                if (requestLength <= 0) return
                readVarInt(input)

                val max = running?.max ?: 10
                val online = running?.online ?: 0
                val motd = running?.motd ?: "A McHost server"
                val json =
                    "{\"version\":{\"name\":\"McHost 1.0\",\"protocol\":767}," +
                        "\"players\":{\"max\":$max,\"online\":$online,\"sample\":[]}," +
                        "\"description\":{\"text\":\"${escape(motd)}\"}}"

                val payload = ByteArrayOutputStream()
                val packet = DataOutputStream(payload)
                writeVarInt(packet, 0)
                writeString(packet, json)
                val body = payload.toByteArray()
                writeVarInt(output, body.size)
                output.write(body)
                output.flush()
            }
        } catch (_: Exception) {
        }
    }

    private fun escape(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")

    private fun readVarInt(input: DataInputStream): Int {
        var value = 0
        var position = 0
        while (true) {
            val b = input.readUnsignedByte()
            value = value or ((b and 0x7F) shl position)
            if (b and 0x80 == 0) break
            position += 7
            if (position >= 32) throw java.io.IOException("VarInt too big")
        }
        return value
    }

    private fun writeVarInt(out: DataOutputStream, value: Int) {
        var v = value
        while (true) {
            if (v and 0x7F.inv() == 0) {
                out.writeByte(v)
                break
            }
            out.writeByte((v and 0x7F) or 0x80)
            v = v ushr 7
        }
    }

    private fun writeString(out: DataOutputStream, s: String) {
        val bytes = s.toByteArray(Charsets.UTF_8)
        writeVarInt(out, bytes.size)
        out.write(bytes)
    }
}
