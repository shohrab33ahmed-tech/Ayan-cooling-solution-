package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AyanViewModel

@Composable
fun AdminScreen(viewModel: AyanViewModel) {
    var password by remember { mutableStateOf("") }

    val isDark = viewModel.isDarkMode
    val context = LocalContext.current
    val businessConfig by viewModel.businessConfig.collectAsState()
    val isLoggedIn = viewModel.isAdminUnlocked

    if (!isLoggedIn) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = if (isDark) Color(0xFF112240) else Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = "${businessConfig.businessName} Admin",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Edit business name, photos, services, prices, offers, products, technicians, and bookings.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Enter Admin Passcode") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input"),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (!viewModel.unlockAdmin(password)) {
                                Toast.makeText(context, "Invalid passcode. Default passcode: admin", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("admin_login_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Unlock Admin Panel", fontWeight = FontWeight.Bold)
                    }

                    Text(
                        "Local Device Access • Default passcode: admin",
                        fontSize = 11.sp,
                        color = if (isDark) Color(0xFF8892B0) else Color.Gray
                    )
                }
            }
        }
    } else {
        val tabs = listOf(
            "Brand & Home",
            "Services & Prices",
            "Products",
            "Techs",
            "Offers",
            "Bookings",
            "Analytics",
            "Inbox & Reviews"
        )
        val activeTab = viewModel.requestedAdminTab.let { if (it in tabs) it else tabs.first() }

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
                    .widthIn(max = 720.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${businessConfig.businessName} Control Center",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Edit Everything • Changes Apply Immediately",
                            fontSize = 11.sp,
                            color = Color(0xFF0D9488),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.lockAdmin()
                            password = ""
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_logout_btn")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Lock Admin Panel")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tabs.forEach { tab ->
                        val active = activeTab == tab
                        Box(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) MaterialTheme.colorScheme.primary else if (isDark) Color(0xFF112240) else Color(0xFFE2E8F0))
                                .clickable { viewModel.selectAdminTab(tab) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                tab,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (activeTab) {
                    "Brand & Home" -> BrandAndHomeEditorView(viewModel, isDark)
                    "Services & Prices" -> ServicesManagementView(viewModel, isDark)
                    "Products" -> MarketplaceManagementView(viewModel, isDark)
                    "Techs" -> TechniciansManagementView(viewModel, isDark)
                    "Offers" -> OffersManagementView(viewModel, isDark)
                    "Bookings" -> BookingsManagementView(viewModel, isDark)
                    "Analytics" -> AnalyticsView(viewModel, isDark)
                    "Inbox & Reviews" -> InboxManagementView(viewModel, isDark)
                }
            }
        }
    }
}
