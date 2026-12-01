package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Booking
import com.example.ui.AyanViewModel
import com.example.ui.components.GlassCard
import com.example.util.openWhatsAppChat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TrackerScreen(viewModel: AyanViewModel) {
    val isDark = viewModel.isDarkMode
    val context = LocalContext.current

    var trackingCode by remember { mutableStateOf("") }
    var trackingPhone by remember { mutableStateOf("") }

    val trackedBooking by viewModel.trackedBooking.collectAsState()
    val businessConfig by viewModel.businessConfig.collectAsState()
    val allBookings by viewModel.bookings.collectAsState()
    val errorText = viewModel.trackSearchError

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color.Transparent)
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        ) {
            Text(
                text = "Real-Time Booking Tracker",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Track your technician assignment and service progress by booking code.",
                fontSize = 12.sp,
                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            GlassCard(isDark = isDark) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Verify Your Order Credentials",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = trackingCode,
                        onValueChange = { trackingCode = it },
                        label = { Text("Booking ID (e.g. AYAN-7492)") },
                        leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracker_code_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = trackingPhone,
                        onValueChange = { trackingPhone = it },
                        label = { Text("Registered Phone Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tracker_phone_input"),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (trackingCode.isNotBlank() && trackingPhone.isNotBlank()) {
                                viewModel.trackBooking(trackingCode, trackingPhone)
                            } else {
                                Toast.makeText(context, "Please fill in both fields", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("track_submit_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.LocationSearching, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Locate Active Status", fontWeight = FontWeight.Bold)
                    }

                    if (allBookings.isNotEmpty()) {
                        Text(
                            "Quick Lookup (Saved on Device)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            allBookings.take(4).forEach { b ->
                                AssistChip(
                                    onClick = {
                                        trackingCode = b.bookingCode
                                        trackingPhone = b.phone
                                        viewModel.trackBooking(b.bookingCode, b.phone)
                                    },
                                    label = { Text("${b.bookingCode} • ${b.serviceType}", fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .clickable {
                                trackingCode = "AYAN-7492"
                                trackingPhone = "03001234567"
                            }
                            .padding(10.dp)
                            .testTag("tracker_demo_fill_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Tap here to autofill sample booking (AYAN-7492)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (errorText != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFECEF), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = errorText,
                        color = Color(0xFFEF4444),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = trackedBooking != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut()
            ) {
                trackedBooking?.let { booking ->
                    BookingTimelineDetails(
                        booking = booking,
                        supportPhone = businessConfig.supportPhone,
                        isDark = isDark,
                        onReschedule = { newDate, newTime ->
                            viewModel.rescheduleBooking(booking.id, newDate, newTime)
                        },
                        onCancelBooking = {
                            viewModel.cancelBooking(booking.id)
                        },
                        onClear = {
                            viewModel.clearTrackedBooking()
                            trackingCode = ""
                            trackingPhone = ""
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingTimelineDetails(
    booking: Booking,
    supportPhone: String,
    isDark: Boolean,
    onReschedule: (String, String) -> Unit,
    onCancelBooking: () -> Unit,
    onClear: () -> Unit
) {
    val context = LocalContext.current
    var showRescheduleDialog by remember { mutableStateOf(false) }
    var showCancelConfirmDialog by remember { mutableStateOf(false) }
    val isCancelled = booking.status == "Cancelled"
    val stages = listOf(
        Triple("Booked", "Order Confirmed", Icons.Default.CalendarToday),
        Triple("Technician Assigned", "Staff Selected", Icons.Default.VerifiedUser),
        Triple("On The Way", "Engineer Transit", Icons.Default.LocalShipping),
        Triple("Work Started", "Active Repair", Icons.Default.Build),
        Triple("Completed", "Service Complete", Icons.Default.TaskAlt)
    )

    val activeIndex = stages.indexOfFirst { it.first == booking.status }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) Color(0xFF112240) else Color.White
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ORDER ID: ${booking.bookingCode}",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Requested: ${booking.serviceType}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Booking Code", booking.bookingCode))
                            Toast.makeText(context, "Copied ${booking.bookingCode}", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy booking code")
                    }
                    IconButton(
                        onClick = {
                            val summary = buildString {
                                appendLine("Booking Code: ${booking.bookingCode}")
                                appendLine("Service: ${booking.serviceType}")
                                appendLine("Status: ${booking.status}")
                                appendLine("Slot: ${booking.date} (${booking.time})")
                                appendLine("Address: ${booking.address}")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Service Booking ${booking.bookingCode}")
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Booking Slip"))
                        }
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share booking slip")
                    }
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Clear, contentDescription = "Close tracking details")
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

            if (isCancelled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Cancel, contentDescription = "Cancelled", tint = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Booking Cancelled", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444), fontSize = 14.sp)
                            Text("This appointment has been cancelled. You can create a new booking anytime.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    stages.forEachIndexed { index, stage ->
                        val isCompleted = index <= activeIndex
                        val isActive = index == activeIndex

                        val accentColor = if (isCompleted) MaterialTheme.colorScheme.primary else Color.LightGray
                        val descColor = if (isActive) Color(0xFF0D9488) else if (isCompleted) MaterialTheme.colorScheme.onSurface else Color.Gray

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(1.5.dp, accentColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = stage.third,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Text(
                                    text = stage.first,
                                    fontWeight = if (isActive) FontWeight.Black else FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stage.second,
                                    fontSize = 11.sp,
                                    color = descColor
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Text("SERVICE DETAILS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Client: ${booking.customerName}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Phone: ${booking.phone}", fontSize = 12.sp)
            Text("Scheduled Slot: ${booking.date} at ${booking.time}", fontSize = 12.sp)
            Text("Service Address: ${booking.address}", fontSize = 12.sp)

            if (!booking.photoUri.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text("Attached Appliance Photo", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                AsyncImage(
                    model = Uri.parse(booking.photoUri),
                    contentDescription = "Attached booking photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            if (booking.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        "Diagnostic Notes: ${booking.description}",
                        fontSize = 11.sp,
                        color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                    )
                }
            }

            if (!isCancelled && booking.status != "Completed") {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showRescheduleDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tracker_reschedule_btn")
                    ) {
                        Icon(Icons.Default.EditCalendar, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reschedule", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showCancelConfirmDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tracker_cancel_btn")
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Cancel Order", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (activeIndex >= 1 && !isCancelled) {
                val assignedTechName = remember(booking.description) {
                    val regex = "\\[Assigned Specialist: (.*?)\\]".toRegex()
                    regex.find(booking.description)?.groups?.get(1)?.value ?: "Senior HVAC Specialist"
                }
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0D9488).copy(alpha = 0.1f))
                        .border(1.dp, Color(0xFF0D9488).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ASSIGNED STAFF", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF0D9488))
                            Text(assignedTechName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    openWhatsAppChat(
                                        context,
                                        supportPhone,
                                        "Hello, checking on booking ${booking.bookingCode} (${booking.serviceType})."
                                    )
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(Color(0xFF25D366))
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = "WhatsApp Support", tint = Color.White, modifier = Modifier.size(18.dp))
                            }

                            Button(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:$supportPhone")
                                    }
                                    try {
                                        context.startActivity(dialIntent)
                                    } catch (_: Exception) {
                                        Toast.makeText(
                                            context,
                                            "No dialer available. Dispatch line: $supportPhone",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tracker_call_tech_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Tech", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRescheduleDialog) {
        var newDate by remember(booking.date) { mutableStateOf(booking.date) }
        var newTime by remember(booking.time) { mutableStateOf(booking.time) }
        var showDatePicker by remember { mutableStateOf(false) }
        val timeSlots = remember {
            listOf(
                "09:00 AM - 12:00 PM",
                "12:00 PM - 03:00 PM",
                "03:00 PM - 06:00 PM",
                "06:00 PM - 09:00 PM"
            )
        }

        if (showDatePicker) {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            pickerState.selectedDateMillis?.let { millis ->
                                newDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("Select")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
                }
            ) {
                DatePicker(state = pickerState)
            }
        }

        AlertDialog(
            onDismissRequest = { showRescheduleDialog = false },
            title = { Text("Reschedule ${booking.bookingCode}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select a new appointment date and arrival window:", fontSize = 12.sp, color = Color.Gray)
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Date: $newDate", fontWeight = FontWeight.Bold)
                    }
                    Text("Time Slot", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    timeSlots.forEach { slot ->
                        val selected = newTime == slot
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                    RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    else Color.Transparent
                                )
                                .clickable { newTime = slot }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(slot, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReschedule(newDate, newTime)
                        showRescheduleDialog = false
                    }
                ) {
                    Text("Save Slot")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRescheduleDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCancelConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmDialog = false },
            title = { Text("Cancel Booking?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to cancel appointment ${booking.bookingCode} (${booking.serviceType})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelBooking()
                        showCancelConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                ) {
                    Text("Yes, Cancel")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirmDialog = false }) {
                    Text("Keep Booking")
                }
            }
        )
    }
}
