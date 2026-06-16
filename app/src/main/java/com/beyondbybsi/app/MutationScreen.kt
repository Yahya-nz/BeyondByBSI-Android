package com.beyondbybsi.app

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beyondbybsi.app.data.local.TransactionEntity
import java.text.NumberFormat
import java.util.Locale

private val MutationTeal = Color(0xFF00AAA5)

private data class MutationItem(
    val date: String,
    val title: String,
    val destination: String,
    val amount: String,
    val time: String,
    val incoming: Boolean = false
)

private val mutationItems = listOf(
    MutationItem("24 Desember 2024", "Donasi", "ke Pondok As-Salam | 9908...", "-Rp100.000", "09:18:13 WIB"),
    MutationItem("23 Desember 2024", "Transfer", "ke BRI | 908708764567", "-Rp102.500", "20:09:20 WIB"),
    MutationItem("23 Desember 2024", "Pembayaran QRIS", "ke DINNCAFE | 73737289...", "-Rp90.000", "13:12:13 WIB"),
    MutationItem("23 Desember 2024", "E-Wallet", "ke Shopeepay | 087767899...", "-Rp51.000", "10:17:00 WIB"),
    MutationItem("23 Desember 2024", "Transfer", "ke BSI | 8866229937", "-Rp100.000", "19:00:20 WIB"),
    MutationItem("23 Desember 2024", "Transfer Masuk", "ke BSI | 8866229937", "+Rp21.000", "18:56:00 WIB", true),
    MutationItem("23 Desember 2024", "Pembayaran QRIS", "ke Marugame | 999000028...", "-Rp94.000", "17:12:13 WIB")
)

@Composable
fun MutationScreen(
    onHome: () -> Unit,
    onQris: () -> Unit,
    onActivity: () -> Unit,
    onProfile: () -> Unit
) {
    val storedTransactions by remember { ByondServices.repository.transactions }.collectAsState(initial = emptyList())
    val mutations = storedTransactions.map { it.toMutationItem() }.ifEmpty { mutationItems }
    var statementOpen by remember { mutableStateOf(false) }
    BackHandler {
        if (statementOpen) statementOpen = false else onHome()
    }
    if (statementOpen) {
        StatementScreen(onBack = { statementOpen = false })
    } else {
        MutationList(
            items = mutations,
            onHome = onHome,
            onQris = onQris,
            onActivity = onActivity,
            onProfile = onProfile,
            onStatement = { statementOpen = true }
        )
    }
}

@Composable
private fun MutationList(
    items: List<MutationItem>,
    onHome: () -> Unit,
    onQris: () -> Unit,
    onActivity: () -> Unit,
    onProfile: () -> Unit,
    onStatement: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0xFFF8F9F9))) {
        Column(Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF438F8B))
                    .statusBarsPadding()
                    .height(58.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(Modifier.weight(1f))
                Text("Mutasi", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Surface(
                    color = Color.White.copy(alpha = .16f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.clickable(onClick = onStatement)
                ) {
                    Text("e-Statement", color = Color.White, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
            Text("Mutasi Transaksi", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MutationTeal),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text("Easy Mudharabah | ******287", fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.KeyboardArrowDown, null)
                    }
                }
                Surface(
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MutationTeal),
                    color = Color.White,
                    modifier = Modifier.padding(start = 8.dp).size(44.dp)
                ) {
                    Icon(Icons.Default.FilterAlt, "Filter", tint = MutationTeal, modifier = Modifier.padding(10.dp))
                }
            }
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 105.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items.forEachIndexed { index, item ->
                    if (index == 0 || items[index - 1].date != item.date) {
                        item {
                            Text(item.date, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                        }
                    }
                    item { MutationRow(item) }
                }
            }
        }
        MutationBottomBar(onHome, onQris, onActivity, onProfile, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun MutationRow(item: MutationItem) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Icon(
            if (item.incoming) Icons.Default.Download else Icons.Default.Upload,
            null,
            tint = if (item.incoming) MutationTeal else Color(0xFFD7194B),
            modifier = Modifier.size(20.dp)
        )
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(item.title, fontWeight = FontWeight.SemiBold)
            Text(item.destination, color = Color.Gray, fontSize = 12.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(item.amount, color = if (item.incoming) MutationTeal else Color.Black, fontWeight = FontWeight.Bold)
            Text(item.time, color = Color.LightGray, fontSize = 9.sp)
        }
    }
}

