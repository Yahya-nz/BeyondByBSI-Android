package com.beyondbybsi.app

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonAdd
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.beyondbybsi.app.data.local.FavoriteTransferEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val TransferTeal = Color(0xFF00A9A5)
private val TransferDark = Color(0xFF171717)
private val TransferGray = Color(0xFF8D8D8D)
private const val TRANSACTION_PIN = "112233"

private data class Recipient(
    val name: String,
    val bank: String,
    val account: String,
    val favorite: Boolean = true
)

private data class BankOption(
    val name: String,
    val logo: Int
)

private enum class TransferPage {
    Recipients, AddRecipient, Amount, Pin, Receipt
}

private enum class TransferOverlay {
    Banks, Methods, Confirmation, Loading, AddFavorite, DeleteFavorite, CancelTransaction
}

private enum class CancelTarget { Recipients, AddRecipient }

@Composable
fun TransferFlow(onBackHome: () -> Unit, onReceiptHome: () -> Unit = onBackHome) {
    val repository = remember { ByondServices.repository }
    val scope = rememberCoroutineScope()
    val storedFavorites by repository.transferFavorites.collectAsState(initial = emptyList())
    var page by remember { mutableStateOf(TransferPage.Recipients) }
    var overlay by remember { mutableStateOf<TransferOverlay?>(null) }
    var selectedRecipient by remember { mutableStateOf<Recipient?>(null) }
    var amount by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("BI-Fast") }
    var saveAsFavorite by remember { mutableStateOf(false) }
    var selectedBank by remember { mutableStateOf("BSI") }
    var newAccount by remember { mutableStateOf("") }
    var fromNewRecipient by remember { mutableStateOf(false) }
    var cancelTarget by remember { mutableStateOf(CancelTarget.Recipients) }
    var pendingFavorite by remember { mutableStateOf<Recipient?>(null) }
    var favoriteToastVisible by remember { mutableStateOf(false) }
    var favoriteDeletedToastVisible by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(emptyList<Recipient>()) }

    LaunchedEffect(storedFavorites) {
        favorites = storedFavorites.map { it.toRecipient() }
    }

    BackHandler {
        when {
            overlay != null -> overlay = null
            page == TransferPage.Recipients -> onBackHome()
            page == TransferPage.Receipt -> onBackHome()
            page == TransferPage.AddRecipient && newAccount.isNotEmpty() -> {
                cancelTarget = CancelTarget.Recipients
                overlay = TransferOverlay.CancelTransaction
            }
            page == TransferPage.Amount && amount.isNotEmpty() -> {
                cancelTarget = if (fromNewRecipient) CancelTarget.AddRecipient else CancelTarget.Recipients
                overlay = TransferOverlay.CancelTransaction
            }
            page == TransferPage.Amount && fromNewRecipient -> page = TransferPage.AddRecipient
            else -> page = TransferPage.Recipients
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (page) {
            TransferPage.Recipients -> RecipientListScreen(
                favorites = favorites,
                onBack = onBackHome,
                onSelect = {
                    selectedRecipient = it
                    amount = ""
                    fromNewRecipient = false
                    method = if (it.bank == "BSI") "Transfer Sesama BSI" else "BI-Fast"
                    saveAsFavorite = favorites.any { favorite ->
                        favorite.bank == it.bank && favorite.account == it.account && favorite.favorite
                    }
                    page = TransferPage.Amount
                },
                onAddRecentFavorite = { recipient ->
                    pendingFavorite = recipient
                    overlay = TransferOverlay.AddFavorite
                },
                onToggleFavorite = { recipient ->
                    pendingFavorite = recipient
                    overlay = TransferOverlay.DeleteFavorite
                },
                onAdd = {
                    newAccount = ""
                    page = TransferPage.AddRecipient
                }
            )
            TransferPage.AddRecipient -> AddRecipientScreen(
                selectedBank = selectedBank,
                account = newAccount,
                onAccountChange = { newAccount = it },
                onBack = {
                    if (newAccount.isNotEmpty()) {
                        cancelTarget = CancelTarget.Recipients
                        overlay = TransferOverlay.CancelTransaction
                    } else {
                        page = TransferPage.Recipients
                    }
                },
                onPickBank = { overlay = TransferOverlay.Banks },
                onValidated = { recipient ->
                    selectedRecipient = recipient
                    amount = ""
                    fromNewRecipient = true
                    method = "BI-Fast"
                    saveAsFavorite = false
                    page = TransferPage.Amount
                }
            )
            TransferPage.Amount -> AmountScreen(
                recipient = requireNotNull(selectedRecipient),
                amount = amount,
                method = method,
                saveAsFavorite = saveAsFavorite,
                onAmountChange = { amount = it.filter(Char::isDigit).take(12) },
                onSaveAsFavoriteChange = { checked ->
                    saveAsFavorite = checked
                    if (checked) {
                        val recipient = requireNotNull(selectedRecipient)
                        favorites = listOf(recipient.copy(favorite = true)) + favorites
                            .filterNot { it.bank == recipient.bank && it.account == recipient.account }
                        scope.launch {
                            repository.saveTransferFavorite(recipient.name, recipient.bank, recipient.account)
                        }
                        favoriteToastVisible = true
                    } else {
                        val recipient = requireNotNull(selectedRecipient)
                        favorites = favorites.filterNot {
                            it.bank == recipient.bank && it.account == recipient.account
                        }
                        scope.launch {
                            repository.deleteTransferFavorite(recipient.bank, recipient.account)
                        }
                    }
                },
                onBack = {
                    if (amount.isNotEmpty()) {
                        cancelTarget = if (fromNewRecipient) CancelTarget.AddRecipient else CancelTarget.Recipients
                        overlay = TransferOverlay.CancelTransaction
                    } else {
                        page = if (fromNewRecipient) TransferPage.AddRecipient else TransferPage.Recipients
                    }
                },
                onPickMethod = { overlay = TransferOverlay.Methods },
                onContinue = { overlay = TransferOverlay.Confirmation }
            )
            TransferPage.Pin -> PinScreen(
                onBack = { page = TransferPage.Amount },
                onSuccess = {
                    val recipient = requireNotNull(selectedRecipient)
                    if (saveAsFavorite && favorites.none { it.bank == recipient.bank && it.account == recipient.account }) {
                        favorites = favorites + recipient.copy(favorite = true)
                        scope.launch {
                            repository.saveTransferFavorite(recipient.name, recipient.bank, recipient.account)
                        }
                    }
                    scope.launch {
                        repository.recordTransfer(
                            recipientName = recipient.name,
                            bankCode = recipient.bank,
                            accountNumber = recipient.account,
                            amount = amount.toLongOrNull() ?: 0L,
                            fee = if (recipient.bank == "BSI") 0L else adminFee(method),
                            method = method
                        )
                    }
                    overlay = TransferOverlay.Loading
                }
            )
            TransferPage.Receipt -> ReceiptScreen(
                recipient = requireNotNull(selectedRecipient),
                amount = amount.toLongOrNull() ?: 0L,
                method = method,
                onHome = onReceiptHome
            )
        }

        when (overlay) {
            TransferOverlay.Banks -> BankPicker(
                onDismiss = { overlay = null },
                onSelect = {
                    selectedBank = it.name
                    overlay = null
                }
            )
            TransferOverlay.Methods -> MethodPicker(
                selected = method,
                onDismiss = { overlay = null },
                onSelect = {
                    method = it
                    overlay = null
                }
            )
            TransferOverlay.Confirmation -> ConfirmationSheet(
                recipient = requireNotNull(selectedRecipient),
                amount = amount.toLongOrNull() ?: 0L,
                method = method,
                onDismiss = { overlay = null },
                onContinue = {
                    overlay = null
                    page = TransferPage.Pin
                }
            )
            TransferOverlay.Loading -> LoadingOverlay {
                overlay = null
                page = TransferPage.Receipt
            }
            TransferOverlay.AddFavorite -> AddFavoriteDialog(
                onDismiss = {
                    pendingFavorite = null
                    overlay = null
                },
                onConfirm = {
                    val recipient = requireNotNull(pendingFavorite)
                    favorites = listOf(recipient.copy(favorite = true)) + favorites
                        .filterNot { it.bank == recipient.bank && it.account == recipient.account }
                    scope.launch {
                        repository.saveTransferFavorite(recipient.name, recipient.bank, recipient.account)
                    }
                    pendingFavorite = null
                    overlay = null
                    favoriteToastVisible = true
                }
            )
            TransferOverlay.DeleteFavorite -> DeleteFavoriteSheet(
                recipient = requireNotNull(pendingFavorite),
                onDismiss = {
                    pendingFavorite = null
                    overlay = null
                },
                onConfirm = {
                    val recipient = requireNotNull(pendingFavorite)
                    favorites = favorites.filterNot {
                        it.bank == recipient.bank && it.account == recipient.account
                    }
                    scope.launch {
                        repository.deleteTransferFavorite(recipient.bank, recipient.account)
                    }
                    pendingFavorite = null
                    overlay = null
                    favoriteDeletedToastVisible = true
                }
            )
            TransferOverlay.CancelTransaction -> CancelTransactionDialog(
                onDismiss = { overlay = null },
                onConfirm = {
                    amount = ""
                    saveAsFavorite = false
                    overlay = null
                    page = when (cancelTarget) {
                        CancelTarget.Recipients -> {
                            newAccount = ""
                            fromNewRecipient = false
                            TransferPage.Recipients
                        }
                        CancelTarget.AddRecipient -> TransferPage.AddRecipient
                    }
                }
            )
            null -> Unit
        }

        if (favoriteToastVisible) {
            FavoriteToast("Penerima ditambahkan ke favorit!", Modifier.align(Alignment.TopCenter))
            LaunchedEffect(Unit) {
                delay(1_800)
                favoriteToastVisible = false
            }
        }
        if (favoriteDeletedToastVisible) {
            FavoriteToast("Penerima favorit dihapus!", Modifier.align(Alignment.TopCenter))
            LaunchedEffect(Unit) {
                delay(1_800)
                favoriteDeletedToastVisible = false
            }
        }
    }
}

