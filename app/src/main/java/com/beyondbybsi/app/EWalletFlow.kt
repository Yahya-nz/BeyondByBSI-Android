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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.beyondbybsi.app.data.local.FavoriteEWalletEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val WalletTeal = Color(0xFF00A9A5)
private val WalletGray = Color(0xFF909090)
private const val WALLET_PIN = "112233"

private data class WalletProvider(val name: String, val logo: Int?, val color: Color)
private data class WalletRecipient(
    val name: String,
    val provider: WalletProvider,
    val phone: String,
    val favorite: Boolean = true
)

private enum class WalletPage { List, Add, Amount, Pin, Receipt }
private enum class WalletOverlay { Providers, Confirmation, Loading, CancelTransaction }
private enum class WalletCancelTarget { List, Add }

private val walletProviders = listOf(
    WalletProvider("ShopeePay", R.drawable.logo_shopee, Color(0xFFFF523A)),
    WalletProvider("GoPay", R.drawable.logo_gopay, Color(0xFF08ADD0)),
    WalletProvider("DANA", R.drawable.logo_dana, Color(0xFF1687E8)),
    WalletProvider("OVO", R.drawable.logo_ovo, Color(0xFF5B28CE)),
    WalletProvider("LinkAja", null, Color(0xFFE42534))
)

