package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ServiceCatalogItem
import com.example.ui.AyanViewModel
import com.example.ui.components.GlassCard
import com.example.util.CatalogImage
import com.example.util.savePickedImageToInternalStorage

@Composable
fun BrandAndHomeEditorView(viewModel: AyanViewModel, isDark: Boolean) {
    val context = LocalContext.current
    val config by viewModel.businessConfig.collectAsState()

    var businessName by remember(config) { mutableStateOf(config.businessName) }
    var fullCompanyName by remember(config) { mutableStateOf(config.fullCompanyName) }
    var heroBadgeText by remember(config) { mutableStateOf(config.heroBadgeText) }
    var heroTitle by remember(config) { mutableStateOf(config.heroTitle) }
    var heroSubtitle by remember(config) { mutableStateOf(config.heroSubtitle) }
    var heroBannerUri by remember(config) { mutableStateOf(config.heroBannerUri) }
    var supportPhone by remember(config) { mutableStateOf(config.supportPhone) }
    var stat1Value by remember(config) { mutableStateOf(config.stat1Value) }
    var stat1Label by remember(config) { mutableStateOf(config.stat1Label) }
    var stat2Value by remember(config) { mutableStateOf(config.stat2Value) }
    var stat2Label by remember(config) { mutableStateOf(config.stat2Label) }
    var stat3Value by remember(config) { mutableStateOf(config.stat3Value) }
    var stat3Label by remember(config) { mutableStateOf(config.stat3Label) }
    var coverageHeadline by remember(config) { mutableStateOf(config.coverageHeadline) }
    var coverageSubtitle by remember(config) { mutableStateOf(config.coverageSubtitle) }
    var coverageZones by remember(config) { mutableStateOf(config.coverageZones) }
    var adminPasscode by remember(config) { mutableStateOf(config.adminPasscode) }
    var primaryColorHex by remember(config) { mutableStateOf(config.primaryColorHex) }
    var usdRateText by remember(config) { mutableStateOf(config.usdRate.toInt().toString()) }
    var beforeAfterTitle by remember(config) { mutableStateOf(config.beforeAfterTitle) }
    var beforeAfterSubtitle by remember(config) { mutableStateOf(config.beforeAfterSubtitle) }
    var beforePhotoUri by remember(config) { mutableStateOf(config.beforePhotoUri) }
    var afterPhotoUri by remember(config) { mutableStateOf(config.afterPhotoUri) }
    var websiteUrl by remember(config) { mutableStateOf(config.websiteUrl) }

    val heroPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            heroBannerUri = savePickedImageToInternalStorage(context, uri, "hero_banner")
        }
    }

    val beforePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            beforePhotoUri = savePickedImageToInternalStorage(context, uri, "before_photo")
        }
    }

    val afterPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            afterPhotoUri = savePickedImageToInternalStorage(context, uri, "after_photo")
        }
    }

    val accentSwatches = remember {
        listOf(
            "#0F52BA" to "Sapphire",
            "#0D9488" to "Teal",
            "#4338CA" to "Indigo",
            "#1E293B" to "Slate",
            "#E11D48" to "Crimson"
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Business Name, Branding & Home", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Brand Identity & Contact", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Header / Short Brand Name") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_business_name"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fullCompanyName,
                    onValueChange = { fullCompanyName = it },
                    label = { Text("Full Company Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = supportPhone,
                    onValueChange = { supportPhone = it },
                    label = { Text("Support / Dispatch Phone") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = websiteUrl,
                    onValueChange = { websiteUrl = it },
                    label = { Text("Official Website URL (optional)") },
                    placeholder = { Text("https://ayancooling.com") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_website_url"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = adminPasscode,
                    onValueChange = { adminPasscode = it },
                    label = { Text("Admin Passcode") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Hero Banner Photo & Text", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    CatalogImage(
                        photoUriOrKey = heroBannerUri,
                        fallbackKey = "hero",
                        fallbackIcon = Icons.Default.Image,
                        contentDescription = "Hero Banner Preview",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            heroPhotoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                    ) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo", fontSize = 12.sp)
                    }
                    if (heroBannerUri != null) {
                        OutlinedButton(
                            onClick = { heroBannerUri = null },
                            modifier = Modifier.heightIn(min = 44.dp)
                        ) {
                            Text("Reset", fontSize = 12.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = heroBadgeText,
                    onValueChange = { heroBadgeText = it },
                    label = { Text("Top Badge Text") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = heroTitle,
                    onValueChange = { heroTitle = it },
                    label = { Text("Hero Headline") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                OutlinedTextField(
                    value = heroSubtitle,
                    onValueChange = { heroSubtitle = it },
                    label = { Text("Hero Subtitle") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        }

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Stats Banner & Coverage Zones", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stat1Value, onValueChange = { stat1Value = it }, label = { Text("Stat 1 Val") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = stat1Label, onValueChange = { stat1Label = it }, label = { Text("Stat 1 Label") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stat2Value, onValueChange = { stat2Value = it }, label = { Text("Stat 2 Val") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = stat2Label, onValueChange = { stat2Label = it }, label = { Text("Stat 2 Label") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = stat3Value, onValueChange = { stat3Value = it }, label = { Text("Stat 3 Val") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = stat3Label, onValueChange = { stat3Label = it }, label = { Text("Stat 3 Label") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(
                    value = coverageHeadline,
                    onValueChange = { coverageHeadline = it },
                    label = { Text("Coverage Section Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = coverageSubtitle,
                    onValueChange = { coverageSubtitle = it },
                    label = { Text("Coverage Subtitle") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = coverageZones,
                    onValueChange = { coverageZones = it },
                    label = { Text("Service Zones (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Theme Accent & Currency Rate", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Text("Brand Accent Color", fontSize = 11.sp, color = Color.Gray)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    accentSwatches.forEach { (hex, label) ->
                        val selected = primaryColorHex.equals(hex, ignoreCase = true)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { primaryColorHex = hex }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(hex))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Default.Check, contentDescription = label, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                OutlinedTextField(
                    value = usdRateText,
                    onValueChange = { usdRateText = it },
                    label = { Text("USD Conversion Rate (Rs. per $1)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_usd_rate"),
                    singleLine = true
                )
            }
        }

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Before & After Showcase", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = beforeAfterTitle,
                    onValueChange = { beforeAfterTitle = it },
                    label = { Text("Showcase Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = beforeAfterSubtitle,
                    onValueChange = { beforeAfterSubtitle = it },
                    label = { Text("Showcase Subtitle") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Before Photo", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            CatalogImage(
                                photoUriOrKey = beforePhotoUri,
                                fallbackIcon = Icons.Default.PhotoCamera,
                                contentDescription = "Before Photo Preview",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = {
                                    beforePhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text("Pick", fontSize = 11.sp)
                            }
                            if (beforePhotoUri != null) {
                                OutlinedButton(
                                    onClick = { beforePhotoUri = null },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("Reset", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("After Photo", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            CatalogImage(
                                photoUriOrKey = afterPhotoUri,
                                fallbackIcon = Icons.Default.PhotoCamera,
                                contentDescription = "After Photo Preview",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(
                                onClick = {
                                    afterPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text("Pick", fontSize = 11.sp)
                            }
                            if (afterPhotoUri != null) {
                                OutlinedButton(
                                    onClick = { afterPhotoUri = null },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("Reset", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = {
                if (businessName.isBlank() || fullCompanyName.isBlank() || heroTitle.isBlank()) {
                    viewModel.triggerNotification("Brand name and headline cannot be empty.")
                } else {
                    val parsedUsdRate = (usdRateText.toDoubleOrNull() ?: config.usdRate).coerceAtLeast(1.0)
                    viewModel.saveBusinessConfig(
                        config.copy(
                            businessName = businessName.trim(),
                            fullCompanyName = fullCompanyName.trim(),
                            heroBadgeText = heroBadgeText.trim(),
                            heroTitle = heroTitle.trim(),
                            heroSubtitle = heroSubtitle.trim(),
                            heroBannerUri = heroBannerUri,
                            supportPhone = supportPhone.trim(),
                            stat1Value = stat1Value.trim(),
                            stat1Label = stat1Label.trim(),
                            stat2Value = stat2Value.trim(),
                            stat2Label = stat2Label.trim(),
                            stat3Value = stat3Value.trim(),
                            stat3Label = stat3Label.trim(),
                            coverageHeadline = coverageHeadline.trim(),
                            coverageSubtitle = coverageSubtitle.trim(),
                            coverageZones = coverageZones.trim(),
                            adminPasscode = adminPasscode.ifBlank { "admin" }.trim(),
                            primaryColorHex = primaryColorHex,
                            usdRate = parsedUsdRate,
                            beforeAfterTitle = beforeAfterTitle.ifBlank { config.beforeAfterTitle }.trim(),
                            beforeAfterSubtitle = beforeAfterSubtitle.ifBlank { config.beforeAfterSubtitle }.trim(),
                            beforePhotoUri = beforePhotoUri,
                            afterPhotoUri = afterPhotoUri,
                            websiteUrl = websiteUrl.trim()
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("save_brand_config_btn")
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Brand & Home Changes", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ServicesManagementView(viewModel: AyanViewModel, isDark: Boolean) {
    val servicesList by viewModel.services.collectAsState()
    var editingService by remember { mutableStateOf<ServiceCatalogItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Services & Rate Card Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.heightIn(min = 42.dp).testTag("admin_add_service_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Service", fontSize = 12.sp)
            }
        }

        servicesList.forEach { service ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDark) Color(0xFF112240) else Color.White
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        CatalogImage(
                            photoUriOrKey = service.customPhotoUri,
                            fallbackKey = service.defaultImageKey,
                            fallbackIcon = serviceIconForKey(service.iconKey),
                            contentDescription = service.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(service.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "Range: ${viewModel.formatPrice(service.minPrice)} - ${viewModel.formatPrice(service.maxPrice)}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Rate Card: Std ${viewModel.formatPrice(service.standardPrice)} • Inv ${viewModel.formatPrice(service.inverterPrice)}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = { editingService = service }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Service", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.deleteService(service) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Service", tint = Color.Red)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ServiceEditorDialog(
            initial = ServiceCatalogItem(
                title = "",
                description = "",
                minPrice = 2000.0,
                maxPrice = 8000.0,
                standardPrice = 2500.0,
                inverterPrice = 4500.0,
                keyFeatures = "Full Inspection, Genuine Parts, Warranty"
            ),
            isNew = true,
            onDismiss = { showAddDialog = false },
            onSave = {
                viewModel.saveService(it)
                showAddDialog = false
            }
        )
    }

    editingService?.let { current ->
        ServiceEditorDialog(
            initial = current,
            isNew = false,
            onDismiss = { editingService = null },
            onSave = {
                viewModel.saveService(it)
                editingService = null
            }
        )
    }
}

@Composable
fun ServiceEditorDialog(
    initial: ServiceCatalogItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (ServiceCatalogItem) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var minPrice by remember { mutableStateOf(initial.minPrice.toInt().toString()) }
    var maxPrice by remember { mutableStateOf(initial.maxPrice.toInt().toString()) }
    var standardPrice by remember { mutableStateOf(initial.standardPrice.toInt().toString()) }
    var inverterPrice by remember { mutableStateOf(initial.inverterPrice.toInt().toString()) }
    var isYearly by remember { mutableStateOf(initial.isYearly) }
    var showInRateCard by remember { mutableStateOf(initial.showInRateCard) }
    var keyFeatures by remember { mutableStateOf(initial.keyFeatures) }
    var localTip by remember { mutableStateOf(initial.localTip) }
    var iconKey by remember { mutableStateOf(initial.iconKey) }
    var customPhotoUri by remember { mutableStateOf(initial.customPhotoUri) }
    var defaultImageKey by remember { mutableStateOf(initial.defaultImageKey) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            customPhotoUri = savePickedImageToInternalStorage(context, uri, "service")
        }
    }

    val iconOptions = listOf("ac", "build", "settings", "shipping", "kitchen", "dispenser", "wash", "bolt", "assignment")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Service" else "Edit Service & Prices", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    CatalogImage(
                        photoUriOrKey = customPhotoUri,
                        fallbackKey = defaultImageKey,
                        fallbackIcon = serviceIconForKey(iconKey),
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Pick Photo", fontSize = 11.sp)
                    }
                    if (customPhotoUri != null || defaultImageKey != null) {
                        OutlinedButton(
                            onClick = {
                                customPhotoUri = null
                                defaultImageKey = null
                            }
                        ) {
                            Text("Use Icon", fontSize = 11.sp)
                        }
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Service Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = minPrice, onValueChange = { minPrice = it }, label = { Text("Min Price (Rs)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = maxPrice, onValueChange = { maxPrice = it }, label = { Text("Max Price (Rs)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = standardPrice, onValueChange = { standardPrice = it }, label = { Text("Standard Rate") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = inverterPrice, onValueChange = { inverterPrice = it }, label = { Text("Inverter+ Rate") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Yearly Contract (/ Yr)", fontSize = 12.sp)
                    Switch(checked = isYearly, onCheckedChange = { isYearly = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Show in Rate Card Table", fontSize = 12.sp)
                    Switch(checked = showInRateCard, onCheckedChange = { showInRateCard = it })
                }
                Text("Icon:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    iconOptions.forEach { key ->
                        val selected = iconKey == key
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.5.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { iconKey = key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(serviceIconForKey(key), contentDescription = key, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                OutlinedTextField(value = keyFeatures, onValueChange = { keyFeatures = it }, label = { Text("Features (comma separated)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = localTip, onValueChange = { localTip = it }, label = { Text("Rate Card Insight / Tip") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val minVal = minPrice.toDoubleOrNull() ?: 0.0
                    val maxVal = maxPrice.toDoubleOrNull() ?: minVal
                    val stdVal = standardPrice.toDoubleOrNull() ?: minVal
                    val invVal = inverterPrice.toDoubleOrNull() ?: maxVal
                    if (title.isNotBlank()) {
                        onSave(
                            initial.copy(
                                title = title.trim(),
                                description = description.trim(),
                                minPrice = minVal,
                                maxPrice = maxVal,
                                standardPrice = stdVal,
                                inverterPrice = invVal,
                                isYearly = isYearly,
                                showInRateCard = showInRateCard,
                                keyFeatures = keyFeatures.trim(),
                                localTip = localTip.trim(),
                                iconKey = iconKey,
                                customPhotoUri = customPhotoUri,
                                defaultImageKey = defaultImageKey
                            )
                        )
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