@Composable
private fun TransferHeader(title: String, onBack: () -> Unit) {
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
private fun RecipientListScreen(
    favorites: List<Recipient>,
    onBack: () -> Unit,
    onSelect: (Recipient) -> Unit,
    onAddRecentFavorite: (Recipient) -> Unit,
    onToggleFavorite: (Recipient) -> Unit,
    onAdd: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val recentRecipients = listOf(
        Recipient("Raisa Anggraini", "BSI", "9987654322", false),
        Recipient("Carlita Amanda", "BSI", "876543287", false),
        Recipient("Bondan Nura", "BRI", "908708764567", false)
    )
    val visibleFavorites = favorites.filter { recipient ->
        recipient.favorite && (
            searchQuery.isBlank() ||
                recipient.name.contains(searchQuery, ignoreCase = true) ||
                recipient.bank.contains(searchQuery, ignoreCase = true) ||
                recipient.account.contains(searchQuery)
            )
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TransferHeader("Transfer", onBack)
        LazyColumn(
            contentPadding = PaddingValues(bottom = 92.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                Text(
                    "Transaksi Terbaru",
                    color = Color(0xFF555555),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    recentRecipients.forEach { recipient ->
                        RecentRecipient(
                            recipient = recipient,
                            isFavorite = favorites.any {
                                it.bank == recipient.bank && it.account == recipient.account && it.favorite
                            },
                            onClick = { onSelect(recipient) },
                            onFavoriteClick = { onAddRecentFavorite(recipient) }
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(top = 18.dp), thickness = 8.dp, color = Color(0xFFF6F6F6))
                Text(
                    "Favorit",
                    color = Color(0xFF555555),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(16.dp)
                )
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TransferGray) },
                    placeholder = { Text("Cari penerima disini", color = TransferGray) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }
            items(visibleFavorites, key = { "${it.bank}-${it.account}" }) { recipient ->
                RecipientRow(
                    recipient,
                    onClick = { onSelect(recipient) },
                    onToggleFavorite = { onToggleFavorite(recipient) }
                )
            }
            if (visibleFavorites.isEmpty()) {
                item {
                    Text(
                        if (searchQuery.isBlank()) "Belum ada penerima favorit." else "Penerima tidak ditemukan.",
                        color = TransferGray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            }
        }
        Button(
            onClick = onAdd,
            colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 30.dp, vertical = 10.dp)
                .height(50.dp)
        ) {
            Text("Tambah Penerima Baru")
        }
    }
}

@Composable
private fun RecentRecipient(
    recipient: Recipient,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(270.dp)
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            InitialAvatar(recipient.name.split(" ").take(2).joinToString("") { it.take(1) })
            Column(Modifier.padding(start = 12.dp)) {
                Text(recipient.name, fontWeight = FontWeight.SemiBold)
                Text("${recipient.bank} | ${recipient.account}", color = TransferGray, fontSize = 13.sp)
            }
            Spacer(Modifier.weight(1f))
            IconButton(
                onClick = onFavoriteClick,
                enabled = !isFavorite
            ) {
                Icon(
                    if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "Sudah favorit" else "Tambah favorit",
                    tint = if (isFavorite) Color(0xFFFFAB35) else TransferGray
                )
            }
        }
    }
}

@Composable
private fun RecipientRow(recipient: Recipient, onClick: () -> Unit, onToggleFavorite: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 9.dp)
    ) {
        InitialAvatar(recipient.name.split(" ").take(2).joinToString("") { it.take(1) })
        Column(Modifier.padding(start = 16.dp)) {
            Text(recipient.name, fontWeight = FontWeight.SemiBold)
            Text("${recipient.bank} | ${recipient.account}", color = TransferGray, fontSize = 13.sp)
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onToggleFavorite) {
            Icon(
                if (recipient.favorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                contentDescription = if (recipient.favorite) "Hapus favorit" else "Tambah favorit",
                tint = Color(0xFFFFAB35)
            )
        }
    }
}

