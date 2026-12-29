package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CartEntity::class,
        SavedItemEntity::class,
        FavoriteEntity::class,
        RecentlyViewedEntity::class,
        SearchHistoryEntity::class,
        AddressEntity::class,
        PaymentMethodEntity::class,
        OrderEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KoraDatabase : RoomDatabase() {
    abstract fun koraDao(): KoraDao

    companion object {
        @Volatile
        private var INSTANCE: KoraDatabase? = null

        fun getInstance(context: Context): KoraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KoraDatabase::class.java,
                    "kora_store_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
