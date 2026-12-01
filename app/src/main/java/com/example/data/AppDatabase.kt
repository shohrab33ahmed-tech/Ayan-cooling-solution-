package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BusinessConfig::class,
        ServiceCatalogItem::class,
        SeasonalOfferEntity::class,
        Booking::class,
        MarketplaceItem::class,
        Technician::class,
        Testimonial::class,
        ContactMessage::class,
        NewsletterSubscriber::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessConfigDao(): BusinessConfigDao
    abstract fun serviceCatalogDao(): ServiceCatalogDao
    abstract fun seasonalOfferDao(): SeasonalOfferDao
    abstract fun bookingDao(): BookingDao
    abstract fun marketplaceDao(): MarketplaceDao
    abstract fun technicianDao(): TechnicianDao
    abstract fun testimonialDao(): TestimonialDao
    abstract fun contactMessageDao(): ContactMessageDao
    abstract fun newsletterDao(): NewsletterDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ayan_cooling_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
