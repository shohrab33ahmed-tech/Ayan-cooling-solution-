package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.data.MarketplaceItem
import com.example.data.Technician
import com.example.ui.AyanViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.StarRatingBar
import com.example.util.CatalogImage
import com.example.util.openWhatsAppChat
import com.example.util.savePickedImageToInternalStorage

@Composable
fun MarketplaceSection(
    viewModel: AyanViewModel,
    isDark: Boolean,
    onEditClick: () -> Unit
) {
    val context = LocalContext.current
    val searchQuery by viewModel.marketplaceSearchQuery.collectAsState()
    val activeCategory by viewModel.marketplaceCategoryFilter.collectAsState()

    var showOnlyWishlist by remember { mutableStateOf(false) }
    var sellTitle by remember { mutableStateOf("") }
    var sellPrice by remember { mutableStateOf("") }
    var sellCategory by remember { mutableStateOf("AC") }
    var sellCondition by remember { mutableStateOf("Excellent") }
    var sellDesc by remember { mutableStateOf("") }
    var sellPhotoUri by remember { mutableStateOf<String?>(null) }
    var showSellDialog by remember { mutableStateOf(false) }
    var inspectingProduct by remember { mutableStateOf<MarketplaceItem?>(null) }
    val businessConfig by viewModel.businessConfig.collectAsState()

    val sellPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            sellPhotoUri = savePickedImageToInternalStorage(context, uri, "product")
        }
    }

    val itemsRaw by viewModel.filteredMarketplaceItems.collectAsState()

    val filteredItems = remember(itemsRaw, showOnlyWishlist) {
        itemsRaw.filter { item -> !showOnlyWishlist || item.isWishlisted }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Refurbished Appliances Marketplace",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Certified, cleaned, serviced, and backed by a 1-Year Local Warranty.",
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                )
            }
            if (viewModel.isAdminUnlocked) {
                TextButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("marketplace_search_bar"),
            placeholder = { Text("Search used ACs, refrigerators...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("All", "AC", "Refrigerator", "Water Dispenser").forEach { cat ->
                val active = activeCategory == cat
                Box(
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) MaterialTheme.colorScheme.primary else if (isDark) Color(0xFF112240) else Color(0xFFE2E8F0))
                        .clickable { viewModel.updateCategoryFilter(cat) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        cat,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            IconButton(
                onClick = { showOnlyWishlist = !showOnlyWishlist },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(if (showOnlyWishlist) Color(0xFFEF4444) else if (isDark) Color(0xFF112240) else Color(0xFFE2E8F0))
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Wishlist Filter",
                    tint = if (showOnlyWishlist) Color.White else Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { showSellDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("marketplace_list_appliance_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("List Your Used Appliance For Sale", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showSellDialog) {
            AlertDialog(
                onDismissRequest = { showSellDialog = false },
                title = { Text("List Appliance for Sale", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                                .clickable {
                                    sellPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                CatalogImage(
                                    photoUriOrKey = sellPhotoUri,
                                    fallbackIcon = Icons.Default.PhotoCamera,
                                    contentDescription = "Product Photo",
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (sellPhotoUri != null) "Photo Attached" else "Choose Product Photo",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    if (sellPhotoUri != null) "Tap to change photo" else "Optional gallery image",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        OutlinedTextField(
                            value = sellTitle,
                            onValueChange = { sellTitle = it },
                            label = { Text("Appliance Model Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = sellPrice,
                            onValueChange = { sellPrice = it },
                            label = { Text(if (viewModel.isUsd) "Asking Price (USD)" else "Asking Price (Rs.)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("AC", "Refrigerator", "Water Dispenser").forEach { item ->
                                val active = sellCategory == item
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { sellCategory = item }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        item,
                                        fontSize = 11.sp,
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Like New", "Excellent", "Good", "Refurbished").forEach { item ->
                                val active = sellCondition == item
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent)
                                        .clickable { sellCondition = item }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(item, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = sellDesc,
                            onValueChange = { sellDesc = it },
                            label = { Text("Condition, history, years used") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val priceVal = sellPrice.toDoubleOrNull()
                            if (sellTitle.isNotBlank() && priceVal != null && priceVal > 0.0) {
                                val basePkrPrice = if (viewModel.isUsd) priceVal * businessConfig.usdRate.coerceAtLeast(1.0) else priceVal
                                viewModel.addMarketplaceItem(
                                    title = sellTitle,
                                    price = basePkrPrice,
                                    category = sellCategory,
                                    condition = sellCondition,
                                    description = sellDesc,
                                    photoUri = sellPhotoUri
                                )
                                sellTitle = ""
                                sellPrice = ""
                                sellDesc = ""
                                sellPhotoUri = null
                                showSellDialog = false
                            } else {
                                Toast.makeText(context, "Please enter a valid model name and price", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Text("Publish Listing")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSellDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No appliances match your active filters or wishlist.",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                filteredItems.forEach { item ->
                    ProductRowCard(item, viewModel, isDark) {
                        inspectingProduct = item
                    }
                }
            }
        }

        inspectingProduct?.let { product ->
            ProductDetailDialog(
                item = product,
                supportPhone = businessConfig.supportPhone,
                viewModel = viewModel,
                onDismiss = { inspectingProduct = null }
            )
        }
    }
}

@Composable
fun ProductRowCard(
    item: MarketplaceItem,
    viewModel: AyanViewModel,
    isDark: Boolean,
    onCardClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        isDark = isDark,
        onClick = onCardClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                val categoryIcon = when (item.category) {
                    "AC" -> Icons.Default.AcUnit
                    "Refrigerator" -> Icons.Default.Kitchen
                    else -> Icons.Default.LocalDrink
                }
                val fallbackKey = when (item.category) {
                    "AC" -> "ac"
                    "Refrigerator" -> "fridge"
                    else -> "dispenser"
                }
                CatalogImage(
                    photoUriOrKey = item.imageUrl,
                    fallbackKey = fallbackKey,
                    fallbackIcon = categoryIcon,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0D9488).copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            item.condition.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0D9488)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        item.category,
                        fontSize = 10.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    item.description,
                    fontSize = 11.sp,
                    maxLines = 2,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = viewModel.formatPrice(item.price),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    StarRatingBar(rating = item.rating, starSize = 12.dp)
                }
            }

            IconButton(
                onClick = { viewModel.toggleWishlist(item.id, item.isWishlisted) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("wishlist_btn_${item.id}")
            ) {
                Icon(
                    imageVector = if (item.isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Toggle Wishlist",
                    tint = if (item.isWishlisted) Color.Red else Color.Gray
                )
            }
        }
    }
}

@Composable
fun ProductDetailDialog(
    item: MarketplaceItem,
    supportPhone: String,
    viewModel: AyanViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showReserveForm by remember { mutableStateOf(false) }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    var buyerNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.title, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    val categoryIcon = when (item.category) {
                        "AC" -> Icons.Default.AcUnit
                        "Refrigerator" -> Icons.Default.Kitchen
                        else -> Icons.Default.LocalDrink
                    }
                    val fallbackKey = when (item.category) {
                        "AC" -> "ac"
                        "Refrigerator" -> "fridge"
                        else -> "dispenser"
                    }
                    CatalogImage(
                        photoUriOrKey = item.imageUrl,
                        fallbackKey = fallbackKey,
                        fallbackIcon = categoryIcon,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = viewModel.formatPrice(item.price),
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    StarRatingBar(rating = item.rating, starSize = 14.dp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(onClick = {}, label = { Text(item.category, fontSize = 11.sp) })
                    AssistChip(onClick = {}, label = { Text(item.condition, fontSize = 11.sp) })
                    AssistChip(onClick = {}, label = { Text("1-Yr Warranty", fontSize = 11.sp) })
                }

                Text(item.description, fontSize = 13.sp, lineHeight = 18.sp)

                if (showReserveForm) {
                    HorizontalDivider()
                    Text("Reserve / Inquire About This Unit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    OutlinedTextField(
                        value = buyerName,
                        onValueChange = { buyerName = it },
                        label = { Text("Your Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = buyerPhone,
                        onValueChange = { buyerPhone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = buyerNote,
                        onValueChange = { buyerNote = it },
                        label = { Text("Delivery area or question (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (!showReserveForm) {
                Button(onClick = { showReserveForm = true }) {
                    Text("Reserve Unit")
                }
            } else {
                Button(
                    onClick = {
                        if (buyerName.isBlank() || buyerPhone.isBlank()) {
                            Toast.makeText(context, "Enter your name and phone number.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.submitContactMessage(
                                name = buyerName,
                                phone = buyerPhone,
                                email = "Marketplace Order",
                                text = "[Marketplace Request: ${item.title} (${viewModel.formatPrice(item.price)})] ${buyerNote.trim()}"
                            )
                            onDismiss()
                        }
                    }
                ) {
                    Text("Send Request")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        openWhatsAppChat(
                            context,
                            supportPhone,
                            "Hi, I'm interested in ${item.title} listed at ${viewModel.formatPrice(item.price)}."
                        )
                    }
                ) {
                    Text("WhatsApp", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:$supportPhone")
                        }
                        try {
                            context.startActivity(dialIntent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Call: $supportPhone", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Call")
                }
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
fun MeetOurTechnicians(
    viewModel: AyanViewModel,
    isDark: Boolean,
    onEditClick: () -> Unit
) {
    val techs by viewModel.technicians.collectAsState()
    var selectedTech by remember { mutableStateOf<Technician?>(null) }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Certified Core Engineers",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Experienced HVAC and home appliance specialists.",
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            if (viewModel.isAdminUnlocked) {
                TextButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(techs, key = { it.id }) { tech ->
                TechnicianCard(tech, isDark) {
                    selectedTech = tech
                }
            }
        }

        if (selectedTech != null) {
            val tech = selectedTech!!
            AlertDialog(
                onDismissRequest = { selectedTech = null },
                title = { Text(tech.name, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!tech.photoUri.isNullOrBlank()) {
                                CatalogImage(
                                    photoUriOrKey = tech.photoUri,
                                    contentDescription = tech.name,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(parseHexColor(tech.avatarColorHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Experience: ${tech.experienceYears} Years", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                StarRatingBar(rating = tech.rating, starSize = 14.dp)
                            }
                        }
                        HorizontalDivider()
                        Text("Certifications:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        tech.certifications.split(",").filter { it.isNotBlank() }.forEach { cert ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(cert.trim(), fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Status: ${tech.status}",
                            fontWeight = FontWeight.Bold,
                            color = if (tech.status == "Available") Color(0xFF0D9488) else Color(0xFFEF4444)
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { selectedTech = null }) {
                        Text("Done")
                    }
                }
            )
        }
    }
}

@Composable
fun TechnicianCard(tech: Technician, isDark: Boolean, onViewProfile: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .width(220.dp)
            .padding(vertical = 4.dp),
        isDark = isDark
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val color = remember(tech.avatarColorHex) {
                parseHexColor(tech.avatarColorHex)
            }
            if (!tech.photoUri.isNullOrBlank()) {
                CatalogImage(
                    photoUriOrKey = tech.photoUri,
                    contentDescription = tech.name,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(color),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = tech.name
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                tech.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                "${tech.experienceYears} Years Exp",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(4.dp))

            StarRatingBar(rating = tech.rating, starSize = 13.dp)

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (tech.status == "Available") Color(0xFF0D9488).copy(alpha = 0.15f)
                        else Color(0xFFEF4444).copy(alpha = 0.15f)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    tech.status.uppercase(),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (tech.status == "Available") Color(0xFF0D9488) else Color(0xFFEF4444)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onViewProfile,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("tech_profile_${tech.id}"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                elevation = null,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("View Profile", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
