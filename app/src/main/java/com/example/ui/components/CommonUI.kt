package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AyanOrangeAccent
import kotlin.math.sin

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val containerColor = if (isDark) {
        Color(0x2BFFFFFF) // High-fidelity translucent white-on-dark (17% white opacity)
    } else {
        Color(0x66FFFFFF) // bg-white/40 (40% white opacity)
    }
    
    val borderColor = if (isDark) {
        Color(0x33FFFFFF) // border-white/20
    } else {
        Color(0x99FFFFFF) // border-white/60 (60% white opacity)
    }

    val cardModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .background(containerColor)
    } else {
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(containerColor)
    }

    Column(
        modifier = cardModifier
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp),
        content = content
    )
}

@Composable
fun PremiumGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(Color(0xFF0F52BA), Color(0xFF00A4E4)),
    icon: @Composable (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = colors,
                    start = Offset(0f, 0f),
                    end = Offset(300f, 300f)
                )
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                icon()
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun StarRatingBar(
    rating: Float,
    maxStars: Int = 5,
    starSize: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        for (i in 1..maxStars) {
            val starColor = if (i <= rating) AyanOrangeAccent else Color.LightGray
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Rating $i",
                tint = starColor,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

// Interactive Before & After Slider supporting real uploaded photos or custom Canvas artwork
@Composable
fun BeforeAfterSlider(
    modifier: Modifier = Modifier,
    isDark: Boolean,
    title: String = "✨ Repair Transformation Showcase",
    subtitle: String = "Drag the center bar to see the direct results of our high-pressure deep chemical jet wash",
    beforePhotoUri: String? = null,
    afterPhotoUri: String? = null
) {
    var sliderPosition by remember { mutableStateOf(0.5f) }
    val hasRealPhotos = !beforePhotoUri.isNullOrBlank() || !afterPhotoUri.isNullOrBlank()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (isDark) Color(0xFF112240) else Color(0xFFE2E8F0))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val containerWidth = size.width.toFloat()
                        if (containerWidth > 0) {
                            sliderPosition = (sliderPosition + dragAmount.x / containerWidth).coerceIn(0f, 1f)
                        }
                    }
                }
        ) {
            if (hasRealPhotos) {
                com.example.util.CatalogImage(
                    photoUriOrKey = afterPhotoUri,
                    fallbackKey = "ac",
                    contentDescription = "After service transformation",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(
                            androidx.compose.foundation.shape.GenericShape { size, _ ->
                                addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width * sliderPosition, size.height))
                            }
                        )
                ) {
                    com.example.util.CatalogImage(
                        photoUriOrKey = beforePhotoUri,
                        fallbackKey = "ac",
                        contentDescription = "Before service condition",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val splitX = size.width * sliderPosition
                    drawLine(
                        color = Color.White,
                        start = Offset(splitX, 0f),
                        end = Offset(splitX, size.height),
                        strokeWidth = 3.dp.toPx()
                    )
                    drawCircle(color = Color(0x55000000), radius = 22.dp.toPx(), center = Offset(splitX, size.height / 2))
                    drawCircle(color = Color(0xFF0F52BA), radius = 18.dp.toPx(), center = Offset(splitX, size.height / 2))
                    drawCircle(color = Color.White, radius = 14.dp.toPx(), center = Offset(splitX, size.height / 2))
                }
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val splitX = canvasWidth * sliderPosition

                    drawRect(
                        color = Color(0xFF0F172A),
                        size = size
                    )

                    for (y in 20..canvasHeight.toInt() step 30) {
                        drawRoundRect(
                            color = Color(0xFF38BDF8),
                            topLeft = Offset(20f, y.toFloat()),
                            size = Size(canvasWidth - 40f, 8f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f),
                            alpha = 0.5f
                        )
                    }

                    drawCircle(Color.White, radius = 6f, center = Offset(canvasWidth * 0.75f, 60f), alpha = 0.8f)
                    drawCircle(Color.White, radius = 4f, center = Offset(canvasWidth * 0.85f, 160f), alpha = 0.9f)
                    drawCircle(Color.White, radius = 8f, center = Offset(canvasWidth * 0.65f, 120f), alpha = 0.7f)

                    clipRect(right = splitX) {
                        drawRect(color = Color(0xFF2A1C0F))
                        for (y in 20..canvasHeight.toInt() step 30) {
                            drawRoundRect(
                                color = Color(0xFF78350F),
                                topLeft = Offset(20f, y.toFloat()),
                                size = Size(canvasWidth - 40f, 10f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                            )
                        }
                        drawCircle(Color(0xFF451A03), radius = 24f, center = Offset(100f, 80f), alpha = 0.8f)
                        drawCircle(Color(0xFF451A03), radius = 32f, center = Offset(240f, 170f), alpha = 0.7f)
                        drawCircle(Color(0xFF78350F), radius = 18f, center = Offset(50f, 200f), alpha = 0.9f)
                    }

                    drawLine(
                        color = Color.White,
                        start = Offset(splitX, 0f),
                        end = Offset(splitX, canvasHeight),
                        strokeWidth = 3.dp.toPx()
                    )
                    drawCircle(color = Color(0x55000000), radius = 22.dp.toPx(), center = Offset(splitX, canvasHeight / 2))
                    drawCircle(color = Color(0xFF0F52BA), radius = 18.dp.toPx(), center = Offset(splitX, canvasHeight / 2))
                    drawCircle(color = Color.White, radius = 14.dp.toPx(), center = Offset(splitX, canvasHeight / 2))
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(Color(0x99000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("BEFORE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(Color(0xAA0F52BA), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("AFTER", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Custom Analytics bar chart drawn in Canvas for Admin Panel
@Composable
fun AnalyticalDashboardChart(
    bookingsCount: List<Int>,
    categories: List<String>,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val barColor = Color(0xFF0F52BA)
    val accentColor = Color(0xFF00A4E4)
    val textColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF0A192F)
    val gridColor = if (isDark) Color(0x1EFFFFFF) else Color(0x1A000000)

    val maxValue = bookingsCount.maxOrNull() ?: 10

    Column(modifier = modifier) {
        Text(
            text = "📊 Live Booking Frequency Analytics",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = textColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(if (isDark) Color(0xFF0A192F) else Color(0xFFF1F5F9), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            val width = size.width
            val height = size.height

            val leftMargin = 30f
            val bottomMargin = 40f
            val chartWidth = width - leftMargin
            val chartHeight = height - bottomMargin

            // Draw Gridlines
            val gridCount = 4
            for (i in 0..gridCount) {
                val y = chartHeight - (chartHeight / gridCount) * i
                drawLine(
                    color = gridColor,
                    start = Offset(leftMargin, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
            }

            // Draw bars
            val barSpacing = 40f
            val itemWidth = (chartWidth - (barSpacing * (bookingsCount.size + 1))) / bookingsCount.size

            bookingsCount.forEachIndexed { index, valRaw ->
                val barHeightFraction = valRaw.toFloat() / maxValue.toFloat()
                val barHeight = chartHeight * barHeightFraction
                
                val x = leftMargin + barSpacing + index * (itemWidth + barSpacing)
                val y = chartHeight - barHeight

                // Draw solid/gradient bar
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(accentColor, barColor),
                        startY = y,
                        endY = chartHeight
                    ),
                    topLeft = Offset(x, y),
                    size = Size(itemWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                // Value above bar
                drawCircle(
                    color = accentColor,
                    radius = 4f,
                    center = Offset(x + itemWidth / 2, y)
                )
            }
        }
        
        // Show labels row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            categories.forEach { category ->
                Text(
                    text = category,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
                )
            }
        }
    }
}

// Simulated dynamic audio wave for speech/voice booking notes
@Composable
fun VoiceRecorderWaveform(
    isRecording: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveScale1 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale1"
    )
    val waveScale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale2"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(if (isDark) Color(0xFF0F172A) else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (isRecording) {
            Text(
                text = "Listening...",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F52BA),
                modifier = Modifier.padding(end = 12.dp)
            )
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val width = size.width
                val height = size.height
                val barCount = 15
                val barWidth = 8f
                val spacing = (width - (barCount * barWidth)) / (barCount - 1)

                for (i in 0 until barCount) {
                    val multiplier = if (i % 2 == 0) waveScale1 else waveScale2
                    // simple sine envelope
                    val envelope = sin((i.toFloat() / barCount.toFloat()) * Math.PI).toFloat()
                    val barHeight = (height * 0.8f) * multiplier * envelope
                    val x = i * (barWidth + spacing)
                    val y = (height - barHeight) / 2

                    drawRoundRect(
                        color = Color(0xFF0F52BA),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
                    )
                }
            }
        } else {
            Text(
                text = "Tap Microphone to dictate voice details...",
                fontSize = 12.sp,
                color = if (isDark) Color(0xFF8892B0) else Color(0xFF64748B)
            )
        }
    }
}
