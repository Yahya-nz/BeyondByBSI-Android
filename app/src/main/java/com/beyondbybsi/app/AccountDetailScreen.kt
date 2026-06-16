package com.beyondbybsi.app

import android.content.ClipData
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DetailTeal = Color(0xFF00A9A5)

@Composable
fun AccountDetailScreen(onBack: () -> Unit) {
    var active by remember { mutableStateOf(true) }
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        DetailHeader(onBack)
        PrimaryDebitCard()
        HorizontalDivider(
            thickness = 8.dp,
            color = Color(0xFFF8F8F8),
            modifier = Modifier.padding(top = 16.dp)
        )
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text("Identitas", color = Color(0xFF555555), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            DetailField("Nama Rekening", "Carlita Amanda")
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    DetailField("Nomor Rekening", "876543287")
                }
                IconButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Nomor Rekening", "876543287"))
                    Toast.makeText(context, "Nomor rekening disalin", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin nomor rekening", tint = DetailTeal)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Status Tabungan", color = Color.Gray, fontSize = 13.sp)
                    Text("Aktif", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                }
                Switch(
                    checked = active,
                    onCheckedChange = { active = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = DetailTeal
                    )
                )
            }
            HorizontalDivider(Modifier.padding(top = 8.dp))
        }
        HorizontalDivider(thickness = 8.dp, color = Color(0xFFF8F8F8))
        Column(Modifier.padding(horizontal = 16.dp, vertical = 18.dp)) {
            Text("Detail Kartu", color = Color(0xFF555555), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            DetailField("Nomor Kartu", "7765 XXXX XXXX 1100")
            DetailField("Jenis Kartu", "BSI Debit GPN")
            DetailField("Jenis Akad", "Mudharabah Muthlaqah")
            DetailField("Masa Berlaku Kartu", "09/28", showDivider = false)
        }
    }
}

@Composable
private fun DetailHeader(onBack: () -> Unit) {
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
            "Detail Rekening",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.size(38.dp))
    }
}

@Composable
private fun PrimaryDebitCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(168.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(R.drawable.account_card_primary),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column {
                    Surface(color = Color.White.copy(alpha = 0.45f), shape = CircleShape) {
                        Text(
                            "Utama",
                            color = Color(0xFF176B65),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 10.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(R.drawable.card_chip),
                            contentDescription = "Chip kartu",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(width = 38.dp, height = 29.dp)
                        )
                        Text("Gold\nDebit", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(start = 12.dp))
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 1.dp)
                ) {
                    Text("XXXX XXXX XXXX 1100", color = Color.White, fontSize = 16.sp)
                    Text(
                        "CARLITA AMANDA",
                        color = Color.White,
                        fontSize = 16.sp,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 5.dp)
                    )
                }
                Text(
                    "9/28",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
                Text(
                    "BYOND\nby BSI",
                    color = Color.White,
                    textAlign = TextAlign.End,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
private fun DetailField(label: String, value: String, showDivider: Boolean = true) {
    Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Text(label, color = Color.Gray, fontSize = 13.sp)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
        if (showDivider) HorizontalDivider(Modifier.padding(top = 8.dp))
    }
}
