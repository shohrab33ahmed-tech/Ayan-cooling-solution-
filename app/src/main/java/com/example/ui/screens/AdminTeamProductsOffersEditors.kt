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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MarketplaceItem
import com.example.data.SeasonalOfferEntity
import com.example.data.Technician
import com.example.ui.AyanViewModel
import com.example.util.CatalogImage
import com.example.util.savePickedImageToInternalStorage
import kotlin.random.Random

@Composable
fun MarketplaceManagementView(viewModel: AyanViewModel, isDark: Boolean) {
    val itemsList by viewModel.marketplaceItems.collectAsState()
    var editingItem by remember { mutableStateOf<MarketplaceItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Products & Prices Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Button(onClick = { showAddDialog = true }, modifier = Modifier.heightIn(min = 42.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Product", fontSize = 12.sp)
            }
        }

        if (itemsList.isEmpty()) {
            Text("No products currently listed.", fontSize = 12.sp, color = Color.Gray)
        } else {
            itemsList.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color(0xFF112240) else Color.White, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        val fallbackKey = when (item.category) {
                            "AC" -> "ac"
                            "Refrigerator" -> "fridge"
                            else -> "dispenser"
                        }
                        CatalogImage(
                            photoUriOrKey = item.imageUrl,
                            fallbackKey = fallbackKey,
                            fallbackIcon = Icons.Default.AcUnit,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.title, fontWeight = FontWeight.Bold)
                        Text("${item.category} • ${viewModel.formatPrice(item.price)} • ${item.condition}", fontSize = 11.sp, color = Color.Gray)
                    }
                    IconButton(onClick = { editingItem = item }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Product", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { viewModel.deleteMarketplaceItem(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Product", tint = Color.Red)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ProductEditorDialog(
            initial = MarketplaceItem(
                id = 100 + Random.nextInt(900),
                title = "",
                price = 50000.0,
                category = "AC",
                imageUrl = "ac",
                condition = "Excellent",
                description = ""
            ),
            isNew = true,
            onDismiss = { showAddDialog = false },
            onSave = {
                viewModel.updateMarketplaceItem(it)
                showAddDialog = false
            }
        )
    }

    editingItem?.let { current ->
        ProductEditorDialog(
            initial = current,
            isNew = false,
            onDismiss = { editingItem = null },
            onSave = {
                viewModel.updateMarketplaceItem(it)
                editingItem = null
            }
        )
    }
}

