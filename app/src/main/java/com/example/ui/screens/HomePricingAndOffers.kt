package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AyanViewModel
import com.example.ui.components.GlassCard

@Composable
fun ServiceCostEstimator(viewModel: AyanViewModel, isDark: Boolean, onBookClick: (String?) -> Unit) {
    val config by viewModel.businessConfig.collectAsState()
    val servicesList by viewModel.services.collectAsState()

    val areas = remember(config.coverageZones) {
        val parsed = config.coverageZones.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (parsed.isNotEmpty()) parsed else listOf("DHA / Clifton", "Gulshan-e-Iqbal", "PECHS", "North Nazimabad")
    }

    var selectedAppliance by remember { mutableStateOf("AC") }
    var selectedProblem by remember { mutableStateOf("Not Cooling") }
    var selectedArea by remember(areas) { mutableStateOf(areas.first()) }

    val appliances = listOf("AC", "Refrigerator", "Water Dispenser")
    val problems = listOf("Not Cooling", "Water Leaking", "Loud Noises", "Dead (No Power)", "Relocation / Dismount", "Chemical Jet Wash")

    val mappedServiceType = remember(selectedAppliance, selectedProblem, servicesList) {
        val desired = when {
            selectedAppliance == "Refrigerator" -> "Refrigerator Repair"
            selectedAppliance == "Water Dispenser" -> "Water Dispenser Repair"
            selectedProblem == "Relocation / Dismount" -> "AC Relocation"
            selectedProblem == "Chemical Jet Wash" -> "Jet Chemical Overhaul Wash"
            selectedProblem == "Not Cooling" -> "Gas Charging"
            else -> "AC Repair"
        }
        servicesList.firstOrNull { it.title.equals(desired, ignoreCase = true) }?.title
            ?: servicesList.firstOrNull()?.title
            ?: desired
    }

    val estimateCost = remember(selectedAppliance, selectedProblem, selectedArea, servicesList) {
        val matchedService = servicesList.firstOrNull { it.title.equals(mappedServiceType, ignoreCase = true) }
        val base = matchedService?.standardPrice ?: when (selectedAppliance) {
            "AC" -> 3000.0
            "Refrigerator" -> 2000.0
            else -> 1500.0
        }
        val faultAdder = when (selectedProblem) {
            "Not Cooling" -> 1500.0
            "Water Leaking" -> 500.0
            "Loud Noises" -> 800.0
            "Dead (No Power)" -> 2500.0
            "Relocation / Dismount" -> 1000.0
            else -> 500.0
        }
        val areaIndex = areas.indexOf(selectedArea).coerceAtLeast(0)
        val dispatchAdder = 500.0 + (areaIndex % 3) * 200.0
        base + faultAdder + dispatchAdder
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Interactive Service Cost Estimator",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Select your appliance, issue, and zone for an instant estimate based on live rates.",
            fontSize = 12.sp,
            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("1. Choose Appliance Type", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    appliances.forEach { app ->
                        val selected = selectedAppliance == app
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) MaterialTheme.colorScheme.primary else if (isDark) Color(0xFF0A192F) else Color(0xFFE2E8F0))
                                .clickable { selectedAppliance = app }
                                .padding(horizontal = 6.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                app,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Text("2. Select Cooling Fault Symptoms", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                ) {
                    var expanded by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { expanded = !expanded }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedProblem, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Symptom")
                    }

                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        problems.forEach { prob ->
                            DropdownMenuItem(
                                text = { Text(prob) },
                                onClick = {
                                    selectedProblem = prob
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Text("3. Confirm Service Area Location", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9))
                ) {
                    var areaExpanded by remember { mutableStateOf(false) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { areaExpanded = !areaExpanded }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedArea, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Area")
                    }

                    DropdownMenu(expanded = areaExpanded, onDismissRequest = { areaExpanded = false }) {
                        areas.forEach { area ->
                            DropdownMenuItem(
                                text = { Text(area) },
                                onClick = {
                                    selectedArea = area
                                    areaExpanded = false
                                }
                            )
                        }
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ESTIMATED QUOTATION", fontSize = 10.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Text("Incl. $mappedServiceType + Dispatch", fontSize = 11.sp, color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = viewModel.formatPrice(estimateCost),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Button(
                        onClick = { onBookClick(mappedServiceType) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("estimator_book_now_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Book Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun KarachiPremiumPricingCard(
    viewModel: AyanViewModel,
    isDark: Boolean,
    onBookClick: (String?) -> Unit,
    onEditClick: () -> Unit
) {
    var expandedRow by remember { mutableStateOf<Int?>(null) }
    val allServices by viewModel.services.collectAsState()
    val rateRows = remember(allServices) {
        allServices.filter { it.showInRateCard }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp, 24.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Service Rate Card",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )
                Text(
                    text = "Transparent pricing with coastal safeguards.",
                    fontSize = 11.sp,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                    lineHeight = 15.sp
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

        Spacer(modifier = Modifier.height(14.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            isDark = isDark
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "Verified Shield",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(16.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Coastal Rust Guard: Services include anti-corrosive copper protection against humid coastal air.",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark) Color(0xFF8892B0) else Color(0xFF1E3F66),
                            lineHeight = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SERVICE DESCRIPTION",
                        modifier = Modifier.weight(1.5f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.3.sp
                    )
                    Text(
                        text = "STANDARD",
                        modifier = Modifier.weight(0.9f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        letterSpacing = 0.3.sp
                    )
                    Text(
                        text = "INVERTER+",
                        modifier = Modifier.weight(0.9f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        letterSpacing = 0.3.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                if (rateRows.isEmpty()) {
                    Text(
                        "No rate card items selected. Enable 'Show in Rate Card' in Admin -> Services & Prices.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    rateRows.forEachIndexed { index, row ->
                        val isExpanded = expandedRow == row.id
                        val rowBg = if (index % 2 == 1) {
                            if (isDark) Color(0x06FFFFFF) else Color(0x03000000)
                        } else {
                            Color.Transparent
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(rowBg)
                                .clickable { expandedRow = if (isExpanded) null else row.id }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1.5f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = serviceIconForKey(row.iconKey),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = row.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 14.sp
                                    )
                                }
                                Text(
                                    text = viewModel.formatPrice(row.standardPrice),
                                    modifier = Modifier.weight(0.9f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End
                                )
                                Text(
                                    text = viewModel.formatPrice(row.inverterPrice),
                                    modifier = Modifier.weight(0.9f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.End
                                )
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(top = 8.dp)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.04f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "Service Insight:",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = row.localTip.ifBlank { row.description },
                                        fontSize = 10.5.sp,
                                        color = if (isDark) Color(0xFF8892B0) else Color(0xFF4A5568),
                                        lineHeight = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        OutlinedButton(
                                            onClick = { onBookClick(row.title) },
                                            modifier = Modifier
                                                .heightIn(min = 40.dp)
                                                .testTag("table_book_btn_${row.id}"),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text("Book Service", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (index < rateRows.size - 1) {
                            HorizontalDivider(
                                color = if (isDark) Color(0x12FFFFFF) else Color(0x0A000000),
                                thickness = 0.5.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonalOffers(
    viewModel: AyanViewModel,
    isDark: Boolean,
    onOfferClick: (String) -> Unit,
    onEditClick: () -> Unit
) {
    val offers by viewModel.seasonalOffers.collectAsState()

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Seasonal Offers",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap any offer card below to auto-apply its promo code to your booking.",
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

        if (offers.isEmpty()) {
            Text("No seasonal offers currently active.", fontSize = 12.sp, color = Color.Gray)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(offers, key = { it.id }) { offer ->
                    Box(
                        modifier = Modifier
                            .width(300.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF0F52BA), Color(0xFF00A4E4))
                                )
                            )
                            .clickable { onOfferClick(offer.promoCode) }
                            .padding(20.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    offer.title,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White.copy(alpha = 0.22f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        offer.promoCode,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                offer.description,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Tap to apply & book →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFCCFBF1)
                            )
                        }
                    }
                }
            }
        }
    }
}
