package com.cococopi.mchost.ui

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.cococopi.mchost.data.Repo
import com.cococopi.mchost.model.Server
import com.cococopi.mchost.ui.theme.Green
import com.cococopi.mchost.ui.theme.Muted
import com.cococopi.mchost.ui.theme.Surface2
import com.cococopi.mchost.ui.theme.Text
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter

@Composable
fun InviteDialog(server: Server, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val code = server.inviteCode
    val qr = remember(code) { qrBitmap("https://mchostapp.com/invite/$code") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF0D140C)
        ) {
            Column(
                Modifier.padding(18.dp).verticalScroll(rememberScrollState())
            ) {
                Text("Invite players", style = MaterialTheme.typography.headlineMedium, color = Text)
                Spacer(Modifier.width(2.dp))
                Text(
                    server.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Box(
                    Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(10.dp)).padding(10.dp)
                ) {
                    if (qr != null) {
                        Image(
                            bitmap = qr.asImageBitmap(),
                            contentDescription = "Invite QR code",
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Box(Modifier.fillMaxWidth().aspectRatio(1f).background(Surface2), contentAlignment = Alignment.Center) {
                            Text("QR unavailable", color = Muted)
                        }
                    }
                }
                Spacer(Modifier.width(2.dp))
                Text("Code", style = MaterialTheme.typography.labelSmall, color = Muted, modifier = Modifier.padding(top = 12.dp))
                Text(code, style = MaterialTheme.typography.headlineMedium, color = Green)
                Text(
                    "Friends without McHost get it from Google Play through the link; the invitation opens by itself after the install.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                )
                MCButton("➦  Share invitation", Modifier.fillMaxWidth()) {
                    val text = "Join my Minecraft server \"${server.name}\" on McHost!\n" +
                        "Code: $code\nhttps://mchostapp.com/invite/$code"
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share invitation"))
                }
                Spacer(Modifier.width(2.dp))
                MCGhostButton("⧉  Copy code", Modifier.fillMaxWidth()) {
                    clipboard.setText(AnnotatedString(code))
                    Repo.message("Invite code copied")
                }
                Spacer(Modifier.width(2.dp))
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "New code",
                        style = MaterialTheme.typography.labelMedium,
                        color = Muted,
                        modifier = Modifier.clickable { Repo.refreshInvite(server.id) }.padding(8.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Done",
                        style = MaterialTheme.typography.labelMedium,
                        color = Green,
                        modifier = Modifier.clickable(onClick = onDismiss).padding(8.dp)
                    )
                }
            }
        }
    }
}

private fun qrBitmap(text: String, size: Int = 480): Bitmap? = try {
    val matrix = MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(x, y, if (matrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
        }
    }
    bitmap
} catch (_: Exception) {
    null
}
