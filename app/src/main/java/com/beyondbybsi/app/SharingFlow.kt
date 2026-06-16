package com.beyondbybsi.app

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beyondbybsi.app.data.local.CampaignEntity
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

private val ShareTeal = Color(0xFF00AAA5)
private val ShareGray = Color(0xFF888888)
private const val SHARE_PIN = "112233"

private enum class SharePage { Home, Campaign, Amount, Pin, Receipt }
private enum class ShareOverlay { Confirmation, Loading }

@Composable
fun SharingFlow(
    startWithInfaq: Boolean = false,
    initialAmount: String = "",
    onBack: () -> Unit,
    onReceiptHome: () -> Unit
) {
    var page by remember { mutableStateOf(if (startWithInfaq) SharePage.Amount else SharePage.Home) }
    var overlay by remember { mutableStateOf<ShareOverlay?>(null) }
    var isInfaq by remember { mutableStateOf(startWithInfaq) }
    var amount by remember { mutableStateOf(initialAmount) }

    BackHandler {
        when {
            overlay != null -> overlay = null
            page == SharePage.Home -> onBack()
            page == SharePage.Campaign -> page = SharePage.Home
            page == SharePage.Amount && !isInfaq -> page = SharePage.Campaign
            page == SharePage.Amount -> page = SharePage.Home
            page == SharePage.Pin -> page = SharePage.Amount
            else -> onReceiptHome()
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (page) {
            SharePage.Home -> SharingHome(
                onBack = onBack,
                onCampaign = {
                    isInfaq = false
                    page = SharePage.Campaign
                },
                onInfaq = {
                    isInfaq = true
                    amount = ""
                    page = SharePage.Amount
                }
            )
            SharePage.Campaign -> CampaignScreen(
                onBack = { page = SharePage.Home },
                onDonate = {
                    isInfaq = false
                    amount = ""
                    page = SharePage.Amount
                }
            )
            SharePage.Amount -> ShareAmountScreen(
                isInfaq = isInfaq,
                amount = amount,
                onAmountChange = { amount = it.filter(Char::isDigit).take(12) },
                onBack = { page = if (isInfaq) SharePage.Home else SharePage.Campaign },
                onContinue = { overlay = ShareOverlay.Confirmation }
            )
            SharePage.Pin -> SharePin(
                onBack = { page = SharePage.Amount },
                onSuccess = { overlay = ShareOverlay.Loading }
            )
            SharePage.Receipt -> ShareReceipt(
                isInfaq = isInfaq,
                amount = amount.toLongOrNull() ?: 0L,
                onHome = onReceiptHome
            )
        }

        when (overlay) {
            ShareOverlay.Confirmation -> ShareConfirmation(
                isInfaq = isInfaq,
                amount = amount.toLongOrNull() ?: 0L,
                onDismiss = { overlay = null },
                onContinue = {
                    overlay = null
                    page = SharePage.Pin
                }
            )
            ShareOverlay.Loading -> ShareLoading {
                overlay = null
                page = SharePage.Receipt
            }
            null -> Unit
        }
    }
}

@Composable
private fun SharingHome(onBack: () -> Unit, onCampaign: () -> Unit, onInfaq: () -> Unit) {
    val campaigns by remember { ByondServices.repository.campaigns }.collectAsState(initial = emptyList())
    val visibleCampaigns = campaigns.ifEmpty {
        listOf(
            CampaignEntity("fallback-pondok", "Donasi", "Berbagi bersama Pondok As-Salam", "BSI Maslahat", 1_500_000, 3_000_000, "campaign_pondok_as_salam"),
            CampaignEntity("fallback-ulurkan", "Infaq", "Ulurkan Tangan untuk Sesama", "BSI Maslahat", 15_000_000, 20_000_000, "campaign_ulurkan_tangan")
        )
    }
    Column(Modifier.fillMaxSize().background(Color.White)) {
        ShareHeader("Berbagi", onBack)
        Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            ShareCategory("Zakat", R.drawable.share_zakat) {}
            ShareCategory("Infaq", R.drawable.share_infaq, onInfaq)
            ShareCategory("Wakaf", R.drawable.share_wakaf) {}
            ShareCategory("Donasi", R.drawable.share_donasi, onCampaign)
        }
        HorizontalDivider(thickness = 8.dp, color = Color(0xFFF7F7F7))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Text("Aksi Terpilih", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555))
            Spacer(Modifier.weight(1f))
            Text("Lihat Semua >", color = ShareGray)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            visibleCampaigns.forEach { campaign ->
                CampaignCard(
                    title = campaign.title,
                    image = campaign.drawableRes(),
                    collected = "Rp${campaign.collectedAmount.shareRupiah()}",
                    target = "Rp${campaign.targetAmount.shareRupiah()}",
                    progress = (campaign.collectedAmount.toFloat() / campaign.targetAmount).coerceIn(0f, 1f),
                    onClick = onCampaign
                )
            }
        }
        HorizontalDivider(Modifier.padding(top = 18.dp), thickness = 8.dp, color = Color(0xFFF7F7F7))
        Text("Riwayat Berbagi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555), modifier = Modifier.padding(16.dp))
        OutlinedTextField(
            value = "",
            onValueChange = {},
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Cari penerima disini") },
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(52.dp)
        )
        ShareHistory("Donasi", "Pondok As-Salam | 99021...", "Rp100.000", R.drawable.share_donasi)
        ShareHistory("Infaq", "BAZNAS", "Rp10.000", R.drawable.share_infaq)
        ShareHistory("Infaq", "BAZNAS", "Rp50.000", R.drawable.share_infaq)
    }
}

