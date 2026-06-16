package com.beyondbybsi.app

import android.content.ContentValues
import android.content.Intent
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beyondbybsi.app.data.local.TransactionEntity
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

private val ActivityTeal = Color(0xFF00AAA5)

private enum class ActivityPage { List, FilterResult, Receipt }
private enum class ActivityType { Donation, Transfer, Wallet, Qris }

private data class ActivityItem(
    val date: String,
    val title: String,
    val information: String,
    val amount: String,
    val successful: Boolean,
    val type: ActivityType
)

private val decemberActivities = listOf(
    ActivityItem("24 Desember 2024", "Donasi", "Pondok As-Salam | 90870...", "-Rp100.000", true, ActivityType.Donation),
    ActivityItem("23 Desember 2024", "Transfer", "BRI | 908708764567", "-Rp102.500", true, ActivityType.Transfer),
    ActivityItem("23 Desember 2024", "E-Wallet", "GoPay | 08765431344", "-Rp16.000", false, ActivityType.Wallet),
    ActivityItem("23 Desember 2024", "Pembayaran QRIS", "DINNCAFE | 737372828...", "-Rp90.000", true, ActivityType.Qris),
    ActivityItem("23 Desember 2024", "E-Wallet", "GoPay | 0887654211888", "-Rp51.000", true, ActivityType.Wallet)
)

private val octoberActivities = listOf(
    ActivityItem("29 Oktober 2024", "Transfer", "BRI | 908708764567", "-Rp102.500", true, ActivityType.Transfer),
    ActivityItem("29 Oktober 2024", "E-Wallet", "Shopeepay | 087767890...", "-Rp30.000", true, ActivityType.Wallet),
    ActivityItem("28 Oktober 2024", "Transfer", "BSI | 8866229937", "-Rp100.000", false, ActivityType.Transfer),
    ActivityItem("20 Oktober 2024", "Transfer", "BSI | 8866229937", "-Rp100.000", true, ActivityType.Transfer),
    ActivityItem("20 Oktober 2024", "Transfer", "BSI | 8866229937", "-Rp100.000", false, ActivityType.Transfer),
    ActivityItem("15 Oktober 2024", "Pembayaran QRIS", "FORDO | 00998877", "-Rp70.500", true, ActivityType.Qris)
)

@Composable
fun ActivityScreen(
    onHome: () -> Unit,
    onMutation: () -> Unit,
    onQris: () -> Unit,
    onProfile: () -> Unit
) {
    val storedTransactions by remember { ByondServices.repository.transactions }.collectAsState(initial = emptyList())
    val databaseActivities = storedTransactions.map { it.toActivityItem() }
    var page by remember { mutableStateOf(ActivityPage.List) }
    var month by remember { mutableStateOf("Desember") }
    var filterOpen by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<ActivityItem?>(null) }

    BackHandler {
        when {
            filterOpen -> filterOpen = false
            page != ActivityPage.List -> page = ActivityPage.List
            else -> onHome()
        }
    }

    when (page) {
        ActivityPage.List -> ActivityList(
            month = month,
            items = activityItemsForMonth(month, databaseActivities.ifEmpty { decemberActivities + octoberActivities }),
            onMonth = { month = it },
            onFilter = { filterOpen = true },
            onSelect = {
                selected = it
                loading = true
            },
            onHome = onHome,
            onMutation = onMutation,
            onQris = onQris,
            onProfile = onProfile
        )
        ActivityPage.FilterResult -> FilterResultScreen(
            onBack = { page = ActivityPage.List },
            onSelect = {
                selected = it
                loading = true
            }
        )
        ActivityPage.Receipt -> ReceiptDetailScreen(requireNotNull(selected)) {
            page = ActivityPage.List
        }
    }

    if (filterOpen) {
        ActivityFilterSheet(
            october = month == "Oktober",
            onDismiss = { filterOpen = false },
            onApply = {
                month = "Oktober"
                filterOpen = false
                loading = true
                selected = null
            }
        )
    }
    if (loading) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .72f)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color.White)
                Text("Memproses transaksi...", color = Color.White, modifier = Modifier.padding(top = 16.dp))
            }
        }
        LaunchedEffect(selected) {
            delay(900)
            loading = false
            page = if (selected == null) ActivityPage.FilterResult else ActivityPage.Receipt
        }
    }
}

private fun activityItemsForMonth(month: String, items: List<ActivityItem>): List<ActivityItem> =
    when (month) {
        "Oktober" -> items.filter { it.date.contains("Oktober", ignoreCase = true) }
        "November" -> items.filter { it.date.contains("November", ignoreCase = true) }
        else -> items.filterNot {
            it.date.contains("Oktober", ignoreCase = true) || it.date.contains("November", ignoreCase = true)
        }
    }

