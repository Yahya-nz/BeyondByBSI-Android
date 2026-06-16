package com.beyondbybsi.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.beyondbybsi.app.data.local.PrayerScheduleEntity
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val PrayerTeal = Color(0xFF00A9A5)
private val PrayerDarkTeal = Color(0xFF0E8F89)
private val PrayerYellow = Color(0xFFFFE75A)
private val PrayerOrange = Color(0xFFFFB034)

private enum class PrayerPage { Home, Qibla }

@Composable
fun PrayerFlow(onBack: () -> Unit) {
    val schedules by remember { ByondServices.repository.prayerSchedules }.collectAsState(initial = emptyList())
    var page by remember { mutableStateOf(PrayerPage.Home) }

    BackHandler {
        if (page == PrayerPage.Home) onBack() else page = PrayerPage.Home
    }

    when (page) {
        PrayerPage.Home -> PrayerHome(schedules = schedules, onBack = onBack, onQibla = { page = PrayerPage.Qibla })
        PrayerPage.Qibla -> QiblaDetail(onBack = { page = PrayerPage.Home })
    }
}

@Composable
private fun PrayerHome(schedules: List<PrayerScheduleEntity>, onBack: () -> Unit, onQibla: () -> Unit) {
    val visibleSchedules = schedules.ifEmpty {
        listOf(
            PrayerScheduleEntity("fallback-subuh", "Sleman, DIY", "Subuh", "04:19", 1),
            PrayerScheduleEntity("fallback-dzuhur", "Sleman, DIY", "Dzuhur", "11:37", 2),
            PrayerScheduleEntity("fallback-ashar", "Sleman, DIY", "Ashar", "14:54", 3),
            PrayerScheduleEntity("fallback-maghrib", "Sleman, DIY", "Maghrib", "17:37", 4),
            PrayerScheduleEntity("fallback-isya", "Sleman, DIY", "Isya", "18:46", 5)
        )
    }
    val activePrayer = visibleSchedules.first()
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .background(PrayerTeal)
                .statusBarsPadding()
        ) {
            PrayerHeader("Solat", onBack, tint = Color.White, chip = true)
            Surface(color = PrayerDarkTeal, shape = CircleShape, modifier = Modifier.padding(top = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)) {
                    Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(activePrayer.city, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp))
                }
            }
            Text(activePrayer.time, color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
            Text("(${activePrayer.prayerName} - 7 jam 09 menit lagi)", color = Color.White, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth().padding(top = 24.dp, start = 10.dp, end = 10.dp)) {
                visibleSchedules.forEachIndexed { index, item ->
                    PrayerTime(item.prayerName, item.time, selected = index == 0, moon = item.prayerName.equals("Isya", ignoreCase = true))
                }
            }
        }

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxSize().padding(top = 360.dp)
        ) {
            LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 28.dp)) {
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 10.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.width(54.dp).height(4.dp).background(Color(0xFFD6D6D6), CircleShape))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(onClick = onQibla).padding(16.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("Kiblat", fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 26.dp).align(Alignment.CenterHorizontally))
                            Text("Arahkan ponsel hingga posisi\nKa'bah berada di tengah.", fontSize = 16.sp)
                            Text("Detail >", color = PrayerTeal, modifier = Modifier.padding(top = 10.dp))
                        }
                        QiblaCompass(angle = 320f, size = 92, compact = true)
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Color(0xFFE8E8E8))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text("Masjid Terdekat", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555))
                        Spacer(Modifier.weight(1f))
                        Text("Lihat Semua >", color = Color.Gray)
                    }
                }
                items(listOf(1, 2, 3)) {
                    MosqueRow()
                }
            }
        }
    }
}

@Composable
private fun PrayerTime(name: String, time: String, selected: Boolean = false, moon: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp).padding(top = 6.dp)) {
            if (moon) {
                Box(Modifier.size(24.dp).background(Color.White, CircleShape))
                Box(Modifier.size(22.dp).padding(start = 7.dp).background(PrayerTeal, CircleShape))
            } else {
                Canvas(Modifier.size(30.dp)) {
                    drawCircle(Color.White, radius = size.minDimension / 4)
                    repeat(8) { i ->
                        val a = Math.toRadians((i * 45).toDouble())
                        drawLine(
                            Color.White,
                            Offset(center.x + cos(a).toFloat() * 12f, center.y + sin(a).toFloat() * 12f),
                            Offset(center.x + cos(a).toFloat() * 15f, center.y + sin(a).toFloat() * 15f),
                            strokeWidth = 3f
                        )
                    }
                }
            }
        }
        Text(time, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        if (selected) Box(Modifier.padding(top = 4.dp).size(7.dp).background(Color.White, CircleShape))
    }
}

