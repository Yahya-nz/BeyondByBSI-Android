package com.beyondbybsi.app.data

import com.beyondbybsi.app.data.local.AccountEntity
import com.beyondbybsi.app.data.local.BankEntity
import com.beyondbybsi.app.data.local.ByondDao
import com.beyondbybsi.app.data.local.CampaignEntity
import com.beyondbybsi.app.data.local.DummySeed
import com.beyondbybsi.app.data.local.EWalletProviderEntity
import com.beyondbybsi.app.data.local.FavoriteEWalletEntity
import com.beyondbybsi.app.data.local.FavoriteTransferEntity
import com.beyondbybsi.app.data.local.PrayerScheduleEntity
import com.beyondbybsi.app.data.local.TransactionEntity
import com.beyondbybsi.app.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class ByondRepository(private val dao: ByondDao) {
    private val seedMutex = Mutex()

    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val transactions: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val transferFavorites: Flow<List<FavoriteTransferEntity>> = dao.observeTransferFavorites()
    val banks: Flow<List<BankEntity>> = dao.observeBanks()
    val eWalletProviders: Flow<List<EWalletProviderEntity>> = dao.observeEWalletProviders()
    val eWalletFavorites: Flow<List<FavoriteEWalletEntity>> = dao.observeEWalletFavorites()
    val campaigns: Flow<List<CampaignEntity>> = dao.observeCampaigns()
    val prayerSchedules: Flow<List<PrayerScheduleEntity>> = dao.observePrayerSchedules()

    suspend fun seedIfNeeded() {
        seedMutex.withLock {
            if (dao.userCount() > 0) return
            insertSeed()
        }
    }

    suspend fun resetDummyData() {
        seedMutex.withLock {
            dao.clearPrayerSchedules()
            dao.clearCampaigns()
            dao.clearEWalletFavorites()
            dao.clearEWalletProviders()
            dao.clearTransferFavorites()
            dao.clearBanks()
            dao.clearTransactions()
            dao.clearAccounts()
            dao.clearUsers()
            insertSeed()
        }
    }

    private suspend fun insertSeed() {
        dao.insertUsers(DummySeed.users)
        dao.insertAccounts(DummySeed.accounts)
        dao.insertBanks(DummySeed.banks)
        dao.insertTransferFavorites(DummySeed.transferFavorites)
        dao.insertEWalletProviders(DummySeed.eWalletProviders)
        dao.insertEWalletFavorites(DummySeed.eWalletFavorites)
        dao.insertTransactions(DummySeed.transactions)
        dao.insertCampaigns(DummySeed.campaigns)
        dao.insertPrayerSchedules(DummySeed.prayerSchedules)
    }

    suspend fun authenticate(username: String, password: String): UserEntity? =
        dao.authenticate(username, password)

    suspend fun saveTransferFavorite(name: String, bankCode: String, accountNumber: String) {
        dao.upsertTransferFavorite(
            FavoriteTransferEntity(
                id = favoriteTransferId(bankCode, accountNumber),
                name = name,
                bankCode = bankCode,
                bankName = bankCode,
                accountNumber = accountNumber,
                favorite = true
            )
        )
    }

    suspend fun deleteTransferFavorite(bankCode: String, accountNumber: String) {
        dao.deleteTransferFavorite(bankCode, accountNumber)
    }

    suspend fun saveEWalletFavorite(alias: String, providerId: String, providerName: String, phone: String) {
        dao.upsertEWalletFavorite(
            FavoriteEWalletEntity(
                id = favoriteEWalletId(providerId, phone),
                alias = alias,
                providerId = providerId,
                providerName = providerName,
                phone = phone,
                favorite = true
            )
        )
    }

    suspend fun deleteEWalletFavorite(providerId: String, phone: String) {
        dao.deleteEWalletFavorite(providerId, phone)
    }

    suspend fun recordTransfer(
        recipientName: String,
        bankCode: String,
        accountNumber: String,
        amount: Long,
        fee: Long,
        method: String
    ) {
        recordTransaction(
            type = "TRANSFER",
            title = "Transfer",
            counterpartyName = recipientName,
            channelName = bankCode,
            accountOrPhone = accountNumber,
            amount = amount + fee,
            fee = fee,
            note = "$bankCode | $accountNumber | $method"
        )
        dao.debitAccount("account-primary", amount + fee)
    }

    suspend fun recordEWallet(
        alias: String,
        providerName: String,
        phone: String,
        amount: Long,
        fee: Long = 1_000
    ) {
        recordTransaction(
            type = "EWALLET",
            title = "E-Wallet",
            counterpartyName = alias,
            channelName = providerName,
            accountOrPhone = phone,
            amount = amount + fee,
            fee = fee,
            note = "$providerName | $phone"
        )
        dao.debitAccount("account-primary", amount + fee)
    }

    suspend fun recordQris(amount: Long, merchant: String = "DINNCAFE", location: String = "Yogyakarta") {
        recordTransaction(
            type = "QRIS",
            title = "Pembayaran QRIS",
            counterpartyName = merchant,
            channelName = "QRIS",
            accountOrPhone = location,
            amount = amount,
            fee = 0,
            note = "$merchant | $location"
        )
        dao.debitAccount("account-primary", amount)
    }

    private suspend fun recordTransaction(
        type: String,
        title: String,
        counterpartyName: String,
        channelName: String,
        accountOrPhone: String,
        amount: Long,
        fee: Long,
        note: String
    ) {
        val now = Date()
        dao.insertTransaction(
            TransactionEntity(
                id = "trx-${UUID.randomUUID()}",
                type = type,
                title = title,
                counterpartyName = counterpartyName,
                channelName = channelName,
                accountOrPhone = accountOrPhone,
                amount = amount,
                fee = fee,
                status = "SUCCESS",
                dateLabel = dateFormat.format(now),
                timeLabel = timeFormat.format(now),
                note = note,
                createdAt = now.time
            )
        )
    }

    private fun favoriteTransferId(bankCode: String, accountNumber: String): String =
        "tf-${bankCode.lowercase(Locale.US)}-$accountNumber"

    private fun favoriteEWalletId(providerId: String, phone: String): String =
        "ew-${providerId.lowercase(Locale.US)}-$phone"

    private companion object {
        val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
        val timeFormat = SimpleDateFormat("HH:mm 'WIB'", Locale("id", "ID"))
    }
}
