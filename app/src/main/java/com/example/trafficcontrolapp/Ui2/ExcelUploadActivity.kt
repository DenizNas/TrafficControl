package com.example.trafficcontrolapp.Ui2

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

class ExcelUploadActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TrafficControlAppTheme {
                ExcelUploadScreen { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcelUploadScreen(onBackPressed: () -> Unit) {
    var sheetData by remember { mutableStateOf<List<List<String>>?>(null) }

    // Dosya seçiciyi başlatmak ve sonucunu işlemek için ActivityResultLauncher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // --- GERÇEK UYGULAMA İÇİN NOT ---
            // Bu noktada, seçilen dosyanın URI'ını kullanarak bir InputStream açılır
            // ve Apache POI gibi bir kütüphane ile Excel dosyası okunup işlenir.
            // val context = LocalContext.current
            // val inputStream = context.contentResolver.openInputStream(uri)
            // val workbook = XSSFWorkbook(inputStream)
            // ... (Excel'i ayrıştırma ve `sheetData`'yı doldurma mantığı)

            // --- SİMÜLASYON ---
            // Şimdilik, dosya seçimi başarılı olduğunda önizlemeyi göstermek için
            // sahte veri kullanmaya devam ediyoruz.
            sheetData = listOf(
                listOf("Plaka", "Tarih", "İhlal Türü", "Ceza Tutarı"),
                listOf("34 CİHAZ 123", "20.07.2024", "Hız Sınırı (Dosya)", "2500 TL"),
                listOf("34 DOSYA 456", "20.07.2024", "Emniyet Kemeri (Dosya)", "1250 TL"),
                listOf("34 XLS 789", "19.07.2024", "Kırmızı Işık (Dosya)", "1800 TL")
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EXCEL YÜKLEME & ÖNİZLEME", fontWeight = FontWeight.Bold, color = TextWhite) },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBg)
            )
        },
        containerColor = DarkBg
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (sheetData == null) {
                ExcelFilePicker { 
                    // Dosya seçiciyi başlat. Sadece Excel dosyalarını filtrelemek için MIME türleri belirtilebilir.
                    // Örn: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                    filePickerLauncher.launch("*/*")
                }
            } else {
                ExcelPreview(sheetData!!) { sheetData = null }
            }
        }
    }
}

@Composable
fun ExcelFilePicker(onFileSelectClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.UploadFile, contentDescription = "Upload Icon", tint = AccentBlue, modifier = Modifier.size(128.dp))
        Spacer(modifier = Modifier.height(24.dp))
        Text("Denetim verilerini içeren Excel dosyasını yükleyin", color = TextGray, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onFileSelectClick) {
            Text("Cihazdan Dosya Seç")
        }
    }
}

@Composable
fun ExcelPreview(data: List<List<String>>, onGoBack: () -> Unit) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text("Yüklenen Veri Önizlemesi", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Lütfen verilerin doğruluğunu kontrol edin ve onaylayın.", color = TextGray)
        Spacer(modifier = Modifier.height(16.dp))

        // Tablo
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .border(1.dp, TextGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            itemsIndexed(data) { rowIndex, rowData ->
                val isHeader = rowIndex == 0
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isHeader) CardBg else Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    rowData.forEach { cellData ->
                        Text(
                            text = cellData,
                            color = if (isHeader) TextWhite else TextGray,
                            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                if (!isHeader) {
                    Divider(color = TextGray.copy(alpha = 0.3f))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Onay Butonları
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
             Text("Excel dosyasını onaylıyor musunuz?", color = TextWhite, fontSize = 16.sp)
             Spacer(modifier = Modifier.height(16.dp))
             Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = onGoBack, // Geri Dön butonuna basıldığında dosya seçiciye dön
                    colors = ButtonDefaults.buttonColors(containerColor = CardBg, contentColor = TextWhite)
                ) {
                    Text("Geri Dön")
                }
                Button(
                    onClick = { /* TODO: Onaylama mantığını uygula */ },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                ) {
                    Text("Evet, Onayla")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExcelUploadScreenPreview() {
    TrafficControlAppTheme {
        ExcelUploadScreen { }
    }
}