@Composable
private fun StatementScreen(onBack: () -> Unit) {
    var downloaded by remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().padding(horizontal = 16.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(68.dp)) {
            Surface(
                color = Color(0xFFF2F2F2),
                shape = CircleShape,
                modifier = Modifier.align(Alignment.CenterStart).size(42.dp).clickable(onClick = onBack)
            ) { Icon(Icons.Default.ArrowBack, "Kembali", modifier = Modifier.padding(9.dp)) }
            Text("e-Statement", fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
            color = Color.White,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp, 12.dp)) {
                Text("Easy Mudharabah | ******287", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                Icon(Icons.Default.KeyboardArrowDown, null)
            }
        }
        Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
            Surface(color = Color(0xFFDCECE9), shape = RoundedCornerShape(24.dp), modifier = Modifier.size(180.dp, 130.dp)) {
                Icon(Icons.Default.Description, null, tint = Color(0xFF376E69), modifier = Modifier.padding(36.dp))
            }
        }
        Text("Pilih e-Statement Anda", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Pilih periode di bawah untuk unduh laporan Anda.", fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 22.dp)) {
            StatementChoice("Desember 2024", Modifier.weight(1f))
            StatementChoice("PDF", Modifier.weight(.45f))
        }
        Button(
            onClick = { downloaded = true },
            colors = ButtonDefaults.buttonColors(containerColor = MutationTeal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp)
        ) {
            Icon(Icons.Default.Download, null, modifier = Modifier.size(18.dp))
            Text("Unduh", modifier = Modifier.padding(start = 12.dp))
        }
        if (downloaded) {
            Text("Laporan Desember 2024 berhasil diunduh", color = MutationTeal, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp))
        }
        Spacer(Modifier.height(120.dp).navigationBarsPadding())
    }
}

@Composable
private fun StatementChoice(label: String, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MutationTeal),
        color = Color.White,
        modifier = modifier
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(label, color = MutationTeal, modifier = Modifier.weight(1f))
            Icon(Icons.Default.KeyboardArrowDown, null, tint = MutationTeal)
        }
    }
}

@Composable
private fun MutationBottomBar(
    onHome: () -> Unit,
    onQris: () -> Unit,
    onActivity: () -> Unit,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth().height(118.dp).navigationBarsPadding()) {
        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(86.dp)
        ) {
            Row(horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                MutationBottomItem(Icons.Default.Home, "Beranda", false, onHome)
                MutationBottomItem(Icons.Default.Description, "Mutasi", true, {})
                Spacer(Modifier.width(70.dp))
                MutationBottomItem(Icons.Default.ReceiptLong, "Aktivitas", false, onActivity)
                MutationBottomItem(Icons.Default.Person, "Profil", false, onProfile)
            }
        }
        Surface(
            color = MutationTeal,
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
private fun MutationBottomItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, label, tint = if (selected) MutationTeal else Color.Gray)
        Text(label, fontSize = 11.sp, color = if (selected) MutationTeal else Color.Gray)
    }
}

private fun TransactionEntity.toMutationItem(): MutationItem =
    MutationItem(
        date = dateLabel,
        title = title,
        destination = "ke $channelName | $accountOrPhone",
        amount = "-Rp${amount.mutationRupiah()}",
        time = timeLabel,
        incoming = false
    )

private fun Long.mutationRupiah(): String =
    NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)
