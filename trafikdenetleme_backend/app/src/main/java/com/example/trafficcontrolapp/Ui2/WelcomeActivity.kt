package com.example.trafficcontrolapp.Ui2

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trafficcontrolapp.Ui2.ui.theme.TrafficControlAppTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// WelcomeActivity Renkleri
private val DarkBlue = Color(0xFF2C384A)
private val SelectedBlue = Color(0xFF007BFF)
private val LightGrayBg = Color(0xFFF0F2F5)

// Yeni Veri Sınıfı
data class DistrictInfo(val name: String, val dailyInspections: Int, val activeTeams: Int)

class WelcomeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrafficControlAppTheme {
                WelcomeScreen()
            }
        }
    }
}

@Composable
fun WelcomeScreen() {
    var isSidebarExpanded by remember { mutableStateOf(true) }

    Row(modifier = Modifier.fillMaxSize()) {
        NavigationSideBar(isSidebarExpanded, onToggle = { isSidebarExpanded = !isSidebarExpanded })
        MainContent()
    }
}

@Composable
fun NavigationSideBar(isExpanded: Boolean, onToggle: () -> Unit) {
    val context = LocalContext.current
    val width by animateDpAsState(targetValue = if (isExpanded) 260.dp else 80.dp, label = "sidebarWidth")
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Çıkış Yap") },
            text = { Text("Uygulamadan çıkmak istediğinize emin misiniz?") },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        val intent = Intent(context, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        context.startActivity(intent)
                    }
                ) {
                    Text("Evet")
                }
            },
            dismissButton = {
                Button(onClick = { showLogoutDialog = false }) {
                    Text("Hayır")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(width)
            .background(DarkBlue)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if(isExpanded) Arrangement.SpaceBetween else Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isExpanded) {
                Text("DENETİM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
            IconButton(
                onClick = onToggle,
                modifier = Modifier.clip(CircleShape).background(SelectedBlue.copy(alpha = 0.5f))
            ) {
                Icon(
                    if (isExpanded) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Toggle Sidebar",
                    tint = Color.White
                )
            }
        }
        if (isExpanded) {
             Text("SİSTEMİ", color = Color.White, fontWeight = FontWeight.Light, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.height(32.dp))

        // Menü Öğeleri
        NavigationItem("Ana Sayfa", Icons.Default.Dashboard, selected = true, isExpanded = isExpanded)
        NavigationItem("Dashboard", Icons.Default.Assessment, isExpanded = isExpanded, onClick = {
            context.startActivity(Intent(context, DashboardActivity::class.java))
        })
        NavigationItem("Geçmiş Denetimler", Icons.Default.History, isExpanded = isExpanded, onClick = {
            context.startActivity(Intent(context, PastInspectionsActivity::class.java))
        })
        NavigationItem("Excel Yükleme & Önizleme", Icons.Default.UploadFile, isExpanded = isExpanded, onClick = {
            context.startActivity(Intent(context, ExcelUploadActivity::class.java))
        })
        NavigationItem("Yeni Denetim Başlat", Icons.Default.AddCircleOutline, isExpanded = isExpanded)

        Spacer(modifier = Modifier.weight(1f))

        NavigationItem("Çıkış Yap", Icons.AutoMirrored.Filled.Logout, isExpanded = isExpanded, onClick = { showLogoutDialog = true })
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun NavigationItem(text: String, icon: ImageVector, selected: Boolean = false, isExpanded: Boolean, onClick: () -> Unit = {}) {
    val horizontalPadding = if (isExpanded) 12.dp else 8.dp
    val itemArrangement = if(isExpanded) Arrangement.Start else Arrangement.Center

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .background(if (selected) SelectedBlue else Color.Transparent)
            .padding(horizontal = horizontalPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = itemArrangement
    ) {
        Icon(imageVector = icon, contentDescription = text, tint = Color.White)
        AnimatedVisibility(visible = isExpanded) {
            Row {
                Spacer(modifier = Modifier.width(16.dp))
                Text(text, color = Color.White, fontSize = 14.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun MainContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayBg)
            .padding(32.dp)
    ) {
        Header("Mustafa Yılmaz")
        Spacer(modifier = Modifier.height(32.dp))

        Text("Karşılama Sayfası & Yapılacaklar", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            DashboardCard(
                title = "Hemen Yeni Bir Denetime Başla",
                description = "Tüm taleplerin tarihi ve öncelik durumları önünüze listelensin.",
                buttonText = "Yeni Denetim Başlat",
                modifier = Modifier.weight(1f)
            )
            DashboardCard(
                title = "Gelecekteki Planlı Denetimler",
                content = {
                    Column {
                        Text("• 01.11.2025 - Depo Sayımı Denetimi")
                        Text("• 15.11.2025 - Finansal Süreç Denetimi")
                    }
                },
                buttonText = "Tümünü Gör",
                modifier = Modifier.weight(1f)
            )
            DashboardCard(
                title = "Haftalık Özet",
                description = "Bu hafta tamamlanan denetim sayısı: 5\nBekleyen onanma aksiyon: 2",
                buttonText = "Detaylı Dashboard'a Git",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        StatsSection()

        Spacer(modifier = Modifier.height(32.dp))

        // Yeni eklenen ilçe denetim bölümü
        DistrictInspectionsSection()
    }
}

@Composable
fun DistrictInspectionsSection() {
    val districtData = listOf(
        DistrictInfo("Bölge A", 152, 12),
        DistrictInfo("Bölge B", 121, 9),
        DistrictInfo("Bölge C", 98, 7),
        DistrictInfo("Bölge D", 75, 6),
        DistrictInfo("Bölge E", 110, 8)
    )

    var selectedDistrict by remember { mutableStateOf(districtData.first()) }

    Column {
        // Filtreleme Çipleri
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            districtData.forEach { district ->
                FilterChip(
                    selected = district == selectedDistrict,
                    onClick = { selectedDistrict = district },
                    label = { Text(district.name) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SelectedBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Veri Kartları
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            InfoCard("Günlük Denetim", selectedDistrict.dailyInspections.toString(), Icons.Default.CheckCircle, Modifier.weight(1f))
            InfoCard("Anlık Ekip Sayısı", selectedDistrict.activeTeams.toString(), Icons.Default.People, Modifier.weight(1f))
            // Gelecekte buraya daha fazla kart eklenebilir
            Spacer(modifier = Modifier.weight(2f))
        }
    }
}

@Composable
fun InfoCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = title, tint = SelectedBlue, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, color = Color.Gray, fontSize = 14.sp)
                Text(value, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = DarkBlue)
            }
        }
    }
}


@Composable
fun Header(userName: String) {
    var now by remember { mutableStateOf(Date()) }
    var displayedInfoIndex by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = Date()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            displayedInfoIndex = (displayedInfoIndex + 1) % 3
        }
    }

    val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    val dateFormatter = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Hoş Geldin, ", fontSize = 16.sp)
            Text(userName, fontWeight = FontWeight.Bold, color = SelectedBlue, fontSize = 16.sp)
            Spacer(modifier = Modifier.weight(1f))

            AnimatedContent(
                targetState = displayedInfoIndex,
                label = "InfoSwitcher",
                transitionSpec = {
                    (slideInHorizontally { height -> height } + fadeIn()).togetherWith(slideOutHorizontally { height -> -height } + fadeOut())
                }
            ) { targetIndex ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    when (targetIndex) {
                        0 -> {
                            Icon(Icons.Default.Schedule, contentDescription = "Saat", tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(timeFormatter.format(now), color = Color.Gray, fontSize = 14.sp)
                        }
                        1 -> {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Tarih", tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(dateFormatter.format(now), color = Color.Gray, fontSize = 14.sp)
                        }
                        2 -> {
                            Icon(Icons.Default.LocationOn, contentDescription = "Konum", tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("İstanbul, Türkiye", color = Color.Gray, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    title: String,
    description: String? = null,
    content: @Composable (() -> Unit)? = null,
    buttonText: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxHeight()
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SelectedBlue)
            Spacer(modifier = Modifier.height(8.dp))
            Box(modifier = Modifier.heightIn(min = 60.dp)) {
                if (description != null) {
                    Text(description, fontSize = 14.sp, color = Color.Gray)
                } else if (content != null) {
                    content()
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(buttonText)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun WelcomeScreenPreview() {
    TrafficControlAppTheme {
        WelcomeScreen()
    }
}