@Composable
private fun ActivityList(
    month: String,
    items: List<ActivityItem>,
    onMonth: (String) -> Unit,
    onFilter: () -> Unit,
    onSelect: (ActivityItem) -> Unit,
    onHome: () -> Unit,
    onMutation: () -> Unit,
    onQris: () -> Unit,
    onProfile: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Color(0xFFF8F9F9))) {
        Column(Modifier.fillMaxSize()) {
            ActivityTopBar("Aktivitas")
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(16.dp, 14.dp, 16.dp, 8.dp)) {
                Text("Riwayat Transaksi", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.FilterAlt, "Filter", modifier = Modifier.size(25.dp).clickable(onClick = onFilter))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)
            ) {
                listOf("Oktober", "November", "Desember").forEach {
                    Surface(
                        color = if (month == it) ActivityTeal else Color(0xFFF4F4F4),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (month == it) ActivityTeal else Color(0xFFE2E2E2)),
                        modifier = Modifier.width(120.dp).clickable { onMonth(it) }
                    ) {
                        Text(it, color = if (month == it) Color.White else Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }
            HorizontalDivider(Modifier.padding(16.dp), color = Color(0xFFEAEAEA))
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)) {
                items.forEachIndexed { index, item ->
                    if (index == 0 || items[index - 1].date != item.date) {
                        item { Text(item.date, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(16.dp, 7.dp)) }
                    }
                    item { ActivityRow(item, onSelect) }
                }
            }
        }
        ActivityBottomBar(onHome, onMutation, onQris, onProfile, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun ActivityRow(item: ActivityItem, onSelect: (ActivityItem) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().clickable { onSelect(item) }.background(Color.White).padding(horizontal = 22.dp, vertical = 10.dp)
    ) {
        Surface(color = if (item.successful) Color(0xFFE5F5F3) else Color(0xFFEEEEEE), shape = CircleShape, modifier = Modifier.size(46.dp)) {
            Icon(activityIcon(item.type), null, tint = if (item.successful) ActivityTeal else Color.Gray, modifier = Modifier.padding(12.dp))
        }
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(item.title, fontWeight = FontWeight.SemiBold)
            Text(item.information, color = Color.Gray, fontSize = 12.sp, maxLines = 1)
            Text(if (item.successful) "Berhasil" else "Gagal", color = if (item.successful) ActivityTeal else Color.Gray, fontSize = 12.sp)
        }
        Text(item.amount, fontWeight = FontWeight.Bold, color = if (item.successful) Color.Black else Color.Gray)
    }
}

@Composable
private fun ActivityFilterSheet(october: Boolean, onDismiss: () -> Unit, onApply: () -> Unit) {
    var failed by remember { mutableStateOf(october) }
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .68f)).clickable(onClick = onDismiss))
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().clickable {}
        ) {
            Column(Modifier.navigationBarsPadding().padding(16.dp)) {
                Text("Filter Transaksi", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                FilterBox("Cari penerima disini")
                Text("Periode", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilterBox(if (october) "01 Okt 2024" else "01 Des 2024", Modifier.weight(1f))
                    Text("–", modifier = Modifier.padding(horizontal = 8.dp))
                    FilterBox(if (october) "29 Okt 2024" else "29 Des 2024", Modifier.weight(1f))
                }
                Text("Sumber Dana", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                FilterBox("Easy Mudharabah | ******287")
                Text("Jenis Transaksi", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                FilterBox("Semua")
                Text("Status Transaksi", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    listOf("Semua", "Berhasil", "Gagal").forEach {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (failed && it == "Gagal") ActivityTeal else Color.LightGray),
                            modifier = Modifier.weight(1f).clickable { failed = it == "Gagal" }
                        ) { Text(it, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 12.dp)) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 38.dp, vertical = 22.dp)) {
                    Button(onClick = { failed = false }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F1F1), contentColor = Color.Black), modifier = Modifier.weight(1f)) { Text("Reset") }
                    Button(onClick = onApply, enabled = failed, colors = ButtonDefaults.buttonColors(containerColor = ActivityTeal), modifier = Modifier.weight(1f)) { Text("Terapkan") }
                }
            }
        }
    }
}

@Composable
private fun FilterBox(text: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(13.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)), modifier = modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(text, modifier = Modifier.padding(14.dp), maxLines = 1)
    }
}

@Composable
private fun FilterResultScreen(onBack: () -> Unit, onSelect: (ActivityItem) -> Unit) {
    val failedItems = octoberActivities.filter { !it.successful }
    Column(Modifier.fillMaxSize().background(Color.White)) {
        ActivityTopBar("Filter Transaksi", onBack)
        Text("Hasil Pencarian", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(16.dp))
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Color(0xFFEAEAEA))
        failedItems.forEach { item ->
            Text(item.date, color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 4.dp))
            ActivityRow(item, onSelect)
        }
    }
}

