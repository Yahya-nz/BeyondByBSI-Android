package com.beyondbybsi.app

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Paint
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val QrisTeal = Color(0xFF00AAA5)
private enum class QrisPage { Scan, Pay, Input, Pin, Receipt }

@Composable
fun QrisFlow(onBack: () -> Unit, onHome: () -> Unit) {
    val repository = remember { ByondServices.repository }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf(QrisPage.Scan) }
    var amount by remember { mutableStateOf("") }
    var confirming by remember { mutableStateOf(false) }
    var processing by remember { mutableStateOf(false) }

    BackHandler {
        when {
            confirming -> confirming = false
            page == QrisPage.Scan || page == QrisPage.Pay -> onBack()
            page == QrisPage.Input -> page = QrisPage.Scan
            page == QrisPage.Pin -> page = QrisPage.Input
            else -> onHome()
        }
    }

    when (page) {
        QrisPage.Scan -> QrisScan(
            processing = processing,
            onBack = onBack,
            onDetected = {
                processing = true
            },
            onQrPay = { page = QrisPage.Pay }
        )
        QrisPage.Pay -> QrisPay(
            onBack = onBack,
            onScan = { page = QrisPage.Scan }
        )
        QrisPage.Input -> QrisInput(
            amount = amount,
            onBack = { page = QrisPage.Scan },
            onDigit = { if (amount.length < 9) amount += it },
            onDelete = { amount = amount.dropLast(1) },
            onContinue = { confirming = true }
        )
        QrisPage.Pin -> QrisPin(
            onBack = { page = QrisPage.Input },
            onSuccess = {
                scope.launch {
                    repository.recordQris(amount.toLongOrNull() ?: 0L)
                }
                processing = true
                page = QrisPage.Receipt
            }
        )
        QrisPage.Receipt -> QrisReceipt(amount = amount.toLongOrNull() ?: 0, onHome = onHome)
    }

    if (page == QrisPage.Scan) {
        LaunchedEffect(processing) {
            if (processing) {
                delay(1_400)
                processing = false
                page = QrisPage.Input
            }
        }
    }
    if (page == QrisPage.Receipt && processing) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .45f)), contentAlignment = Alignment.Center) {
            Surface(shape = RoundedCornerShape(24.dp), color = Color.White) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(40.dp)) {
                    CircularProgressIndicator(color = QrisTeal)
                    Text("Memproses transaksi...", modifier = Modifier.padding(top = 18.dp))
                }
            }
        }
        LaunchedEffect(Unit) {
            delay(1_400)
            processing = false
        }
    }
    if (confirming) {
        QrisConfirmation(
            amount = amount.toLongOrNull() ?: 0,
            onDismiss = { confirming = false },
            onContinue = {
                confirming = false
                page = QrisPage.Pin
            }
        )
    }
}

