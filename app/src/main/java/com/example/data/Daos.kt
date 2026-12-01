package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessConfigDao {
    @Query("SELECT * FROM business_config WHERE id = 1 LIMIT 1")
    fun getBusinessConfig(): Flow<BusinessConfig?>

    @Query("SELECT * FROM business_config WHERE id = 1 LIMIT 1")
    suspend fun getBusinessConfigOnce(): BusinessConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusinessConfig(config: BusinessConfig)
}

@Dao
interface ServiceCatalogDao {
    @Query("SELECT * FROM services ORDER BY id ASC")
    fun getAllServices(): Flow<List<ServiceCatalogItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceCatalogItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertService(service: ServiceCatalogItem)

    @Delete
    suspend fun deleteService(service: ServiceCatalogItem)
}

@Dao
interface SeasonalOfferDao {
    @Query("SELECT * FROM seasonal_offers ORDER BY id ASC")
    fun getAllOffers(): Flow<List<SeasonalOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<SeasonalOfferEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOffer(offer: SeasonalOfferEntity)

    @Delete
    suspend fun deleteOffer(offer: SeasonalOfferEntity)
}

@Dao
interface BookingDao {
    @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
    fun getAllBookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE bookingCode = :code AND phone = :phone LIMIT 1")
    suspend fun getBookingByCodeAndPhone(code: String, phone: String): Booking?

    @Query("SELECT * FROM bookings WHERE bookingCode = :code LIMIT 1")
    suspend fun getBookingByCode(code: String): Booking?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookings(bookings: List<Booking>)

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateBookingStatus(id: Int, status: String)

    @Query("UPDATE bookings SET date = :date, time = :time WHERE id = :id")
    suspend fun updateBookingSchedule(id: Int, date: String, time: String)

    @Query("UPDATE bookings SET description = :description WHERE id = :id")
    suspend fun updateBookingDescription(id: Int, description: String)

    @Delete
    suspend fun deleteBooking(booking: Booking)
}

@Dao
interface MarketplaceDao {
    @Query("SELECT * FROM marketplace_items ORDER BY id ASC")
    fun getMarketplaceItems(): Flow<List<MarketplaceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItems(items: List<MarketplaceItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarketplaceItem(item: MarketplaceItem)

    @Query("UPDATE marketplace_items SET isWishlisted = :isWishlisted WHERE id = :id")
    suspend fun updateWishlist(id: Int, isWishlisted: Boolean)

    @Delete
    suspend fun deleteMarketplaceItem(item: MarketplaceItem)
}

@Dao
interface TechnicianDao {
    @Query("SELECT * FROM technicians ORDER BY id ASC")
    fun getAllTechnicians(): Flow<List<Technician>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechnicians(technicians: List<Technician>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechnician(technician: Technician)

    @Query("UPDATE technicians SET status = :status WHERE id = :id")
    suspend fun updateTechnicianStatus(id: Int, status: String)

    @Delete
    suspend fun deleteTechnician(technician: Technician)
}

@Dao
interface TestimonialDao {
    @Query("SELECT * FROM testimonials ORDER BY id DESC")
    fun getAllTestimonials(): Flow<List<Testimonial>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestimonials(testimonials: List<Testimonial>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestimonial(testimonial: Testimonial)

    @Delete
    suspend fun deleteTestimonial(testimonial: Testimonial)
}

@Dao
interface ContactMessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<ContactMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ContactMessage)

    @Delete
    suspend fun deleteMessage(message: ContactMessage)
}

@Dao
interface NewsletterDao {
    @Query("SELECT * FROM newsletter_subscribers ORDER BY timestamp DESC")
    fun getAllSubscribers(): Flow<List<NewsletterSubscriber>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriber(subscriber: NewsletterSubscriber)
}