@Composable
private fun ShareCategory(label: String, icon: Int, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick)) {
        Surface(color = Color(0xFFEAF7F6), shape = CircleShape, shadowElevation = 2.dp, modifier = Modifier.size(58.dp)) {
            Image(painterResource(icon), label, modifier = Modifier.padding(17.dp))
        }
        Text(label, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun CampaignCard(title: String, image: Int, collected: String, target: String, progress: Float, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD6D6D6)),
        modifier = Modifier.width(250.dp).clickable(onClick = onClick)
    ) {
        Column {
            Image(painterResource(image), title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(96.dp))
            Text(title, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(7.dp).background(Color(0xFFD6EEEC), CircleShape)) {
                Box(Modifier.fillMaxWidth(progress).height(7.dp).background(ShareTeal, CircleShape))
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                Column {
                    Text(collected, color = ShareTeal)
                    Text("terkumpul dari $target", fontSize = 10.sp)
                }
                Spacer(Modifier.weight(1f))
                Surface(color = ShareTeal, shape = CircleShape) {
                    Text("Donasi", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp))
                }
            }
        }
    }
}

@Composable
private fun ShareHistory(title: String, subtitle: String, amount: String, icon: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 10.dp)) {
        Surface(color = Color(0xFFEAF7F6), shape = CircleShape, modifier = Modifier.size(44.dp)) {
            Image(painterResource(icon), null, modifier = Modifier.padding(12.dp))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, color = ShareGray, fontSize = 13.sp)
            Text("Berhasil", color = ShareTeal, fontSize = 13.sp)
        }
        Spacer(Modifier.weight(1f))
        Text(amount, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CampaignScreen(onBack: () -> Unit, onDonate: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        ShareHeader("Aksi Terpilih", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text("Berbagi bersama Pondok As-Salam", fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp))
            Image(
                painterResource(R.drawable.campaign_pondok_as_salam),
                "Pondok As-Salam",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(130.dp).padding(horizontal = 16.dp)
            )
            HorizontalDivider(Modifier.padding(top = 16.dp), thickness = 8.dp, color = Color(0xFFF7F7F7))
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                Text("Informasi", color = ShareTeal, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Update", color = ShareGray, fontSize = 17.sp)
            }
            Box(Modifier.width(106.dp).height(4.dp).background(ShareTeal, CircleShape).align(Alignment.CenterHorizontally).padding(top = 6.dp))
            Text(
                "Pondok As-Salam menampung lebih dari 150 santri dari berbagai daerah, masing-masing membawa impian untuk menuntut ilmu. Sayangnya, kondisi yang mereka hadapi jauh dari memadai. Ruang kelas sempit dan lembap, sementara buku pelajaran sangat terbatas, membuat santri harus bergantian belajar.\n\nDukungan Anda sangatlah berarti bagi santri untuk terus belajar dan meraih mimpi mereka. Mari #BerbagiBersamaPondokAsSalam, karena setiap santri berhak mendapatkan tempat belajar yang nyaman, layak, dan penuh semangat.\n\nDurasi Donasi:\nMulai: 26 Juni 2024\nTenggat: 26 Desember 2024",
                fontSize = 14.sp,
                modifier = Modifier.padding(16.dp)
            )
        }
        Button(
            onClick = onDonate,
            colors = ButtonDefaults.buttonColors(containerColor = ShareTeal),
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 28.dp, vertical = 12.dp).height(50.dp)
        ) { Text("Donasi Sekarang") }
    }
}

