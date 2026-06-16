package com.beyondbybsi.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        AccountEntity::class,
        TransactionEntity::class,
        FavoriteTransferEntity::class,
        BankEntity::class,
        EWalletProviderEntity::class,
        FavoriteEWalletEntity::class,
        CampaignEntity::class,
        PrayerScheduleEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class ByondDatabase : RoomDatabase() {
    abstract fun byondDao(): ByondDao

    companion object {
        @Volatile private var instance: ByondDatabase? = null

        fun getInstance(context: Context): ByondDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ByondDatabase::class.java,
                    "byond_dummy.db"
                ).build().also { instance = it }
            }
    }
}
