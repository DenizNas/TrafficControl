package com.example.trafficcontrolapp.Ui2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Ortak Tema Renkleri (Tüm uygulama tarafından kullanılacak)
internal val DarkBg = Color(0xFF0F172A)
internal val CardBg = Color(0xFF1E293B)
internal val AccentBlue = Color(0xFF38BDF8)
internal val TextWhite = Color.White
internal val TextGray = Color(0xFF94A3B8)
internal val PositiveGreen = Color(0xFF22C55E)
internal val NegativeRed = Color(0xFFEF4444)
internal val SelectedBlue = Color(0xFF007BFF)


@Composable
fun CustomFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (selected) AccentBlue else CardBg
    val contentColor = if (selected) DarkBg else TextGray

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun StatsSection() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatCard(
            title = "TOPLAM DENETİM",
            value = "14,520",
            changes = listOf("+12%" to true),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "CEZA ORANI",
            value = "%18",
            changes = listOf("-%3" to false),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "BAŞARILI DENETİM ORANI",
            value = "%45",
            changes = listOf("+3" to true, "-8" to false),
            modifier = Modifier.weight(1f)
        )
        StatCard(
            title = "ORTALAMA SÜRE",
            value = "7 dk",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    changes: List<Pair<String, Boolean>> = emptyList()
) {
    Card(
        modifier = modifier.clickable { /* TODO */ },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = TextWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                changes.forEach { (changeValue, isPositive) ->
                    ChangeIndicator(changeValue, isPositive)
                }
            }
        }
    }
}

@Composable
fun ChangeIndicator(value: String, isPositive: Boolean) {
    Spacer(modifier = Modifier.width(8.dp))
    Icon(
        if (isPositive) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
        contentDescription = null,
        tint = if (isPositive) PositiveGreen else NegativeRed,
        modifier = Modifier.size(16.dp)
    )
    Text(value, color = if (isPositive) PositiveGreen else NegativeRed, fontSize = 14.sp)
}
