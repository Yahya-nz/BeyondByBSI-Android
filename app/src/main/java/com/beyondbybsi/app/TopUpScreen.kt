package com.beyondbybsi.app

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhoneAndroid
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TopUpTeal = Color(0xFF00A9A5)

private data class TopUpCategory(
    val label: String,
    val icon: ImageVector? = null,
    val drawable: Int? = null,
    val tint: Color
)

@Composable
fun TopUpScreen(onBack: () -> Unit, onEWallet: () -> Unit) {
    BackHandler(onBack = onBack)
    val categories = listOf(
        TopUpCategory("E-Wallet", drawable = R.drawable.quick_wallet, tint = Color(0xFFE7A223)),
        TopUpCategory("Isi Pulsa", drawable = R.drawable.quick_pulsa, tint = Color(0xFFA52C8C)),
        TopUpCategory("E-Money", drawable = R.drawable.quick_emoney, tint = Color(0xFFF36A2D)),
        TopUpCategory("Listrik", icon = Icons.Default.Bolt, tint = Color(0xFFFFD800))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
    ) {
        TopUpHeader(onBack)
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            categories.forEach { category ->
                TopUpCategoryItem(
                    category = category,
                    onClick = if (category.label == "E-Wallet") onEWallet else ({})
                )
            }
        }
        HorizontalDivider(thickness = 8.dp, color = Color(0xFFF8F8F8))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("E-Wallet Ku", color = Color(0xFF555555), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("Edit", color = Color.Gray, fontSize = 13.sp)
                Icon(Icons.Default.Edit, contentDescription = "Edit E-Wallet", tint = Color.Gray, modifier = Modifier.size(14.dp))
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                TopUpWalletCard("ShopeePay", "Rp14.000", R.drawable.logo_shopee, Color(0xFFFF523A), onEWallet)
                TopUpWalletCard("GoPay", "Rp14.000", R.drawable.logo_gopay, Color(0xFF08ADD0), onEWallet)
            }
        }
    }
}

@Composable
private fun TopUpHeader(onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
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
            "Top-up",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.size(38.dp))
    }
}

@Composable
private fun TopUpCategoryItem(category: TopUpCategory, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clickable(onClick = onClick)
    ) {
        Surface(
            color = Color(0xFFEAF7F6),
            shape = CircleShape,
            shadowElevation = 2.dp,
            modifier = Modifier.size(58.dp)
        ) {
            if (category.drawable != null) {
                Image(
                    painterResource(category.drawable),
                    contentDescription = category.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(15.dp)
                )
            } else {
                Icon(
                    category.icon ?: Icons.Default.Bolt,
                    contentDescription = category.label,
                    tint = category.tint,
                    modifier = Modifier.padding(15.dp)
                )
            }
        }
        Text(category.label, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 7.dp))
    }
}

@Composable
private fun TopUpWalletCard(
    label: String,
    amount: String,
    logo: Int,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(98.dp)
            .height(82.dp)
            .clickable(onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(logo),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(accent)
            ) {
                Text(amount, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}
