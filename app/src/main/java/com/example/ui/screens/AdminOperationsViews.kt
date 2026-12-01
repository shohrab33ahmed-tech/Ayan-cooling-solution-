package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Booking
import com.example.ui.AyanViewModel
import com.example.ui.components.AnalyticalDashboardChart
import com.example.ui.components.GlassCard

@Composable
fun AnalyticsView(viewModel: AyanViewModel, isDark: Boolean) {
    val bookingsList by viewModel.bookings.collectAsState()
    val techsList by viewModel.technicians.collectAsState()
    val inboxList by viewModel.contactMessages.collectAsState()
    val subsList by viewModel.newsletterSubscribers.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard("Active Orders", "${bookingsList.size}", Icons.Default.CalendarToday, MaterialTheme.colorScheme.primary, isDark, Modifier.weight(1f))
            MetricCard("Est. Revenue", viewModel.formatPrice((bookingsList.size * 18000 + 350000).toDouble()), Icons.Default.Payments, Color(0xFF0D9488), isDark, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricCard("Core Techs", "${techsList.size}", Icons.Default.VerifiedUser, Color(0xFF38BDF8), isDark, Modifier.weight(1f))
            MetricCard("Inbox Enq", "${inboxList.size}", Icons.AutoMirrored.Filled.Send, Color(0xFFF59E0B), isDark, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(8.dp))

        val categoryFrequencies = remember(bookingsList) {
            val countAC = bookingsList.count { it.serviceType.contains("AC", ignoreCase = true) || it.serviceType.contains("Gas", ignoreCase = true) }
            val countFridge = bookingsList.count { it.serviceType.contains("Refrigerator", ignoreCase = true) }
            val countDispenser = bookingsList.count { it.serviceType.contains("Dispenser", ignoreCase = true) || it.serviceType.contains("Water", ignoreCase = true) }
            val countAMC = bookingsList.count { it.serviceType.contains("Maintenance", ignoreCase = true) || it.serviceType.contains("AMC", ignoreCase = true) }

            listOf(
                if (countAC == 0) 3 else countAC,
                if (countFridge == 0) 2 else countFridge,
                if (countDispenser == 0) 1 else countDispenser,
                if (countAMC == 0) 2 else countAMC
            )
        }

        AnalyticalDashboardChart(
            bookingsCount = categoryFrequencies,
            categories = listOf("AC Services", "Fridge Care", "Dispenser", "AMC/Other"),
            isDark = isDark,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        GlassCard(isDark = isDark) {
            Text("Active Newsletter Subscribers (${subsList.size})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            if (subsList.isEmpty()) {
                Text("No active email subscriptions yet.", fontSize = 12.sp, color = Color.Gray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    subsList.forEach { sub ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(sub.email, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Active Member", fontSize = 10.sp, color = Color(0xFF0D9488), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF112240) else Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun BookingsManagementView(viewModel: AyanViewModel, isDark: Boolean) {
    val bookingsList by viewModel.bookings.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Active Booking Logs", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            if (bookingsList.isNotEmpty()) {
                TextButton(
                    onClick = {
                        val summary = bookingsList.joinToString("\n\n") { b ->
                            "${b.bookingCode} [${b.status}]\n${b.customerName} (${b.phone})\n${b.serviceType} • ${b.date} ${b.time}\n${b.address}"
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Dispatch Bookings Summary (${bookingsList.size})")
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Dispatch Summary"))
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share List", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (bookingsList.isEmpty()) {
            Text("No active service bookings in database.", fontSize = 12.sp, color = Color.Gray)
        } else {
            bookingsList.forEach { booking ->
                AdminBookingRow(booking, viewModel, isDark)
            }
        }
    }
}

@Composable
fun AdminBookingRow(booking: Booking, viewModel: AyanViewModel, isDark: Boolean) {
    var expanded by remember { mutableStateOf(false) }
    val techniciansList by viewModel.technicians.collectAsState()
    val statuses = listOf("Booked", "Technician Assigned", "On The Way", "Work Started", "Completed", "Cancelled")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF112240) else Color.White
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(booking.bookingCode, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                    Text("${booking.customerName} • ${booking.phone}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Service: ${booking.serviceType}", fontSize = 12.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (booking.status == "Cancelled") Color(0xFFEF4444).copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        booking.status.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (booking.status == "Cancelled") Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider()
                    Text("Slot: ${booking.date} at ${booking.time}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Address: ${booking.address}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    if (!booking.photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(booking.photoUri),
                            contentDescription = "Customer appliance photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (booking.description.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = booking.description,
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFF8892B0) else Color(0xFF475569)
                            )
                        }
                    }

                    HorizontalDivider()
                    Text("Update Step Progress:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statuses.forEach { s ->
                            val active = booking.status == s
                            val chipBg = when {
                                active && s == "Cancelled" -> Color(0xFFEF4444)
                                active -> MaterialTheme.colorScheme.primary
                                else -> Color.Gray.copy(alpha = 0.5f)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(chipBg)
                                    .clickable { viewModel.updateBookingStatus(booking.id, s) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(s, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (techniciansList.isNotEmpty()) {
                        Text("Assign Technician:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            techniciansList.forEach { tech ->
                                val isAssigned = booking.description.contains("[Assigned Specialist: ${tech.name}]")
                                FilterChip(
                                    selected = isAssigned,
                                    onClick = { viewModel.assignTechnicianToBooking(booking, tech.name) },
                                    label = { Text(tech.name, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = { viewModel.deleteBooking(booking) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("delete_booking_${booking.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Booking Record", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun InboxManagementView(viewModel: AyanViewModel, isDark: Boolean) {
    val inboxList by viewModel.contactMessages.collectAsState()
    val reviewsList by viewModel.testimonials.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Customer Success Inquiries", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (inboxList.isEmpty()) {
            Text("No customer messages received yet.", fontSize = 12.sp, color = Color.Gray)
        } else {
            inboxList.forEach { msg ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF112240) else Color.White
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(msg.senderName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Email: ${msg.senderEmail} • Phone: ${msg.senderPhone}", fontSize = 11.sp, color = Color.Gray)
                            }

                            IconButton(onClick = { viewModel.deleteMessage(msg) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Message", tint = Color.Red, modifier = Modifier.size(20.dp))
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = msg.messageText,
                            fontSize = 12.sp,
                            color = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0A192F),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text("Manage Customer Reviews (${reviewsList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        reviewsList.forEach { rev ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0xFF112240) else Color.White, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${rev.customerName} (${rev.rating}★ • ${rev.serviceType})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(rev.reviewText, fontSize = 11.sp, color = Color.Gray, maxLines = 2)
                }
                IconButton(onClick = { viewModel.deleteTestimonial(rev) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Review", tint = Color.Red)
                }
            }
        }
    }
}
