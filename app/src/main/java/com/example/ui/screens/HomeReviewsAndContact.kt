package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BusinessConfig
import com.example.data.Testimonial
import com.example.ui.AyanViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.StarRatingBar
import com.example.ui.theme.AyanOrangeAccent
import com.example.util.openWebsiteUrl

@Composable
fun CustomerTestimonials(viewModel: AyanViewModel, isDark: Boolean) {
    val testimonials by viewModel.testimonials.collectAsState()
    val servicesList by viewModel.services.collectAsState()

    val serviceOptions = remember(servicesList) {
        if (servicesList.isNotEmpty()) {
            servicesList.map { it.title }
        } else {
            listOf("AC Repair", "AC Installation", "Refrigerator Repair", "Water Dispenser Repair", "Annual Maintenance")
        }
    }

    var submitName by remember { mutableStateOf("") }
    var submitRating by remember { mutableStateOf(5) }
    var submitType by remember(serviceOptions) { mutableStateOf(serviceOptions.first()) }
    var submitText by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Verified Client Reviews",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Read customer experiences or share your own feedback.",
            fontSize = 12.sp,
            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(testimonials, key = { it.id }) { review ->
                TestimonialCard(review, isDark)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { showForm = !showForm },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("toggle_review_form_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
        ) {
            Icon(Icons.Default.RateReview, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (showForm) "Hide Review Form" else "Write a Customer Review", fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = showForm) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .background(if (isDark) Color(0xFF112240) else Color.White, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Your Experience", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                OutlinedTextField(
                    value = submitName,
                    onValueChange = { submitName = it },
                    label = { Text("Your Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_name_input"),
                    singleLine = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    serviceOptions.forEach { option ->
                        val active = submitType == option
                        FilterChip(
                            selected = active,
                            onClick = { submitType = option },
                            label = { Text(option, fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Rating:", fontSize = 13.sp)
                    (1..5).forEach { r ->
                        val active = r <= submitRating
                        IconButton(
                            onClick = { submitRating = r },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Rate $r stars",
                                tint = if (active) AyanOrangeAccent else Color.LightGray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = submitText,
                    onValueChange = { submitText = it },
                    label = { Text("What did you think of our cooling services?") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_text_input"),
                    minLines = 2
                )

                Button(
                    onClick = {
                        if (submitName.isNotBlank() && submitText.isNotBlank()) {
                            viewModel.submitReview(
                                customerName = submitName,
                                rating = submitRating,
                                serviceType = submitType,
                                reviewText = submitText
                            )
                            submitName = ""
                            submitText = ""
                            submitRating = 5
                            showForm = false
                        } else {
                            viewModel.triggerNotification("Name and review comment cannot be empty.")
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                        .heightIn(min = 48.dp)
                        .testTag("submit_review_btn")
                ) {
                    Text("Submit Review")
                }
            }
        }
    }
}

@Composable
fun TestimonialCard(review: Testimonial, isDark: Boolean) {
    GlassCard(
        modifier = Modifier
            .width(280.dp)
            .height(165.dp),
        isDark = isDark
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    review.customerName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(review.relativeTime, fontSize = 10.sp, color = Color.Gray)
            }
            Text(
                review.serviceType,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            StarRatingBar(rating = review.rating.toFloat(), starSize = 12.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                review.reviewText,
                fontSize = 11.sp,
                maxLines = 4,
                lineHeight = 15.sp,
                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
            )
        }
    }
}

@Composable
fun ServiceCoverageMap(
    config: BusinessConfig,
    isDark: Boolean,
    isAdminUnlocked: Boolean,
    onEditClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val radiusPulse by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 56f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radius"
    )

    val zones = remember(config.coverageZones) {
        config.coverageZones.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = config.coverageHeadline,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = config.coverageSubtitle,
                    fontSize = 12.sp,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
            if (isAdminUnlocked) {
                TextButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFE2E8F0))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                for (x in 0..width.toInt() step 50) {
                    drawLine(
                        color = if (isDark) Color(0x11FFFFFF) else Color(0x1A000000),
                        start = Offset(x.toFloat(), 0f),
                        end = Offset(x.toFloat(), height),
                        strokeWidth = 1f
                    )
                }
                for (y in 0..height.toInt() step 50) {
                    drawLine(
                        color = if (isDark) Color(0x11FFFFFF) else Color(0x1A000000),
                        start = Offset(0f, y.toFloat()),
                        end = Offset(width, y.toFloat()),
                        strokeWidth = 1f
                    )
                }

                val hotspots = listOf(
                    Pair(width * 0.25f, height * 0.70f),
                    Pair(width * 0.50f, height * 0.72f),
                    Pair(width * 0.68f, height * 0.35f),
                    Pair(width * 0.42f, height * 0.45f)
                )

                hotspots.forEach { pair ->
                    drawCircle(
                        color = Color(0xFF0F52BA),
                        radius = radiusPulse,
                        center = Offset(pair.first, pair.second),
                        alpha = (1f - (radiusPulse / 56f)).coerceIn(0f, 1f),
                        style = Stroke(width = 2f)
                    )
                    drawCircle(
                        color = Color(0xFF0F52BA),
                        radius = 8f,
                        center = Offset(pair.first, pair.second)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(Color(0xAA000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text("${config.businessName} Rapid Dispatch Zones", color = Color(0xFF2DD4BF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                zones.forEach { zone ->
                    Box(
                        modifier = Modifier
                            .background(Color(0xBB0F52BA), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(zone, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ContactFormSection(
    viewModel: AyanViewModel,
    config: BusinessConfig,
    isDark: Boolean,
    onOpenWebPreview: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var senderName by remember { mutableStateOf("") }
    var senderPhone by remember { mutableStateOf("") }
    var senderEmail by remember { mutableStateOf("") }
    var senderMessage by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "Connect With Customer Success",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "Have questions regarding custom AMC pricing or commercial split installations?",
            fontSize = 12.sp,
            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        GlassCard(isDark = isDark) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = senderName,
                    onValueChange = { senderName = it },
                    label = { Text("Your Full Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_name_field"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = senderPhone,
                    onValueChange = { senderPhone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = senderEmail,
                    onValueChange = { senderEmail = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = senderMessage,
                    onValueChange = { senderMessage = it },
                    label = { Text("How can ${config.fullCompanyName} assist you?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        if (senderName.isNotBlank() && senderPhone.isNotBlank() && senderMessage.isNotBlank()) {
                            viewModel.submitContactMessage(
                                name = senderName,
                                phone = senderPhone,
                                email = senderEmail,
                                text = senderMessage
                            )
                            senderName = ""
                            senderPhone = ""
                            senderEmail = ""
                            senderMessage = ""
                        } else {
                            viewModel.triggerNotification("Please fill in Name, Phone, and Message.")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("submit_contact_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Contact Inquiry", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        if (config.websiteUrl.isNotBlank()) {
                            openWebsiteUrl(context, config.websiteUrl)
                        } else {
                            onOpenWebPreview()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("contact_visit_website_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (config.websiteUrl.isNotBlank()) "Visit Official Website" else "Open Interactive Website",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun NewsletterSection(viewModel: AyanViewModel) {
    var emailInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF0F52BA), Color(0xFF1E3F66))
                )
            )
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.MailOutline, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Subscribe To Discount Alerts",
                fontWeight = FontWeight.Black,
                fontSize = 18.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                "Receive seasonal discount codes, AMC reminders, and HVAC maintenance tips.",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    modifier = Modifier
                        .weight(1.8f)
                        .testTag("newsletter_email_input"),
                    placeholder = { Text("your.email@example.com", color = Color.LightGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (emailInput.contains("@")) {
                            viewModel.subscribeNewsletter(emailInput)
                            emailInput = ""
                        } else {
                            viewModel.triggerNotification("Please enter a valid email address.")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("newsletter_subscribe_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Subscribe", color = Color(0xFF0F52BA), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

fun parseHexColor(hex: String): Color {
    return try {
        val cleaned = hex.trim().replace("#", "").replace("0x", "").replace("0X", "")
        when (cleaned.length) {
            6 -> Color(cleaned.toLong(16) or 0xFF000000)
            8 -> Color(cleaned.toLong(16))
            else -> Color(0xFF0F52BA)
        }
    } catch (_: Exception) {
        Color(0xFF0F52BA)
    }
}
