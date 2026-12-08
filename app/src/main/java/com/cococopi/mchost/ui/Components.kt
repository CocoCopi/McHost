package com.cococopi.mchost.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cococopi.mchost.ui.theme.ConsoleFont
import com.cococopi.mchost.ui.theme.Gold
import com.cococopi.mchost.ui.theme.Green
import com.cococopi.mchost.ui.theme.GreenBright
import com.cococopi.mchost.ui.theme.GreenDim
import com.cococopi.mchost.ui.theme.GreenSoft
import com.cococopi.mchost.ui.theme.Line
import com.cococopi.mchost.ui.theme.Muted
import com.cococopi.mchost.ui.theme.PixelFont
import com.cococopi.mchost.ui.theme.Red
import com.cococopi.mchost.ui.theme.Surface
import com.cococopi.mchost.ui.theme.Surface2
import com.cococopi.mchost.ui.theme.Surface3
import com.cococopi.mchost.ui.theme.Text

@Composable
fun CubeLogo(size: Dp, modifier: Modifier = Modifier, tint: Color = Green) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val top = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.3f)
            lineTo(w * 0.5f, h * 0.6f)
            lineTo(0f, h * 0.3f)
            close()
        }
        val left = Path().apply {
            moveTo(0f, h * 0.3f)
            lineTo(w * 0.5f, h * 0.6f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.7f)
            close()
        }
        val right = Path().apply {
            moveTo(w, h * 0.3f)
            lineTo(w * 0.5f, h * 0.6f)
            lineTo(w * 0.5f, h)
            lineTo(w, h * 0.7f)
            close()
        }
        drawPath(top, brush = Brush.linearGradient(listOf(tint.copy(alpha = 0.95f), GreenBright.copy(alpha = 0.8f))))
        drawPath(left, color = GreenDim)
        drawPath(right, color = tint.copy(alpha = 0.55f))
    }
}

@Composable
fun BlockAvatar(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.24f)).background(
            Brush.linearGradient(listOf(GreenSoft, Surface3))
        ).border(1.dp, Green.copy(alpha = 0.25f), RoundedCornerShape(size * 0.24f)),
        contentAlignment = Alignment.Center
    ) {
        CubeLogo(size * 0.62f)
    }
}

@Composable
fun StatusPill(status: com.cococopi.mchost.model.ServerStatus) {
    val (label, color, bg) = when (status) {
        com.cococopi.mchost.model.ServerStatus.ONLINE -> Triple("ONLINE", Green, GreenSoft)
        com.cococopi.mchost.model.ServerStatus.STARTING -> Triple("STARTING", Gold, Color(0xFF352B10))
        com.cococopi.mchost.model.ServerStatus.STOPPING -> Triple("STOPPING", Gold, Color(0xFF352B10))
        com.cococopi.mchost.model.ServerStatus.CRASHED -> Triple("CRASHED", Red, Color(0xFF381714))
        com.cococopi.mchost.model.ServerStatus.STOPPED -> Triple("OFFLINE", Muted, Surface3)
    }
    Row(
        Modifier.clip(RoundedCornerShape(6.dp)).background(bg).padding(horizontal = 7.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Pill(text: String, color: Color = Green, bg: Color = GreenSoft, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier.clip(RoundedCornerShape(6.dp)).background(bg).padding(horizontal = 7.dp, vertical = 3.dp),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun SectionCard(modifier: Modifier = Modifier, border: Color = Line, content: @Composable () -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Surface).border(1.dp, border, RoundedCornerShape(16.dp)).padding(14.dp)
    ) {
        content()
    }
}

@Composable
fun MetricCell(label: String, value: String, modifier: Modifier = Modifier, valueColor: Color = Green) {
    Column(
        modifier.clip(RoundedCornerShape(9.dp)).background(Surface2).padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Muted, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun MCButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Green,
    textColor: Color = Color(0xFF07200A),
    onClick: () -> Unit
) {
    Box(
        modifier.height(46.dp).clip(RoundedCornerShape(10.dp)).background(color).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = textColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun MCGhostButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Text,
    border: Color = Surface3,
    onClick: () -> Unit
) {
    Box(
        modifier.height(46.dp).clip(RoundedCornerShape(10.dp)).background(Surface2).border(1.dp, border, RoundedCornerShape(10.dp)).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
fun LabeledValue(label: String, value: String, valueColor: Color = Green) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Muted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
    }
}

@Composable
fun Stepper(value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable { onChange((value - 1).coerceAtLeast(min)) },
            contentAlignment = Alignment.Center
        ) { Text("−", style = MaterialTheme.typography.headlineSmall, color = Text) }
        Text(
            value.toString(),
            modifier = Modifier.width(46.dp),
            style = MaterialTheme.typography.titleLarge,
            color = Green,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(Surface3).clickable { onChange((value + 1).coerceAtMost(max)) },
            contentAlignment = Alignment.Center
        ) { Text("+", style = MaterialTheme.typography.headlineSmall, color = Text) }
    }
}

@Composable
fun ToggleRow(title: String, subtitle: String? = null, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Text)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A1B08),
                checkedTrackColor = Green,
                uncheckedThumbColor = Muted,
                uncheckedTrackColor = Surface3
            )
        )
    }
}

@Composable
fun SelectableChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(8.dp))
            .background(if (selected) GreenSoft else Surface2)
            .border(1.dp, if (selected) GreenDim else Surface3, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (selected) Green else Text)
    }
}

@Composable
fun EmptyState(emoji: String, title: String, subtitle: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 40.sp)
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = Text)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.padding(horizontal = 24.dp))
        if (action != null) {
            Spacer(Modifier.height(14.dp))
            action()
        }
    }
}

@Composable
fun KeyValueRow(label: String, value: String, valueColor: Color = Text) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = valueColor)
    }
}

@Composable
fun HeaderBar(title: String, subtitle: String? = null, onBack: (() -> Unit)? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
            Text(
                "‹",
                fontSize = 30.sp,
                color = Text,
                modifier = Modifier.width(30.dp).clickable(onClick = onBack)
            )
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 1)
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun ConsoleLineText(time: String, text: String, kind: Int) {
    val color = when (kind) {
        1 -> Green
        2 -> Gold
        3 -> Red
        4 -> Color(0xFF66D9E8)
        else -> Color(0xFFD8E0D6)
    }
    Text(
        "$time $text",
        fontFamily = ConsoleFont,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = color
    )
}

@Composable
fun ProgressSteps(step: Int, total: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i ->
            Box(
                Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp))
                    .background(if (i <= step) Green else Surface3)
            )
        }
    }
}

@Composable
fun StatRow(icon: String, label: String, value: String, valueColor: Color = Green) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 16.sp, modifier = Modifier.width(28.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Muted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
    }
}

val PanelBg = Color(0xFF0A0C0A)
val GridLine = Color(0xFF232A23)
val WarningBg = Color(0xFF2A2110)

@Composable
fun InfoBox(text: String, color: Color = Gold, bg: Color = WarningBg, icon: String = "!") {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(bg).padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(icon, color = color, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(18.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

fun shadeColor(base: Color, factor: Float): Color = Color(
    (base.red * factor).coerceIn(0f, 1f),
    (base.green * factor).coerceIn(0f, 1f),
    (base.blue * factor).coerceIn(0f, 1f),
    base.alpha
)