@Composable
fun EWalletFlow(onBack: () -> Unit, onHome: () -> Unit) {
    val repository = remember { ByondServices.repository }
    val scope = rememberCoroutineScope()
    val storedFavorites by repository.eWalletFavorites.collectAsState(initial = emptyList())
    var page by remember { mutableStateOf(WalletPage.List) }
    var overlay by remember { mutableStateOf<WalletOverlay?>(null) }
    var selectedProvider by remember { mutableStateOf(walletProviders.first()) }
    var selectedRecipient by remember { mutableStateOf<WalletRecipient?>(null) }
    var amount by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var fromNewRecipient by remember { mutableStateOf(false) }
    var cancelTarget by remember { mutableStateOf(WalletCancelTarget.List) }
    var saveFavorite by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(emptyList<WalletRecipient>()) }

    LaunchedEffect(storedFavorites) {
        favorites = storedFavorites.map { it.toWalletRecipient() }
    }

    BackHandler {
        when {
            overlay != null -> overlay = null
            page == WalletPage.List -> onBack()
            page == WalletPage.Receipt -> onHome()
            page == WalletPage.Add && newPhone.isNotEmpty() -> {
                cancelTarget = WalletCancelTarget.List
                overlay = WalletOverlay.CancelTransaction
            }
            page == WalletPage.Amount && amount.isNotEmpty() -> {
                cancelTarget = if (fromNewRecipient) WalletCancelTarget.Add else WalletCancelTarget.List
                overlay = WalletOverlay.CancelTransaction
            }
            page == WalletPage.Amount && fromNewRecipient -> page = WalletPage.Add
            else -> page = WalletPage.List
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (page) {
            WalletPage.List -> WalletListScreen(
                favorites = favorites,
                onBack = onBack,
                onSelect = {
                    selectedRecipient = it
                    selectedProvider = it.provider
                    amount = ""
                    fromNewRecipient = false
                    saveFavorite = it.favorite
                    page = WalletPage.Amount
                },
                onDelete = { recipient ->
                    favorites = favorites.filterNot {
                        it.provider.name == recipient.provider.name && it.phone == recipient.phone
                    }
                    scope.launch {
                        repository.deleteEWalletFavorite(recipient.provider.name.providerId(), recipient.phone)
                    }
                },
                onAdd = {
                    newPhone = ""
                    page = WalletPage.Add
                }
            )
            WalletPage.Add -> WalletAddScreen(
                provider = selectedProvider,
                phone = newPhone,
                onPhoneChange = { newPhone = it },
                onBack = {
                    if (newPhone.isNotEmpty()) {
                        cancelTarget = WalletCancelTarget.List
                        overlay = WalletOverlay.CancelTransaction
                    } else {
                        page = WalletPage.List
                    }
                },
                onPickProvider = { overlay = WalletOverlay.Providers },
                onContinue = {
                    selectedRecipient = WalletRecipient("CXXXXXXXA", selectedProvider, it, false)
                    amount = ""
                    fromNewRecipient = true
                    saveFavorite = false
                    page = WalletPage.Amount
                }
            )
            WalletPage.Amount -> WalletAmountScreen(
                recipient = requireNotNull(selectedRecipient),
                amount = amount,
                saveFavorite = saveFavorite,
                onAmountChange = { amount = it.filter(Char::isDigit).take(9) },
                onSaveFavoriteChange = { saveFavorite = it },
                onBack = {
                    if (amount.isNotEmpty()) {
                        cancelTarget = if (fromNewRecipient) WalletCancelTarget.Add else WalletCancelTarget.List
                        overlay = WalletOverlay.CancelTransaction
                    } else {
                        page = if (fromNewRecipient) WalletPage.Add else WalletPage.List
                    }
                },
                onContinue = { overlay = WalletOverlay.Confirmation }
            )
            WalletPage.Pin -> WalletPinScreen(
                onBack = { page = WalletPage.Amount },
                onSuccess = {
                    val recipient = requireNotNull(selectedRecipient)
                    if (saveFavorite && favorites.none { it.provider.name == recipient.provider.name && it.phone == recipient.phone }) {
                        favorites = favorites + recipient.copy(favorite = true)
                        scope.launch {
                            repository.saveEWalletFavorite(
                                alias = recipient.name,
                                providerId = recipient.provider.name.providerId(),
                                providerName = recipient.provider.name,
                                phone = recipient.phone
                            )
                        }
                    }
                    scope.launch {
                        repository.recordEWallet(
                            alias = recipient.name,
                            providerName = recipient.provider.name,
                            phone = recipient.phone,
                            amount = amount.toLongOrNull() ?: 0L
                        )
                    }
                    overlay = WalletOverlay.Loading
                }
            )
            WalletPage.Receipt -> WalletReceipt(
                recipient = requireNotNull(selectedRecipient),
                amount = amount.toLongOrNull() ?: 0L,
                onHome = onHome
            )
        }

        when (overlay) {
            WalletOverlay.Providers -> WalletProviderPicker(
                onDismiss = { overlay = null },
                onSelect = {
                    selectedProvider = it
                    overlay = null
                }
            )
            WalletOverlay.Confirmation -> WalletConfirmation(
                recipient = requireNotNull(selectedRecipient),
                amount = amount.toLongOrNull() ?: 0L,
                onDismiss = { overlay = null },
                onContinue = {
                    overlay = null
                    page = WalletPage.Pin
                }
            )
            WalletOverlay.Loading -> WalletLoading {
                overlay = null
                page = WalletPage.Receipt
            }
            WalletOverlay.CancelTransaction -> WalletCancelTransactionDialog(
                onDismiss = { overlay = null },
                onConfirm = {
                    amount = ""
                    saveFavorite = false
                    overlay = null
                    page = when (cancelTarget) {
                        WalletCancelTarget.List -> {
                            newPhone = ""
                            fromNewRecipient = false
                            WalletPage.List
                        }
                        WalletCancelTarget.Add -> WalletPage.Add
                    }
                }
            )
            null -> Unit
        }
    }
}

