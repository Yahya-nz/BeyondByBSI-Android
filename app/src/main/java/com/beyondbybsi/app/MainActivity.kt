package com.beyondbybsi.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.beyondbybsi.app.data.local.AccountEntity
import com.beyondbybsi.app.ui.theme.BeyondByBSITheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

private val Teal = Color(0xFF00A9A5)
private val DarkTeal = Color(0xFF126D68)
private val DarkText = Color(0xFF171717)
private val LightBackground = Color(0xFFF8FAFA)
private const val BIOMETRIC_DELAY_MS = 1_500L

private enum class AppScreen { Splash, Login, Home, Transfer, Pay, More, Sharing, Prayer, Portfolio, AccountDetail, TopUp, EWallet, Mutasi, Qris, Activity, Profile }
private enum class LoginSheet { Credentials, Biometrics }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            BeyondByBSITheme {
                BeyondApp()
            }
        }
    }
}

@Composable
private fun BeyondApp() {
    var screen by remember { mutableStateOf(AppScreen.Splash) }
    var eWalletBackScreen by remember { mutableStateOf(AppScreen.Home) }
    var accountDetailBackScreen by remember { mutableStateOf(AppScreen.Home) }
    var sharingStartsWithInfaq by remember { mutableStateOf(false) }
    var sharingInitialAmount by remember { mutableStateOf("") }
    var showInfaqPrompt by remember { mutableStateOf(false) }
    var sheet by remember { mutableStateOf<LoginSheet?>(null) }

    LaunchedEffect(Unit) {
        delay(1_200)
        screen = AppScreen.Login
    }

    Box(Modifier.fillMaxSize()) {
        when (screen) {
            AppScreen.Splash -> SplashScreen()
            AppScreen.Login -> LoginScreen(
                onCredentials = { sheet = LoginSheet.Credentials },
                onBiometrics = { sheet = LoginSheet.Biometrics }
            )
            AppScreen.Home -> HomeScreen(
                onTransfer = { screen = AppScreen.Transfer },
                onEWallet = {
                    eWalletBackScreen = AppScreen.Home
                    screen = AppScreen.EWallet
                },
                onPay = { screen = AppScreen.Pay },
                onMore = { screen = AppScreen.More },
                onAccountDetail = { screen = AppScreen.AccountDetail },
                onSharing = {
                    sharingStartsWithInfaq = false
                    sharingInitialAmount = ""
                    screen = AppScreen.Sharing
                },
                onMutasi = { screen = AppScreen.Mutasi },
                onQris = { screen = AppScreen.Qris },
                onActivity = { screen = AppScreen.Activity },
                onProfile = { screen = AppScreen.Profile }
            )
            AppScreen.Transfer -> TransferFlow(
                onBackHome = { screen = AppScreen.Home },
                onReceiptHome = { showInfaqPrompt = true }
            )
            AppScreen.Pay -> PayMenuScreen(onBack = { screen = AppScreen.Home })
            AppScreen.More -> MoreMenuScreen(
                onBack = { screen = AppScreen.Home },
                onTopUp = { screen = AppScreen.TopUp },
                onSharing = {
                    sharingStartsWithInfaq = false
                    sharingInitialAmount = ""
                    screen = AppScreen.Sharing
                },
                onPrayer = { screen = AppScreen.Prayer },
                onPortfolio = { screen = AppScreen.Portfolio }
            )
            AppScreen.Sharing -> SharingFlow(
                startWithInfaq = sharingStartsWithInfaq,
                initialAmount = sharingInitialAmount,
                onBack = { screen = if (sharingStartsWithInfaq) AppScreen.Home else AppScreen.More },
                onReceiptHome = {
                    if (sharingStartsWithInfaq) {
                        screen = AppScreen.Home
                    } else {
                        showInfaqPrompt = true
                    }
                }
            )
            AppScreen.Prayer -> PrayerFlow(onBack = { screen = AppScreen.More })
            AppScreen.Portfolio -> PortfolioScreen(
                onBack = { screen = AppScreen.More },
                onAccountDetail = {
                    accountDetailBackScreen = AppScreen.Portfolio
                    screen = AppScreen.AccountDetail
                }
            )
            AppScreen.AccountDetail -> AccountDetailScreen(onBack = { screen = accountDetailBackScreen })
            AppScreen.TopUp -> TopUpScreen(
                onBack = { screen = AppScreen.More },
                onEWallet = {
                    eWalletBackScreen = AppScreen.TopUp
                    screen = AppScreen.EWallet
                }
            )
            AppScreen.EWallet -> EWalletFlow(
                onBack = { screen = eWalletBackScreen },
                onHome = { screen = AppScreen.Home }
            )
            AppScreen.Mutasi -> MutationScreen(
                onHome = { screen = AppScreen.Home },
                onQris = { screen = AppScreen.Qris },
                onActivity = { screen = AppScreen.Activity },
                onProfile = { screen = AppScreen.Profile }
            )
            AppScreen.Qris -> QrisFlow(
                onBack = { screen = AppScreen.Home },
                onHome = { screen = AppScreen.Home }
            )
            AppScreen.Activity -> ActivityScreen(
                onHome = { screen = AppScreen.Home },
                onMutation = { screen = AppScreen.Mutasi },
                onQris = { screen = AppScreen.Qris },
                onProfile = { screen = AppScreen.Profile }
            )
            AppScreen.Profile -> ProfileScreen(
                onHome = { screen = AppScreen.Home },
                onMutation = { screen = AppScreen.Mutasi },
                onQris = { screen = AppScreen.Qris },
                onActivity = { screen = AppScreen.Activity }
            )
        }

        if (showInfaqPrompt) {
            InfaqPrompt(
                onSkip = {
                    showInfaqPrompt = false
                    screen = AppScreen.Home
                },
                onContinue = { amount ->
                    showInfaqPrompt = false
                    sharingStartsWithInfaq = true
                    sharingInitialAmount = amount
                    screen = AppScreen.Sharing
                }
            )
        }

        when (sheet) {
            LoginSheet.Credentials -> CredentialsSheet(
                onDismiss = { sheet = null },
                onAuthenticated = {
                    sheet = null
                    screen = AppScreen.Home
                }
            )
            LoginSheet.Biometrics -> BiometricsSheet(
                onDismiss = { sheet = null },
                onAuthenticated = {
                    sheet = null
                    screen = AppScreen.Home
                }
            )
            null -> Unit
        }
    }
}