@Composable
private fun InitialAvatar(initials: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(42.dp).background(TransferTeal, CircleShape)
    ) {
        Text(initials.uppercase(), color = Color.White, fontSize = 13.sp)
    }
}

@Composable
private fun AddRecipientScreen(
    selectedBank: String,
    account: String,
    onAccountChange: (String) -> Unit,
    onBack: () -> Unit,
    onPickBank: () -> Unit,
    onValidated: (Recipient) -> Unit
) {
    val valid = selectedBank == "BRI" && account == "908708764567"
    val invalid = account.isNotEmpty() && !valid

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TransferHeader("Tambah Penerima", onBack)
        Text("Bank Tujuan", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0D0D0)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).clickable(onClick = onPickBank)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                androidx.compose.foundation.Image(
                    painter = painterResource(bankOptions.first { it.name == selectedBank }.logo),
                    contentDescription = selectedBank,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp)
                )
                Text(selectedBank, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 14.dp))
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ExpandMore, null)
            }
        }
        Text("Nomor Rekening Tujuan", color = Color.Gray, modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp))
        OutlinedTextField(
            value = account,
            onValueChange = { onAccountChange(it.filter(Char::isDigit).take(16)) },
            leadingIcon = { Icon(Icons.Default.PersonAdd, null) },
            trailingIcon = {
                if (account.isNotEmpty()) {
                    IconButton(onClick = { onAccountChange("") }) {
                        Icon(Icons.Default.Close, "Hapus nomor rekening")
                    }
                }
            },
            placeholder = { Text("Masukkan nomor rekening") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = invalid,
            supportingText = {
                if (invalid) Text("Nomor tidak ditemukan, silakan coba lagi")
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TransferTeal,
                errorBorderColor = MaterialTheme.colorScheme.error,
                errorSupportingTextColor = MaterialTheme.colorScheme.error
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        if (valid) {
            Surface(
                color = Color(0xFFEAF8F7),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                    InitialAvatar("BN")
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("Bondan Nura", fontWeight = FontWeight.Bold)
                        Text("BRI | 908708764567", color = TransferGray)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { onValidated(Recipient("Bondan Nura", "BRI", account, false)) },
            enabled = valid,
            colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(28.dp).height(50.dp)
        ) {
            Text("Selanjutnya")
        }
    }
}

@Composable
private fun AmountScreen(
    recipient: Recipient,
    amount: String,
    method: String,
    saveAsFavorite: Boolean,
    onAmountChange: (String) -> Unit,
    onSaveAsFavoriteChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onPickMethod: () -> Unit,
    onContinue: () -> Unit
) {
    val amountNumber = amount.toLongOrNull() ?: 0L
    Column(Modifier.fillMaxSize().background(Color.White)) {
        TransferHeader("Transfer", onBack)
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            InitialAvatar(recipient.name.split(" ").take(2).joinToString("") { it.take(1) })
            Text(recipient.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            Text("${recipient.bank} | ${recipient.account}", color = TransferGray)
        }
        Text("Nominal", color = Color.Gray, modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp))
        OutlinedTextField(
            value = amount,
            onValueChange = onAmountChange,
            prefix = { Text("Rp", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
            placeholder = { Text("0", fontSize = 22.sp, fontWeight = FontWeight.Bold) },
            trailingIcon = {
                if (amount.isNotEmpty()) IconButton(onClick = { onAmountChange("") }) {
                    Icon(Icons.Default.Close, "Hapus nominal")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = TransferTeal),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Text(
            "*Minimum transaksi Rp10.000",
            color = TransferGray,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Text("Metode", color = Color.Gray, modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0D0D0)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clickable(enabled = recipient.bank != "BSI", onClick = onPickMethod)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                Text(
                    if (recipient.bank == "BSI") "Transfer Sesama BSI" else "$method (+Rp${adminFee(method).formatRupiah(false)})",
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.weight(1f))
                if (recipient.bank != "BSI") Icon(Icons.Default.ExpandMore, null)
            }
        }
        OutlinedTextField(
            value = "",
            onValueChange = {},
            placeholder = { Text("Catatan (0/40)") },
            minLines = 3,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSaveAsFavoriteChange(!saveAsFavorite) }
                .padding(horizontal = 8.dp)
        ) {
            Checkbox(
                checked = saveAsFavorite,
                onCheckedChange = onSaveAsFavoriteChange,
                colors = CheckboxDefaults.colors(checkedColor = TransferTeal)
            )
            Text(
                if (saveAsFavorite) "Tersimpan sebagai Favorit" else "Simpan sebagai Favorit",
                color = if (saveAsFavorite) TransferDark else TransferGray
            )
        }
        Spacer(Modifier.weight(1f))
        Text("Sumber Dana", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        SourceAccount()
        Button(
            onClick = onContinue,
            enabled = amountNumber >= 10_000,
            colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp).height(50.dp)
        ) {
            Text("Selanjutnya")
        }
    }
}

@Composable
private fun SourceAccount() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, TransferTeal),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            Box(
                Modifier
                    .size(width = 58.dp, height = 44.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFF16736D), TransferTeal)), RoundedCornerShape(6.dp))
            )
            Column(Modifier.padding(start = 12.dp)) {
                Text("Easy Mudharabah | ******287", fontSize = 13.sp)
                Text("● ● ● ● ● ●", fontSize = 15.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

private val bankOptions = listOf(
    BankOption("BSI", R.drawable.bank_bsi),
    BankOption("BRI", R.drawable.bank_bri),
    BankOption("Bank Mandiri", R.drawable.bank_mandiri),
    BankOption("BCA", R.drawable.bank_bca),
    BankOption("BNI", R.drawable.bank_bni),
    BankOption("CIMB Niaga", R.drawable.bank_cimb),
    BankOption("Bank Sinarmas", R.drawable.bank_sinarmas),
    BankOption("Jenius", R.drawable.bank_jenius),
    BankOption("BTN", R.drawable.bank_btn),
    BankOption("Maybank Indonesia", R.drawable.bank_maybank),
    BankOption("Bank Panin", R.drawable.bank_panin),
    BankOption("Bank Jago", R.drawable.bank_jago)
)

@Composable
private fun BankPicker(onDismiss: () -> Unit, onSelect: (BankOption) -> Unit) {
    var query by remember { mutableStateOf("") }
    val visibleBanks = bankOptions.filter { it.name.contains(query, ignoreCase = true) }
    TransferSheet(onDismiss, height = 680.dp) {
        Text("Pilih Bank Tujuan", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Cari penerima disini") },
            singleLine = true,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
        )
        LazyColumn {
            items(visibleBanks, key = { it.name }) { bank ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(bank) }
                        .padding(vertical = 10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(38.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(bank.logo),
                            contentDescription = bank.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(bank.name, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 12.dp))
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun MethodPicker(selected: String, onDismiss: () -> Unit, onSelect: (String) -> Unit) {
    var pendingSelection by remember(selected) { mutableStateOf(selected) }
    TransferSheet(onDismiss, height = 650.dp) {
        Text("Pilih Metode Transfer", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        listOf(
            Triple("BI-Fast", "2.500", "Real-time transfer"),
            Triple("Online", "6.500", "Real-time transfer"),
            Triple("SKN", "2.900", "Senin - Jumat")
        ).forEach { (name, fee, process) ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (pendingSelection == name) TransferTeal else Color(0xFFE0E0E0)),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).clickable { pendingSelection = name }
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = pendingSelection == name,
                            onClick = { pendingSelection = name },
                            colors = RadioButtonDefaults.colors(selectedColor = TransferTeal)
                        )
                        Text("$name (+ Rp$fee)", fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    Row {
                        Text("Proses", fontSize = 13.sp)
                        Spacer(Modifier.weight(1f))
                        Text(process, fontSize = 13.sp)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { onSelect(pendingSelection) },
            colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Pilih Metode")
        }
    }
}

@Composable
private fun ConfirmationSheet(
    recipient: Recipient,
    amount: Long,
    method: String,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    val fee = if (recipient.bank == "BSI") 0L else adminFee(method)
    TransferSheet(onDismiss, height = 455.dp) {
        Text("Konfirmasi Transfer", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            InitialAvatar(recipient.name.split(" ").take(2).joinToString("") { it.take(1) })
            Column(Modifier.padding(start = 14.dp)) {
                Text(recipient.name, fontWeight = FontWeight.Bold)
                Text("${recipient.bank} | ${recipient.account}", color = TransferGray)
            }
        }
        HorizontalDivider()
        SummaryRow("Nominal", "Rp${amount.formatRupiah(false)}")
        if (recipient.bank != "BSI") SummaryRow("Metode", method)
        SummaryRow("Biaya Admin", if (fee == 0L) "-" else "Rp${fee.formatRupiah(false)}")
        SummaryRow("Catatan", "-")
        Surface(
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, TransferTeal),
            modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
        ) {
            Row(modifier = Modifier.padding(14.dp)) {
                Text("Total", fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Rp${(amount + fee).formatRupiah(false)}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onContinue,
            colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Selanjutnya")
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(top = 9.dp)) {
        Text(label, color = Color.Gray)
        Spacer(Modifier.weight(1f))
        Text(value, color = Color.Gray)
    }
}

@Composable
private fun PinScreen(onBack: () -> Unit, onSuccess: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var invalidDots by remember { mutableStateOf(false) }

    LaunchedEffect(invalidDots) {
        if (invalidDots) {
            delay(450)
            error = true
            delay(900)
            pin = ""
            error = false
            invalidDots = false
        }
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        TransferHeader("PIN", onBack)
        Text(
            "Masukkan PIN BSI Mobile Anda",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 55.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(22.dp), modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 44.dp)) {
            repeat(6) { index ->
                val dotColor = when {
                    invalidDots -> MaterialTheme.colorScheme.error
                    index < pin.length -> TransferTeal
                    else -> Color(0xFFD9D9D9)
                }
                Box(Modifier.size(17.dp).background(dotColor, CircleShape))
            }
        }
        if (error) {
            Text(
                "PIN tidak sesuai. Coba lagi.",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 18.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Surface(color = Color.White, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Column(Modifier.padding(vertical = 22.dp)) {
                (listOf("1","2","3","4","5","6","7","8","9","","0","⌫")).chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                        row.forEach { key ->
                            TextButton(
                                onClick = {
                                    when {
                                        key == "⌫" -> pin = pin.dropLast(1)
                                        key.isNotEmpty() && pin.length < 6 -> {
                                            pin += key
                                            error = false
                                            if (pin.length == 6) {
                                                if (pin == TRANSACTION_PIN) onSuccess() else {
                                                    invalidDots = true
                                                }
                                            }
                                        }
                                    }
                                },
                                enabled = key.isNotEmpty(),
                                modifier = Modifier.size(width = 92.dp, height = 68.dp)
                            ) {
                                if (key == "⌫") Icon(Icons.Default.Backspace, "Hapus", tint = TransferTeal)
                                else Text(key, color = TransferTeal, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingOverlay(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1_500)
        onFinished()
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f))
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(28.dp)) {
                CircularProgressIndicator(color = TransferTeal)
                Text("Memproses transaksi...", modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}

@Composable
private fun ReceiptScreen(recipient: Recipient, amount: Long, method: String, onHome: () -> Unit) {
    val context = LocalContext.current
    val fee = if (recipient.bank == "BSI") 0L else adminFee(method)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF3E938E), Color.White), endY = 460f))
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 42.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(72.dp).background(TransferTeal, CircleShape)
                ) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(44.dp))
                }
                Text("Rp${(amount + fee).formatRupiah(false)}", color = TransferTeal, fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                Text("Alhamdulillah, transaksi berhasil", fontSize = 16.sp)
                Text("15 Juni 2026, 21:10 WIB", color = TransferGray, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                ReceiptDetail("Penerima", recipient.name, "${recipient.bank} -\n${recipient.account}")
                ReceiptDetail("Sumber Dana", "Carlita Amanda", "BSI - XXXXXX3287")
                HorizontalDivider(Modifier.padding(vertical = 12.dp))
                Text("Lihat Detail", color = Color.Gray)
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
                    val total = amount + fee
                    context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Resi Transfer BYOND\nPenerima: ${recipient.name}\nNominal: Rp${total.formatRupiah(false)}\nStatus: Berhasil"
                        )
                    }, "Bagikan resi transfer"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F1F1), contentColor = TransferDark)
            ) {
                Icon(Icons.Default.Share, null)
                Text("Bagikan", modifier = Modifier.padding(start = 8.dp))
            }
            Button(onClick = onHome, colors = ButtonDefaults.buttonColors(containerColor = TransferTeal)) {
                Icon(Icons.Default.Home, null)
                Text("Beranda", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun ReceiptDetail(label: String, name: String, account: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Column {
            Text(label, color = TransferGray, fontSize = 13.sp)
            Text(name, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
        Spacer(Modifier.weight(1f))
        Text(account, textAlign = TextAlign.End, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
private fun AddFavoriteDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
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
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                Surface(
                    color = Color(0xFFDDF1EF),
                    shape = CircleShape,
                    modifier = Modifier.size(62.dp)
                ) {
                    Icon(
                        Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = Color(0xFF007B78),
                        modifier = Modifier.padding(17.dp)
                    )
                }
                Text(
                    "Tambahkan ke Favorit?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
                Text(
                    "Simpan akun tujuan ke daftar favorit?",
                    color = Color(0xFF333333),
                    modifier = Modifier.padding(top = 8.dp, bottom = 22.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = TransferGray
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7C7C7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Batal")
                    }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Ya")
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteFavoriteSheet(
    recipient: Recipient,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    TransferSheet(onDismiss, height = 290.dp) {
        Surface(
            color = Color(0xFFFFD7DA),
            shape = CircleShape,
            modifier = Modifier.align(Alignment.CenterHorizontally).size(58.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = null,
                tint = Color(0xFFEA4650),
                modifier = Modifier.padding(17.dp)
            )
        }
        Text(
            "Hapus dari Favorit?",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 14.dp)
        )
        Text(
            "Akun tujuan ${recipient.name} akan dihapus dari\ndaftar favorit.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 7.dp)
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = TransferGray),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7C7C7)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Batal") }
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4650)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Hapus") }
        }
    }
}

@Composable
private fun CancelTransactionDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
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
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = TransferGray),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7C7C7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Batal") }
                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = TransferTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Keluar") }
                }
            }
        }
    }
}

@Composable
private fun FavoriteToast(message: String, modifier: Modifier = Modifier) {
    Surface(
        color = Color(0xFFDDF3F1),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, TransferTeal),
        shadowElevation = 5.dp,
        modifier = modifier
            .statusBarsPadding()
            .padding(top = 70.dp, start = 54.dp, end = 54.dp)
            .fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(color = Color(0xFF007B78), shape = CircleShape, modifier = Modifier.size(20.dp)) {
                Text(
                    "!",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    fontSize = 13.sp
                )
            }
            Text(
                message,
                color = Color(0xFF164946),
                fontSize = 13.sp,
                modifier = Modifier.padding(start = 10.dp)
            )
        }
    }
}

@Composable
private fun TransferSheet(
    onDismiss: () -> Unit,
    height: androidx.compose.ui.unit.Dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).clickable(onClick = onDismiss))
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(height).clickable {}
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 16.dp)
            ) {
                Box(Modifier.padding(vertical = 12.dp).width(54.dp).height(4.dp).background(Color(0xFFD2D2D2), CircleShape))
                content()
            }
        }
    }
}

private fun adminFee(method: String): Long = when (method) {
    "Online" -> 6_500L
    "SKN" -> 2_900L
    else -> 2_500L
}

private fun FavoriteTransferEntity.toRecipient(): Recipient =
    Recipient(name = name, bank = bankCode, account = accountNumber, favorite = favorite)

private fun Long.formatRupiah(withPrefix: Boolean = true): String {
    val formatted = NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)
    return if (withPrefix) "Rp$formatted" else formatted
}
