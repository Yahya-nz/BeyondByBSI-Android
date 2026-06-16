package com.beyondbybsi.app.data.local

object DummySeed {
    val users = listOf(
        UserEntity(
            id = "user-carlita",
            username = "CarlitaAman01",
            password = "4manBgt!",
            fullName = "Carlita Amanda",
            greetingName = "Carlita",
            biometricEnabled = true
        )
    )

    val accounts = listOf(
        AccountEntity(
            id = "account-primary",
            userId = "user-carlita",
            accountName = "Easy Mudharabah",
            accountNumber = "876543287",
            maskedNumber = "87****287",
            cardNumber = "XXXX XXXX XXXX 1100",
            balance = 12_450_000,
            cardType = "Utama",
            cardDrawableName = "account_card_primary",
            isPrimary = true
        ),
        AccountEntity(
            id = "account-secondary",
            userId = "user-carlita",
            accountName = "Tabungan Easy Wadiah",
            accountNumber = "876543287",
            maskedNumber = "87****287",
            cardNumber = "XXXX XXXX XXXX 1200",
            balance = 1_070_000,
            cardType = "Lainnya",
            cardDrawableName = "account_card_secondary",
            isPrimary = false
        )
    )

    val banks = listOf(
        BankEntity("BSI", "BSI", "bank_bsi"),
        BankEntity("BCA", "BCA", "bank_bca"),
        BankEntity("BNI", "BNI", "bank_bni"),
        BankEntity("BRI", "BRI", "bank_bri"),
        BankEntity("MANDIRI", "Mandiri", "bank_mandiri"),
        BankEntity("CIMB", "CIMB Niaga", "bank_cimb"),
        BankEntity("JAGO", "Bank Jago", "bank_jago"),
        BankEntity("JENIUS", "Jenius", "bank_jenius"),
        BankEntity("MAYBANK", "Maybank", "bank_maybank"),
        BankEntity("PANIN", "Panin", "bank_panin"),
        BankEntity("SINARMAS", "Sinarmas", "bank_sinarmas")
    )

    val transferFavorites = listOf(
        FavoriteTransferEntity("tf-bsi-52452783998", "Charles Abel Adiguna", "BSI", "BSI", "52452783998", true),
        FavoriteTransferEntity("tf-bri-66778899006", "Charley Bostanten", "BRI", "BRI", "66778899006", true),
        FavoriteTransferEntity("tf-bsi-55667889932", "Alya Kusuma", "BSI", "BSI", "55667889932", true),
        FavoriteTransferEntity("tf-bsi-74379579752", "Antonius Jauhar", "BSI", "BSI", "74379579752", true),
        FavoriteTransferEntity("tf-bri-74379579752", "Ronald Agustinus", "BRI", "BRI", "74379579752", true),
        FavoriteTransferEntity("tf-bsi-9807675543213456", "Mayangsari Putri Raharja", "BSI", "BSI", "9807675543213456", true),
        FavoriteTransferEntity("tf-bsi-77665544332", "Cario Jauhar", "BSI", "BSI", "77665544332", true)
    )

    val eWalletProviders = listOf(
        EWalletProviderEntity("shopeepay", "ShopeePay", "logo_shopee", "#FF523A"),
        EWalletProviderEntity("gopay", "GoPay", "logo_gopay", "#08ADD0"),
        EWalletProviderEntity("dana", "DANA", "logo_dana", "#1687E8"),
        EWalletProviderEntity("ovo", "OVO", "logo_ovo", "#5B28CE"),
        EWalletProviderEntity("linkaja", "LinkAja", null, "#E42534")
    )

    val eWalletFavorites = listOf(
        FavoriteEWalletEntity("ew-ovo-0897975543222", "Rasyaa_55", "ovo", "OVO", "0897975543222", true),
        FavoriteEWalletEntity("ew-shopeepay-0896575540987", "CarlitaAm", "shopeepay", "ShopeePay", "0896575540987", true),
        FavoriteEWalletEntity("ew-shopeepay-0887654211888", "CarlitaAmanda", "shopeepay", "ShopeePay", "0887654211888", true)
    )

    val transactions = listOf(
        TransactionEntity("trx-donation-1", "DONATION", "Donasi", "Pondok As-Salam", "Berbagi", "90870...", 100_000, 0, "SUCCESS", "24 Desember 2024", "12:10:01 WIB", "Pondok As-Salam | 90870...", 1_735_020_001_000),
        TransactionEntity("trx-transfer-1", "TRANSFER", "Transfer", "Bondan Nura", "BRI", "908708764567", 102_500, 2_500, "SUCCESS", "23 Desember 2024", "13:12:13 WIB", "BRI | 908708764567", 1_734_937_933_000),
        TransactionEntity("trx-wallet-1", "EWALLET", "E-Wallet", "CarlitaAmanda", "GoPay", "08765431344", 16_000, 1_000, "FAILED", "23 Desember 2024", "14:12:13 WIB", "GoPay | 08765431344", 1_734_941_533_000),
        TransactionEntity("trx-qris-1", "QRIS", "Pembayaran QRIS", "DINNCAFE", "QRIS", "737372828...", 90_000, 0, "SUCCESS", "23 Desember 2024", "15:12:13 WIB", "DINNCAFE | 737372828...", 1_734_945_133_000),
        TransactionEntity("trx-wallet-2", "EWALLET", "E-Wallet", "CarlitaAmanda", "GoPay", "0887654211888", 51_000, 1_000, "SUCCESS", "23 Desember 2024", "16:12:13 WIB", "GoPay | 0887654211888", 1_734_948_733_000),
        TransactionEntity("trx-transfer-2", "TRANSFER", "Transfer", "Raisa Anggraini", "BRI", "908708764567", 102_500, 2_500, "SUCCESS", "29 Oktober 2024", "10:11:12 WIB", "BRI | 908708764567", 1_730_173_872_000),
        TransactionEntity("trx-qris-2", "QRIS", "Pembayaran QRIS", "FORDO", "QRIS", "00998877", 70_500, 0, "SUCCESS", "15 Oktober 2024", "09:11:12 WIB", "FORDO | 00998877", 1_728_963_072_000)
    )

    val campaigns = listOf(
        CampaignEntity("campaign-pondok-as-salam", "Donasi", "Pondok As-Salam", "BSI Maslahat", 8_750_000, 25_000_000, "campaign_pondok_as_salam"),
        CampaignEntity("campaign-ulurkan-tangan", "Infaq", "Ulurkan Tangan untuk Sesama", "BSI Maslahat", 5_300_000, 20_000_000, "campaign_ulurkan_tangan")
    )

    val prayerSchedules = listOf(
        PrayerScheduleEntity("jakarta-subuh", "Jakarta", "Subuh", "04:38", 1),
        PrayerScheduleEntity("jakarta-dzuhur", "Jakarta", "Dzuhur", "11:55", 2),
        PrayerScheduleEntity("jakarta-ashar", "Jakarta", "Ashar", "15:17", 3),
        PrayerScheduleEntity("jakarta-maghrib", "Jakarta", "Maghrib", "17:48", 4),
        PrayerScheduleEntity("jakarta-isya", "Jakarta", "Isya", "19:02", 5)
    )
}