@Composable
fun ProductEditorDialog(
    initial: MarketplaceItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (MarketplaceItem) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial.title) }
    var price by remember { mutableStateOf(initial.price.toInt().toString()) }
    var category by remember { mutableStateOf(initial.category) }
    var condition by remember { mutableStateOf(initial.condition) }
    var description by remember { mutableStateOf(initial.description) }
    var imageUrl by remember { mutableStateOf(initial.imageUrl) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            savePickedImageToInternalStorage(context, uri, "product")?.let { imageUrl = it }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Product" else "Edit Product & Photo", fontWeight = FontWeight.Bold) },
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
                    val fallbackKey = when (category) {
                        "AC" -> "ac"
                        "Refrigerator" -> "fridge"
                        else -> "dispenser"
                    }
                    CatalogImage(
                        photoUriOrKey = imageUrl,
                        fallbackKey = fallbackKey,
                        fallbackIcon = Icons.Default.PhotoCamera,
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
                        Text("Pick Product Photo", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            imageUrl = when (category) {
                                "AC" -> "ac"
                                "Refrigerator" -> "fridge"
                                else -> "dispenser"
                            }
                        }
                    ) {
                        Text("Default", fontSize = 11.sp)
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Product Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (Rs.)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("AC", "Refrigerator", "Water Dispenser").forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 11.sp) })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Like New", "Excellent", "Good", "Refurbished").forEach { cond ->
                        FilterChip(selected = condition == cond, onClick = { condition = cond }, label = { Text(cond, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceVal = price.toDoubleOrNull()
                    if (title.isNotBlank() && priceVal != null && priceVal > 0.0) {
                        onSave(
                            initial.copy(
                                title = title.trim(),
                                price = priceVal,
                                category = category,
                                condition = condition,
                                description = description.trim(),
                                imageUrl = imageUrl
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

@Composable
fun TechniciansManagementView(viewModel: AyanViewModel, isDark: Boolean) {
    val techsList by viewModel.technicians.collectAsState()
    var editingTech by remember { mutableStateOf<Technician?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Team & Staff Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Button(onClick = { showAddDialog = true }, modifier = Modifier.heightIn(min = 42.dp)) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Tech", fontSize = 12.sp)
            }
        }

        techsList.forEach { tech ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0xFF112240) else Color.White, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!tech.photoUri.isNullOrBlank()) {
                    CatalogImage(
                        photoUriOrKey = tech.photoUri,
                        contentDescription = tech.name,
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(tech.avatarColorHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tech.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(tech.name, fontWeight = FontWeight.Bold)
                    Text("${tech.experienceYears} Yrs • ${tech.status}", fontSize = 11.sp, color = Color.Gray)
                }
                IconButton(onClick = { editingTech = tech }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Technician", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { viewModel.deleteTechnician(tech) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Technician", tint = Color.Red)
                }
            }
        }
    }

    if (showAddDialog) {
        TechnicianEditorDialog(
            initial = Technician(
                id = 10 + Random.nextInt(90),
                name = "",
                experienceYears = 5,
                rating = 4.9f,
                certifications = "Certified HVAC Technician",
                status = "Available",
                avatarColorHex = "0xFF0F52BA"
            ),
            isNew = true,
            onDismiss = { showAddDialog = false },
            onSave = {
                viewModel.updateTechnician(it)
                showAddDialog = false
            }
        )
    }

    editingTech?.let { current ->
        TechnicianEditorDialog(
            initial = current,
            isNew = false,
            onDismiss = { editingTech = null },
            onSave = {
                viewModel.updateTechnician(it)
                editingTech = null
            }
        )
    }
}

@Composable
fun TechnicianEditorDialog(
    initial: Technician,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (Technician) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial.name) }
    var experience by remember { mutableStateOf(initial.experienceYears.toString()) }
    var certs by remember { mutableStateOf(initial.certifications) }
    var status by remember { mutableStateOf(initial.status) }
    var photoUri by remember { mutableStateOf(initial.photoUri) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = savePickedImageToInternalStorage(context, uri, "tech")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Technician" else "Edit Technician", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!photoUri.isNullOrBlank()) {
                        CatalogImage(
                            photoUriOrKey = photoUri,
                            contentDescription = name,
                            modifier = Modifier.size(56.dp).clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier.size(56.dp).clip(CircleShape).background(parseHexColor(initial.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Text("Pick Profile Photo", fontSize = 11.sp)
                        }
                        if (photoUri != null) {
                            TextButton(onClick = { photoUri = null }) { Text("Remove Photo", fontSize = 11.sp) }
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Years Experience") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = certs, onValueChange = { certs = it }, label = { Text("Certifications (comma separated)") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Available", "On Service Call", "Offline").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st, fontSize = 11.sp) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val expInt = experience.toIntOrNull() ?: 1
                if (name.isNotBlank()) {
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            experienceYears = expInt,
                            certifications = certs.trim(),
                            status = status,
                            photoUri = photoUri
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun OffersManagementView(viewModel: AyanViewModel, isDark: Boolean) {
    val offers by viewModel.seasonalOffers.collectAsState()
    var editingOffer by remember { mutableStateOf<SeasonalOfferEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Seasonal Offers Editor", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Button(onClick = { showAddDialog = true }, modifier = Modifier.heightIn(min = 42.dp)) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Offer", fontSize = 12.sp)
            }
        }

        offers.forEach { offer ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0xFF112240) else Color.White, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(offer.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("${offer.description} • Code: ${offer.promoCode}", fontSize = 11.sp, color = Color.Gray)
                }
                IconButton(onClick = { editingOffer = offer }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Offer", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { viewModel.deleteSeasonalOffer(offer) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Offer", tint = Color.Red)
                }
            }
        }
    }

    if (showAddDialog) {
        OfferEditorDialog(
            initial = SeasonalOfferEntity(title = "", description = "", promoCode = "SAVE20"),
            isNew = true,
            onDismiss = { showAddDialog = false },
            onSave = {
                viewModel.saveSeasonalOffer(it)
                showAddDialog = false
            }
        )
    }

    editingOffer?.let { current ->
        OfferEditorDialog(
            initial = current,
            isNew = false,
            onDismiss = { editingOffer = null },
            onSave = {
                viewModel.saveSeasonalOffer(it)
                editingOffer = null
            }
        )
    }
}

@Composable
fun OfferEditorDialog(
    initial: SeasonalOfferEntity,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (SeasonalOfferEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var description by remember { mutableStateOf(initial.description) }
    var promoCode by remember { mutableStateOf(initial.promoCode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isNew) "Add Seasonal Offer" else "Edit Seasonal Offer", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Offer Headline") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Offer Details & Price") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = promoCode, onValueChange = { promoCode = it }, label = { Text("Promo Code") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() && description.isNotBlank()) {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            description = description.trim(),
                            promoCode = promoCode.trim()
                        )
                    )
                }
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
