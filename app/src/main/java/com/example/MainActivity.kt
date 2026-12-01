package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.SampleSupportAiRepository
import com.example.ui.AyanViewModel
import com.example.ui.AyanViewModelFactory
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BookingDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.screens.WebsitePortalDialog
import com.example.ui.screens.parseHexColor
import com.example.ui.theme.MyApplicationTheme
import com.example.util.openWebsiteUrl
import com.example.util.openWhatsAppChat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val ROUTE_HOME = "home"
const val ROUTE_TRACKER = "tracker"
const val ROUTE_ADMIN = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val database = remember { AppDatabase.getDatabase(context.applicationContext) }
            val repository = remember { AppRepository(database) }
            val supportAiRepository = remember { SampleSupportAiRepository() }
            val factory = remember { AyanViewModelFactory(application, repository, supportAiRepository) }

            val viewModel: AyanViewModel = viewModel(factory = factory)
            val businessConfig by viewModel.businessConfig.collectAsState()

            MyApplicationTheme(
                darkTheme = viewModel.isDarkMode,
                primaryColorOverride = parseHexColor(businessConfig.primaryColorHex)
            ) {
                MainAppContent(viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: AyanViewModel) {
    val coroutineScope = rememberCoroutineScope()
    val isDark = viewModel.isDarkMode
    val context = LocalContext.current
    val businessConfig by viewModel.businessConfig.collectAsState()
    val supportPhone = businessConfig.supportPhone.ifBlank { stringResource(R.string.support_phone_number) }
    val aiNotice = stringResource(R.string.ai_placeholder_notice)

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

    val homeListState = rememberLazyListState()
    val firstVisibleSection by remember { derivedStateOf { homeListState.firstVisibleItemIndex } }

    var showBookingDialog by remember { mutableStateOf(false) }
    var showWebsiteDialog by remember { mutableStateOf(false) }
    var preselectedService by remember { mutableStateOf<String?>(null) }
    var preselectedPromoCode by remember { mutableStateOf<String?>(null) }

    var showSupportChat by remember { mutableStateOf(false) }
    var supportInput by remember { mutableStateOf("") }
    val chatMessages by viewModel.supportChatMessages.collectAsState()
    val isSupportReplying by viewModel.isSupportReplying.collectAsState()
    val chatListState = rememberLazyListState()

    val notificationText by viewModel.notification.collectAsState()

    BackHandler(enabled = showSupportChat) {
        showSupportChat = false
    }

    BackHandler(enabled = showWebsiteDialog) {
        showWebsiteDialog = false
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    LaunchedEffect(notificationText) {
        notificationText?.let {
            delay(4000)
            viewModel.clearNotification()
        }
    }

    fun navigateToRoute(route: String) {
        if (currentRoute != route) {
            navController.navigate(route) {
                popUpTo(ROUTE_HOME) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    fun scrollToHomeSection(sectionIndex: Int) {
        coroutineScope.launch {
            if (currentRoute != ROUTE_HOME) {
                navController.popBackStack(ROUTE_HOME, inclusive = false)
            }
            homeListState.animateScrollToItem(sectionIndex)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawLine(
                            color = if (isDark) Color(0x33FFFFFF) else Color(0x33000000),
                            start = Offset(0f, this.size.height),
                            end = Offset(this.size.width, this.size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    },
                color = if (isDark) Color(0xCC0A192F) else Color(0xCCFFFFFF)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { scrollToHomeSection(0) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF0F52BA), Color(0xFF00A4E4))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AcUnit,
                                    contentDescription = stringResource(R.string.app_name),
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = businessConfig.businessName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isDark) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.toggleDarkMode() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("theme_toggle_btn")
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Light or Dark Theme",
                                    tint = if (isDark) Color.Yellow else Color.DarkGray
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(17.dp))
                                    .background(if (isDark) Color(0xFF112240) else Color(0xFFF1F5F9))
                                    .border(1.dp, if (isDark) Color(0x33FFFFFF) else Color(0x11000000), RoundedCornerShape(17.dp))
                                    .clickable { viewModel.toggleCurrency() }
                                    .testTag("currency_toggle_btn")
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (!viewModel.isUsd) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "PKR",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!viewModel.isUsd) Color.White else (if (isDark) Color.LightGray else Color.DarkGray)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (viewModel.isUsd) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "USD",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (viewModel.isUsd) Color.White else (if (isDark) Color.LightGray else Color.DarkGray)
                                    )
                                }
                            }

                            Button(
                                onClick = { preselectedService = null; preselectedPromoCode = null; showBookingDialog = true },
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .testTag("navbar_book_now_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Text(stringResource(R.string.cta_book_now), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isDark) Color(0x44112240) else Color(0x66F1F5F9))
                            .drawBehind {
                                drawLine(
                                    color = if (isDark) Color(0x1EFFFFFF) else Color(0x22000000),
                                    start = Offset(0f, this.size.height),
                                    end = Offset(this.size.width, this.size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_home),
                            isActive = currentRoute == ROUTE_HOME && firstVisibleSection == 0,
                            isDark = isDark
                        ) { scrollToHomeSection(0) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_services),
                            isActive = currentRoute == ROUTE_HOME && firstVisibleSection == 1,
                            isDark = isDark
                        ) { scrollToHomeSection(1) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_estimator),
                            isActive = currentRoute == ROUTE_HOME && firstVisibleSection in 2..3,
                            isDark = isDark
                        ) { scrollToHomeSection(2) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_transformations),
                            isActive = currentRoute == ROUTE_HOME && firstVisibleSection in 4..5,
                            isDark = isDark
                        ) { scrollToHomeSection(4) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_marketplace),
                            isActive = currentRoute == ROUTE_HOME && firstVisibleSection in 6..7,
                            isDark = isDark
                        ) { scrollToHomeSection(6) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_testimonials),
                            isActive = currentRoute == ROUTE_HOME && firstVisibleSection >= 8,
                            isDark = isDark
                        ) { scrollToHomeSection(8) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_tracker),
                            isActive = currentRoute == ROUTE_TRACKER,
                            isDark = isDark
                        ) { navigateToRoute(ROUTE_TRACKER) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_admin),
                            isActive = currentRoute == ROUTE_ADMIN,
                            isDark = isDark
                        ) { navigateToRoute(ROUTE_ADMIN) }

                        NavbarShortcutLink(
                            text = stringResource(R.string.nav_website),
                            isActive = showWebsiteDialog,
                            isDark = isDark
                        ) {
                            showWebsiteDialog = true
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF8FAFC))
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x3360A5FA), Color.Transparent),
                            center = Offset(this.size.width * -0.1f, this.size.height * -0.1f),
                            radius = this.size.width * 0.8f
                        ),
                        center = Offset(this.size.width * -0.1f, this.size.height * -0.1f),
                        radius = this.size.width * 0.8f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x1A6366F1), Color.Transparent),
                            center = Offset(this.size.width * 1.1f, this.size.height * 0.9f),
                            radius = this.size.width * 0.8f
                        ),
                        center = Offset(this.size.width * 1.1f, this.size.height * 0.9f),
                        radius = this.size.width * 0.8f
                    )
                }
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = Modifier.fillMaxSize()
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        viewModel = viewModel,
                        onBookClick = { service ->
                            preselectedService = service
                            preselectedPromoCode = null
                            showBookingDialog = true
                        },
                        onOfferClick = { promoCode ->
                            preselectedService = null
                            preselectedPromoCode = promoCode
                            showBookingDialog = true
                        },
                        onOpenAdminTab = { tab ->
                            viewModel.selectAdminTab(tab)
                            navigateToRoute(ROUTE_ADMIN)
                        },
                        onOpenWebsite = {
                            if (businessConfig.websiteUrl.isNotBlank()) {
                                openWebsiteUrl(context, businessConfig.websiteUrl)
                            } else {
                                showWebsiteDialog = true
                            }
                        },
                        listState = homeListState
                    )
                }
                composable(ROUTE_TRACKER) {
                    TrackerScreen(viewModel = viewModel)
                }
                composable(ROUTE_ADMIN) {
                    AdminScreen(viewModel = viewModel)
                }
            }

            // Floating Action Buttons
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (currentRoute == ROUTE_HOME && firstVisibleSection > 0) {
                    SmallFloatingActionButton(
                        onClick = { scrollToHomeSection(0) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = "Scroll to top")
                    }
                }

                SmallFloatingActionButton(
                    onClick = {
                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                            data = Uri.parse("tel:$supportPhone")
                        }
                        try {
                            context.startActivity(dialIntent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Customer Care: $supportPhone", Toast.LENGTH_LONG).show()
                        }
                    },
                    containerColor = Color(0xFF0D9488),
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Call Customer Service")
                }

                FloatingActionButton(
                    onClick = { showSupportChat = !showSupportChat },
                    containerColor = Color(0xFF25D366),
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.testTag("floating_whatsapp_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Chat,
                        contentDescription = "Support Assistant Chat",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Support Assistant Overlay Card
            AnimatedVisibility(
                visible = showSupportChat,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 90.dp, end = 16.dp)
                    .widthIn(max = 330.dp)
                    .fillMaxWidth(0.88f)
                    .height(380.dp)
                    .shadow(16.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Card(
                    modifier = Modifier.fillMaxSize(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF112240) else Color.White
                    ),
                    border = BorderStroke(1.dp, Color(0xFF25D366).copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.SupportAgent, contentDescription = null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("${businessConfig.businessName} Support", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Offline Sample Guide", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = {
                                        openWhatsAppChat(
                                            context,
                                            supportPhone,
                                            "Hello ${businessConfig.businessName}, I would like assistance."
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("WhatsApp", color = Color(0xFFBBF7D0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(onClick = { showSupportChat = false }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close Support Chat", tint = Color.White)
                                }
                            }
                        }

                        // Notice banner for placeholder AI responses when Firebase is not enabled
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFEF3C7))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = aiNotice,
                                color = Color(0xFF92400E),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        LazyColumn(
                            state = chatListState,
                            modifier = Modifier
                                .weight(1f)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(chatMessages) { msg ->
                                val alignment = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
                                val bubbleBg = if (msg.isUser) {
                                    Color(0xFFDCF8C6)
                                } else if (isDark) {
                                    Color(0xFF0A192F)
                                } else {
                                    Color(0xFFF1F5F9)
                                }
                                val textCol = if (msg.isUser) Color.Black else MaterialTheme.colorScheme.onSurface

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Box(
                                        modifier = Modifier
                                            .align(alignment)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bubbleBg)
                                            .padding(10.dp)
                                            .widthIn(max = 225.dp)
                                    ) {
                                        Text(msg.text, fontSize = 11.sp, color = textCol, lineHeight = 15.sp)
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = supportInput,
                                onValueChange = { supportInput = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("whatsapp_message_input"),
                                placeholder = { Text("Ask about AC, gas charging...", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = {
                                    if (supportInput.isNotBlank() && !isSupportReplying) {
                                        val msg = supportInput
                                        supportInput = ""
                                        viewModel.sendSupportMessage(msg)
                                    }
                                },
                                enabled = !isSupportReplying,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("whatsapp_send_btn")
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send Message",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showBookingDialog) {
                BookingDialog(
                    viewModel = viewModel,
                    preselectedService = preselectedService,
                    preselectedPromoCode = preselectedPromoCode,
                    onDismiss = { showBookingDialog = false }
                )
            }

            if (showWebsiteDialog) {
                WebsitePortalDialog(
                    businessName = businessConfig.businessName,
                    websiteUrl = businessConfig.websiteUrl,
                    onDismiss = { showWebsiteDialog = false }
                )
            }

            AnimatedVisibility(
                visible = notificationText != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
                    .fillMaxWidth(0.9f)
            ) {
                notificationText?.let { text ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.shadow(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.clearNotification() }) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss Notification", tint = Color.White)
                            }
                        }
                    }
                }
            }

            val currentCode = viewModel.currentBookingCode
            if (currentCode != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.clearBookingCode() },
                    title = { Text("Booking Confirmed!", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text("Your service appointment is scheduled.")
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "TRACKING CODE: $currentCode",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Save this code to monitor progress in the Tracker tab.",
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                color = Color.Gray
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.clearBookingCode()
                                navigateToRoute(ROUTE_TRACKER)
                            }
                        ) {
                            Text("Track Progress")
                        }
                    },
                    dismissButton = {
                        Row {
                            TextButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "${businessConfig.fullCompanyName} Booking $currentCode")
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "My ${businessConfig.fullCompanyName} tracking code is $currentCode."
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share Tracking Code"))
                                }
                            ) {
                                Text("Share Code")
                            }
                            TextButton(onClick = { viewModel.clearBookingCode() }) {
                                Text("Done")
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun NavbarShortcutLink(
    text: String,
    isActive: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)

    Box(
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 2.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isActive) activeColor else inactiveColor
            )

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .width(16.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(if (isActive) activeColor else Color.Transparent)
            )
        }
    }
}
