package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.Technician
import com.example.ui.AyanViewModel
import com.example.util.savePickedImageToInternalStorage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDialog(
    viewModel: AyanViewModel,
    preselectedService: String? = null,
    preselectedPromoCode: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val businessConfig by viewModel.businessConfig.collectAsState()
    val catalogServices by viewModel.services.collectAsState()
    val activeOffers by viewModel.seasonalOffers.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var promoCodeInput by remember(preselectedPromoCode) { mutableStateOf(preselectedPromoCode ?: "") }

    val baseServices = remember(catalogServices) {
        if (catalogServices.isNotEmpty()) {
            catalogServices.map { it.title }
        } else {
            listOf(
                "AC Repair",
                "AC Installation",
                "Gas Charging",
                "AC Relocation",
                "Refrigerator Repair",
                "Water Dispenser Repair",
                "Annual Maintenance"
            )
        }
    }
    val servicesList = remember(preselectedService, baseServices) {
        if (!preselectedService.isNullOrBlank() && preselectedService !in baseServices) {
            listOf(preselectedService) + baseServices
        } else {
            baseServices
        }
    }

    var serviceType by remember(preselectedService, servicesList) {
        mutableStateOf(preselectedService ?: servicesList.firstOrNull() ?: "AC Repair")
    }

    val defaultDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
    var date by remember { mutableStateOf(defaultDate) }
    var showDatePicker by remember { mutableStateOf(false) }

    val timeSlots = remember {
        listOf(
            "09:00 AM - 12:00 PM",
            "12:00 PM - 03:00 PM",
            "03:00 PM - 06:00 PM",
            "06:00 PM - 09:00 PM"
        )
    }
    var timeSlot by remember { mutableStateOf(timeSlots.first()) }
    var description by remember { mutableStateOf("") }

    // Real Photo Picker state (copied to internal storage for reliable persistence)
    var selectedPhotoPath by remember { mutableStateOf<String?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoPath = savePickedImageToInternalStorage(context, uri, "booking")
        }
    }

    // Real Speech-to-Text via system RecognizerIntent
    var voiceDictationUsed by remember { mutableStateOf(false) }
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                description = if (description.isBlank()) {
                    spokenText
                } else {
                    "$description $spokenText"
                }
                voiceDictationUsed = true
            }
        }
    }

    val districts = remember(businessConfig.coverageZones) {
        val parsed = businessConfig.coverageZones.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (parsed.isNotEmpty()) parsed else listOf("Clifton", "DHA", "Gulshan-e-Iqbal", "PECHS")
    }
    var selectedDistrict by remember(districts) { mutableStateOf(districts.first()) }

    val technicianList by viewModel.technicians.collectAsState()
    val filteredTechnicians = remember(technicianList, selectedDistrict) {
        val matching = technicianList.filter { tech ->
            when (tech.name) {
                "Ayan Khan" -> selectedDistrict in listOf("Clifton", "DHA", "PECHS")
                "Sarah Malik" -> selectedDistrict in listOf("Gulshan-e-Iqbal", "PECHS", "North Nazimabad", "Gulshan")
                "Rohan Sen" -> selectedDistrict in listOf("Clifton", "DHA", "Korangi")
                "Vikram Singh" -> selectedDistrict in listOf("North Nazimabad", "Gulshan-e-Iqbal", "Gulshan", "Malir", "Korangi")
                else -> true
            }
        }
        matching.ifEmpty { technicianList }
    }

    var selectedTechnician by remember { mutableStateOf<Technician?>(null) }
    LaunchedEffect(filteredTechnicians) {
        selectedTechnician = filteredTechnicians.firstOrNull()
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val isDark = viewModel.isDarkMode

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 600.dp)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(28.dp)),
            color = if (isDark) Color(0xFF112240) else Color.White,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Book Service Appointment",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${businessConfig.fullCompanyName} • Verified Dispatch",
                            fontSize = 12.sp,
                            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_booking_dialog")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Dialog")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_name_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number (e.g. 03001234567)") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_phone_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("Service Address") },
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_address_input"),
                        minLines = 2
                    )

                    Column {
                        Text(
                            "Dispatch Zone",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        var distExpanded by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                                .clickable { distExpanded = !distExpanded }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = selectedDistrict,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                DropdownMenu(
                                    expanded = distExpanded,
                                    onDismissRequest = { distExpanded = false }
                                ) {
                                    districts.forEach { dist ->
                                        DropdownMenuItem(
                                            text = { Text(dist) },
                                            onClick = {
                                                selectedDistrict = dist
                                                distExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(
                                onClick = { distExpanded = !distExpanded },
                                modifier = Modifier.testTag("district_dropdown_trigger")
                            ) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select District")
                            }
                        }
                    }

                    Column {
                        Text(
                            "Available Technicians (${filteredTechnicians.size} nearby)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredTechnicians.forEach { tech ->
                                val isSelected = selectedTechnician?.id == tech.id
                                val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                                val bgColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                } else {
                                    if (isDark) Color(0xFF0A192F) else Color(0xFFF8FAFC)
                                }

                                Card(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .height(82.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                                        .clickable { selectedTechnician = tech }
                                        .testTag("tech_card_${tech.id}"),
                                    colors = CardDefaults.cardColors(containerColor = bgColor)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = tech.name,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = "${String.format(Locale.US, "%.1f", tech.rating)} • ${tech.experienceYears}y exp",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                                            )
                                        }
                                        Text(
                                            text = "ETA: 15-25 mins",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0D9488)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column {
                        Text(
                            "Select Service Type",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        var expanded by remember { mutableStateOf(false) }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                                .clickable { expanded = !expanded }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = serviceType,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    servicesList.forEach { s ->
                                        DropdownMenuItem(
                                            text = { Text(s) },
                                            onClick = {
                                                serviceType = s
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = { expanded = !expanded }) {
                                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select Service")
                            }
                        }

                        val selectedCatalogService = remember(serviceType, catalogServices) {
                            catalogServices.firstOrNull { it.title == serviceType }
                        }
                        if (selectedCatalogService != null) {
                            val suffix = if (selectedCatalogService.isYearly) " / Yr" else ""
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Live Rate Preview",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Std ${viewModel.formatPrice(selectedCatalogService.standardPrice)}$suffix • Inv+ ${viewModel.formatPrice(selectedCatalogService.inverterPrice)}$suffix",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Preferred Date",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                                    .clickable { showDatePicker = true }
                                    .padding(horizontal = 10.dp)
                                    .testTag("booking_date_picker_btn"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Choose Date",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = date,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1.3f)) {
                            Text(
                                "Time Slot",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            var slotExpanded by remember { mutableStateOf(false) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                                    .clickable { slotExpanded = !slotExpanded }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = timeSlot,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    DropdownMenu(
                                        expanded = slotExpanded,
                                        onDismissRequest = { slotExpanded = false }
                                    ) {
                                        timeSlots.forEach { slot ->
                                            DropdownMenuItem(
                                                text = { Text(slot, fontSize = 12.sp) },
                                                onClick = {
                                                    timeSlot = slot
                                                    slotExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { slotExpanded = !slotExpanded }) {
                                    Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Select Time Slot")
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Describe the issue (e.g. AC rattling, weak cooling)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    val matchedOffer = remember(promoCodeInput, activeOffers) {
                        val trimmed = promoCodeInput.trim()
                        if (trimmed.isEmpty()) null
                        else activeOffers.firstOrNull { it.promoCode.equals(trimmed, ignoreCase = true) }
                    }
                    Column {
                        OutlinedTextField(
                            value = promoCodeInput,
                            onValueChange = { promoCodeInput = it.uppercase(Locale.US) },
                            label = { Text("Promo Code (Optional)") },
                            leadingIcon = { Icon(Icons.Default.LocalOffer, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("booking_promo_input"),
                            singleLine = true
                        )
                        if (matchedOffer != null) {
                            Text(
                                text = "Applied: ${matchedOffer.title} (${matchedOffer.description})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0D9488),
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        } else if (promoCodeInput.isNotBlank()) {
                            Text(
                                text = "Promo code will be noted for technician verification.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                            .clickable {
                                if (selectedPhotoPath != null) {
                                    selectedPhotoPath = null
                                } else {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            }
                            .padding(12.dp)
                            .testTag("booking_photo_picker_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedPhotoPath != null) {
                            AsyncImage(
                                model = Uri.parse(selectedPhotoPath),
                                contentDescription = "Selected appliance photo",
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Attach Appliance Photo",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedPhotoPath != null) "Appliance Photo Attached" else "Attach Appliance Photo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedPhotoPath != null) "Tap to remove selected photo" else "Pick an image from your gallery (optional)",
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                            )
                        }
                        if (selectedPhotoPath != null) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove Photo",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDark) Color(0xFF1E293B) else Color(0xFFEFF6FF))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Voice Issue Dictation",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Dictate appliance symptoms using device speech recognition",
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                    )
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Describe the appliance issue")
                                }
                                try {
                                    speechRecognizerLauncher.launch(intent)
                                } catch (_: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Voice input is unavailable on this device. Please type your issue above.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("booking_voice_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Start Voice Dictation",
                                tint = Color.White
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (name.isBlank() || phone.isBlank() || address.isBlank()) {
                                viewModel.triggerNotification("Please fill in Name, Phone, and Address fields.")
                            } else {
                                val voiceNotes = if (voiceDictationUsed) "Voice Dictated" else null
                                val formattedAddress = if (address.contains(selectedDistrict, ignoreCase = true)) {
                                    address.trim()
                                } else {
                                    "${address.trim()}, $selectedDistrict"
                                }
                                val fullDescription = buildString {
                                    append("[District: $selectedDistrict Dispatch] ")
                                    selectedTechnician?.let { tech ->
                                        append("[Assigned Specialist: ${tech.name}] ")
                                    }
                                    if (promoCodeInput.isNotBlank()) {
                                        append("[Promo: ${promoCodeInput.trim()}] ")
                                    }
                                    if (description.isNotBlank()) {
                                        append("\n")
                                        append(description.trim())
                                    }
                                }
                                viewModel.createBooking(
                                    customerName = name,
                                    phone = phone,
                                    address = formattedAddress,
                                    serviceType = serviceType,
                                    date = date,
                                    time = timeSlot,
                                    description = fullDescription,
                                    photoUri = selectedPhotoPath,
                                    voiceText = voiceNotes
                                )
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .heightIn(min = 48.dp)
                            .testTag("submit_booking_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Confirm Booking")
                    }
                }
            }
        }
    }
}
