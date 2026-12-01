package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessConfig
import com.example.data.ServiceCatalogItem
import com.example.ui.AyanViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.PremiumGradientButton
import com.example.util.CatalogImage
import kotlinx.coroutines.delay

@Composable
fun HeroSection(
    config: BusinessConfig,
    isDark: Boolean,
    isAdminUnlocked: Boolean,
    onBookClick: (String?) -> Unit,
    onViewServicesClick: () -> Unit,
    onEditClick: () -> Unit
) {
    var showBadge by remember { mutableStateOf(false) }
    var showHeadline by remember { mutableStateOf(false) }
    var showSubtitle by remember { mutableStateOf(false) }
    var showButtons by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showBadge = true
        delay(100)
        showHeadline = true
        delay(100)
        showSubtitle = true
        delay(100)
        showButtons = true
    }

    val badgeAlpha by animateFloatAsState(
        targetValue = if (showBadge) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "badgeAlpha"
    )
    val headlineAlpha by animateFloatAsState(
        targetValue = if (showHeadline) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "headlineAlpha"
    )
    val subtitleAlpha by animateFloatAsState(
        targetValue = if (showSubtitle) 1f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "subtitleAlpha"
    )
    val buttonsAlpha by animateFloatAsState(
        targetValue = if (showButtons) 1f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "buttonsAlpha"
    )
    val buttonsScale by animateFloatAsState(
        targetValue = if (showButtons) 1f else 0.9f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "buttonsScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 410.dp)
            .background(
                Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF0F52BA).copy(alpha = 0.35f), Color(0xFF0A192F))
                    } else {
                        listOf(Color(0xFFE6F0FA), Color(0xFFF4F7FC))
                    }
                )
            )
            .padding(24.dp)
            .padding(top = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { alpha = badgeAlpha }
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = config.heroBadgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (isAdminUnlocked) {
                    Spacer(modifier = Modifier.width(8.dp))
                    AssistChip(
                        onClick = onEditClick,
                        label = { Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .graphicsLayer {
                        alpha = headlineAlpha
                        scaleX = buttonsScale
                        scaleY = buttonsScale
                    }
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                CatalogImage(
                    photoUriOrKey = config.heroBannerUri,
                    fallbackKey = "hero",
                    fallbackIcon = Icons.Default.AcUnit,
                    contentDescription = config.heroTitle,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = config.heroTitle,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .graphicsLayer { alpha = headlineAlpha }
                    .padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = config.heroSubtitle,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .graphicsLayer { alpha = subtitleAlpha }
                    .padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = buttonsAlpha
                        scaleX = buttonsScale
                        scaleY = buttonsScale
                    },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PremiumGradientButton(
                    text = "Book A Service",
                    onClick = { onBookClick(null) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                        .testTag("hero_book_service_btn"),
                    icon = { Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                )

                OutlinedButton(
                    onClick = onViewServicesClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .padding(start = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Text("View Services", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun StatsBanner(config: BusinessConfig, isDark: Boolean) {
    val cardBg = if (isDark) Color(0xFF112240) else Color.White

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .offset(y = (-16).dp)
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .background(cardBg, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StatNode(config.stat1Value, config.stat1Label, isDark)
        Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.LightGray.copy(alpha = 0.5f)))
        StatNode(config.stat2Value, config.stat2Label, isDark)
        Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.LightGray.copy(alpha = 0.5f)))
        StatNode(config.stat3Value, config.stat3Label, isDark)
    }
}

@Composable
fun StatNode(value: String, label: String, isDark: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
        )
    }
}

fun serviceIconForKey(iconKey: String): ImageVector {
    return when (iconKey) {
        "build" -> Icons.Default.Build
        "ac" -> Icons.Default.AcUnit
        "settings" -> Icons.Default.Settings
        "shipping" -> Icons.Default.LocalShipping
        "kitchen" -> Icons.Default.Kitchen
        "dispenser" -> Icons.Default.LocalDrink
        "assignment" -> Icons.AutoMirrored.Filled.Assignment
        "wash" -> Icons.Default.Shower
        "bolt" -> Icons.Default.Bolt
        else -> Icons.Default.AcUnit
    }
}

@Composable
fun ServicesSection(
    viewModel: AyanViewModel,
    isDark: Boolean,
    onBookClick: (String?) -> Unit,
    onEditClick: () -> Unit
) {
    val services by viewModel.services.collectAsState()

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Specialized Cooling Services",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Completed by trained technicians with genuine replacement parts.",
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                    modifier = Modifier.padding(bottom = 16.dp)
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

        if (services.isEmpty()) {
            Text(
                text = "No services configured yet. Open Admin Center to add services.",
                fontSize = 12.sp,
                color = Color.Gray
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(services, key = { it.id }) { service ->
                    ServiceCard(viewModel, service, isDark, onBookClick)
                }
            }
        }
    }
}

@Composable
fun ServiceCard(
    viewModel: AyanViewModel,
    service: ServiceCatalogItem,
    isDark: Boolean,
    onBookClick: (String?) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val hasBannerPhoto = !service.customPhotoUri.isNullOrBlank() || !service.defaultImageKey.isNullOrBlank()
    val features = remember(service.keyFeatures) {
        service.keyFeatures.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    GlassCard(
        modifier = Modifier
            .width(280.dp)
            .padding(vertical = 4.dp),
        isDark = isDark
    ) {
        Column {
            if (hasBannerPhoto) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    CatalogImage(
                        photoUriOrKey = service.customPhotoUri,
                        fallbackKey = service.defaultImageKey,
                        fallbackIcon = serviceIconForKey(service.iconKey),
                        contentDescription = service.title,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = serviceIconForKey(service.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = service.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (service.isYearly) {
                        viewModel.formatPrice(service.minPrice) + " / Yr"
                    } else if (service.minPrice == service.maxPrice) {
                        viewModel.formatPrice(service.minPrice)
                    } else {
                        viewModel.formatPriceRange(service.minPrice, service.maxPrice)
                    },
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = service.description,
                fontSize = 12.sp,
                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                lineHeight = 18.sp,
                minLines = 3
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Text("Includes:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    features.forEach { feature ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(feature, fontSize = 11.sp, color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0A192F))
                        }
                    }
                    if (service.localTip.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = service.localTip,
                            fontSize = 10.5.sp,
                            color = if (isDark) Color(0xFF8892B0) else Color(0xFF475569),
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                ) {
                    Text(if (isExpanded) "Hide" else "Details", fontSize = 11.sp)
                }

                Button(
                    onClick = { onBookClick(service.title) },
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("service_book_btn_${service.title.replace(" ", "_")}"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Book Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