@Composable
private fun ShareAmountScreen(
    isInfaq: Boolean,
    amount: String,
    onAmountChange: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val value = amount.toLongOrNull() ?: 0L
    Column(Modifier.fillMaxSize().background(Color.White)) {
        ShareHeader(if (isInfaq) "Infaq" else "Transfer", onBack)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Surface(color = ShareTeal, shape = CircleShape, modifier = Modifier.size(62.dp)) {
                Text(if (isInfaq) "BA" else "PA", color = Color.White, fontSize = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 18.dp))
            }
            Text(if (isInfaq) "BAZNAS" else "Pondok As-Salam", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
            Text(if (isInfaq) "BSI | 7007007007" else "BSI | 990218393786", color = ShareGray)
        }
        Text("Nominal", color = ShareGray, modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            prefix = { Text("Rp", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
            trailingIcon = {
                if (amount.isNotEmpty()) IconButton(onClick = { onAmountChange("") }) {
                    Icon(Icons.Default.Close, "Hapus nominal")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ShareTeal),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState()).padding(16.dp)) {
            listOf(10_000L, 30_000L, 50_000L, 100_000L).forEach { preset ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (value == preset) ShareTeal else Color(0xFFD5D5D5)),
                    modifier = Modifier.clickable { onAmountChange(preset.toString()) }
                ) {
                    Text("Rp${preset.shareRupiah()}", color = if (value == preset) ShareTeal else ShareGray, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                }
            }
        }
        HorizontalDivider(thickness = 8.dp, color = Color(0xFFF7F7F7))
        Text("Sumber Dana", color = ShareGray, modifier = Modifier.padding(16.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ShareTeal),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                Image(painterResource(R.drawable.account_card_primary), null, contentScale = ContentScale.Crop, modifier = Modifier.size(width = 60.dp, height = 48.dp))
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Easy Mudharabah | ******287", fontSize = 13.sp)
                    Text("●  ●  ●  ●  ●  ●", modifier = Modifier.padding(top = 5.dp))
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onContinue,
            enabled = value >= 5_000L,
            colors = ButtonDefaults.buttonColors(containerColor = ShareTeal),
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(28.dp).height(50.dp)
        ) { Text("Selanjutnya") }
    }
}

