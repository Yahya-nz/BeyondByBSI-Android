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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beyondbybsi.app.data.local.AccountEntity
import java.text.NumberFormat
import java.util.Locale

private val PortfolioTeal = Color(0xFF00867E)
private val PortfolioHeader = Color(0xFF438F8B)
private val PortfolioText = Color(0xFF202020)

private enum class PortfolioPage { Overview, Savings }

@Composable
fun PortfolioScreen(onBack: () -> Unit, onAccountDetail: () -> Unit) {
    val accounts by remember { ByondServices.repository.accounts }.collectAsState(initial = emptyList())
    var page by remember { mutableStateOf(PortfolioPage.Overview) }

    when (page) {
        PortfolioPage.Overview -> PortfolioOverview(
            accounts = accounts,
            onBack = onBack,
            onSavings = { page = PortfolioPage.Savings }
        )
        PortfolioPage.Savings -> SavingsPortfolio(
            accounts = accounts,
            onBack = { page = PortfolioPage.Overview },
            onAccountDetail = onAccountDetail
        )
    }
}

@Composable
private fun PortfolioOverview(accounts: List<AccountEntity>, onBack: () -> Unit, onSavings: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val totalSavings = accounts.sumOf { it.balance }.takeIf { it > 0 } ?: 2_140_000L
    val goldValue = 9_985_800L
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .verticalScroll(rememberScrollState())
    ) {
        PortfolioTop("Portofolio", onBack)
        SummaryCard(
            title = "Total Portofolio",
            amount = "Rp${(totalSavings + goldValue).portfolioRupiah()}",
            trailingIcon = Icons.Default.TrendingUp,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp)) {
                LegendDot(Color(0xFF00A9A5), "Rekening: 10.24%")
                Spacer(Modifier.width(14.dp))
                LegendDot(Color(0xFFF9A331), "Emas: 87.96%")
            }
        }

        PortfolioSectionHeader("Tabungan Ku", onClick = onSavings)
        PortfolioBannerCard(
            title = "Total Tabungan",
            value = totalSavings.portfolioRupiah(),
            gradient = Brush.horizontalGradient(listOf(Color(0xFF007A72), Color(0xFF008D82))),
            iconTint = Color(0xFFFFB33A),
            onClick = onSavings
        )

        PortfolioSectionHeader("Investasi") {
            Toast.makeText(context, "Investasi belum tersedia di prototype", Toast.LENGTH_SHORT).show()
        }
        PortfolioBannerCard(
            title = "Total Emas",
            value = "6,6 gram",
            suffix = " (Rp9.985.800)",
            gradient = Brush.horizontalGradient(listOf(Color(0xFF123D5F), Color(0xFF0E5480))),
            iconTint = Color(0xFFFFCC4D)
        )

        PortfolioSectionHeader("Pembiayaan", trailing = "Lihat Semua +") {
            Toast.makeText(context, "Pembiayaan belum tersedia di prototype", Toast.LENGTH_SHORT).show()
        }
        FinancingCard()
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun SavingsPortfolio(accounts: List<AccountEntity>, onBack: () -> Unit, onAccountDetail: () -> Unit) {
    BackHandler(onBack = onBack)
    val visibleAccounts = accounts.ifEmpty {
        listOf(
            AccountEntity("fallback-primary", "user-carlita", "Tabungan Easy Mudharabah", "876543287", "87****287", "XXXX XXXX XXXX 1100", 1_070_000L, "Utama", "account_card_primary", true),
            AccountEntity("fallback-secondary", "user-carlita", "Tabungan Easy Wadiah", "876543287", "87****287", "XXXX XXXX XXXX 1200", 1_070_000L, "Lainnya", "account_card_secondary", false)
        )
    }
    val primaryAccounts = visibleAccounts.filter { it.isPrimary }
    val otherAccounts = visibleAccounts.filterNot { it.isPrimary }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
            .verticalScroll(rememberScrollState())
    ) {
        PortfolioTop("Tabungan Ku", onBack)
        SummaryCard(
            title = "Total Saldo",
            amount = "Rp${visibleAccounts.sumOf { it.balance }.portfolioRupiah()}",
            trailingIcon = Icons.Default.CreditCard,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp)
        )

        Text(
            "Rekening Utama",
            color = Color(0xFF555555),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
        )
        primaryAccounts.forEach { account ->
            SavingAccountCard(account = account, onClick = onAccountDetail)
        }

        Text(
            "Rekening Lainnya",
            color = Color(0xFF555555),
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
        )
        otherAccounts.forEach { account ->
            SavingAccountCard(account = account, onClick = onAccountDetail)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PortfolioTop(title: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(138.dp)
            .background(
                PortfolioHeader,
                RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .statusBarsPadding()
    ) {
        Surface(
            color = Color.White.copy(alpha = .22f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 16.dp, top = 12.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.White)
            }
        }
        Text(
            title,
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 21.dp)
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amount: String,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
            .fillMaxWidth()
            .offset(y = (-42).dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = PortfolioText, fontSize = 13.sp)
                Text(
                    amount,
                    color = Color.Black,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                content()
            }
            Surface(color = Color(0xFFE2F6F4), shape = RoundedCornerShape(10.dp)) {
                Icon(trailingIcon, null, tint = PortfolioTeal, modifier = Modifier.padding(9.dp).size(18.dp))
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(color = color, shape = CircleShape, modifier = Modifier.size(12.dp)) {}
        Text(label, color = Color(0xFF333333), fontSize = 11.sp, modifier = Modifier.padding(start = 4.dp))
    }
}

@Composable
private fun PortfolioSectionHeader(title: String, trailing: String = "Lihat Semua >", onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 18.dp, bottom = 12.dp)
    ) {
        Text(title, color = Color(0xFF4B4B4B), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(trailing, color = Color(0xFF777777), fontSize = 12.sp, modifier = Modifier.clickable(onClick = onClick))
    }
}