@Composable
private fun QrisScan(
    processing: Boolean,
    onBack: () -> Unit,
    onDetected: () -> Unit,
    onQrPay: () -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var flashEnabled by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null && !processing) onDetected()
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasPermission) {
            CameraPreview(
                onCameraReady = { camera = it },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.Center).padding(28.dp)
            ) {
                Icon(Icons.Default.Info, null, tint = Color.White, modifier = Modifier.size(48.dp))
                Text(
                    "Izin kamera diperlukan untuk memindai QR.",
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 14.dp)
                )
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = QrisTeal),
                    modifier = Modifier.padding(top = 16.dp)
                ) { Text("Izinkan Kamera") }
            }
        }

        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .18f)))
        Box(Modifier.statusBarsPadding().fillMaxSize()) {
            QrisHeader("QRIS", onBack, Color.White)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.Center)
            ) {
                if (processing) {
                    CircularProgressIndicator(color = Color.White)
                    Text("Memproses transaksi...", color = Color.White, modifier = Modifier.padding(top = 18.dp))
                } else {
                    ScanFrame(
                        modifier = Modifier
                            .size(260.dp)
                            .clickable(enabled = hasPermission, onClick = onDetected)
                    )
                    Text("Arahkan kamera ke kode QR", color = Color.White, modifier = Modifier.padding(top = 24.dp))
                    Text(
                        "Ketuk bingkai untuk simulasi hasil scan",
                        color = Color.White.copy(alpha = .82f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(20.dp, 0.dp, 20.dp, 80.dp)
            ) {
                Surface(
                    color = if (flashEnabled) QrisTeal else Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(enabled = camera?.cameraInfo?.hasFlashUnit() == true) {
                            flashEnabled = !flashEnabled
                            camera?.cameraControl?.enableTorch(flashEnabled)
                        }
                ) {
                    Icon(
                        Icons.Default.FlashOn,
                        "Flash",
                        tint = if (flashEnabled) Color.White else QrisTeal,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp).clickable {
                        galleryLauncher.launch("image/*")
                    }
                ) {
                    Icon(Icons.Default.Image, "Galeri", tint = QrisTeal, modifier = Modifier.padding(12.dp))
                }
            }
            QrisTabs(
                scanSelected = true,
                onScan = {},
                onPay = onQrPay,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun CameraPreview(
    onCameraReady: (Camera) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { previewContext ->
            PreviewView(previewContext).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        modifier = modifier,
        update = { previewView ->
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                val provider = providerFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                runCatching {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                }.onSuccess(onCameraReady)
            }, ContextCompat.getMainExecutor(context))
        }
    )
}

@Composable
private fun ScanFrame(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val line = 5.dp.toPx()
        val corner = 58.dp.toPx()
        val inset = line
        val frameColor = Color.White
        drawLine(frameColor, Offset(inset, corner), Offset(inset, inset), line)
        drawLine(frameColor, Offset(inset, inset), Offset(corner, inset), line)
        drawLine(frameColor, Offset(size.width - corner, inset), Offset(size.width - inset, inset), line)
        drawLine(frameColor, Offset(size.width - inset, inset), Offset(size.width - inset, corner), line)
        drawLine(frameColor, Offset(inset, size.height - corner), Offset(inset, size.height - inset), line)
        drawLine(frameColor, Offset(inset, size.height - inset), Offset(corner, size.height - inset), line)
        drawLine(frameColor, Offset(size.width - corner, size.height - inset), Offset(size.width - inset, size.height - inset), line)
        drawLine(frameColor, Offset(size.width - inset, size.height - corner), Offset(size.width - inset, size.height - inset), line)
    }
}

@Composable
private fun QrisPay(onBack: () -> Unit, onScan: () -> Unit) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize().background(Color(0xFFF7F9F9))) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            QrisHeader("QR Bayar", onBack, Color.Black)
            Text(
                "Tunjukkan QR ini kepada penerima pembayaran",
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp)
            )
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 12.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(18.dp)
                ) {
                    Surface(color = Color(0xFFE2F2F0), shape = CircleShape, modifier = Modifier.size(58.dp)) {
                        Icon(Icons.Default.AccountBalanceWallet, null, tint = QrisTeal, modifier = Modifier.padding(15.dp))
                    }
                    Text("Carlita Amanda", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                    Text("Easy Mudharabah | ******287", color = Color.Gray, fontSize = 13.sp)
                    DummyPaymentQr(Modifier.padding(top = 16.dp).size(205.dp))
                    Text("BYOND-3287-15062026", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                    Text(
                        "QR ini adalah data dummy untuk kebutuhan prototipe.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 10.dp)
            ) {
                Button(
                    onClick = {
                        saveDummyQr(context)
                        Toast.makeText(context, "QR berhasil disimpan ke galeri", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = QrisTeal),
                    border = androidx.compose.foundation.BorderStroke(1.dp, QrisTeal)
                ) {
                    Icon(Icons.Default.SaveAlt, null, modifier = Modifier.size(18.dp))
                    Text("Simpan", modifier = Modifier.padding(start = 8.dp))
                }
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "QR Bayar Carlita Amanda\nEasy Mudharabah ******287\nKode: BYOND-3287-15062026"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan QR Bayar"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = QrisTeal)
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                    Text("Bagikan", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        QrisTabs(
            scanSelected = false,
            onScan = onScan,
            onPay = {},
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun DummyPaymentQr(modifier: Modifier = Modifier) {
    val modules = 29
    Canvas(modifier.background(Color.White)) {
        val cell = size.minDimension / modules
        fun finder(left: Int, top: Int) {
            drawRect(Color.Black, Offset(left * cell, top * cell), Size(7 * cell, 7 * cell))
            drawRect(Color.White, Offset((left + 1) * cell, (top + 1) * cell), Size(5 * cell, 5 * cell))
            drawRect(Color.Black, Offset((left + 2) * cell, (top + 2) * cell), Size(3 * cell, 3 * cell))
        }
        finder(1, 1)
        finder(modules - 8, 1)
        finder(1, modules - 8)
        for (row in 0 until modules) {
            for (column in 0 until modules) {
                val inFinder =
                    (column in 1..7 && row in 1..7) ||
                    (column in modules - 8 until modules - 1 && row in 1..7) ||
                    (column in 1..7 && row in modules - 8 until modules - 1)
                val filled = ((row * 17 + column * 31 + row * column) % 7) < 3
                if (!inFinder && filled) {
                    drawRect(
                        Color.Black,
                        Offset(column * cell, row * cell),
                        Size(cell + .5f, cell + .5f)
                    )
                }
            }
        }
    }
}

private fun saveDummyQr(context: Context) {
    val bitmap = Bitmap.createBitmap(900, 900, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint().apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.FILL
        isAntiAlias = false
    }
    val modules = 29
    val cell = bitmap.width.toFloat() / modules
    fun finder(left: Int, top: Int) {
        canvas.drawRect(left * cell, top * cell, (left + 7) * cell, (top + 7) * cell, paint)
        paint.color = android.graphics.Color.WHITE
        canvas.drawRect((left + 1) * cell, (top + 1) * cell, (left + 6) * cell, (top + 6) * cell, paint)
        paint.color = android.graphics.Color.BLACK
        canvas.drawRect((left + 2) * cell, (top + 2) * cell, (left + 5) * cell, (top + 5) * cell, paint)
    }
    finder(1, 1)
    finder(modules - 8, 1)
    finder(1, modules - 8)
    for (row in 0 until modules) {
        for (column in 0 until modules) {
            val inFinder =
                (column in 1..7 && row in 1..7) ||
                (column in modules - 8 until modules - 1 && row in 1..7) ||
                (column in 1..7 && row in modules - 8 until modules - 1)
            if (!inFinder && ((row * 17 + column * 31 + row * column) % 7) < 3) {
                canvas.drawRect(column * cell, row * cell, (column + 1) * cell, (row + 1) * cell, paint)
            }
        }
    }
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "BYOND_QR_Bayar_${System.currentTimeMillis()}.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BYOND")
    }
    context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)?.let { uri ->
        context.contentResolver.openOutputStream(uri)?.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
    bitmap.recycle()
}

@Composable
private fun QrisTabs(
    scanSelected: Boolean,
    onScan: () -> Unit,
    onPay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        shadowElevation = 5.dp,
        modifier = modifier.navigationBarsPadding().padding(bottom = 14.dp).size(304.dp, 52.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = if (scanSelected) QrisTeal else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(6.dp).weight(1f).fillMaxSize().clickable(onClick = onScan)
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.QrCodeScanner,
                        null,
                        tint = if (scanSelected) Color.White else QrisTeal,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "Pindai QR",
                        color = if (scanSelected) Color.White else QrisTeal,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            Surface(
                color = if (!scanSelected) QrisTeal else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(6.dp).weight(1f).fillMaxSize().clickable(onClick = onPay)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("QR Bayar", color = if (!scanSelected) Color.White else QrisTeal)
                }
            }
        }
    }
}

@Composable
private fun QrisInput(
    amount: String,
    onBack: () -> Unit,
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onContinue: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(Color(0xFFFAFAFA)).statusBarsPadding()) {
        QrisHeader("QRIS", onBack, Color.Black)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 16.dp)) {
            Surface(color = QrisTeal, shape = CircleShape, modifier = Modifier.size(60.dp)) {
                Icon(Icons.Default.Storefront, null, tint = Color.White, modifier = Modifier.padding(16.dp))
            }
            Text("DINNCAFE", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 12.dp))
            Text("Yogyakarta | 0000850007652", color = Color.Gray, fontSize = 13.sp)
            Text("Nominal", color = Color.Gray, modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, QrisTeal),
                modifier = Modifier.fillMaxWidth().height(58.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(if (amount.isEmpty()) "Rp" else rupiahPlain(amount.toLongOrNull() ?: 0), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    if (amount.isNotEmpty()) {
                        Surface(color = Color.LightGray, shape = CircleShape, modifier = Modifier.size(22.dp).clickable { repeat(amount.length) { onDelete() } }) {
                            Text("x", color = Color.White, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        Column(Modifier.fillMaxWidth().background(Color.White).padding(16.dp, 18.dp)) {
            Text("Sumber Dana", color = Color.Gray)
            Surface(
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, QrisTeal),
                color = Color.White,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(72.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                    Surface(color = QrisTeal, shape = RoundedCornerShape(8.dp), modifier = Modifier.size(55.dp)) {
                        Icon(Icons.Default.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.padding(15.dp))
                    }
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("Easy Mudharabah | ******287", fontSize = 13.sp)
                        Text("● ● ● ● ● ●", fontSize = 16.sp, modifier = Modifier.padding(top = 7.dp))
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        NumberPad(onDigit, onDelete)
        Button(
            onClick = onContinue,
            enabled = (amount.toLongOrNull() ?: 0) > 0,
            colors = ButtonDefaults.buttonColors(containerColor = QrisTeal),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().padding(28.dp, 12.dp).height(50.dp).navigationBarsPadding()
        ) { Text("Selanjutnya") }
    }
}

@Composable
private fun NumberPad(onDigit: (String) -> Unit, onDelete: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 40.dp)) {
        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫")).forEach { row ->
            Row(horizontalArrangement = Arrangement.SpaceAround, modifier = Modifier.fillMaxWidth()) {
                row.forEach { key ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(72.dp, 48.dp).clickable(enabled = key.isNotEmpty()) {
                            if (key == "⌫") onDelete() else onDigit(key)
                        }
                    ) {
                        if (key == "⌫") Icon(Icons.Default.Backspace, key, tint = QrisTeal) else Text(key, color = QrisTeal, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun QrisConfirmation(amount: Long, onDismiss: () -> Unit, onContinue: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .65f)).clickable(onClick = onDismiss)) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().clickable {}
        ) {
            Column(modifier = Modifier.navigationBarsPadding().padding(20.dp)) {
                Text("Konfirmasi QRIS", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 22.dp)) {
                    Surface(color = QrisTeal, shape = CircleShape, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Storefront, null, tint = Color.White, modifier = Modifier.padding(13.dp))
                    }
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("DINNCAFE", fontWeight = FontWeight.Bold)
                        Text("Yogyakarta | 0000850007652", color = Color.Gray, fontSize = 12.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 20.dp)) {
                    Text("Nominal", color = Color.Gray)
                    Spacer(Modifier.weight(1f))
                    Text(rupiah(amount), color = Color.Gray)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, QrisTeal),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Text("Total", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text(rupiah(amount), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = QrisTeal),
                    modifier = Modifier.fillMaxWidth().padding(top = 28.dp).height(50.dp)
                ) { Text("Selanjutnya") }
            }
        }
    }
}

@Composable
private fun QrisPin(onBack: () -> Unit, onSuccess: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var invalidDots by remember { mutableStateOf(false) }
    LaunchedEffect(invalidDots) {
        if (invalidDots) {
            delay(450)
            showError = true
            delay(900)
            pin = ""
            showError = false
            invalidDots = false
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
        QrisHeader("PIN", onBack, Color.Black)
        Spacer(Modifier.height(130.dp))
        Text("Masukkan PIN BSI Mobile Anda", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.padding(top = 48.dp)) {
            repeat(6) { index ->
                val dotColor = when {
                    invalidDots -> Color(0xFFBA1A1A)
                    index < pin.length -> QrisTeal
                    else -> Color.LightGray
                }
                Box(Modifier.size(20.dp).background(dotColor, CircleShape))
            }
        }
        if (showError) {
            Text("PIN tidak sesuai. Coba lagi.", color = Color(0xFFBA1A1A), modifier = Modifier.padding(top = 18.dp))
        }
        Spacer(Modifier.weight(1f))
        NumberPad(
            onDigit = {
                if (pin.length < 6 && !invalidDots) {
                    pin += it
                    if (pin.length == 6) {
                        if (pin == "112233") onSuccess() else invalidDots = true
                    }
                }
            },
            onDelete = { if (!invalidDots) pin = pin.dropLast(1) }
        )
        Spacer(Modifier.height(40.dp).navigationBarsPadding())
    }
}

@Composable
private fun QrisReceipt(amount: Long, onHome: () -> Unit) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize().background(Color(0xFFF7F8F8))) {
        Box(Modifier.fillMaxWidth().height(180.dp).background(Color(0xFF438F8B)))
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).statusBarsPadding().padding(top = 55.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                Surface(color = QrisTeal, shape = CircleShape, modifier = Modifier.size(72.dp)) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.padding(18.dp))
                }
                Text(rupiah(amount), color = QrisTeal, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
                Text("Alhamdulillah, transaksi berhasil", fontSize = 18.sp)
                Text("15 Juni 2026, 21:10 WIB", color = Color.Gray, modifier = Modifier.padding(top = 10.dp))
                ReceiptPair("Nama Merchant", "DINNCAFE")
                ReceiptPair("Lokasi Merchant", "Yogyakarta")
                ReceiptPair("Sumber Dana", "BSI - XXXXXX3287")
                Text("Lihat Detail⌄", color = Color.Gray, modifier = Modifier.padding(top = 18.dp))
                Text(
                    "Terima kasih telah menggunakan BYOND. Semoga layanan kami memberi kemudahan dan keberkahan untuk Anda.",
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 22.dp)
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 38.dp)
        ) {
            Button(
                onClick = {
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Resi QRIS BYOND\nMerchant: DINNCAFE\nNominal: ${rupiah(amount)}\nStatus: Berhasil"
                        )
                    }, "Bagikan resi QRIS"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8E8E8), contentColor = Color.Black)
            ) {
                Icon(Icons.Default.Share, null)
                Text("Bagikan", modifier = Modifier.padding(start = 8.dp))
            }
            Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = QrisTeal)) {
                Icon(Icons.Default.Home, null)
                Text("Beranda", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ReceiptPair(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        Text(label, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QrisHeader(title: String, onBack: () -> Unit, color: Color) {
    Box(Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 16.dp)) {
        Surface(
            color = if (color == Color.White) Color.White.copy(alpha = .18f) else Color(0xFFF2F2F2),
            shape = CircleShape,
            modifier = Modifier.align(Alignment.CenterStart).size(42.dp).clickable(onClick = onBack)
        ) { Icon(Icons.Default.ArrowBack, "Kembali", tint = color, modifier = Modifier.padding(9.dp)) }
        Text(title, color = color, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
    }
}

private fun rupiah(value: Long): String =
    "Rp" + NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID")).format(value)

private fun rupiahPlain(value: Long): String = rupiah(value)