@Composable
private fun ShareConfirmation(isInfaq: Boolean, amount: Long, onDismiss: () -> Unit, onContinue: () -> Unit) {
    ShareSheet(onDismiss, 410.dp) {
        Text(if (isInfaq) "Konfirmasi Infaq" else "Konfirmasi Transfer", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)) {
            Surface(color = ShareTeal, shape = CircleShape, modifier = Modifier.size(46.dp)) {
                Text(if (isInfaq) "BA" else "PA", color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 13.dp))
            }
            Column(Modifier.padding(start = 14.dp)) {
                Text(if (isInfaq) "BAZNAS" else "Pondok As-Salam", fontWeight = FontWeight.Bold)
                Text(if (isInfaq) "BSI | 7007007007" else "BSI | 990218393786", color = ShareGray)
            }
        }
        HorizontalDivider()
        ShareSummary("Nominal", "Rp${amount.shareRupiah()}")
        ShareSummary("Biaya Admin", "-")
        Surface(shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, ShareTeal), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            Row(Modifier.padding(14.dp)) {
                Text("Total", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Rp${amount.shareRupiah()}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onContinue, colors = ButtonDefaults.buttonColors(containerColor = ShareTeal), modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("Selanjutnya")
        }
    }
}

@Composable
private fun ShareSummary(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Text(label, color = ShareGray)
        Spacer(Modifier.weight(1f))
        Text(value, color = ShareGray)
    }
}