@Composable
private fun ReceiptDetailScreen(item: ActivityItem, onBack: () -> Unit) {
    val context = LocalContext.current
    val isTransfer = item.type == ActivityType.Transfer
    val isWallet = item.type == ActivityType.Wallet
    val amount = when {
        isTransfer -> "Rp102.500"
        isWallet -> "Rp51.000"
        else -> "Rp90.000"
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF7F8F8))) {
        ActivityTopBar("Detail Resi", onBack)
        Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Text(amount, color = ActivityTeal, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("✓  Alhamdulillah, transaksi berhasil", fontSize = 16.sp)
                Text("11 Desember 2024, 21:10 WIB", color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                ReceiptLine("Penerima", if (isTransfer) "Bondan Nura" else if (isWallet) "CarlitaAmanda" else "Nama Merchant")
                ReceiptLine(if (item.type == ActivityType.Qris) "Lokasi Merchant" else "Rekening", if (isTransfer) "BRI - 9087087645670" else if (isWallet) "GoPay | 0887654211888" else "DINNCAFE • Yogyakarta")
                ReceiptLine("Sumber Dana", "Carlita Amanda\nBSI - XXXXXX3287")
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                ReceiptLine("Nomor Transaksi", "FT24190K999J")
                ReceiptLine("Jenis Transaksi", if (isTransfer) "Transfer BI Fast" else if (isWallet) "Top-up E-Wallet" else "QRIS Bayar")
                ReceiptLine("Nominal", if (isTransfer) "Rp100.000" else if (isWallet) "Rp50.000" else "Rp90.000")
                ReceiptLine("Biaya Admin", if (item.type == ActivityType.Qris) "-" else if (isTransfer) "Rp2.500" else "Rp1.000")
                Text("Terima kasih telah menggunakan BYOND.", color = Color.LightGray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 24.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 18.dp)) {
            Button(
                onClick = {
                    val text = "Detail Resi BYOND\n${item.title}\n$amount\n${item.information}\nBerhasil"
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }, "Bagikan resi"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEAEAEA), contentColor = Color.Black)
            ) { Icon(Icons.Default.Share, null); Text("Bagikan", modifier = Modifier.padding(start = 8.dp)) }
            Button(
                onClick = {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, "Resi_BYOND_${System.currentTimeMillis()}.txt")
                        put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/BYOND")
                    }
                    context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)?.let { uri ->
                        context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                            it.write("Detail Resi BYOND\n${item.title}\n$amount\n${item.information}\nStatus: Berhasil")
                        }
                    }
                    Toast.makeText(context, "Resi berhasil diunduh", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ActivityTeal)
            ) { Icon(Icons.Default.Download, null); Text("Unduh", modifier = Modifier.padding(start = 8.dp)) }
        }
    }
}

@Composable
private fun ReceiptLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 13.dp)) {
        Text(label, color = Color.Gray)
        Spacer(Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1.7f), maxLines = 2)
    }
}

@Composable
private fun ActivityTopBar(title: String, onBack: (() -> Unit)? = null) {
    Box(Modifier.fillMaxWidth().background(Color(0xFF438F8B)).statusBarsPadding().height(62.dp)) {
        if (onBack != null) {
            Surface(color = Color.White.copy(alpha = .2f), shape = CircleShape, modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp).size(40.dp).clickable(onClick = onBack)) {
                Icon(Icons.Default.ArrowBack, "Kembali", tint = Color.White, modifier = Modifier.padding(9.dp))
            }
        }
        Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun ActivityBottomBar(onHome: () -> Unit, onMutation: () -> Unit, onQris: () -> Unit, onProfile: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().height(118.dp).navigationBarsPadding()) {
        Surface(
            color = Color.White,
            shadowElevation = 10.dp,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(86.dp)
        ) {
            Row(horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxSize()) {
                ActivityBottomItem(Icons.Default.Home, "Beranda", false, onHome)
                ActivityBottomItem(Icons.Default.Description, "Mutasi", false, onMutation)
                Spacer(Modifier.width(70.dp))
                ActivityBottomItem(Icons.Default.ReceiptLong, "Aktivitas", true, {})
                ActivityBottomItem(Icons.Default.Person, "Profil", false, onProfile)
            }
        }
        Surface(
            color = ActivityTeal,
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
private fun ActivityBottomItem(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Icon(icon, label, tint = if (selected) ActivityTeal else Color.Gray)
        Text(label, color = if (selected) ActivityTeal else Color.Gray, fontSize = 11.sp)
    }
}

private fun activityIcon(type: ActivityType): ImageVector = when (type) {
    ActivityType.Donation -> Icons.Default.GridView
    ActivityType.Transfer -> Icons.Default.Send
    ActivityType.Wallet -> Icons.Default.AccountBalanceWallet
    ActivityType.Qris -> Icons.Default.QrCodeScanner
}

private fun TransactionEntity.toActivityItem(): ActivityItem =
    ActivityItem(
        date = dateLabel,
        title = title,
        information = note.ifBlank { "$channelName | $accountOrPhone" },
        amount = "-Rp${amount.activityRupiah()}",
        successful = status == "SUCCESS",
        type = when (type) {
            "TRANSFER" -> ActivityType.Transfer
            "EWALLET" -> ActivityType.Wallet
            "QRIS" -> ActivityType.Qris
            else -> ActivityType.Donation
        }
    )

private fun Long.activityRupiah(): String =
    NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)