@Composable
private fun SplashScreen() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Teal)
    ) {
        Image(
            painter = painterResource(R.drawable.byond_mark),
            contentDescription = "BYOND by BSI",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(170.dp)
        )
    }
}

private data class QuickMenu(
    val label: String,
    val drawable: Int? = null,
    val icon: ImageVector? = null,
    val tint: Color = Teal
)

@Composable
private fun LoginScreen(
    onCredentials: () -> Unit,
    onBiometrics: () -> Unit
) {
    val quickMenus = listOf(
        QuickMenu("Transfer", R.drawable.quick_transfer),
        QuickMenu("E-Wallet", R.drawable.quick_wallet),
        QuickMenu("QRIS", R.drawable.quick_qris),
        QuickMenu("E-Money", R.drawable.quick_emoney),
        QuickMenu("Pulsa", R.drawable.quick_pulsa),
        QuickMenu("Lainnya", icon = Icons.Default.GridView)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Image(
                painter = painterResource(R.drawable.header_background_login),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Image(
                    painter = painterResource(R.drawable.byond_wordmark),
                    contentDescription = "BYOND by BSI",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .width(92.dp)
                        .height(30.dp)
                )
                Text(
                    text = "Transaksi Hemat,\nVoucher Melimpah!",
                    color = Color.White,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp)
                )
                Image(
                    painter = painterResource(R.drawable.illustration_login),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(top = 20.dp)
                        .fillMaxWidth(0.88f)
                        .height(245.dp)
                )
            }

            Surface(
                color = Color(0xFF078F87),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 30.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .height(62.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 18.dp)
                ) {
                    Text(
                        text = "CASH\nBACK",
                        color = Color(0xFFFFD143),
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        lineHeight = 11.sp
                    )
                    Column(Modifier.padding(start = 16.dp)) {
                        Text("Dapatkan Cashback 70%", color = Color.White, fontSize = 16.sp)
                        Text("Isi Shopeepay kamu sekarang juga!", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }

        Surface(
            color = Color.White,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(top = 16.dp, bottom = 16.dp)
            ) {
                Text("Menu Cepat", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    quickMenus.forEach { menu -> QuickMenuButton(menu) }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 18.dp)
                ) {
                    Box(
                        Modifier
                            .width(50.dp)
                            .height(6.dp)
                            .background(Teal, CircleShape)
                    )
                    Box(
                        Modifier
                            .width(18.dp)
                            .height(6.dp)
                            .background(Color(0xFFD5D5D5), CircleShape)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Button(
                        onClick = onCredentials,
                        colors = ButtonDefaults.buttonColors(containerColor = Teal),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Text("Username", fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        color = Teal,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(52.dp)
                            .clickable(onClick = onBiometrics)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Login sidik jari",
                            tint = Color.White,
                            modifier = Modifier.padding(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickMenuButton(menu: QuickMenu) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(62.dp)
    ) {
        Surface(
            color = Color(0xFFEAF7F6),
            shape = CircleShape,
            shadowElevation = 2.dp,
            modifier = Modifier.size(58.dp)
        ) {
            if (menu.drawable != null) {
                Image(
                    painter = painterResource(menu.drawable),
                    contentDescription = menu.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(16.dp)
                )
            } else if (menu.icon != null) {
                Icon(
                    imageVector = menu.icon,
                    contentDescription = menu.label,
                    tint = menu.tint,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        Text(
            text = menu.label,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun CredentialsSheet(
    onDismiss: () -> Unit,
    onAuthenticated: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }
    var isChecking by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val repository = remember { ByondServices.repository }
    val canSubmit = username.isNotBlank() && password.isNotBlank() && !isChecking

    AppBottomSheet(onDismiss) {
        Text("Masuk Akun", color = DarkText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(
            "Gunakan akun terdaftar.",
            color = DarkText,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 3.dp, bottom = 14.dp)
        )
        AuthTextField(
            value = username,
            onValueChange = {
                username = it
                showError = false
            },
            placeholder = "Masukkan Username",
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(10.dp))
        AuthTextField(
            value = password,
            onValueChange = {
                password = it
                showError = false
            },
            placeholder = "Masukkan Kata Sandi",
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingContent = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password",
                        tint = Teal
                    )
                }
            }
        )
        Text(
            "Lupa Akun?",
            color = Color(0xFF999999),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 6.dp)
        )
        if (showError) {
            Text(
                "Username atau kata sandi tidak sesuai.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(top = 5.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            TextButton(onClick = onDismiss) {
                Text("Batalkan", color = Color(0xFF999999))
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    focusManager.clearFocus()
                    isChecking = true
                    scope.launch {
                        val authenticated = repository.authenticate(username.trim(), password) != null
                        isChecking = false
                        if (authenticated) onAuthenticated() else showError = true
                    }
                },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Teal,
                    disabledContainerColor = Color(0xFFD2D2D2)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .width(120.dp)
                    .height(48.dp)
            ) {
                Text(if (isChecking) "Cek..." else "Masuk", fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingContent: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color(0xFF999999)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingContent,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal,
            unfocusedBorderColor = Color(0xFFC8C8C8),
            focusedTextColor = DarkText,
            cursorColor = Teal
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    )
}

@Composable
private fun BiometricsSheet(onDismiss: () -> Unit, onAuthenticated: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(BIOMETRIC_DELAY_MS)
        onAuthenticated()
    }
    AppBottomSheet(onDismiss) {
        Text("Konfirmasi", color = DarkText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Membaca sidik jari...", color = DarkText, fontSize = 14.sp, modifier = Modifier.padding(top = 3.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 30.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(78.dp)
                    .background(Teal, CircleShape)
            ) {
                Icon(
                    Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(66.dp))
            }
            Spacer(Modifier.width(20.dp))
            Text("Memindai...", color = Teal, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.weight(1f))
        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.Start)
                .offset(x = (-12).dp)
                .padding(bottom = 18.dp)
        ) {
            Text("Batalkan", color = Color(0xFF999999))
        }
    }
}

@Composable
private fun AppBottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.68f))
                .clickable(onClick = onDismiss)
        )
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(360.dp)
                .clickable(onClick = {})
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
            ) {
                Box(
                    Modifier
                        .padding(top = 14.dp, bottom = 14.dp)
                        .width(54.dp)
                        .height(4.dp)
                        .background(Color(0xFFD2D2D2), CircleShape)
                )
                content()
            }
        }
    }
}