@Composable
private fun WalletListScreen(
    favorites: List<WalletRecipient>,
    onBack: () -> Unit,
    onSelect: (WalletRecipient) -> Unit,
    onDelete: (WalletRecipient) -> Unit,
    onAdd: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val recent = listOf(
        WalletRecipient("Raisa Anggraini", walletProviders[1], "089765432233", false),
        WalletRecipient("CarlitaAm", walletProviders[0], "0896575540987", false)
    )
    val visible = favorites.filter {
        query.isBlank() || it.name.contains(query, true) || it.phone.contains(query) || it.provider.name.contains(query, true)
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        WalletHeader("Top-up E-Wallet", onBack)
        LazyColumn(contentPadding = PaddingValues(bottom = 92.dp), modifier = Modifier.weight(1f)) {
            item {
                SectionTitle("Transaksi Terbaru")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)
                ) {
                    recent.forEach { recipient -> WalletRecentCard(recipient) { onSelect(recipient) } }
                }
                HorizontalDivider(Modifier.padding(top = 16.dp), thickness = 8.dp, color = Color(0xFFF8F8F8))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text("E-Wallet Ku", color = Color(0xFF555555), fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("Edit", color = WalletGray, fontSize = 13.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
                    WalletBalanceCard("ShopeePay", R.drawable.logo_shopee, Color(0xFFFF523A)) {
                        onSelect(favorites.first { it.provider.name == "ShopeePay" })
                    }
                    WalletBalanceCard("GoPay", R.drawable.logo_gopay, Color(0xFF08ADD0)) {
                        onSelect(recent.first { it.provider.name == "GoPay" })
                    }
                }
                HorizontalDivider(Modifier.padding(top = 16.dp), thickness = 8.dp, color = Color(0xFFF8F8F8))
                SectionTitle("Favorit")
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    placeholder = { Text("Cari penerima disini") },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }
            items(visible, key = { "${it.provider.name}-${it.phone}" }) { recipient ->
                WalletRecipientRow(
                    recipient = recipient,
                    onClick = { onSelect(recipient) },
                    onDelete = { onDelete(recipient) }
                )
            }
        }
        Button(
            onClick = onAdd,
            colors = ButtonDefaults.buttonColors(containerColor = WalletTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 30.dp, vertical = 10.dp).height(50.dp)
        ) {
            Text("Tambah Penerima Baru")
        }
    }
}

@Composable
private fun WalletHeader(title: String, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().statusBarsPadding().height(66.dp).padding(horizontal = 12.dp)
    ) {
        Surface(color = Color(0xFFF2F2F2), shape = CircleShape) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ArrowBack, "Kembali")
            }
        }
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
        Spacer(Modifier.size(38.dp))
    }
}

@Composable private fun SectionTitle(text: String) {
    Text(text, color = Color(0xFF555555), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp))
}

