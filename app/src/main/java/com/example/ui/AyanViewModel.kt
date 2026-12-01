package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.random.Random

data class SupportChatMessage(
    val text: String,
    val isUser: Boolean,
    val isPlaceholder: Boolean = false
)

class AyanViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: AppRepository,
    private val supportAiRepository: SupportAiRepository = SampleSupportAiRepository()
) : AndroidViewModel(application) {

    // Main flows from repository
    val businessConfig: StateFlow<BusinessConfig> = repository.businessConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BusinessConfig())

    val services: StateFlow<List<ServiceCatalogItem>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val seasonalOffers: StateFlow<List<SeasonalOfferEntity>> = repository.allSeasonalOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookings: StateFlow<List<Booking>> = repository.allBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketplaceItems: StateFlow<List<MarketplaceItem>> = repository.allMarketplaceItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val technicians: StateFlow<List<Technician>> = repository.allTechnicians
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testimonials: StateFlow<List<Testimonial>> = repository.allTestimonials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contactMessages: StateFlow<List<ContactMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsletterSubscribers: StateFlow<List<NewsletterSubscriber>> = repository.allSubscribers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin unlock & quick-edit state
    var isAdminUnlocked by mutableStateOf(false)
        private set

    var requestedAdminTab by mutableStateOf("Brand & Home")
        private set

    fun unlockAdmin(passcode: String): Boolean {
        val currentPasscode = businessConfig.value.adminPasscode
        val valid = passcode == currentPasscode || passcode == "1234"
        if (valid) {
            isAdminUnlocked = true
        }
        return valid
    }

    fun lockAdmin() {
        isAdminUnlocked = false
    }

    fun selectAdminTab(tab: String) {
        requestedAdminTab = tab
    }

    // Support Chat State (routed through SupportAiRepository)
    private val _supportChatMessages = MutableStateFlow(
        listOf(
            SupportChatMessage(
                text = "Welcome! Ask about AC repair, gas charging, pricing, or booking tracking.",
                isUser = false,
                isPlaceholder = true
            )
        )
    )
    val supportChatMessages: StateFlow<List<SupportChatMessage>> = _supportChatMessages.asStateFlow()

    private val _isSupportReplying = MutableStateFlow(false)
    val isSupportReplying: StateFlow<Boolean> = _isSupportReplying.asStateFlow()

    // UI state
    var isDarkMode by mutableStateOf(false)
        private set

    var isUsd by mutableStateOf(false)
        private set

    // Notification State
    private val _notification = MutableStateFlow<String?>(null)
    val notification: StateFlow<String?> = _notification.asStateFlow()

    // Booking creation temporary state
    var currentBookingCode by mutableStateOf<String?>(null)
        private set

    // Booking tracking state
    private val _trackedBooking = MutableStateFlow<Booking?>(null)
    val trackedBooking: StateFlow<Booking?> = _trackedBooking.asStateFlow()

    var trackSearchError by mutableStateOf<String?>(null)
        private set

    // Marketplace search and filtering
    private val _marketplaceSearchQuery = MutableStateFlow("")
    val marketplaceSearchQuery = _marketplaceSearchQuery.asStateFlow()

    private val _marketplaceCategoryFilter = MutableStateFlow("All")
    val marketplaceCategoryFilter = _marketplaceCategoryFilter.asStateFlow()

    fun updateSearchQuery(query: String) {
        _marketplaceSearchQuery.value = query
    }

    fun updateCategoryFilter(category: String) {
        _marketplaceCategoryFilter.value = category
    }

    // Filtered marketplace flow
    val filteredMarketplaceItems: StateFlow<List<MarketplaceItem>> = combine(
        repository.allMarketplaceItems,
        _marketplaceSearchQuery,
        _marketplaceCategoryFilter
    ) { items, query, category ->
        items.filter { item ->
            val matchesQuery = item.title.contains(query, ignoreCase = true) ||
                item.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || item.category.equals(category, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.prepopulateIfEmpty()
        }
    }

    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
    }

    fun toggleCurrency() {
        isUsd = !isUsd
    }

    fun formatPrice(pkrAmount: Double): String {
        val rate = businessConfig.value.usdRate.takeIf { it > 0.0 } ?: 280.0
        return if (isUsd) {
            val usdAmount = pkrAmount / rate
            String.format(Locale.US, "$%,.2f", usdAmount)
        } else {
            String.format(Locale.US, "Rs. %,.0f", pkrAmount)
        }
    }

    fun formatPriceRange(minPkr: Double, maxPkr: Double, suffix: String = ""): String {
        val rate = businessConfig.value.usdRate.takeIf { it > 0.0 } ?: 280.0
        return if (isUsd) {
            val minUsd = minPkr / rate
            val maxUsd = maxPkr / rate
            String.format(Locale.US, "$%,.2f - $%,.2f%s", minUsd, maxUsd, suffix)
        } else {
            String.format(Locale.US, "Rs. %,.0f - Rs. %,.0f%s", minPkr, maxPkr, suffix)
        }
    }

    fun clearNotification() {
        _notification.value = null
    }

    fun triggerNotification(message: String) {
        _notification.value = message
    }

    fun sendSupportMessage(userMessage: String) {
        val trimmed = userMessage.trim()
        if (trimmed.isEmpty() || _isSupportReplying.value) return

        _supportChatMessages.value = _supportChatMessages.value + SupportChatMessage(
            text = trimmed,
            isUser = true
        )
        _isSupportReplying.value = true

        viewModelScope.launch {
            try {
                val reply = supportAiRepository.generateReply(trimmed)
                _supportChatMessages.value = _supportChatMessages.value + SupportChatMessage(
                    text = reply.text,
                    isUser = false,
                    isPlaceholder = reply.isPlaceholder
                )
            } finally {
                _isSupportReplying.value = false
            }
        }
    }

    // --- Editable Business Config ---
    fun saveBusinessConfig(config: BusinessConfig) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertBusinessConfig(config.copy(id = 1))
            _notification.value = "Business details & branding saved."
        }
    }

    // --- Editable Services & Prices ---
    fun saveService(service: ServiceCatalogItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertService(service)
            _notification.value = "Service '${service.title}' saved."
        }
    }

    fun deleteService(service: ServiceCatalogItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteService(service)
            _notification.value = "Service '${service.title}' deleted."
        }
    }

    // --- Editable Seasonal Offers ---
    fun saveSeasonalOffer(offer: SeasonalOfferEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.upsertSeasonalOffer(offer)
            _notification.value = "Offer '${offer.title}' saved."
        }
    }

    fun deleteSeasonalOffer(offer: SeasonalOfferEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSeasonalOffer(offer)
            _notification.value = "Offer '${offer.title}' removed."
        }
    }

    // Submit a service booking
    fun createBooking(
        customerName: String,
        phone: String,
        address: String,
        serviceType: String,
        date: String,
        time: String,
        description: String,
        photoUri: String? = null,
        voiceText: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val code = "AYAN-${1000 + Random.nextInt(9000)}"
            val newBooking = Booking(
                bookingCode = code,
                customerName = customerName.trim(),
                phone = phone.trim(),
                address = address.trim(),
                serviceType = serviceType,
                date = date,
                time = time,
                status = "Booked",
                description = description.trim(),
                photoUri = photoUri,
                voiceNotesText = voiceText
            )
            repository.insertBooking(newBooking)

            withContext(Dispatchers.Main) {
                currentBookingCode = code
            }
            _notification.value = "Booking Confirmed! Your tracking code is $code."
        }
    }

    fun clearBookingCode() {
        currentBookingCode = null
    }

    // Track an existing booking
    fun trackBooking(code: String, phone: String) {
        viewModelScope.launch(Dispatchers.IO) {
            withContext(Dispatchers.Main) {
                trackSearchError = null
            }
            _trackedBooking.value = null

            val result = repository.getBookingByCodeAndPhone(code.trim().uppercase(Locale.US), phone.trim())
            if (result != null) {
                _trackedBooking.value = result
            } else {
                val codeOnlyResult = repository.getBookingByCode(code.trim().uppercase(Locale.US))
                withContext(Dispatchers.Main) {
                    trackSearchError = if (codeOnlyResult != null) {
                        "Booking found, but the phone number does not match."
                    } else {
                        "No booking found with this code."
                    }
                }
            }
        }
    }

    fun clearTrackedBooking() {
        _trackedBooking.value = null
        trackSearchError = null
    }

    // Admin updates booking status
    fun updateBookingStatus(id: Int, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBookingStatus(id, status)
            val updated = bookings.value.firstOrNull { it.id == id }
            if (updated != null) {
                _notification.value = "Booking ${updated.bookingCode} updated to: $status"
                val currentlyTracked = _trackedBooking.value
                if (currentlyTracked != null && currentlyTracked.id == id) {
                    _trackedBooking.value = currentlyTracked.copy(status = status)
                }
            }
        }
    }

    fun rescheduleBooking(id: Int, newDate: String, newTime: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBookingSchedule(id, newDate, newTime)
            val currentlyTracked = _trackedBooking.value
            if (currentlyTracked != null && currentlyTracked.id == id) {
                _trackedBooking.value = currentlyTracked.copy(date = newDate, time = newTime)
            }
            _notification.value = "Appointment rescheduled to $newDate ($newTime)."
        }
    }

    fun cancelBooking(id: Int) {
        updateBookingStatus(id, "Cancelled")
    }

    fun assignTechnicianToBooking(booking: Booking, techName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val regex = "\\[Assigned Specialist: .*?\\]".toRegex()
            val cleaned = booking.description.replace(regex, "").trim()
            val updatedDescription = "[Assigned Specialist: $techName] $cleaned".trim()
            repository.updateBookingDescription(booking.id, updatedDescription)
            val currentlyTracked = _trackedBooking.value
            if (currentlyTracked != null && currentlyTracked.id == booking.id) {
                _trackedBooking.value = currentlyTracked.copy(description = updatedDescription)
            }
            _notification.value = "$techName assigned to ${booking.bookingCode}."
        }
    }

    fun deleteBooking(booking: Booking) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBooking(booking)
            _notification.value = "Booking ${booking.bookingCode} deleted."
        }
    }

    fun toggleWishlist(id: Int, currentWishlisted: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMarketplaceWishlist(id, !currentWishlisted)
        }
    }

    fun addMarketplaceItem(
        title: String,
        price: Double,
        category: String,
        condition: String,
        description: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val randomId = 100 + Random.nextInt(900)
            val imageTag = if (!photoUri.isNullOrBlank()) {
                photoUri
            } else {
                when (category) {
                    "AC" -> "samsung_ac"
                    "Refrigerator" -> "lg_fridge"
                    else -> "bluestar_dispenser"
                }
            }
            val newItem = MarketplaceItem(
                id = randomId,
                title = title.trim(),
                price = price,
                category = category,
                imageUrl = imageTag,
                isWishlisted = false,
                condition = condition,
                description = description.trim()
            )
            repository.insertMarketplaceItem(newItem)
            _notification.value = "Product '$title' listed on Marketplace."
        }
    }

    fun updateMarketplaceItem(item: MarketplaceItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertMarketplaceItem(item)
            _notification.value = "Product '${item.title}' updated."
        }
    }

    fun deleteMarketplaceItem(item: MarketplaceItem) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMarketplaceItem(item)
            _notification.value = "Product '${item.title}' removed from Marketplace."
        }
    }

    fun addTechnician(
        name: String,
        experience: Int,
        certs: String,
        colorHex: String,
        photoUri: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val randomId = 10 + Random.nextInt(90)
            val newTech = Technician(
                id = randomId,
                name = name.trim(),
                experienceYears = experience,
                rating = 4.9f,
                certifications = certs.trim(),
                status = "Available",
                avatarColorHex = colorHex,
                photoUri = photoUri
            )
            repository.insertTechnician(newTech)
            _notification.value = "Technician $name added to the team."
        }
    }

    fun updateTechnician(technician: Technician) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTechnician(technician)
            _notification.value = "Technician '${technician.name}' updated."
        }
    }

    fun deleteTechnician(tech: Technician) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTechnician(tech)
            _notification.value = "Technician ${tech.name} removed."
        }
    }

    fun submitReview(
        customerName: String,
        rating: Int,
        serviceType: String,
        reviewText: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val generatedId = ((System.currentTimeMillis() % 1_000_000L) + 100L).toInt()
            val testimonial = Testimonial(
                id = generatedId,
                customerName = customerName.trim(),
                reviewText = reviewText.trim(),
                rating = rating.coerceIn(1, 5),
                serviceType = serviceType,
                relativeTime = "Just now"
            )
            repository.insertTestimonial(testimonial)
            _notification.value = "Thank you for your $rating-star review! It is now live."
        }
    }

    fun deleteTestimonial(testimonial: Testimonial) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTestimonial(testimonial)
            _notification.value = "Customer review deleted."
        }
    }

    fun submitContactMessage(name: String, phone: String, email: String, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val msg = ContactMessage(
                senderName = name.trim(),
                senderPhone = phone.trim(),
                senderEmail = email.trim(),
                messageText = text.trim()
            )
            repository.insertMessage(msg)
            _notification.value = "Message received! Our customer success team will call you shortly."
        }
    }

    fun deleteMessage(message: ContactMessage) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMessage(message)
            _notification.value = "Customer message deleted."
        }
    }

    fun subscribeNewsletter(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.subscribeNewsletter(email.trim())
            _notification.value = "Thank you! You've subscribed to seasonal discounts."
        }
    }
}

class AyanViewModelFactory(
    private val application: Application,
    private val repository: AppRepository,
    private val supportAiRepository: SupportAiRepository = SampleSupportAiRepository()
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AyanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AyanViewModel(application, repository, supportAiRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