@Composable
private fun SharePin(onBack: () -> Unit, onSuccess: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    LaunchedEffect(invalid) {
        if (invalid) {
            delay(450)
            showError = true
            delay(900)
            pin = ""
            showError = false
            invalid = false
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().background(Color.White)) {
        ShareHeader("PIN", onBack)
        Text("Masukkan PIN BSI Mobile Anda", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 70.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.padding(top = 44.dp)) {
            repeat(6) { index ->
                Box(Modifier.size(18.dp).background(if (invalid) Color(0xFFBA1A1A) else if (index < pin.length) ShareTeal else Color.LightGray, CircleShape))
            }
        }
        if (showError) Text("PIN tidak sesuai. Coba lagi.", color = Color(0xFFBA1A1A), modifier = Modifier.padding(top = 18.dp))
        Spacer(Modifier.weight(1f))
        Surface(shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Column(Modifier.padding(vertical = 20.dp)) {
                listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "delete").chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            TextButton(
                                onClick = {
                                    when {
                                        key == "delete" && !invalid -> pin = pin.dropLast(1)
                                        key.isNotEmpty() && pin.length < 6 && !invalid -> {
                                            pin += key
                                            if (pin.length == 6) {
                                                if (pin == SHARE_PIN) onSuccess() else invalid = true
                                            }
                                        }
                                    }
                                },
                                enabled = key.isNotEmpty(),
                                modifier = Modifier.size(width = 92.dp, height = 68.dp)
                            ) {
                                if (key == "delete") Icon(Icons.Default.Backspace, "Hapus", tint = ShareTeal)
                                else Text(key, color = ShareTeal, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareLoading(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1_400)
        onFinished()
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = .65f))) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
                CircularProgressIndicator(color = ShareTeal)
                Text("Memproses transaksi...", modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
private fun ShareReceipt(isInfaq: Boolean, amount: Long, onHome: () -> Unit) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF438F8B), Color.White), endY = 450f)).statusBarsPadding().padding(horizontal = 20.dp)
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(top = 42.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Surface(color = ShareTeal, shape = CircleShape, modifier = Modifier.size(72.dp)) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.padding(18.dp))
                }
                Text("Rp${amount.shareRupiah()}", color = ShareTeal, fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                Text("Alhamdulillah, transaksi berhasil", fontSize = 16.sp)
                Text("15 Juni 2026, 21:10 WIB", color = ShareGray, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                ShareReceiptRow("Penerima", if (isInfaq) "BAZNAS" else "Pondok As-Salam", if (isInfaq) "BSI -\n7007007007" else "BSI -\n990218393786")
                ShareReceiptRow("Sumber Dana", "Carlita Amanda", "BSI - XXXXXX3287")
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text("Lihat Detail", color = ShareGray)
                Text(
                    "Terima kasih telah menggunakan BYOND. Semoga layanan kami memberi kemudahan dan keberkahan untuk Anda.",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(top = 26.dp)) {
            Button(
                onClick = {
                    val title = if (isInfaq) "Infaq BAZNAS" else "Donasi Pondok As-Salam"
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Resi $title BYOND\nNominal: Rp${amount.shareRupiah()}\nStatus: Berhasil"
                        )
                    }, "Bagikan resi berbagi"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F1F1), contentColor = Color.Black)
            ) {
                Icon(Icons.Default.Share, null)
                Text("Bagikan", modifier = Modifier.padding(start = 8.dp))
            }
            Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = ShareTeal)) {
                Icon(Icons.Default.Home, null)
                Text("Beranda", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ShareReceiptRow(label: String, name: String, account: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column {
            Text(label, color = ShareGray, fontSize = 13.sp)
            Text(name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
        Spacer(Modifier.weight(1f))
        Text(account, textAlign = TextAlign.End, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
fun InfaqPrompt(
    onSkip: () -> Unit,
    onContinue: (String) -> Unit
) {
    var selected by remember { mutableStateOf("") }
    ShareSheet(onSkip, 430.dp) {
        Surface(color = Color(0xFFEAF7F6), shape = CircleShape, border = androidx.compose.foundation.BorderStroke(1.dp, ShareTeal), modifier = Modifier.align(Alignment.CenterHorizontally).size(56.dp)) {
            Image(painterResource(R.drawable.share_infaq), null, modifier = Modifier.padding(16.dp))
        }
        Text("Berbagi Kebaikan", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp))
        Text("Sisihkan sebagian rezeki Anda untuk infaq hari ini.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
            listOf("5000", "10000", "20000").forEach { amount ->
                PromptAmount(amount, selected == amount, Modifier.weight(1f)) { selected = amount }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            PromptAmount("50000", selected == "50000", Modifier.weight(1f)) { selected = "50000" }
            Surface(
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected == "other") ShareTeal else Color(0xFFDADADA)),
                modifier = Modifier.weight(1f).clickable { selected = "other" }
            ) {
                Text("Nominal Lain", textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 14.dp)) {
            Surface(shape = RoundedCornerShape(2.dp), border = androidx.compose.foundation.BorderStroke(1.dp, ShareGray), modifier = Modifier.size(18.dp)) {}
            Text("Jangan tampilkan lagi hari ini", color = ShareGray, modifier = Modifier.padding(start = 8.dp))
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onSkip,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = ShareGray),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7C7C7)),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Lewati") }
            Button(
                onClick = { onContinue(if (selected == "other") "" else selected) },
                enabled = selected.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = ShareTeal),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Lanjutkan") }
        }
    }
}

@Composable
private fun PromptAmount(amount: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = if (selected) Color(0xFFE3F5F3) else Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) ShareTeal else Color(0xFFDADADA)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Text("Rp${amount.toLong().shareRupiah()}", textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 10.dp))
    }
}

@Composable
private fun ShareHeader(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().statusBarsPadding().height(66.dp).padding(horizontal = 16.dp)) {
        Surface(color = Color(0xFFF2F2F2), shape = CircleShape) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ArrowBack, "Kembali")
            }
        }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Spacer(Modifier.size(38.dp))
    }
}

@Composable
private fun ShareSheet(onDismiss: () -> Unit, height: androidx.compose.ui.unit.Dp, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .7f)).clickable(onClick = onDismiss))
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height)
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), content = content)
        }
    }
}

private fun Long.shareRupiah(): String = NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)

private fun CampaignEntity.drawableRes(): Int = when (imageDrawableName) {
    "campaign_ulurkan_tangan" -> R.drawable.campaign_ulurkan_tangan
    else -> R.drawable.campaign_pondok_as_salam
}
