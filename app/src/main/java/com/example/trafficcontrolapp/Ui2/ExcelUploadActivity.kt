package com.example.trafficcontrolapp.Ui2

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.trafficcontrolapp.Ui2.ui.theme.TrafficControlAppTheme
import com.example.trafficcontrolapp.network.ApiClient
import com.example.trafficcontrolapp.network.InspectionDto
import com.example.trafficcontrolapp.network.SimpleMessageResponse
import com.example.trafficcontrolapp.network.TokenManager
import com.example.trafficcontrolapp.network.UserDto
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.apache.poi.openxml4j.util.ZipSecureFile
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.WorkbookFactory
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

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

private enum class UploadType { DutyRoster, UserList, WeaponList }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcelUploadScreen(onBackPressed: () -> Unit) {
    var selectedType by remember { mutableStateOf<UploadType?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hasToken = remember { TokenManager.getToken()?.isNotBlank() == true }
    var isAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(hasToken) {
        if (hasToken) {
            try {
                val me = ApiClient.apiService.getMe()
                isAdmin = me.role == "Admin"
            } catch (_: Exception) {
                isAdmin = false
            }
        } else isAdmin = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EXCEL YÜKLEME & GÖRÜNTÜLEME", fontWeight = FontWeight.Bold, color = TextWhite) },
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
        Column(modifier = Modifier.padding(paddingValues).fillMaxSize().padding(16.dp)) {
            if (!hasToken) {
                Text("Lütfen önce giriş yapın. Admin için: admin / admin123", color = NegativeRed, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
            }
            Text("Yükleme Türünü Seçin", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OptionCard(
                    title = "Görev Listesi",
                    desc = "Excel yükle ve görüntüle",
                    selected = selectedType == UploadType.DutyRoster,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedType = UploadType.DutyRoster }
                )
                if (isAdmin) {
                    OptionCard(
                        title = "Kullanıcı Listesi",
                        desc = "Excel yükle ve görüntüle",
                        selected = selectedType == UploadType.UserList,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedType = UploadType.UserList }
                    )
                }
                OptionCard(
                    title = "Personel Silah Listesi",
                    desc = "Excel yükle ve görüntüle",
                    selected = selectedType == UploadType.WeaponList,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedType = UploadType.WeaponList }
                )
            }

            Spacer(Modifier.height(16.dp))

            key(selectedType) {
                var dutyDateText by remember { mutableStateOf(LocalDate.now().toString()) }
                var selectedUri by remember { mutableStateOf<Uri?>(null) }
                var tempFile by remember { mutableStateOf<File?>(null) }
                var previewData by remember { mutableStateOf<List<List<String>>?>(null) }
                var resultMessage by remember { mutableStateOf<String?>(null) }
                var isUploading by remember { mutableStateOf(false) }
                var isLoadingList by remember { mutableStateOf(false) }
                var users by remember { mutableStateOf<List<UserDto>>(emptyList()) }
                var inspections by remember { mutableStateOf<List<InspectionDto>>(emptyList()) }

                fun clearSelection() {
                    previewData = null
                    selectedUri = null
                    resultMessage = null
                    users = emptyList()
                    inspections = emptyList()
                    tempFile?.delete()
                    tempFile = null
                }

                DisposableEffect(Unit) {
                    onDispose { tempFile?.delete() }
                }

                val savePasswordsLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                ) { uri: Uri? ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    scope.launch {
                        try {
                            val body = ApiClient.apiService.downloadUserPasswords()
                            val bytes = body.bytes()
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                            resultMessage = "Şifre excelini indirdiniz."
                        } catch (e: Exception) {
                            resultMessage = e.message ?: "İndirme başarısız"
                        }
                    }
                }

                val filePickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri: Uri? ->
                    if (uri == null) return@rememberLauncherForActivityResult
                    selectedUri = uri
                    resultMessage = null
                    if (!hasToken) {
                        resultMessage = "Lütfen önce giriş yapın (admin/admin123)"
                        return@rememberLauncherForActivityResult
                    }
                    scope.launch {
                        try {
                            tempFile?.delete(); tempFile = null; previewData = null
                            val inputStream = context.contentResolver.openInputStream(uri)!!
                            val tmp = File.createTempFile("upload", ".tmp", context.cacheDir)
                            FileOutputStream(tmp).use { out -> inputStream.copyTo(out) }
                            tempFile = tmp
                            previewData = buildPreviewFromXlsx(tmp, selectedType)
                        } catch (e: Exception) {
                            previewData = listOf(listOf("Excel dosyası okunamadı veya formatı bozuk: ${e.localizedMessage}"))
                            tempFile?.delete(); tempFile = null
                        }
                    }
                }

