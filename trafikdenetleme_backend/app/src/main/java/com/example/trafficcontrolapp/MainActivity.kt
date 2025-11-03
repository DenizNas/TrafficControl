package com.example.trafficcontrolapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.trafficcontrolapp.data.AppDatabase
import com.example.trafficcontrolapp.data.UserRepository
import com.example.trafficcontrolapp.ui.theme.TrafficControlAppTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val username = intent.getStringExtra("username") ?: ""
        
        setContent {
            TrafficControlAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNav(
                        modifier = Modifier.padding(innerPadding),
                        initialUsername = username
                    )
                }
            }
        }
    }
}

private object Routes {
    const val Welcome = "welcome"
    const val Authorization = "authorization"
    const val Query = "query"
    const val Login = "login"
    const val Control = "control"
    const val PasswordSetup = "passwordSetup"
}

@Composable
private fun AppNav(
    modifier: Modifier = Modifier,
    initialUsername: String = ""
) {
    val navController = rememberNavController()
    var currentUser by remember { mutableStateOf(initialUsername) }
    
    NavHost(
        navController = navController,
        startDestination = if (initialUsername.isNotEmpty()) Routes.Welcome else Routes.Login,
        modifier = modifier
    ) {
        composable(Routes.Login) {
            LoginScreen(
                onLoggedIn = { userName ->
                    currentUser = userName
                    navController.navigate(Routes.Welcome)
                }
            )
        }
        composable(Routes.Welcome) {
            WelcomeScreen(
                userName = currentUser,
                onContinue = { navController.navigate(Routes.Authorization) },
                onSetPassword = { navController.navigate(Routes.PasswordSetup) }
            )
        }
        composable(Routes.Authorization) {
            AuthorizationScreen(
                onOpenQuery = { navController.navigate(Routes.Query) },
                onGoLogin = { navController.navigate(Routes.Login) }
            )
        }
        composable(Routes.Query) {
            QueryScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.Control) {
            ControlScreen()
        }
        composable(Routes.PasswordSetup) {
            PasswordSetupScreen(
                onSaved = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun YesNoWithText(
    question: String,
    modifier: Modifier = Modifier
) {
    var isYes by remember { mutableStateOf<Boolean?>(null) }
    var note by remember { mutableStateOf("") }

    Column(modifier = modifier) {
        Text(text = question)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            RowOption(
                selected = isYes == true,
                label = "Evet",
                onClick = { isYes = true }
            )
            RowOption(
                selected = isYes == false,
                label = "Hayır",
                onClick = { isYes = false }
            )
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Açıklama / Not") },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun RowOption(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = label)
    }
}

@Composable
private fun WelcomeScreen(
    userName: String = "",
    onContinue: () -> Unit, 
    onSetPassword: () -> Unit = {}
) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val repository = remember { UserRepository(database.userDao()) }
    
    var isAuthorized by remember { mutableStateOf(false) }
    var authorizationChecked by remember { mutableStateOf(false) }
    
    // Kullanıcı yetkilendirme durumunu kontrol et
    LaunchedEffect(userName) {
        if (userName.isNotEmpty()) {
            val user = repository.getUserByUsername(userName)
            isAuthorized = user?.isAuthorized ?: false
            authorizationChecked = true
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (userName.isNotEmpty()) "Hoşgeldin, $userName!" else "Karşılama",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )
        
        RegionTimeInfo()
        
        // Yetkilendirme durumu
        if (authorizationChecked) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isAuthorized) 
                        androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                    else 
                        androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isAuthorized) "✅ Yetkilendirme: Onaylandı" else "❌ Yetkilendirme: Beklemede",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (isAuthorized) 
                            "Denetim işlemlerini gerçekleştirebilirsiniz." 
                        else 
                            "Denetim yetkisi için yönetici onayı gereklidir.",
                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        
        YesNoWithText(question = "Sistemi kullanmaya hazır mısınız?")
        
        if (userName.isEmpty()) {
            Button(onClick = onSetPassword) { Text("Şifre Belirle") }
        }
        
        Button(onClick = onContinue) { 
            Text(if (isAuthorized) "Denetim Başlat" else "Devam") 
        }
    }
}

@Composable
private fun AuthorizationScreen(onOpenQuery: () -> Unit, onGoLogin: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Yetkilendirme")
        YesNoWithText(question = "Denetim yetkiniz var mı?")
        Button(onClick = onOpenQuery) { Text("Sorgu Sayfası") }
        Button(onClick = onGoLogin) { Text("Giriş Sayfasına Git") }
    }
}

