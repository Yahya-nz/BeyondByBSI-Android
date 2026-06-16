package com.beyondbybsi.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ByondDao {
    @Query("SELECT COUNT(*) FROM users")
    suspend fun userCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(items: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(items: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(items: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransferFavorites(items: List<FavoriteTransferEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanks(items: List<BankEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEWalletProviders(items: List<EWalletProviderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEWalletFavorites(items: List<FavoriteEWalletEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaigns(items: List<CampaignEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerSchedules(items: List<PrayerScheduleEntity>)

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    suspend fun authenticate(username: String, password: String): UserEntity?

    @Query("SELECT * FROM accounts ORDER BY isPrimary DESC, accountName ASC")
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM favorite_transfers WHERE favorite = 1 ORDER BY name ASC")
    fun observeTransferFavorites(): Flow<List<FavoriteTransferEntity>>

    @Query("SELECT * FROM banks ORDER BY name ASC")
    fun observeBanks(): Flow<List<BankEntity>>

    @Query("SELECT * FROM e_wallet_providers ORDER BY name ASC")
    fun observeEWalletProviders(): Flow<List<EWalletProviderEntity>>

    @Query("SELECT * FROM favorite_e_wallets WHERE favorite = 1 ORDER BY alias ASC")
    fun observeEWalletFavorites(): Flow<List<FavoriteEWalletEntity>>

    @Query("SELECT * FROM campaigns ORDER BY category ASC, title ASC")
    fun observeCampaigns(): Flow<List<CampaignEntity>>

    @Query("SELECT * FROM prayer_schedules ORDER BY activeOrder ASC")
    fun observePrayerSchedules(): Flow<List<PrayerScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransferFavorite(item: FavoriteTransferEntity)

    @Query("DELETE FROM favorite_transfers WHERE bankCode = :bankCode AND accountNumber = :accountNumber")
    suspend fun deleteTransferFavorite(bankCode: String, accountNumber: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEWalletFavorite(item: FavoriteEWalletEntity)

    @Query("DELETE FROM favorite_e_wallets WHERE providerId = :providerId AND phone = :phone")
    suspend fun deleteEWalletFavorite(providerId: String, phone: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(item: TransactionEntity)

    @Query("UPDATE accounts SET balance = balance - :amount WHERE id = :accountId")
    suspend fun debitAccount(accountId: String, amount: Long)

    @Query("DELETE FROM users")
    suspend fun clearUsers()

    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM favorite_transfers")
    suspend fun clearTransferFavorites()

    @Query("DELETE FROM banks")
    suspend fun clearBanks()

    @Query("DELETE FROM e_wallet_providers")
    suspend fun clearEWalletProviders()

    @Query("DELETE FROM favorite_e_wallets")
    suspend fun clearEWalletFavorites()

    @Query("DELETE FROM campaigns")
    suspend fun clearCampaigns()

    @Query("DELETE FROM prayer_schedules")
    suspend fun clearPrayerSchedules()
}
