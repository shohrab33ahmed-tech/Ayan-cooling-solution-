package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_config")
data class BusinessConfig(
    @PrimaryKey val id: Int = 1,
    val businessName: String = "Ayan Cooling",
    val fullCompanyName: String = "Ayan Cooling Solutions",
    val heroBadgeText: String = "KARACHI HVAC & HOME APPLIANCE CARE",
    val heroTitle: String = "Professional AC, Refrigerator & Water Dispenser Services",
    val heroSubtitle: String = "Certified engineering teams delivering rapid cooling diagnostics, gas charging, and repairs across Karachi.",
    val heroBannerUri: String? = null,
    val supportPhone: String = "+923001234567",
    val stat1Value: String = "12+",
    val stat1Label: String = "Years Exp",
    val stat2Value: String = "15 min",
    val stat2Label: String = "Response",
    val stat3Value: String = "4.9 ★",
    val stat3Label: String = "15k+ Jobs",
    val coverageHeadline: String = "Karachi Coverage Area Grid",
    val coverageSubtitle: String = "Active service hubs across Clifton, DHA, Gulshan-e-Iqbal, PECHS, and North Nazimabad.",
    val coverageZones: String = "Clifton, DHA, PECHS, Gulshan",
    val adminPasscode: String = "admin",
    val primaryColorHex: String = "#0F52BA",
    val usdRate: Double = 280.0,
    val beforeAfterTitle: String = "✨ Repair Transformation Showcase",
    val beforeAfterSubtitle: String = "Drag the center bar to see the direct results of our high-pressure deep chemical jet wash",
    val beforePhotoUri: String? = null,
    val afterPhotoUri: String? = null,
    val websiteUrl: String = ""
)

@Entity(tableName = "services")
data class ServiceCatalogItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val minPrice: Double,
    val maxPrice: Double,
    val standardPrice: Double,
    val inverterPrice: Double,
    val isYearly: Boolean = false,
    val showInRateCard: Boolean = true,
    val keyFeatures: String,
    val defaultImageKey: String? = null,
    val customPhotoUri: String? = null,
    val iconKey: String = "ac",
    val localTip: String = ""
)

@Entity(tableName = "seasonal_offers")
data class SeasonalOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val promoCode: String
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookingCode: String, // Unique tracking code like AYAN-XXXX
    val customerName: String,
    val phone: String,
    val address: String,
    val serviceType: String,
    val date: String,
    val time: String,
    val status: String, // "Booked", "Technician Assigned", "On The Way", "Work Started", "Completed"
    val description: String = "",
    val photoUri: String? = null,
    val voiceNotesText: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "marketplace_items")
data class MarketplaceItem(
    @PrimaryKey val id: Int,
    val title: String,
    val price: Double,
    val category: String, // "AC", "Refrigerator", "Water Dispenser"
    val imageUrl: String,
    val isWishlisted: Boolean = false,
    val condition: String, // "Like New", "Excellent", "Good", "Refurbished"
    val description: String,
    val rating: Float = 4.5f
)

@Entity(tableName = "technicians")
data class Technician(
    @PrimaryKey val id: Int,
    val name: String,
    val experienceYears: Int,
    val rating: Float,
    val certifications: String, // Comma separated
    val status: String, // "Available", "On Service Call", "Offline"
    val avatarColorHex: String,
    val photoUri: String? = null
)

@Entity(tableName = "testimonials")
data class Testimonial(
    @PrimaryKey val id: Int,
    val customerName: String,
    val reviewText: String,
    val rating: Int,
    val serviceType: String,
    val relativeTime: String
)

@Entity(tableName = "messages")
data class ContactMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val senderPhone: String,
    val senderEmail: String,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "newsletter_subscribers")
data class NewsletterSubscriber(
    @PrimaryKey val email: String,
    val timestamp: Long = System.currentTimeMillis()
)
