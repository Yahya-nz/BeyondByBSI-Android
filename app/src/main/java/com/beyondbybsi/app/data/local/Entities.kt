package com.beyondbybsi.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val password: String,
    val fullName: String,
    val greetingName: String,
    val biometricEnabled: Boolean
)

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val accountName: String,
    val accountNumber: String,
    val maskedNumber: String,
    val cardNumber: String,
    val balance: Long,
    val cardType: String,
    val cardDrawableName: String,
    val isPrimary: Boolean
)

@Entity(
    tableName = "transactions",
    indices = [Index("createdAt")]
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val counterpartyName: String,
    val channelName: String,
    val accountOrPhone: String,
    val amount: Long,
    val fee: Long,
    val status: String,
    val dateLabel: String,
    val timeLabel: String,
    val note: String,
    val createdAt: Long
)

@Entity(
    tableName = "favorite_transfers",
    indices = [Index(value = ["bankCode", "accountNumber"], unique = true)]
)
data class FavoriteTransferEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bankCode: String,
    val bankName: String,
    val accountNumber: String,
    val favorite: Boolean
)

@Entity(tableName = "banks")
data class BankEntity(
    @PrimaryKey val code: String,
    val name: String,
    val logoDrawableName: String
)

@Entity(tableName = "e_wallet_providers")
data class EWalletProviderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoDrawableName: String?,
    val colorHex: String
)

@Entity(
    tableName = "favorite_e_wallets",
    indices = [Index(value = ["providerId", "phone"], unique = true)]
)
data class FavoriteEWalletEntity(
    @PrimaryKey val id: String,
    val alias: String,
    val providerId: String,
    val providerName: String,
    val phone: String,
    val favorite: Boolean
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val organizer: String,
    val collectedAmount: Long,
    val targetAmount: Long,
    val imageDrawableName: String
)

@Entity(tableName = "prayer_schedules")
data class PrayerScheduleEntity(
    @PrimaryKey val id: String,
    val city: String,
    val prayerName: String,
    val time: String,
    val activeOrder: Int
)