@Composable
private fun HomeScreen(
    onTransfer: () -> Unit,
    onEWallet: () -> Unit,
    onPay: () -> Unit,
    onMore: () -> Unit,
    onAccountDetail: () -> Unit,
    onSharing: () -> Unit,
    onMutasi: () -> Unit,
    onQris: () -> Unit,
    onActivity: () -> Unit,
    onProfile: () -> Unit
) {
    val accounts by remember { ByondServices.repository.accounts }.collectAsState(initial = emptyList())
    val primaryAccount = accounts.firstOrNull { it.isPrimary }
    val homeActions = listOf(
        QuickMenu("Transfer", drawable = R.drawable.quick_transfer),
        QuickMenu("E-Wallet", drawable = R.drawable.quick_wallet),
        QuickMenu("Bayar", icon = Icons.Default.Description),
        QuickMenu("Lainnya", icon = Icons.Default.GridView)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBackground)
    ) {
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 96.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item { HomeHeader() }
            item {
                AccountCard(
                    account = primaryAccount,
                    onOpenDetail = onAccountDetail,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    homeActions.forEach { menu ->
                        HomeAction(
                            menu,
                            onClick = when (menu.label) {
                                "Transfer" -> onTransfer
                                "E-Wallet" -> onEWallet
                                "Bayar" -> onPay
                                "Lainnya" -> onMore
                                else -> ({})
                            }
                        )
                    }
                }
            }
            item { WalletSection(onEWallet = onEWallet) }
            item { SelectedActionsSection(onOpenSharing = onSharing) }
        }
        HomeBottomBar(
            onMutasi = onMutasi,
            onQris = onQris,
            onActivity = onActivity,
            onProfile = onProfile,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun HomeHeader() {
    val context = LocalContext.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFDCECEB), CircleShape)
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = DarkTeal, modifier = Modifier.size(34.dp))
        }
        Column(Modifier.padding(start = 12.dp)) {
            Text("Assalammualaikum", fontSize = 14.sp)
            Text("Carlita Amanda", fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = {
            Toast.makeText(context, "Menu kartu dan pembayaran belum tersedia di prototype", Toast.LENGTH_SHORT).show()
        }) {
            Icon(Icons.Default.Payments, contentDescription = "Menu", tint = DarkTeal)
        }
        IconButton(onClick = {
            Toast.makeText(context, "Belum ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }) {
            Icon(Icons.Default.Notifications, contentDescription = "Notifikasi", tint = DarkTeal)
        }
    }
}

@Composable
private fun AccountCard(
    account: AccountEntity?,
    onOpenDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    var balanceVisible by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(178.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(R.drawable.account_card_primary),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 58.dp)
                ) {
                    Surface(color = Color.White.copy(alpha = 0.42f), shape = CircleShape) {
                        Text(
                            "Utama",
                            color = DarkTeal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                    Text(account?.accountName ?: "Easy Mudharabah", color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(top = 14.dp))
                    Text(account?.maskedNumber ?: "87****287", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (balanceVisible) "Rp${(account?.balance ?: 12_450_000L).homeRupiah()}" else "●  ●  ●  ●  ●  ●",
                        color = Color.White,
                        fontSize = if (balanceVisible) 20.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                IconButton(
                    onClick = { balanceVisible = !balanceVisible },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 2.dp)
                        .size(44.dp)
                        .background(Color.White.copy(alpha = 0.28f), CircleShape)
                ) {
                    Icon(
                        if (balanceVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (balanceVisible) "Sembunyikan saldo" else "Tampilkan saldo",
                        tint = Color.White
                    )
                }
                Image(
                    painter = painterResource(R.drawable.detail_button_dashboard),
                    contentDescription = "Buka detail rekening",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(30.dp)
                        .clickable(onClick = onOpenDetail)
                        .padding(4.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeAction(menu: QuickMenu, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(68.dp)
            .clickable(onClick = onClick)
    ) {
        Surface(
            color = Color.White,
            shape = CircleShape,
            shadowElevation = 3.dp,
            modifier = Modifier.size(58.dp)
        ) {
            if (menu.drawable != null) {
                Image(
                    painterResource(menu.drawable),
                    contentDescription = menu.label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.padding(14.dp)
                )
            } else {
                Icon(
                    menu.icon ?: Icons.Default.GridView,
                    contentDescription = menu.label,
                    tint = Teal,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        Text(menu.label, fontSize = 13.sp, modifier = Modifier.padding(top = 7.dp))
    }
}

@Composable
private fun WalletSection(onEWallet: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("E-Wallet Ku", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text(
                "Edit",
                color = Color.Gray,
                fontSize = 13.sp,
                modifier = Modifier.clickable {
                    Toast.makeText(context, "Mode edit e-wallet belum tersedia di prototype", Toast.LENGTH_SHORT).show()
                }
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            WalletCard("ShopeePay", "Rp14.000", R.drawable.logo_shopee, Color(0xFFFF523A), onEWallet)
            WalletCard("GoPay", "Rp14.000", R.drawable.logo_gopay, Color(0xFF08ADD0), onEWallet)
            WalletCard("Tambah", "E-Wallet", null, Teal, onEWallet)
        }
    }
}

@Composable
private fun WalletCard(label: String, amount: String, drawable: Int?, color: Color, onClick: () -> Unit) {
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
                if (drawable != null) {
                    Image(
                        painterResource(drawable),
                        contentDescription = label,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Icon(Icons.Default.Add, contentDescription = label, tint = color)
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(color)
            ) {
                Text(amount, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SelectedActionsSection(onOpenSharing: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text("Aksi Terpilih", fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("Lihat Semua", color = Color.Gray, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onOpenSharing))
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(12.dp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(top = 14.dp)
        ) {
            repeat(3) { index ->
                Surface(
                    color = if (index % 2 == 0) Color(0xFFD8ECEA) else Color(0xFFF7E5C6),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(220.dp)
                        .height(110.dp)
                        .clickable(onClick = onOpenSharing)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text("Sosial", color = DarkTeal, fontSize = 12.sp)
                        Text(
                            if (index == 0) "Berbagi untuk sesama" else "Pilihan kegiatan hari ini",
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeBottomBar(
    onMutasi: () -> Unit,
    onQris: () -> Unit,
    onActivity: () -> Unit,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(118.dp)
            .navigationBarsPadding()
    ) {
        Surface(
            color = Color.White,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(86.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxSize()
            ) {
                BottomItem(Icons.Default.Home, "Beranda", true)
                BottomItem(Icons.Default.Description, "Mutasi", false, onMutasi)
                Spacer(Modifier.width(70.dp))
                BottomItem(Icons.Default.ReceiptLong, "Aktivitas", false, onActivity)
                BottomItem(Icons.Default.Person, "Profil", false, onProfile)
            }
        }
        Surface(
            color = Teal,
            shape = CircleShape,
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-10).dp)
                .size(58.dp)
                .clickable(onClick = onQris)
        ) {
            Image(
                painterResource(R.drawable.logo_qris),
                contentDescription = "QRIS",
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(10.dp)
            )
        }
    }
}

@Composable
private fun BottomItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) Teal else Color.Gray)
        Text(
            label,
            color = if (selected) Teal else Color.Gray,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun Long.homeRupiah(): String =
    NumberFormat.getNumberInstance(Locale("id", "ID")).format(this)
