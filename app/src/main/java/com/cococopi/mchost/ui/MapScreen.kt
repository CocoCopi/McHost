package com.cococopi.mchost.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cococopi.mchost.model.AppState
import com.cococopi.mchost.model.Server
import com.cococopi.mchost.ui.theme.Gold
import com.cococopi.mchost.ui.theme.Green
import com.cococopi.mchost.ui.theme.Line
import com.cococopi.mchost.ui.theme.Muted
import com.cococopi.mchost.ui.theme.Surface
import com.cococopi.mchost.ui.theme.Text
import kotlin.math.abs

@Composable
fun MinecraftMap(server: Server, modifier: Modifier = Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFF3F6D2F))
            .border(1.dp, Line, RoundedCornerShape(14.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val cols = 26
            val rows = 17
            val cw = size.width / cols
            val ch = size.height / rows
            for (x in 0 until cols) {
                for (y in 0 until rows) {
                    val v = ((server.seed + x * 73_856_093L + y * 19_349_663L) ushr 4) % 100
                    val color = when {
                        v < 50 -> Color(0xFF4D7F37)
                        v < 68 -> Color(0xFF588C3E)
                        v < 80 -> Color(0xFF679A4A)
                        v < 88 -> Color(0xFF7C7048)
                        else -> Color(0xFF3C6A8A)
                    }
                    drawRect(
                        color = color,
                        topLeft = Offset(x * cw, y * ch),
                        size = Size(cw + 1f, ch + 1f)
                    )
                }
            }
            val riverY = ((abs(server.seed) / 7) % rows) * ch
            drawRect(
                color = Color(0xFF356A92),
                topLeft = Offset(0f, riverY),
                size = Size(size.width, ch * 1.3f)
            )
            repeat(16) { i ->
                val tx = ((abs(server.seed + i * 173L) % (cols - 2)) + 1) * cw
                val ty = ((abs(server.seed + i * 311L) % (rows - 2)) + 1) * ch
                drawRect(Color(0xFF2E4D22), topLeft = Offset(tx - cw * 0.3f, ty - ch * 0.3f), size = Size(cw * 0.9f, ch * 0.9f))
                drawRect(Color(0xFF6B4A2A), topLeft = Offset(tx, ty + ch * 0.5f), size = Size(cw * 0.25f, ch * 0.35f))
            }
            server.players.forEachIndexed { index, _ ->
                val px = size.width * (0.18f + ((abs(server.seed + index * 97L) % 62L) / 100f))
                val py = size.height * (0.18f + ((abs(server.seed + index * 53L) % 62L) / 100f))
                drawCircle(Color(0x55000000), radius = cw * 0.5f, center = Offset(px + 2f, py + 2f))
                drawCircle(Gold, radius = cw * 0.42f, center = Offset(px, py))
                drawCircle(Color(0xFF1A1A1A), radius = cw * 0.18f, center = Offset(px, py))
            }
        }
        Column(Modifier.fillMaxWidth().padding(10.dp)) {
            androidx.compose.material3.Text(
                "LIVE MAP",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun MapTabScreen(state: AppState, onOpenServers: () -> Unit) {
    val server = state.selected
    Column(Modifier.fillMaxSize()) {
        AppHeader(onInbox = { com.cococopi.mchost.data.Repo.message("No new messages") })
        if (server == null) {
            EmptyState("🗺", "No world to show", "Create a server to see its live map.", action = {
                MCButton("Go to servers", modifier = Modifier.padding(horizontal = 0.dp), onClick = onOpenServers)
            })
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                androidx.compose.material3.Text(server.name, style = MaterialTheme.typography.headlineSmall, color = Text)
                androidx.compose.material3.Text(
                    if (server.isOnline) "${server.players.size} players online · ${server.software} ${server.version}"
                    else "Server offline · start it to see players move",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                MinecraftMap(server, Modifier.fillMaxWidth().height(420.dp))
            }
        }
    }
}
