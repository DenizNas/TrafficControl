package com.example.trafficcontrolapp.Ui2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trafficcontrolapp.Ui2.ui.theme.TrafficControlAppTheme

// Renkler
private val DarkBg = Color(0xFF0F172A)
private val CardBg = Color(0xFF1E293B)
private val AccentBlue = Color(0xFF38BDF8)
private val TextWhite = Color.White
private val TextGray = Color(0xFF94A3B8)
private val PositiveGreen = Color(0xFF22C55E)
private val NegativeRed = Color(0xFFEF4444)

// Veri Sınıfı
data class Inspection(
    val id: String,
    val date: String,
    val time: String,
    val responsible: String,
    val plate: String,
    val violationDetected: Boolean,
    val violationDetails: String
)

class PastInspectionsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrafficControlAppTheme {
                PastInspectionsScreen { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastInspectionsScreen(onBackPressed: () -> Unit) {
    val inspections = remember {
        listOf(
            Inspection("20240718-001", "18.07.2024", "10:30", "Bölge: İstanbul", "34 ABC 123", true, "Hız Sınırı, Emniyet Kemeri"),
            Inspection("20240718-002", "18.07.2024", "10:30", "Personel: Ekip Alpha", "34 XYZ 789", false, "İhlal Türü Hız Smniyet Kemeri -"),
            Inspection("20240718-003", "18.07.2024", "10:30", "Bölge: Ekip Alpha", "34 DEF 456", true, "Kırmızı Işık İhlali")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GEÇMİŞ DENETİMLER", fontWeight = FontWeight.Bold, color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = TextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Profil ekranına git */ }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profil", tint = TextGray, modifier = Modifier.size(32.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        },
        containerColor = DarkBg
    ) { paddingValues ->
        Column(modifier = Modifier
            .padding(paddingValues)
            .padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            SearchAndFilterSection()
            Spacer(modifier = Modifier.height(24.dp))
            InspectionList(inspections)
        }
    }
}

@Composable
fun SearchAndFilterSection() {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tarih Aralığı") }
    val filters = listOf("Tarih Aralığı", "Bölge", "Ekip/Personel")

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Denetim ID, Plaka, Personel Adı...", color = TextGray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextGray) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = CardBg,
                focusedBorderColor = AccentBlue,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                cursorColor = AccentBlue,
                unfocusedContainerColor = CardBg,
                focusedContainerColor = CardBg
            )
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            filters.forEach { filter ->
                CustomFilterChip(
                    label = filter,
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter }
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text("SIRALA: En Yeniye Göre", color = TextGray, fontSize = 12.sp, modifier = Modifier.clickable {})
        }
    }
}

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
fun InspectionList(inspections: List<Inspection>) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items(inspections) { inspection ->
            InspectionItemCard(inspection)
        }
    }
}

@Composable
fun InspectionItemCard(inspection: Inspection) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: Detay ekranına git */ },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("DENETİM ID: #${inspection.id}", fontWeight = FontWeight.Bold, color = TextWhite, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tarih: ${inspection.date}, ${inspection.time}", color = TextGray, fontSize = 14.sp)
                Text(inspection.responsible, color = TextGray, fontSize = 14.sp)
                Text("Plaka: ${inspection.plate}", color = TextGray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ViolationStatus(detected = inspection.violationDetected)
                    Text(inspection.violationDetails, color = TextGray, fontSize = 12.sp, maxLines = 1)
                }
            }
            Icon(
                Icons.Default.ArrowForwardIos, 
                contentDescription = "Detaylar", 
                tint = AccentBlue.copy(alpha = 0.8f), 
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ViolationStatus(detected: Boolean) {
    val backgroundColor = if (detected) NegativeRed else PositiveGreen
    val text = if (detected) "İHLAL TESPİT EDİLDİ" else "İHLAL YOK"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PastInspectionsScreenPreview() {
    TrafficControlAppTheme {
        PastInspectionsScreen { }
    }
}