@Composable
private fun PortfolioBannerCard(
    title: String,
    value: String,
    suffix: String = "",
    gradient: Brush,
    iconTint: Color,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(102.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(gradient)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (suffix.isNotBlank()) {
                    Text(suffix, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(bottom = 3.dp))
                }
            }
        }
        Surface(
            color = Color.White.copy(alpha = .17f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(78.dp)
        ) {}
        Icon(
            Icons.Default.Payments,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).size(48.dp)
        )
    }
}

@Composable
private fun FinancingCard() {
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(118.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF56208C), Color(0xFF3B0D70))))
            .padding(16.dp)
    ) {
        Column(Modifier.align(Alignment.CenterStart)) {
            Text(
                "Yuk, mulai pembiayaan\npertamamu hari ini",
                color = Color.White,
                fontSize = 18.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Bold
            )
            Surface(color = Color.White, shape = CircleShape, modifier = Modifier.padding(top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 12.dp, end = 9.dp, top = 5.dp, bottom = 5.dp)) {
                    Text("Ajukan Sekarang", color = Color(0xFF4E2682), fontSize = 12.sp)
                    Icon(Icons.Default.ArrowForwardIos, null, tint = Color(0xFF4E2682), modifier = Modifier.size(13.dp))
                }
            }
        }
        Icon(
            Icons.Default.CreditCard,
            null,
            tint = Color(0xFFBDEFFF),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 22.dp).size(54.dp)
        )
    }
}

@Composable
private fun SavingAccountCard(
    account: AccountEntity,
    onClick: () -> Unit
) {
    val cardDrawable = if (account.isPrimary) R.drawable.account_card_primary else R.drawable.account_card_secondary
    val badge = if (account.isPrimary) "Utama" else null
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(118.dp)
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(cardDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .padding(start = 0.dp)
                    .width(92.dp)
                    .height(118.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (badge != null) {
                    Surface(color = Color(0xFFE2F6F4), shape = CircleShape) {
                        Text(
                            badge,
                            color = PortfolioTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(account.accountName, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = if (badge == null) 0.dp else 4.dp))
                Text(account.accountNumber, color = Color(0xFF777777), fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                Text("Saldo", color = Color(0xFF777777), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                Text("Rp${account.balance.portfolioRupiah()}", color = PortfolioTeal, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.Bottom)
                    .padding(end = 12.dp, bottom = 12.dp)
                    .clickable(onClick = onClick)
            ) {
                Text("Detail", color = Color(0xFF777777), fontSize = 12.sp)
                Icon(Icons.Default.ArrowForwardIos, null, tint = Color(0xFF777777), modifier = Modifier.size(12.dp))
            }
        }
    }
}

private fun Long.portfolioRupiah(): String =
    NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)