@Composable
private fun QueryScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Sorgu")
        YesNoWithText(question = "Sorgu kriteri uygun mu?")
        Button(onClick = onBack) { Text("Geri") }
    }
}

@Composable
private fun LoginScreen(onLoggedIn: (String) -> Unit) {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val repository = remember { UserRepository(database.userDao()) }
    
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    
    // Demo kullanıcıları başlat
    LaunchedEffect(Unit) {
        repository.initializeDemoUsers()
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Giriş Yap", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Kullanıcı Adı") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Şifre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        TextButton(onClick = { passwordVisible = !passwordVisible }) {
                            Text(if (passwordVisible) "Gizle" else "Göster")
                        }
                    }
                )
                
                if (errorMessage.isNotEmpty()) {
                    Text(
                        text = errorMessage,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.error
                    )
                }
                
                Button(
                    onClick = {
                        if (username.isBlank() || password.isBlank()) {
                            errorMessage = "Kullanıcı adı ve şifre gerekli"
                        } else {
                            isLoading = true
                            errorMessage = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "Giriş yapılıyor..." else "Giriş Yap")
                }
            }
        }
        
        // Demo kullanıcı bilgileri
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Demo Kullanıcılar:", style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                Text("Admin: admin / admin123")
                Text("Denetimci: inspector / inspector123")
                Text("Kullanıcı: user / user123")
            }
        }
    }
    
    // Giriş işlemi
    LaunchedEffect(isLoading) {
        if (isLoading) {
            val user = repository.authenticateUser(username, password)
            if (user != null) {
                onLoggedIn(user.fullName)
            } else {
                errorMessage = "Kullanıcı adı veya şifre hatalı"
            }
            isLoading = false
        }
    }
}

@Composable
private fun ControlScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Denetim")
        YesNoWithText(question = "Denetim başlatılsın mı?")
    }
}

@Preview(showBackground = true)
@Composable
private fun WelcomePreview() {
    TrafficControlAppTheme {
        WelcomeScreen(
            userName = "Sistem Yöneticisi",
            onContinue = {}, 
            onSetPassword = {} 
        ) 
    }
}

@Composable
private fun RegionTimeInfo() {
    var now by remember { mutableStateOf(Date()) }
    // Live tick each second
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = Date()
        }
    }

    val locale = Locale.getDefault()
    val region = locale.displayCountry.ifBlank { locale.displayLanguage }
    val currentTimeZone = TimeZone.getDefault()
    val tzName = currentTimeZone.id
    val timeFormatter = remember(locale, currentTimeZone) {
        SimpleDateFormat("dd.MM.yyyy HH:mm:ss", locale).apply {
            timeZone = currentTimeZone
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = "Bölge: $region")
        Text(text = "Zaman Dilimi: $tzName")
        Text(text = "Tarih/Saat: ${timeFormatter.format(now)}")
    }
}

@Composable
private fun PasswordSetupScreen(onSaved: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    val minLen = 6
    val isMatch = password.isNotEmpty() && password == confirm
    val isLongEnough = password.length >= minLen
    val canSave = isMatch && isLongEnough

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Şifre Belirleme")
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Şifre (min $minLen karakter)") }
        )
        OutlinedTextField(
            value = confirm,
            onValueChange = { confirm = it },
            label = { Text("Şifre (Tekrar)") }
        )
        if (!isLongEnough && password.isNotEmpty()) {
            Text(text = "Şifre en az $minLen karakter olmalı")
        }
        if (confirm.isNotEmpty() && !isMatch) {
            Text(text = "Şifreler uyuşmuyor")
        }
        Button(onClick = onSaved, enabled = canSave) { Text("Kaydet") }
    }
}