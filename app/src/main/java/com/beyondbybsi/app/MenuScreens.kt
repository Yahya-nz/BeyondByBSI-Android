package com.beyondbybsi.app

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val MenuTeal = Color(0xFF00A9A5)

private data class MenuEntry(
    val label: String,
    val icon: ImageVector? = null,
    val color: Color,
    val drawable: Int? = null,
    val onClick: (() -> Unit)? = null
)

@Composable
fun PayMenuScreen(onBack: () -> Unit) {
    val frequent = listOf(
        MenuEntry("Isi Pulsa", drawable = R.drawable.quick_pulsa, color = Color(0xFFA52C8C)),
        MenuEntry("Akademik", Icons.Default.School, Color(0xFF00649A)),
        MenuEntry("Virtual\nAccount", Icons.Default.CreditCard, Color(0xFFE752A8)),
        MenuEntry("PDAM", Icons.Default.WaterDrop, Color(0xFF8FC8EC)),
        MenuEntry("Internet/\nTV Kabel", Icons.Default.PhoneAndroid, Color(0xFF512086)),
        MenuEntry("Pasca\nBayar", Icons.Default.ReceiptLong, Color(0xFF458D89)),
        MenuEntry("Hiburan", Icons.Default.Movie, Color(0xFFA51238))
    )
    val finance = listOf(
        MenuEntry("Angsuran", Icons.Default.CalendarMonth, Color(0xFFF28A4B)),
        MenuEntry("Asuransi", Icons.Default.Shield, MenuTeal),
        MenuEntry("Multi-\npayment", Icons.Default.Payments, Color(0xFF8C18A8)),
        MenuEntry("Hasanah\nCard", Icons.Default.CreditCard, Color(0xFF536BE0)),
        MenuEntry("Tiket", Icons.Default.AirplanemodeActive, Color(0xFF004A94)),
        MenuEntry("IPL/\nProperti", Icons.Default.Business, Color(0xFF876020)),
        MenuEntry("Lembaga", Icons.Default.Savings, Color(0xFFFFB63E)),
        MenuEntry("Aqiqah", Icons.Default.Favorite, Color(0xFFB17C51))
    )
    val government = listOf(
        MenuEntry("BPJS", Icons.Default.Security, Color(0xFF237C57)),
        MenuEntry("Pajak", Icons.Default.AccountBalance, Color(0xFF2348A4)),
        MenuEntry("Samsat", Icons.Default.Badge, Color(0xFF1476A8)),
        MenuEntry("Layanan\nLain", Icons.Default.Payments, Color(0xFF684BB5))
    )
    MenuPage(
        title = "Bayar",
        sections = listOf(
            "Sering Digunakan" to frequent,
            "Cicilan & Keuangan" to finance,
            "Layanan Pemerintah" to government
        ),
        onBack = onBack
    )
}

@Composable
fun MoreMenuScreen(
    onBack: () -> Unit,
    onTopUp: () -> Unit,
    onSharing: () -> Unit,
    onPrayer: () -> Unit,
    onPortfolio: () -> Unit
) {
    val finance = listOf(
        MenuEntry("Top-Up", drawable = R.drawable.quick_wallet, color = Color(0xFF006B95), onClick = onTopUp),
        MenuEntry("Tarik Tunai", Icons.Default.Payments, Color(0xFF6951B5)),
        MenuEntry("Berbagi", drawable = R.drawable.share_donasi, color = Color(0xFFD90A4B), onClick = onSharing),
        MenuEntry("Transaksi\nTerjadwal", Icons.Default.CalendarMonth, Color(0xFF995423)),
        MenuEntry("Kelola\nKartu", Icons.Default.Badge, Color(0xFF657532)),
        MenuEntry("Portofolio", Icons.Default.Savings, Color(0xFF73500E), onClick = onPortfolio)
    )
    val worship = listOf(
        MenuEntry("Solat", drawable = R.drawable.quick_solat, color = Color(0xFF19756D), onClick = onPrayer),
        MenuEntry("Asmaul\nHusna", Icons.Default.VolunteerActivism, Color(0xFFD98E2E)),
        MenuEntry("Hikmah", Icons.Default.MenuBook, Color(0xFF345EAA))
    )
    val findUs = listOf(
        MenuEntry("ATM", Icons.Default.LocalAtm, Color(0xFF1A8279)),
        MenuEntry("Kantor\nCabang", Icons.Default.Business, Color(0xFF777777))
    )
    MenuPage(
        title = "Menu Lainnya",
        sections = listOf(
            "Keuangan" to finance,
            "Ibadah" to worship,
            "Temukan Kami" to findUs
        ),
        onBack = onBack
    )
}

@Composable
private fun MenuPage(
    title: String,
    sections: List<Pair<String, List<MenuEntry>>>,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.fillMaxSize().background(Color.White)
    ) {
        item { MenuHeader(title, onBack) }
        sections.forEachIndexed { index, (heading, entries) ->
            item {
                if (index > 0) HorizontalDivider(thickness = 8.dp, color = Color(0xFFF7F7F7))
                Text(
                    heading,
                    color = Color(0xFF555555),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                )
                MenuGrid(entries)
            }
        }
    }
}

@Composable
private fun MenuHeader(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(66.dp)
            .padding(horizontal = 12.dp)
    ) {
        Surface(color = Color(0xFFF2F2F2), shape = CircleShape) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
            }
        }
        Text(
            title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.size(38.dp))
    }
}

@Composable
private fun MenuGrid(entries: List<MenuEntry>) {
    val context = LocalContext.current
    val rows = (entries.size + 3) / 4
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        userScrollEnabled = false,
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .height((rows * 112).dp)
            .padding(horizontal = 12.dp)
    ) {
        items(entries) { entry ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable {
                    entry.onClick?.invoke()
                        ?: Toast.makeText(
                            context,
                            "${entry.label.replace("\n", " ")} belum tersedia di prototype",
                            Toast.LENGTH_SHORT
                        ).show()
                }
            ) {
                Surface(
                    color = Color(0xFFEAF7F6),
                    shape = CircleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(58.dp)
                ) {
                    if (entry.drawable != null) {
                        Image(
                            painterResource(entry.drawable),
                            contentDescription = entry.label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(15.dp)
                        )
                    } else {
                        Icon(
                            entry.icon ?: Icons.Default.Payments,
                            contentDescription = entry.label,
                            tint = entry.color,
                            modifier = Modifier.padding(15.dp)
                        )
                    }
                }
                Text(
                    entry.label,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .width(78.dp)
                        .padding(top = 7.dp)
                )
            }
        }
    }
}