@Composable
private fun ProviderLogo(provider: WalletProvider, size: Int = 30) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(size.dp).background(Color(0xFFEAF7F6), CircleShape)) {
        if (provider.logo != null) {
            Image(painterResource(provider.logo), provider.name, contentScale = ContentScale.Fit, modifier = Modifier.padding(5.dp))
        } else {
            Text(provider.name.take(1), color = provider.color, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WalletRecentCard(recipient: WalletRecipient, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), shadowElevation = 2.dp, modifier = Modifier.width(270.dp).clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            ProviderLogo(recipient.provider, 44)
            Column(Modifier.padding(start = 12.dp)) {
                Text(recipient.name, fontWeight = FontWeight.SemiBold)
                Text("${recipient.provider.name} | ${recipient.phone}", color = WalletGray, fontSize = 13.sp)
                Text("Rp41.000", color = WalletGray, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun WalletBalanceCard(label: String, logo: Int, color: Color, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), shadowElevation = 2.dp, modifier = Modifier.width(98.dp).height(82.dp).clickable(onClick = onClick)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                Image(painterResource(logo), label, modifier = Modifier.size(28.dp))
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(30.dp).background(color)) {
                Text("Rp14.000", color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun WalletRecipientRow(recipient: WalletRecipient, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 28.dp, vertical = 10.dp)) {
        ProviderLogo(recipient.provider, 42)
        Column(Modifier.padding(start = 16.dp)) {
            Text(recipient.name, fontWeight = FontWeight.SemiBold)
            Text("${recipient.provider.name} | ${recipient.phone}", color = WalletGray, fontSize = 13.sp)
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Star, "Hapus favorit", tint = Color(0xFFFFAB35))
        }
    }
}

@Composable
private fun WalletAddScreen(
    provider: WalletProvider,
    phone: String,
    onPhoneChange: (String) -> Unit,
    onBack: () -> Unit,
    onPickProvider: () -> Unit,
    onContinue: (String) -> Unit
) {
    val valid = phone == "0897975543222"
    val invalid = phone.isNotEmpty() && !valid
    Column(Modifier.fillMaxSize().background(Color.White)) {
        WalletHeader("Top-up ${provider.name}", onBack)
        Text("E-Wallet Tujuan", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0D0D0)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable(onClick = onPickProvider)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                ProviderLogo(provider)
                Text(provider.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
            }
        }
        Text("Nomor Handphone", color = Color.Gray, modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { onPhoneChange(it.filter(Char::isDigit).take(15)) },
            leadingIcon = { Icon(Icons.Default.Person, null) },
            trailingIcon = {
                if (phone.isNotEmpty()) IconButton(onClick = { onPhoneChange("") }) { Icon(Icons.Default.Close, "Hapus") }
            },
            placeholder = { Text("Masukkan nomor handphone") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            isError = invalid,
            supportingText = {
                if (invalid) Text("Nomor tidak ditemukan, silakan coba lagi")
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WalletTeal,
                errorBorderColor = Color(0xFFBA1A1A),
                errorSupportingTextColor = Color(0xFFBA1A1A)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        if (valid) {
            Text("Nomor terdaftar atas nama CXXXXXXXA", color = WalletTeal, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { onContinue(phone) },
            enabled = valid,
            colors = ButtonDefaults.buttonColors(containerColor = WalletTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(28.dp).height(50.dp)
        ) { Text("Selanjutnya") }
    }
}

@Composable
private fun WalletAmountScreen(
    recipient: WalletRecipient,
    amount: String,
    saveFavorite: Boolean,
    onAmountChange: (String) -> Unit,
    onSaveFavoriteChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val amountNumber = amount.toLongOrNull() ?: 0L
    Column(Modifier.fillMaxSize().background(Color.White)) {
        WalletHeader("Top-up ${recipient.provider.name}", onBack)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            ProviderLogo(recipient.provider, 62)
            Text(recipient.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            Text("${recipient.provider.name} | ${recipient.phone}", color = WalletGray)
            if (recipient.favorite) {
                Surface(color = Color(0xFFEAF8F7), shape = CircleShape, border = androidx.compose.foundation.BorderStroke(1.dp, WalletTeal), modifier = Modifier.padding(top = 8.dp)) {
                    Text("✓  Tersimpan sebagai Favorit", color = Color(0xFF176B65), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp))
                }
            }
        }
        Text("Nominal", color = Color.Gray, modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            prefix = { Text("Rp", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
            placeholder = { Text("0", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
            trailingIcon = {
                if (amount.isNotEmpty()) {
                    IconButton(onClick = { onAmountChange("") }) {
                        Icon(Icons.Default.Close, "Hapus nominal")
                    }
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = WalletTeal),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Text("*Minimum transaksi Rp10.000", color = WalletGray, fontSize = 12.sp, modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            listOf(10_000, 30_000, 50_000, 100_000, 150_000).forEach { preset ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (amountNumber == preset.toLong()) WalletTeal else Color(0xFFD5D5D5)),
                    modifier = Modifier.clickable { onAmountChange(preset.toString()) }
                ) {
                    Text("Rp${preset.toLong().walletRupiah()}", color = if (amountNumber == preset.toLong()) WalletTeal else WalletGray, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
                }
            }
        }
        if (!recipient.favorite) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onSaveFavoriteChange(!saveFavorite) }.padding(horizontal = 8.dp, vertical = 8.dp)) {
                Checkbox(checked = saveFavorite, onCheckedChange = onSaveFavoriteChange, colors = CheckboxDefaults.colors(checkedColor = WalletTeal))
                Text("Simpan sebagai Favorit", color = if (saveFavorite) Color.Black else WalletGray)
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Sumber Dana", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        WalletSourceAccount()
        Button(
            onClick = onContinue,
            enabled = amountNumber >= 10_000,
            colors = ButtonDefaults.buttonColors(containerColor = WalletTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(50.dp)
        ) { Text("Selanjutnya") }
    }
}

@Composable
private fun WalletSourceAccount() {
    Surface(shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, WalletTeal), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            Box(Modifier.size(width = 58.dp, height = 44.dp).background(Brush.linearGradient(listOf(Color(0xFF16736D), WalletTeal)), RoundedCornerShape(6.dp)))
            Column(Modifier.padding(start = 12.dp)) {
                Text("Easy Mudharabah | ******287", fontSize = 13.sp)
                Text("● ● ● ● ● ●", fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

@Composable
private fun WalletProviderPicker(onDismiss: () -> Unit, onSelect: (WalletProvider) -> Unit) {
    WalletSheet(onDismiss, 390.dp) {
        Text("Pilih E-Wallet Tujuan", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        walletProviders.forEach { provider ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onSelect(provider) }.padding(vertical = 10.dp)) {
                ProviderLogo(provider)
                Text(provider.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 14.dp))
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun WalletConfirmation(
    recipient: WalletRecipient,
    amount: Long,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    val fee = if (recipient.provider.name == "GoPay") 1_000L else 0L
    WalletSheet(onDismiss, 430.dp) {
        Text("Konfirmasi Top-up", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            ProviderLogo(recipient.provider, 44)
            Column(Modifier.padding(start = 14.dp)) {
                Text(recipient.name, fontWeight = FontWeight.Bold)
                Text("${recipient.provider.name} | ${recipient.phone}", color = WalletGray)
            }
        }
        HorizontalDivider()
        WalletSummary("Nominal", "Rp${amount.walletRupiah()}")
        WalletSummary("Biaya Admin", if (fee == 0L) "-" else "Rp${fee.walletRupiah()}")
        Surface(shape = RoundedCornerShape(10.dp), border = androidx.compose.foundation.BorderStroke(1.dp, WalletTeal), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
            Row(Modifier.padding(14.dp)) {
                Text("Total", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Rp${(amount + fee).walletRupiah()}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onContinue, colors = ButtonDefaults.buttonColors(containerColor = WalletTeal), shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().height(50.dp)) {
            Text("Selanjutnya")
        }
    }
}

@Composable private fun WalletSummary(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Text(label, color = Color.Gray)
        Spacer(Modifier.weight(1f))
        Text(value, color = Color.Gray)
    }
}

@Composable
private fun WalletPinScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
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

    Column(Modifier.fillMaxSize().background(Color.White)) {
        WalletHeader("PIN", onBack)
        Text("Masukkan PIN BSI Mobile Anda", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 55.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 44.dp)) {
            repeat(6) { index ->
                val dotColor = when {
                    invalidDots -> Color(0xFFBA1A1A)
                    index < pin.length -> WalletTeal
                    else -> Color(0xFFD9D9D9)
                }
                Box(Modifier.size(17.dp).background(dotColor, CircleShape))
            }
        }
        if (showError) {
            Text(
                "PIN tidak sesuai. Coba lagi.",
                color = Color(0xFFBA1A1A),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 18.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Surface(color = Color.White, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Column(Modifier.padding(vertical = 22.dp)) {
                listOf("1","2","3","4","5","6","7","8","9","","0","⌫").chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            TextButton(
                                onClick = {
                                    when {
                                        key == "⌫" -> pin = pin.dropLast(1)
                                        key.isNotEmpty() && pin.length < 6 -> {
                                            pin += key
                                            if (pin.length == 6) {
                                                if (pin == WALLET_PIN) onSuccess() else invalidDots = true
                                            }
                                        }
                                    }
                                },
                                enabled = key.isNotEmpty(),
                                modifier = Modifier.size(width = 92.dp, height = 68.dp)
                            ) {
                                if (key == "⌫") Icon(Icons.Default.Backspace, "Hapus", tint = WalletTeal) else Text(key, color = WalletTeal, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletCancelTransactionDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.58f))
            .clickable(onClick = onDismiss)
            .padding(horizontal = 32.dp)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().clickable {}
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(20.dp)) {
                Surface(color = Color(0xFFDDF1EF), shape = CircleShape, modifier = Modifier.size(58.dp)) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = Color(0xFF007B78),
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Text("Batalkan Transaksi?", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(top = 14.dp))
                Text(
                    "Data transaksi yang telah diisi akan\ndihapus.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 7.dp, bottom = 22.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = WalletGray),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7C7C7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Batal") }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = WalletTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Keluar") }
                }
            }
        }
    }
}

@Composable
private fun WalletLoading(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1_500)
        onFinished()
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f))) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
                CircularProgressIndicator(color = WalletTeal)
                Text("Memproses top-up...", modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
private fun WalletReceipt(recipient: WalletRecipient, amount: Long, onHome: () -> Unit) {
    val context = LocalContext.current
    val fee = if (recipient.provider.name == "GoPay") 1_000L else 0L
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF3E938E), Color.White), endY = 460f)).statusBarsPadding().padding(horizontal = 20.dp)
    ) {
        Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(top = 42.dp)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp).background(WalletTeal, CircleShape)) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(44.dp))
                }
                Text("Rp${(amount + fee).walletRupiah()}", color = WalletTeal, fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                Text("Alhamdulillah, transaksi berhasil", fontSize = 16.sp)
                Text("15 Juni 2026, 21:10 WIB", color = WalletGray, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                Row(Modifier.fillMaxWidth().padding(top = 18.dp)) {
                    Column {
                        Text("Penerima", color = WalletGray, fontSize = 13.sp)
                        Text(recipient.name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("${recipient.provider.name} |\n${recipient.phone}", textAlign = TextAlign.End, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                Row(Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Column {
                        Text("Sumber Dana", color = WalletGray, fontSize = 13.sp)
                        Text("Carlita Amanda", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("BSI - XXXXXX3287", textAlign = TextAlign.End, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
                HorizontalDivider(Modifier.padding(vertical = 14.dp))
                Text("Lihat Detail", color = WalletGray)
                Text("Terima kasih telah menggunakan BYOND. Semoga layanan kami memberi kemudahan dan keberkahan untuk Anda.", color = Color.LightGray, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 20.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(top = 26.dp)) {
            Button(
                onClick = {
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Resi Top-up BYOND\n${recipient.provider.name} | ${recipient.phone}\nNominal: Rp${(amount + fee).walletRupiah()}\nStatus: Berhasil"
                        )
                    }, "Bagikan resi top-up"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F1F1), contentColor = Color.Black)
            ) {
                Icon(Icons.Default.Share, null)
                Text("Bagikan", modifier = Modifier.padding(start = 8.dp))
            }
            Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = WalletTeal)) {
                Icon(Icons.Default.Home, null)
                Text("Beranda", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun WalletSheet(onDismiss: () -> Unit, height: androidx.compose.ui.unit.Dp, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).clickable(onClick = onDismiss))
        Surface(color = Color.White, shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp), modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height).clickable {}) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 16.dp)) {
                Box(Modifier.padding(vertical = 12.dp).width(54.dp).height(4.dp).background(Color(0xFFD2D2D2), CircleShape))
                content()
            }
        }
    }
}

private fun Long.walletRupiah(): String = NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)

private fun FavoriteEWalletEntity.toWalletRecipient(): WalletRecipient {
    val provider = walletProviders.firstOrNull { it.name.equals(providerName, ignoreCase = true) }
        ?: walletProviders.first()
    return WalletRecipient(alias, provider, phone, favorite)
}

private fun String.providerId(): String =
    lowercase(Locale.US).replace(" ", "").replace("-", "")
