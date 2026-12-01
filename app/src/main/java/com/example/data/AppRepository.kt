package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppRepository(private val database: AppDatabase) {

    private val businessConfigDao = database.businessConfigDao()
    private val serviceCatalogDao = database.serviceCatalogDao()
    private val seasonalOfferDao = database.seasonalOfferDao()
    private val bookingDao = database.bookingDao()
    private val marketplaceDao = database.marketplaceDao()
    private val technicianDao = database.technicianDao()
    private val testimonialDao = database.testimonialDao()
    private val contactMessageDao = database.contactMessageDao()
    private val newsletterDao = database.newsletterDao()

    val businessConfig: Flow<BusinessConfig> = businessConfigDao.getBusinessConfig()
        .map { it ?: BusinessConfig() }
    val allServices: Flow<List<ServiceCatalogItem>> = serviceCatalogDao.getAllServices()
    val allSeasonalOffers: Flow<List<SeasonalOfferEntity>> = seasonalOfferDao.getAllOffers()
    val allBookings: Flow<List<Booking>> = bookingDao.getAllBookings()
    val allMarketplaceItems: Flow<List<MarketplaceItem>> = marketplaceDao.getMarketplaceItems()
    val allTechnicians: Flow<List<Technician>> = technicianDao.getAllTechnicians()
    val allTestimonials: Flow<List<Testimonial>> = testimonialDao.getAllTestimonials()
    val allMessages: Flow<List<ContactMessage>> = contactMessageDao.getAllMessages()
    val allSubscribers: Flow<List<NewsletterSubscriber>> = newsletterDao.getAllSubscribers()

    suspend fun upsertBusinessConfig(config: BusinessConfig) {
        businessConfigDao.upsertBusinessConfig(config)
    }

    suspend fun upsertService(service: ServiceCatalogItem) {
        serviceCatalogDao.upsertService(service)
    }

    suspend fun deleteService(service: ServiceCatalogItem) {
        serviceCatalogDao.deleteService(service)
    }

    suspend fun upsertSeasonalOffer(offer: SeasonalOfferEntity) {
        seasonalOfferDao.upsertOffer(offer)
    }

    suspend fun deleteSeasonalOffer(offer: SeasonalOfferEntity) {
        seasonalOfferDao.deleteOffer(offer)
    }

    suspend fun insertBooking(booking: Booking) {
        bookingDao.insertBooking(booking)
    }

    suspend fun getBookingByCodeAndPhone(code: String, phone: String): Booking? {
        return bookingDao.getBookingByCodeAndPhone(code, phone)
    }

    suspend fun getBookingByCode(code: String): Booking? {
        return bookingDao.getBookingByCode(code)
    }

    suspend fun updateBookingStatus(id: Int, status: String) {
        bookingDao.updateBookingStatus(id, status)
    }

    suspend fun updateBookingSchedule(id: Int, date: String, time: String) {
        bookingDao.updateBookingSchedule(id, date, time)
    }

    suspend fun updateBookingDescription(id: Int, description: String) {
        bookingDao.updateBookingDescription(id, description)
    }

    suspend fun deleteBooking(booking: Booking) {
        bookingDao.deleteBooking(booking)
    }

    suspend fun updateMarketplaceWishlist(id: Int, isWishlisted: Boolean) {
        marketplaceDao.updateWishlist(id, isWishlisted)
    }

    suspend fun insertMarketplaceItem(item: MarketplaceItem) {
        marketplaceDao.insertMarketplaceItem(item)
    }

    suspend fun deleteMarketplaceItem(item: MarketplaceItem) {
        marketplaceDao.deleteMarketplaceItem(item)
    }

    suspend fun insertTechnician(technician: Technician) {
        technicianDao.insertTechnician(technician)
    }

    suspend fun deleteTechnician(technician: Technician) {
        technicianDao.deleteTechnician(technician)
    }

    suspend fun insertMessage(message: ContactMessage) {
        contactMessageDao.insertMessage(message)
    }

    suspend fun deleteMessage(message: ContactMessage) {
        contactMessageDao.deleteMessage(message)
    }

    suspend fun subscribeNewsletter(email: String) {
        newsletterDao.insertSubscriber(NewsletterSubscriber(email))
    }

    suspend fun insertTestimonial(testimonial: Testimonial) {
        testimonialDao.insertTestimonial(testimonial)
    }

    suspend fun deleteTestimonial(testimonial: Testimonial) {
        testimonialDao.deleteTestimonial(testimonial)
    }

    suspend fun prepopulateIfEmpty() {
        // 0. Business Config
        if (businessConfigDao.getBusinessConfigOnce() == null) {
            businessConfigDao.upsertBusinessConfig(BusinessConfig())
        }

        // 0b. Editable Services Catalog & Rate Card
        val currentServices = serviceCatalogDao.getAllServices().first()
        if (currentServices.isEmpty()) {
            val defaultServices = listOf(
                ServiceCatalogItem(
                    id = 1,
                    title = "AC Repair",
                    description = "Advanced compressor diagnosis, leak repairs, blower restoration, and sensor replacements.",
                    minPrice = 2500.0,
                    maxPrice = 15000.0,
                    standardPrice = 2500.0,
                    inverterPrice = 4500.0,
                    isYearly = false,
                    showInRateCard = false,
                    keyFeatures = "Compressor Repair, Coil Leak Soldering, Fan Motor Fix",
                    defaultImageKey = "ac",
                    iconKey = "build",
                    localTip = "Full indoor/outdoor diagnostics with digital clamp meter and PCB surge protection inspection."
                ),
                ServiceCatalogItem(
                    id = 2,
                    title = "AC Installation",
                    description = "Neat wall mounting, precision vacuuming, flare-nut connections, and outdoor bracket assembly.",
                    minPrice = 4500.0,
                    maxPrice = 12500.0,
                    standardPrice = 4500.0,
                    inverterPrice = 6500.0,
                    isYearly = false,
                    showInRateCard = true,
                    keyFeatures = "Split Mounting, Piping Sleeve, Gas Leak Testing",
                    defaultImageKey = "ac",
                    iconKey = "ac",
                    localTip = "Precision copper flare-nut sealing and complete nitrogen vacuuming to prevent leaks on high-vibration walls in Clifton/DHA."
                ),
                ServiceCatalogItem(
                    id = 3,
                    title = "Gas Charging",
                    description = "Pure R32 / R410 refrigerant charging with digital pressure gauges for peak cooling.",
                    minPrice = 3500.0,
                    maxPrice = 9000.0,
                    standardPrice = 3500.0,
                    inverterPrice = 7500.0,
                    isYearly = false,
                    showInRateCard = true,
                    keyFeatures = "Leak Detection First, Vacuum Process, Original Gas Charge",
                    defaultImageKey = null,
                    iconKey = "settings",
                    localTip = "Includes comprehensive pressure leak tests and anti-corrosive copper coil coating against coastal salt humidity."
                ),
                ServiceCatalogItem(
                    id = 4,
                    title = "AC Relocation",
                    description = "Safe gas pump down, dismounting, transit protection, and complete re-commissioning.",
                    minPrice = 5000.0,
                    maxPrice = 16000.0,
                    standardPrice = 5000.0,
                    inverterPrice = 7000.0,
                    isYearly = false,
                    showInRateCard = false,
                    keyFeatures = "Gas Preservation, Safe Transit, Full Re-installation",
                    defaultImageKey = null,
                    iconKey = "shipping",
                    localTip = "Complete refrigerant recovery before unmounting so no gas is wasted during shifting."
                ),
                ServiceCatalogItem(
                    id = 5,
                    title = "Jet Chemical Overhaul Wash",
                    description = "High-pressure chemical wash removing embedded dust and coastal sludge to restore cooling.",
                    minPrice = 2000.0,
                    maxPrice = 4500.0,
                    standardPrice = 2000.0,
                    inverterPrice = 3500.0,
                    isYearly = false,
                    showInRateCard = true,
                    keyFeatures = "Waterproof Service Jacket, Anti-Fungal Coil Spray, Drain Flush",
                    defaultImageKey = "ac",
                    iconKey = "wash",
                    localTip = "High-pressure chemical wash removing embedded dust and coastal sludge, restoring cooling efficiency and lowering electricity usage."
                ),
                ServiceCatalogItem(
                    id = 6,
                    title = "Refrigerator Repair",
                    description = "No-frost fan fixes, compressor relay repairs, thermostat swaps, and defrost calibration.",
                    minPrice = 2000.0,
                    maxPrice = 12000.0,
                    standardPrice = 1500.0,
                    inverterPrice = 2500.0,
                    isYearly = false,
                    showInRateCard = true,
                    keyFeatures = "Compressor Relays, Thermostat Swaps, Defrost Systems",
                    defaultImageKey = "fridge",
                    iconKey = "kitchen",
                    localTip = "Calibrated for voltage fluctuations and load-shedding surges with a 6-month warranty on solid-state relays."
                ),
                ServiceCatalogItem(
                    id = 7,
                    title = "Water Dispenser Repair",
                    description = "Compressor cooling fixes, heater coil swaps, tap leaks, and complete tank sanitization.",
                    minPrice = 1500.0,
                    maxPrice = 6500.0,
                    standardPrice = 1500.0,
                    inverterPrice = 2500.0,
                    isYearly = false,
                    showInRateCard = true,
                    keyFeatures = "Tap Replacement, Cold Compressor Relay, Heater Coil Swap",
                    defaultImageKey = "dispenser",
                    iconKey = "dispenser",
                    localTip = "Hot/cold tap re-linking, inner tank chemical decontamination, and compressor thermal protection checks."
                ),
                ServiceCatalogItem(
                    id = 8,
                    title = "Annual Maintenance",
                    description = "Scheduled chemical jet cleanings, quarterly pressure checks, and priority support.",
                    minPrice = 12000.0,
                    maxPrice = 12000.0,
                    standardPrice = 12000.0,
                    inverterPrice = 15000.0,
                    isYearly = true,
                    showInRateCard = false,
                    keyFeatures = "Quarterly Chemical Clean, Priority 2hr Care, Free Gas Top-ups",
                    defaultImageKey = null,
                    iconKey = "assignment",
                    localTip = "Year-round preventative maintenance covering seasonal filter washes and summer readiness."
                )
            )
            serviceCatalogDao.insertServices(defaultServices)
        }

        // 0c. Seasonal Offers
        val currentOffers = seasonalOfferDao.getAllOffers().first()
        if (currentOffers.isEmpty()) {
            val defaultOffers = listOf(
                SeasonalOfferEntity(1, "AC CHEMICAL JET CLEAN", "Flat 25% Off deep pressure coil overhaul.", "JETCOOL25"),
                SeasonalOfferEntity(2, "REFRIGERATOR HEALTH CHECK", "Full diagnostic & refrigerant check at Rs. 1,500.", "DEFROST15"),
                SeasonalOfferEntity(3, "MULTI-SPLIT AMC SAVER", "Get 15% off annual contracts for 4+ AC units.", "MULTIPREMIUM")
            )
            seasonalOfferDao.insertOffers(defaultOffers)
        }

        // 1. Prepopulate Technicians
        val currentTechs = technicianDao.getAllTechnicians().first()
        if (currentTechs.isEmpty()) {
            val defaultTechs = listOf(
                Technician(1, "Ayan Khan", 12, 5.0f, "Founder, Lead HVAC Engineer, EPA Universal, Master Chiller Specialist", "Available", "0xFF0F52BA"),
                Technician(2, "Sarah Malik", 8, 4.9f, "Senior Appliance Expert, Refrigerator Lead, Advanced Thermostat Systems", "Available", "0xFF008080"),
                Technician(3, "Rohan Sen", 6, 4.8f, "Smart AC & Inverter Specialist, VRF Systems Certified", "On Service Call", "0xFF4682B4"),
                Technician(4, "Vikram Singh", 5, 4.7f, "Installation & Relocation Specialist, Residential HVAC Specialist", "Available", "0xFF1E3F66")
            )
            technicianDao.insertTechnicians(defaultTechs)
        }

        // 2. Prepopulate Testimonials
        val currentTestimonials = testimonialDao.getAllTestimonials().first()
        if (currentTestimonials.isEmpty()) {
            val defaultTestimonials = listOf(
                Testimonial(1, "Siddharth Sharma", "Incredible service! Sarah diagnosed and repaired my refrigerator leaking issue in less than 30 minutes. Highly professional and clean work.", 5, "Refrigerator Repair", "2 days ago"),
                Testimonial(2, "Emily Watson", "Ayan Cooling Solutions provided top-notch installation for our dual split AC unit. Extremely neat piping and professional wiring. Absolute pros!", 5, "AC Installation", "1 week ago"),
                Testimonial(3, "Kabir Al-Hassan", "My water dispenser wasn't cooling. Rohan found a faulty compressor relay and swapped it on the spot. Reasonable price and super quick service.", 5, "Water Dispenser Repair", "3 days ago"),
                Testimonial(4, "Ziaul Haque", "Signed up for their Annual Maintenance Contract (AMC). They came for the first deep jet cleaning of my 4 home ACs. Highly recommended!", 5, "Annual Maintenance", "5 days ago")
            )
            testimonialDao.insertTestimonials(defaultTestimonials)
        }

        // 3. Prepopulate Marketplace Items
        val currentMarketplace = marketplaceDao.getMarketplaceItems().first()
        if (currentMarketplace.isEmpty()) {
            val defaultItems = listOf(
                MarketplaceItem(1, "Daikin 1.5 Ton 5-Star Inverter AC", 135000.00, "AC", "daikin_ac", false, "Excellent", "Premium Daikin AC with energy efficient swing compressor. Includes 1-year warranty. Self-cleaning mode and PM 2.5 filter.", 4.8f),
                MarketplaceItem(2, "Samsung 1 Ton Split AC", 95000.00, "AC", "samsung_ac", false, "Good", "Reliable non-inverter unit. Fast cooling with turbo mode. Fully serviced and gas fully charged.", 4.4f),
                MarketplaceItem(3, "LG 260L Double Door Refrigerator", 110000.00, "Refrigerator", "lg_fridge", false, "Like New", "Frost-free double door refrigerator with smart inverter compressor. Multi-air flow and humidity controllers. Pristine condition.", 4.7f),
                MarketplaceItem(4, "Whirlpool 190L Single Door Refrigerator", 55000.00, "Refrigerator", "whirlpool_fridge", false, "Good", "Direct cool single door. Very fast ice making, extremely low power consumption. Clean inside-out.", 4.3f),
                MarketplaceItem(5, "Blue Star Hot & Cold Water Dispenser", 32000.00, "Water Dispenser", "bluestar_dispenser", false, "Refurbished", "Floor standing dispenser with 3 taps (Hot, Cold, Ambient) and high efficiency cooling compressor. Sanitized and tested.", 4.5f)
            )
            marketplaceDao.insertMarketplaceItems(defaultItems)
        }

        // 4. Prepopulate initial bookings for testing order tracking
        val currentBookings = bookingDao.getAllBookings().first()
        if (currentBookings.isEmpty()) {
            val defaultBookings = listOf(
                Booking(
                    id = 1,
                    bookingCode = "AYAN-7492",
                    customerName = "Amina Begum",
                    phone = "03001234567",
                    address = "House 45, Street 12, DHA Phase 6, Karachi",
                    serviceType = "Gas Charging",
                    date = "2026-07-06",
                    time = "10:00 AM",
                    status = "Technician Assigned",
                    description = "AC is blowing air but not cold. Technician Ayan Khan assigned.",
                    photoUri = null,
                    voiceNotesText = null
                ),
                Booking(
                    id = 2,
                    bookingCode = "AYAN-5821",
                    customerName = "Samir Khan",
                    phone = "03331234567",
                    address = "Flat 4B, Block 3, Clifton, Karachi",
                    serviceType = "Refrigerator Repair",
                    date = "2026-07-05",
                    time = "02:00 PM",
                    status = "On The Way",
                    description = "Double door compressor makes ticking sound and doesn't cool. Technician Sarah Malik on the way.",
                    photoUri = null,
                    voiceNotesText = null
                )
            )
            bookingDao.insertBookings(defaultBookings)
        }
    }
}