@Composable
private fun MosqueRow() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            Surface(color = Color(0xFFE9F6F4), shape = RoundedCornerShape(9.dp), modifier = Modifier.size(58.dp)) {
                Icon(Icons.Default.Mosque, null, tint = PrayerTeal, modifier = Modifier.padding(13.dp))
            }
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text("Masjid Abu Bakar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Jl. Veteran No.716 Q,\nPandeyan, Umbulharjo", color = Color.Gray, fontSize = 13.sp)
            }
            Surface(color = Color(0xFFF0F0F0), shape = CircleShape) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text("350 M", color = Color.Gray)
                    Icon(Icons.Default.ArrowForward, null, tint = Color.Gray, modifier = Modifier.padding(start = 6.dp).size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun QiblaDetail(onBack: () -> Unit) {
    var angle by remember { mutableFloatStateOf(320f) }
    val locked = angle <= 0f

    LaunchedEffect(Unit) {
        while (angle > 0f) {
            delay(45)
            angle = (angle - 8f).coerceAtLeast(0f)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().background(Color.White)) {
        PrayerHeader("Kiblat", onBack, tint = Color.Black)
        Surface(color = Color(0xFFE6F7F5), shape = CircleShape, modifier = Modifier.padding(top = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)) {
                Icon(Icons.Default.LocationOn, null, tint = PrayerDarkTeal, modifier = Modifier.size(16.dp))
                Text("Sleman, DIY", color = PrayerDarkTeal, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp))
            }
        }
        Spacer(Modifier.height(100.dp))
        QiblaCompass(angle = angle, size = 230)
        Spacer(Modifier.height(66.dp))
        Surface(
            color = PrayerTeal,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(18.dp)) {
                Text(
                    if (locked) "Alhamdulillah Anda sudah\nmenghadap ke kiblat." else "Arahkan ponsel hingga posisi\nKa'bah berada di tengah.",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp
                )
                if (!locked) {
                    HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color.White.copy(alpha = .45f))
                    Text("${angle.toInt()}°", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.navigationBarsPadding())
    }
}

@Composable
private fun QiblaCompass(angle: Float, size: Int, compact: Boolean = false) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(PrayerOrange, radius = r * .93f)
            drawCircle(PrayerYellow, radius = r * .78f)
            drawCircle(Color(0x33A6A223), radius = r * .43f, style = Stroke(width = 5f))
            repeat(12) { i ->
                val a = Math.toRadians((i * 30 - 90).toDouble())
                drawLine(
                    PrayerDarkTeal,
                    Offset(center.x + cos(a).toFloat() * r * .83f, center.y + sin(a).toFloat() * r * .83f),
                    Offset(center.x + cos(a).toFloat() * r * .9f, center.y + sin(a).toFloat() * r * .9f),
                    strokeWidth = if (compact) 1.8f else 3f
                )
            }
            rotate(angle, pivot = center) {
                val north = Path().apply {
                    moveTo(center.x, center.y - r * .72f)
                    lineTo(center.x - r * .1f, center.y)
                    lineTo(center.x + r * .1f, center.y)
                    close()
                }
                val east = Path().apply {
                    moveTo(center.x + r * .43f, center.y - r * .1f)
                    lineTo(center.x, center.y + r * .08f)
                    lineTo(center.x, center.y - r * .08f)
                    close()
                }
                drawPath(north, PrayerDarkTeal)
                drawPath(east, PrayerDarkTeal)
            }
            drawCircle(PrayerOrange, radius = r * .11f)
            drawCircle(PrayerDarkTeal, radius = r * .07f)
        }
        KaabaIcon(Modifier.align(Alignment.TopCenter).padding(top = if (compact) 7.dp else 12.dp), compact)
    }
}

@Composable
private fun KaabaIcon(modifier: Modifier, compact: Boolean) {
    Canvas(modifier.size(if (compact) 14.dp else 22.dp)) {
        drawRoundRect(Color(0xFF121212), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
        drawRect(Color(0xFFFFD35B), topLeft = Offset(0f, size.height * .28f), size = androidx.compose.ui.geometry.Size(size.width, size.height * .18f))
    }
}

@Composable
private fun PrayerHeader(title: String, onBack: () -> Unit, tint: Color, chip: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 16.dp)) {
        Surface(color = if (chip) Color.White.copy(alpha = .22f) else Color(0xFFF2F2F2), shape = CircleShape) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ArrowBack, "Kembali", tint = tint)
            }
        }
        Text(title, color = tint, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Spacer(Modifier.size(38.dp))
    }
}