                if (selectedType == UploadType.DutyRoster) {
                    OutlinedTextField(
                        value = dutyDateText,
                        onValueChange = { dutyDateText = it },
                        label = { Text("Görev Günü (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(color = TextWhite),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = TextGray,
                            focusedLabelColor = TextGray,
                            unfocusedLabelColor = TextGray
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (previewData == null || tempFile == null) {
                        Button(
                            onClick = { filePickerLauncher.launch("*/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = CardBg, contentColor = TextWhite),
                            enabled = selectedType != null
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Excel Seç")
                        }
                        if (selectedType == UploadType.UserList && isAdmin && hasToken) {
                            Button(
                                onClick = { savePasswordsLauncher.launch("kullanici_sifreleri.xlsx") },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                            ) { Text("Şifre Excelini İndir") }
                        }
                        Button(
                            onClick = {
                                if (selectedType == null) return@Button
                                isLoadingList = true
                                resultMessage = null
                                scope.launch {
                                    try {
                                        when (selectedType) {
                                            UploadType.UserList, UploadType.WeaponList -> {
                                                users = ApiClient.apiService.getUsers()
                                                inspections = emptyList()
                                            }
                                            UploadType.DutyRoster -> {
                                                inspections = ApiClient.apiService.getInspections()
                                                users = emptyList()
                                            }
                                            else -> {}
                                        }
                                    } catch (e: Exception) {
                                        resultMessage = e.message ?: "Liste getirilemedi (Giriş yapmanız gerekebilir)"
                                    } finally {
                                        isLoadingList = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CardBg, contentColor = TextWhite),
                            enabled = selectedType != null && !isUploading && hasToken
                        ) {
                            Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (isLoadingList) "Yükleniyor..." else "Görüntüle")
                        }
                    } else {
                        val confirmLabel = if (selectedType == UploadType.DutyRoster) "Görevi Ata" else "Yüklemeyi Tamamla"
                        Button(
                            onClick = {
                                val localTemp = tempFile ?: return@Button
                                isUploading = true
                                resultMessage = null
                                scope.launch {
                                    try {
                                        val requestFile = localTemp.asRequestBody("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".toMediaTypeOrNull())
                                        val filePart = MultipartBody.Part.createFormData("file", localTemp.name, requestFile)
                                        val response: SimpleMessageResponse = when (selectedType) {
                                            UploadType.UserList -> ApiClient.apiService.uploadUserAccounts(filePart)
                                            UploadType.WeaponList -> ApiClient.apiService.uploadPersonnel(filePart)
                                            UploadType.DutyRoster -> {
                                                val dateBody: RequestBody = dutyDateText.toRequestBody("text/plain".toMediaTypeOrNull())
                                                ApiClient.apiService.uploadDutyRoster(dateBody, filePart)
                                            }
                                            null -> throw IllegalStateException("Yükleme türü seçilmedi")
                                        }
                                        resultMessage = response.message
                                        clearSelection()
                                    } catch (e: Exception) {
                                        resultMessage = e.message ?: "Yükleme başarısız"
                                    } finally {
                                        isUploading = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                            enabled = !isUploading && hasToken
                        ) { Text(if (isUploading) "Yükleniyor..." else confirmLabel) }
                        Button(
                            onClick = { clearSelection() },
                            colors = ButtonDefaults.buttonColors(containerColor = CardBg, contentColor = TextWhite)
                        ) { Text("İptal") }
                    }
                }

                resultMessage?.let { Text(it, color = if (it.contains("başarısız", ignoreCase = true)) NegativeRed else TextWhite, modifier = Modifier.padding(top = 8.dp)) }

                Spacer(Modifier.height(16.dp))

                if (previewData != null) {
                    ExcelPreview(data = previewData!!)
                } else if (users.isNotEmpty()) {
                    Text("Kullanıcılar", color = TextWhite, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(Modifier.weight(1f)) {
                        items(users) { u ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Text(u.isim, color = TextWhite, modifier = Modifier.weight(1f))
                                Text(u.sicil, color = TextGray, modifier = Modifier.weight(1f))
                                Text((u.tabanca_marka ?: "-") + " " + (u.tabanca_seri_no ?: ""), color = TextGray, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = TextGray.copy(alpha = 0.3f))
                        }
                    }
                } else if (inspections.isNotEmpty()) {
                    Text("Görevler", color = TextWhite, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(Modifier.weight(1f)) {
                        items(inspections) { i ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Text(i.telsiz_kodu ?: "-", color = TextWhite, modifier = Modifier.weight(1f))
                                Text(i.gorev_yeri ?: "-", color = TextGray, modifier = Modifier.weight(2f))
                                Text(i.arac_plakasi ?: "-", color = TextGray, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = TextGray.copy(alpha = 0.3f))
                        }
                    }
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Bir seçenek seçin, Excel yükleyin veya listeyi görüntüleyin.", color = TextGray, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

private fun buildPreviewFromXlsx(file: File, uploadType: UploadType?): List<List<String>> {
    val defaultRatio = ZipSecureFile.getMinInflateRatio()
    return try {
        ZipSecureFile.setMinInflateRatio(0.001) // Güvenlik limitini geçici olarak düşür
        file.inputStream().use { input ->
            val workbook = WorkbookFactory.create(input)
            val sheet = workbook.getSheetAt(0)
            val formatter = DataFormatter()
            val rows = mutableListOf<List<String>>()

            if (uploadType == UploadType.DutyRoster) {
                val header = listOf("Sicil", "Rütbe", "Görevi", "Tipi", "Baş. Saati", "Bitiş Saati", "Araç", "Telsiz Kodu", "Görev Yeri")
                rows.add(header)
                val columnIndices = listOf(0, 3, 7, 8, 11, 12, 15, 18, 19) // A, D, H, I, L, M, P, S, T

                for (r in 3..sheet.lastRowNum) { // İlk 3 satırı atla
                    val row = sheet.getRow(r)
                    if (row == null || formatter.formatCellValue(row.getCell(0)).isBlank()) {
                        continue // Satır boşsa veya sicil boş ise atla
                    }
                    val cellData = columnIndices.map { index ->
                        val cell = row.getCell(index)
                        formatter.formatCellValue(cell).trim()
                    }
                    rows.add(cellData)
                }

                if (rows.size <= 1) {
                    listOf(listOf("Görev listesi formatına uygun veri bulunamadı."))
                } else {
                    rows
                }
            } else {
                val lastRow = sheet.lastRowNum
                for (r in 0..lastRow) {
                    val row = sheet.getRow(r) ?: continue
                    val cells = mutableListOf<String>()
                    val lastCell = row.lastCellNum.toInt().coerceAtLeast(0)
                    for (c in 0 until lastCell) {
                        val cell = row.getCell(c)
                        cells.add(formatter.formatCellValue(cell).trim())
                    }
                    rows.add(cells)
                }
                 if (rows.isNotEmpty()) rows else listOf(listOf("Önizleme gösterilemiyor, dosya boş."))
            }
        }
    } catch (e: Exception) {
        listOf(listOf("Excel dosyası okunamadı veya formatı bozuk: ${e.localizedMessage}"))
    } finally {
        ZipSecureFile.setMinInflateRatio(defaultRatio) // Limiti varsayılan değere geri yükle
    }
}

private fun columnLabels(count: Int): List<String> {
    fun toLetters(n: Int): String {
        var num = n
        val sb = StringBuilder()
        while (num >= 0) {
            sb.append('A' + (num % 26))
            num = num / 26 - 1
        }
        return sb.reverse().toString()
    }
    return List(count) { idx -> toLetters(idx) }
}

@Composable
private fun OptionCard(title: String, desc: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) AccentBlue.copy(alpha = 0.2f) else CardBg)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = TextWhite, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(desc, color = TextGray, fontSize = 12.sp)
        }
    }
}

@Composable
fun ExcelPreview(data: List<List<String>>) {
    Column {
        Text("Yüklenen Veri Önizlemesi", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Lütfen verilerin doğruluğunu kontrol edin ve onaylayın.", color = TextGray)
        Spacer(modifier = Modifier.height(16.dp))

        val header = data.firstOrNull() ?: emptyList()

        if (header.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBg)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                header.forEach {
                    Text(
                        text = it,
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .border(1.dp, TextGray.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
        ) {
            itemsIndexed(data.drop(1)) { _, rowData ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    rowData.forEach {
                        Text(
                            text = it,
                            color = TextGray,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
                HorizontalDivider(color = TextGray.copy(alpha = 0.3f))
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
