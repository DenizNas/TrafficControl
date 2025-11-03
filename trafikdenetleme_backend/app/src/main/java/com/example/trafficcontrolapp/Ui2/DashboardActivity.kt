package com.example.trafficcontrolapp.Ui2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trafficcontrolapp.R
import com.example.trafficcontrolapp.Ui2.ui.theme.TrafficControlAppTheme

// Renkler
private val DarkBg = Color(0xFF0F172A)
private val CardBg = Color(0xFF1E293B)
private val AccentBlue = Color(0xFF38BDF8)
private val TextWhite = Color.White
private val TextGray = Color(0xFF94A3B8)
private val PositiveGreen = Color(0xFF22C55E)
private val NegativeRed = Color(0xFFEF4444)
private val DarkerBlue = Color(0xFF1E3A8A) // Isı haritası için

// Veri Sınıfları
data class CityData(val name: String, val inspections: Int, val xOffset: Float, val yOffset: Float)
data class TeamPerformance(val name: String, val totalInspections: String, val penalties: String, val successRate: String, val loyaltyRate: String, val avgTime: String)

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrafficControlAppTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    val cities = listOf(
        CityData("İstanbul", 5200, 0.18f, 0.35f),
        CityData("Ankara", 3100, 0.35f, 0.46f),
        CityData("İzmir", 2800, 0.15f, 0.61f),
        CityData("Antalya", 1800, 0.28f, 0.82f),
        CityData("Adana", 1500, 0.45f, 0.85f)
    )
    val performanceData = listOf(
        TeamPerformance("Ekin Alpha", "3,200", "450", "%55", "%55", "6 dk"),
        TeamPerformance("Ekip Beta", "2,800", "120", "%50", "%50", "7 dk")
    )

    Surface(modifier = Modifier.fillMaxSize(), color = DarkBg) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp).clip(RoundedCornerShape(20.dp))
                .background(CardBg.copy(alpha = 0.5f)).padding(24.dp)
        ) {
            HeaderSection()
            Spacer(modifier = Modifier.height(24.dp))
            StatsSection()
            Spacer(modifier = Modifier.height(24.dp))
            ChartsSection(cities = cities)
            Spacer(modifier = Modifier.height(24.dp))
            TableSection(performanceData = performanceData)
        }
    }
}

@Composable
fun HeaderSection() {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).background(AccentBlue, shape = RoundedCornerShape(8.dp))) // Logo Yer Tutucu
        Spacer(modifier = Modifier.width(16.dp))
        Text("TRAFİK DENETLEME", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.weight(1f))
        FilterChip(label = "Bölge Seçimi: İstanbul")
        Spacer(modifier = Modifier.width(16.dp))
        FilterChip(label = "Ekip Seçimi: Tüm Ekipler")
        Spacer(modifier = Modifier.weight(1f))
        SegmentedButton()
    }
}

@Composable
fun FilterChip(label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { /* TODO */ }) {
        Text(label, color = TextGray, fontSize = 14.sp)
        Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextGray)
    }
}

@Composable
fun SegmentedButton() {
    Row(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(CardBg)) {
        Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = AccentBlue), shape = RoundedCornerShape(8.dp)) { Text("BU AY", color = DarkBg, fontWeight = FontWeight.Bold) }
        Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)) { Text("BU HAFTA", color = TextGray) }
        Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)) { Text("BU YIL", color = TextGray) }
        Button(onClick = { }, colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)) { Text("ÖZEL ARALIK", color = TextGray) }
    }
}

@Composable
fun StatsSection() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatCard(title = "TOPLAM DENETİM", value = "14,520", change = "+12%", isPositive = true, modifier = Modifier.weight(1f))
        StatCard(title = "CEZA ORANI", value = "%18", change = "-%3", isPositive = false, modifier = Modifier.weight(1f))
        StatCard(title = "BAŞARILI DENETİM ORANI", value = "%45", change = "+3", isPositive = true, change2 = "-8", isPositive2 = false, modifier = Modifier.weight(1f))
        StatCard(title = "ORTALAMA SÜRE", value = "7 dk", modifier = Modifier.weight(1f))
    }
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier, change: String? = null, isPositive: Boolean = true, change2: String? = null, isPositive2: Boolean = true) {
    Card(modifier = modifier.clickable { /* TODO */ }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = TextWhite, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                change?.let { 
                    ChangeIndicator(it, isPositive)
                }
                change2?.let {
                     ChangeIndicator(it, isPositive2)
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

@Composable
fun ChartsSection(cities: List<CityData>) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            //ChartCard(title = "BÖLGESEL DENETİM DAĞILIMI") { InteractiveMap(cities) }
            ChartCard(title = "ZAMAN İÇİNDE DENETİM TRENDİ") { LineChartPlaceholder() }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ChartCard(title = "BÖLGESEL CEZA ORANLARI") { BarChartPlaceholder() }
            ChartCard(title = "KURAL İHLALİ TÜRLERİ DAĞILIMI") { DonutChartPlaceholder() }
        }
    }
}

