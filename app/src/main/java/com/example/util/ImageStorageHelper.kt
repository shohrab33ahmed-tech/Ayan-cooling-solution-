package com.example.util

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import java.io.File
import java.io.FileOutputStream

/**
 * Copies a Photo Picker content:// URI into app-private filesDir so it stays readable
 * across app restarts without requiring any broad storage permissions.
 */
fun savePickedImageToInternalStorage(
    context: Context,
    sourceUri: Uri,
    prefix: String
): String? {
    return try {
        val dir = File(context.filesDir, "custom_images").apply { mkdirs() }
        val file = File(dir, "${prefix}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        } ?: return null
        Uri.fromFile(file).toString()
    } catch (_: Exception) {
        sourceUri.toString()
    }
}

fun resolveDefaultDrawableRes(imageKey: String?): Int? {
    return when (imageKey) {
        "hero" -> R.drawable.img_hero_banner_1783283732176
        "ac", "daikin_ac", "samsung_ac" -> R.drawable.img_service_ac_1783283742849
        "fridge", "lg_fridge", "whirlpool_fridge" -> R.drawable.img_service_refrigerator_1783283752071
        "dispenser", "bluestar_dispenser" -> R.drawable.img_service_water_dispenser_1783283763178
        else -> null
    }
}

fun isExternalOrLocalUri(value: String?): Boolean {
    if (value.isNullOrBlank()) return false
    return value.startsWith("file://") ||
        value.startsWith("content://") ||
        value.startsWith("http://") ||
        value.startsWith("https://") ||
        value.startsWith("/")
}

@Composable
fun CatalogImage(
    photoUriOrKey: String?,
    fallbackKey: String? = null,
    fallbackIcon: ImageVector? = null,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    when {
        isExternalOrLocalUri(photoUriOrKey) -> {
            val model = if (photoUriOrKey!!.startsWith("/")) {
                File(photoUriOrKey)
            } else {
                Uri.parse(photoUriOrKey)
            }
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        resolveDefaultDrawableRes(photoUriOrKey ?: fallbackKey) != null -> {
            val resId = resolveDefaultDrawableRes(photoUriOrKey ?: fallbackKey)!!
            Image(
                painter = painterResource(id = resId),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = ContentScale.Crop
            )
        }
        else -> {
            Box(
                modifier = modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F52BA).copy(alpha = 0.18f),
                            Color(0xFF00A4E4).copy(alpha = 0.08f)
                        )
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                if (fallbackIcon != null) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = contentDescription,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }
    }
}
