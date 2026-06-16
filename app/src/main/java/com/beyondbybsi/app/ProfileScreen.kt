package com.beyondbybsi.app

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val ProfileTeal = Color(0xFF00AAA5)

@Composable
fun ProfileScreen(onHome: () -> Unit, onMutation: () -> Unit, onQris: () -> Unit, onActivity: () -> Unit) {
    var accountOpen by remember { mutableStateOf(false) }
    BackHandler {
        if (accountOpen) accountOpen = false else onHome()
    }
    if (accountOpen) {
        AccountInformationScreen { accountOpen = false }
    } else {
        ProfileMain(onHome, onMutation, onQris, onActivity) { accountOpen = true }
    }
}

@Composable
private fun ProfileMain(onHome: () -> Unit, onMutation: () -> Unit, onQris: () -> Unit, onActivity: () -> Unit, onAccount: () -> Unit) {
    var fingerprint by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Box(Modifier.fillMaxSize().background(Color(0xFFFAFAFA))) {
        LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)) {
            item { ProfileHeader("Profil Pengguna") }
            item { ProfileSection("Pengaturan Akun", listOf(
                ProfileMenu("Informasi Akun", Icons.Default.AccountCircle, onAccount),
                ProfileMenu("Kelola Kartu", Icons.Default.CreditCard),
                ProfileMenu("Sumber Dana", Icons.Default.Wallet),
                ProfileMenu("Atur Fast Menu", Icons.Default.QrCodeScanner)
            )) }
            item {
                Text("Keamanan dan Privasi", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555), modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE6E6E6)), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Column {
                        ProfileRow(ProfileMenu("Ubah PIN Transaksi", Icons.Default.Password))
                        ProfileRow(ProfileMenu("Ubah Kata Sandi (Login)", Icons.Default.Lock))
                        ProfileRow(ProfileMenu("Autentikasi Dua Faktor (2FA)", Icons.Default.Security))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            Icon(Icons.Default.Fingerprint, null, tint = Color.Gray)
                            Text("Autentikasi Sidik Jari", modifier = Modifier.padding(start = 14.dp).weight(1f))
                            Switch(checked = fingerprint, onCheckedChange = { fingerprint = it }, colors = SwitchDefaults.colors(checkedTrackColor = ProfileTeal))
                        }
                    }
                }
            }
            item { ProfileSection("Informasi", listOf(
                ProfileMenu("Tentang BYOND by BSI", Icons.Default.Info),
                ProfileMenu("Info Kurs", Icons.Default.Description),
                ProfileMenu("Reset Dummy Data", Icons.Default.RestartAlt) {
                    scope.launch {
                        ByondServices.repository.resetDummyData()
                        Toast.makeText(context, "Dummy data dikembalikan ke awal", Toast.LENGTH_SHORT).show()
                    }
                }
            )) }
        }
        ProfileBottomBar(onHome, onMutation, onQris, onActivity, Modifier.align(Alignment.BottomCenter))
    }
}

private data class ProfileMenu(val label: String, val icon: ImageVector, val onClick: () -> Unit = {})

@Composable
private fun ProfileSection(title: String, menus: List<ProfileMenu>) {
    Column {
        Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555), modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE6E6E6)), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Column { menus.forEach { ProfileRow(it) } }
        }
    }
}

@Composable
private fun ProfileRow(menu: ProfileMenu) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(onClick = menu.onClick).padding(14.dp)) {
        Icon(menu.icon, null, tint = Color.Gray, modifier = Modifier.size(22.dp))
        Text(menu.label, modifier = Modifier.padding(start = 14.dp).weight(1f))
        Icon(Icons.Default.KeyboardArrowRight, null, tint = Color.Gray)
    }
    HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = Color(0xFFE2E2E2))
}

@Composable
private fun AccountInformationScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Box(Modifier.fillMaxWidth().height(170.dp).background(Color(0xFF438F8B)).statusBarsPadding()) {
            Surface(color = Color.White.copy(alpha = .2f), shape = CircleShape, modifier = Modifier.padding(14.dp).size(40.dp).clickable(onClick = onBack)) {
                Icon(Icons.Default.ArrowBack, "Kembali", tint = Color.White, modifier = Modifier.padding(9.dp))
            }
            Text("Informasi Akun", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
            Surface(color = Color(0xFFDCECEA), shape = CircleShape, modifier = Modifier.align(Alignment.BottomCenter).size(90.dp)) {
                Icon(Icons.Default.Person, null, tint = Color(0xFF39736E), modifier = Modifier.padding(18.dp))
            }
        }
        Text("Detail Informasi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555), modifier = Modifier.padding(16.dp, 18.dp, 16.dp, 6.dp))
        AccountInfoRow(Icons.Default.Person, "Nama", "Carlita Amanda")
        AccountInfoRow(Icons.Default.Email, "Email", "carlitaAmanda@gmail.com")
        AccountInfoRow(Icons.Default.Phone, "Nomor Telepon", "08898276272890")
        AccountInfoRow(Icons.Default.Smartphone, "Perangkat", "Android 77")
        AccountInfoRow(Icons.Default.Info, "Versi Aplikasi", "2.0")
    }
}

@Composable
private fun AccountInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 11.dp)) {
        Icon(icon, null, tint = Color.Gray, modifier = Modifier.size(22.dp))
        Column(Modifier.padding(start = 16.dp).weight(1f)) {
            Text(label, color = Color.Gray, fontSize = 12.sp)
            Text(value, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
    }
    HorizontalDivider(Modifier.padding(start = 64.dp, end = 32.dp), color = Color(0xFFDADADA))
}

@Composable
private fun ProfileHeader(title: String) {
    Box(Modifier.fillMaxWidth().background(Color(0xFF438F8B), RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)).statusBarsPadding().height(70.dp)) {
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun ProfileBottomBar(onHome: () -> Unit, onMutation: () -> Unit, onQris: () -> Unit, onActivity: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(118.dp).navigationBarsPadding()) {
        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(86.dp)
        ) {
            Row(horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                ProfileBottomItem(Icons.Default.Home, "Beranda", false, onHome)
                ProfileBottomItem(Icons.Default.Description, "Mutasi", false, onMutation)
                Spacer(Modifier.width(70.dp))
                ProfileBottomItem(Icons.Default.ReceiptLong, "Aktivitas", false, onActivity)
                ProfileBottomItem(Icons.Default.Person, "Profil", true, {})
            }
        }
        Surface(
            color = ProfileTeal,
            shape = CircleShape,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-10).dp)
                .size(58.dp)
                .clickable(onClick = onQris)
        ) {
            Image(
                painter = painterResource(R.drawable.logo_qris),
                contentDescription = "QRIS",
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun ProfileBottomItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, label, tint = if (selected) ProfileTeal else Color.Gray)
        Text(label, color = if (selected) ProfileTeal else Color.Gray, fontSize = 11.sp)
    }
}