@Composable
fun ChartCard(title: String, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth().fillMaxHeight(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxSize(), content = content)
        }
    }
}



@Composable
fun PulsatingDot(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "PulsatingDot")
    val size by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "size"
    )
    val glow by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = 25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "glow"
    )

    Box(modifier = modifier.clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size((glow * 2).dp)) {
            drawCircle(color = NegativeRed.copy(alpha = 0.3f), radius = glow)
            drawCircle(color = NegativeRed, radius = size)
        }
    }
}

@Composable
fun LineChartPlaceholder() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path().apply {
            moveTo(0f, size.height * 0.8f)
            cubicTo(size.width * 0.2f, size.height * 0.7f, size.width * 0.4f, size.height * 0.4f, size.width * 0.6f, size.height * 0.3f)
            cubicTo(size.width * 0.8f, size.height * 0.2f, size.width * 0.9f, size.height * 0.25f, size.width, size.height * 0.1f)
        }
        drawPath(path, color = AccentBlue, style = Stroke(width = 3.dp.toPx()))
    }
}

@Composable
fun BarChartPlaceholder() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceAround) {
        Bar(0.8f, "25%")
        Bar(0.5f, "15%")
        Bar(0.4f, "15%")
    }
}

@Composable
fun Bar(fraction: Float, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
         Box(modifier = Modifier.fillMaxWidth(fraction).height(15.dp).background(AccentBlue.copy(alpha=0.7f), RoundedCornerShape(4.dp)))
         Spacer(Modifier.width(8.dp))
         Text(label, color = TextGray, fontSize=12.sp)
    }
}

@Composable
fun DonutChartPlaceholder() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(120.dp)) {
            drawArc(color = AccentBlue, startAngle = -90f, sweepAngle = 270f, useCenter = false, style = Stroke(width = 20.dp.toPx()))
            drawArc(color = NegativeRed, startAngle = 180f, sweepAngle = 60f, useCenter = false, style = Stroke(width = 20.dp.toPx()))
            drawArc(color = Color.Yellow, startAngle = 240f, sweepAngle = 30f, useCenter = false, style = Stroke(width = 20.dp.toPx()))
        }
    }
}

@Composable
fun TableSection(performanceData: List<TeamPerformance>) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardBg)) {
        Column(Modifier.padding(16.dp)) {
            Text("EN İYİ PERFORMANS GÖSTEREN EKİPLER/PERSONELLER", color = TextGray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.2f))) {
                for ((title, weight) in tableHeader) {
                    TableCell(text = title, weight = weight, isHeader = true)
                }
            }
            HorizontalDivider(color = TextGray.copy(alpha = 0.2f), thickness = 1.dp)

            performanceData.forEach { team ->
                TableRow(team)
                HorizontalDivider(color = TextGray.copy(alpha = 0.2f), thickness = 1.dp)
            }
        }
    }
}

val tableHeader = listOf("Ekip/Personel" to 2f, "Toplam Denetim" to 1.2f, "Ceza Sayısı" to 1f, "Başarı Oranı" to 1f, "Bağlılık Oranı" to 1.1f, "Ort. Süre" to 1f)

@Composable
fun RowScope.TableCell(text: String, weight: Float, isHeader: Boolean = false, align: TextAlign = TextAlign.Center) {
    Text(
        text = text,
        modifier = Modifier.weight(weight).padding(8.dp),
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        color = if (isHeader) TextWhite else TextGray,
        textAlign = align,
        fontSize = 12.sp
    )
}

@Composable
fun TableRow(team: TeamPerformance) {
    Row(Modifier.fillMaxWidth().clickable { /* TODO */ }, verticalAlignment = Alignment.CenterVertically) {
        TableCell(text = team.name, weight = 2f, align = TextAlign.Start)
        TableCell(text = team.totalInspections, weight = 1.2f)
        TableCell(text = team.penalties, weight = 1f)
        TableCell(text = team.successRate, weight = 1f)
        TableCell(text = team.loyaltyRate, weight = 1.1f)
        TableCell(text = team.avgTime, weight = 1f)
    }
}

@Preview(showBackground = true, widthDp = 1440, heightDp = 900)
@Composable
fun DashboardScreenPreview() {
    TrafficControlAppTheme {
        DashboardScreen()
    }
}