package com.example.itshopapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import java.text.NumberFormat
import java.util.Locale

fun formatBaht(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "฿${formatter.format(amount)}"
}

@Composable
fun ProductImage(
    imageUrl: String,
    contentDescription: String,
    category: String,
    modifier: Modifier = Modifier,
    placeholderBackgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val trimmedUrl = imageUrl.trim()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(placeholderBackgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        if (trimmedUrl.isEmpty()) {
            ProductImagePlaceholder(
                category = category,
                backgroundColor = placeholderBackgroundColor,
            )
        } else {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(trimmedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            strokeWidth = 2.5.dp,
                        )
                    }
                },
                error = {
                    ProductImagePlaceholder(
                        category = category,
                        backgroundColor = placeholderBackgroundColor,
                    )
                },
            )
        }
    }
}

@Composable
fun ProductImagePlaceholder(
    category: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = HardwarePlaceholderIcon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(34.dp),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = category.ifBlank { "IT Hardware" },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun CategoryBadge(
    category: String,
    modifier: Modifier = Modifier,
) {
    val (containerColor, contentColor) = when (category.uppercase()) {
        "CPU" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "GPU" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "RAM" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

val ShoppingCartIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ShoppingCart",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 18f)
            curveTo(5.9f, 18f, 5.01f, 18.9f, 5.01f, 20f)
            reflectiveCurveTo(5.9f, 22f, 7f, 22f)
            reflectiveCurveTo(9f, 21.1f, 9f, 20f)
            reflectiveCurveTo(8.1f, 18f, 7f, 18f)
            close()
            moveTo(1f, 2f)
            verticalLineTo(4f)
            horizontalLineTo(3f)
            lineTo(6.6f, 11.59f)
            lineTo(5.25f, 14.04f)
            curveTo(5.09f, 14.32f, 5f, 14.65f, 5f, 15f)
            curveTo(5f, 16.1f, 5.9f, 17f, 7f, 17f)
            horizontalLineTo(19f)
            verticalLineTo(15f)
            horizontalLineTo(7.42f)
            curveTo(7.28f, 15f, 7.17f, 14.89f, 7.17f, 14.75f)
            lineTo(7.2f, 14.63f)
            lineTo(8.1f, 13f)
            horizontalLineTo(15.55f)
            curveTo(16.3f, 13f, 16.96f, 12.59f, 17.3f, 11.97f)
            lineTo(20.88f, 5.48f)
            curveTo(20.96f, 5.34f, 21f, 5.17f, 21f, 5f)
            curveTo(21f, 4.45f, 20.55f, 4f, 20f, 4f)
            horizontalLineTo(5.21f)
            lineTo(4.27f, 2f)
            horizontalLineTo(1f)
            close()
            moveTo(17f, 18f)
            curveTo(15.9f, 18f, 15.01f, 18.9f, 15.01f, 20f)
            reflectiveCurveTo(15.9f, 22f, 17f, 22f)
            reflectiveCurveTo(19f, 21.1f, 19f, 20f)
            reflectiveCurveTo(18.1f, 18f, 17f, 18f)
            close()
        }
    }.build()
}

val AddShoppingCartIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "AddShoppingCart",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11f, 9f)
            horizontalLineTo(13f)
            verticalLineTo(6f)
            horizontalLineTo(16f)
            verticalLineTo(4f)
            horizontalLineTo(13f)
            verticalLineTo(1f)
            horizontalLineTo(11f)
            verticalLineTo(4f)
            horizontalLineTo(8f)
            verticalLineTo(6f)
            horizontalLineTo(11f)
            verticalLineTo(9f)
            close()
            moveTo(7f, 18f)
            curveTo(5.9f, 18f, 5.01f, 18.9f, 5.01f, 20f)
            reflectiveCurveTo(5.9f, 22f, 7f, 22f)
            reflectiveCurveTo(9f, 21.1f, 9f, 20f)
            reflectiveCurveTo(8.1f, 18f, 7f, 18f)
            close()
            moveTo(17f, 18f)
            curveTo(15.9f, 18f, 15.01f, 18.9f, 15.01f, 20f)
            reflectiveCurveTo(15.9f, 22f, 17f, 22f)
            reflectiveCurveTo(19f, 21.1f, 19f, 20f)
            reflectiveCurveTo(18.1f, 18f, 17f, 18f)
            close()
            moveTo(7.17f, 14.75f)
            lineTo(7.2f, 14.63f)
            lineTo(8.1f, 13f)
            horizontalLineTo(15.55f)
            curveTo(16.3f, 13f, 16.96f, 12.59f, 17.3f, 11.97f)
            lineTo(21.16f, 4.96f)
            lineTo(19.42f, 4f)
            lineTo(18.31f, 6f)
            lineTo(15.55f, 11f)
            horizontalLineTo(8.53f)
            lineTo(8.4f, 10.73f)
            lineTo(6.16f, 6f)
            lineTo(5.21f, 4f)
            lineTo(4.27f, 2f)
            horizontalLineTo(1f)
            verticalLineTo(4f)
            horizontalLineTo(3f)
            lineTo(6.6f, 11.59f)
            lineTo(5.25f, 14.04f)
            curveTo(5.09f, 14.32f, 5f, 14.65f, 5f, 15f)
            curveTo(5f, 16.1f, 5.9f, 17f, 7f, 17f)
            horizontalLineTo(19f)
            verticalLineTo(15f)
            horizontalLineTo(7.42f)
            curveTo(7.29f, 15f, 7.17f, 14.89f, 7.17f, 14.75f)
            close()
        }
    }.build()
}

val CheckIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Check",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9f, 16.17f)
            lineTo(4.83f, 12f)
            lineTo(3.41f, 13.41f)
            lineTo(9f, 19f)
            lineTo(21f, 7f)
            lineTo(19.59f, 5.59f)
            close()
        }
    }.build()
}

val LogoutIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Logout",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(17f, 7f)
            lineTo(15.59f, 8.41f)
            lineTo(18.17f, 11f)
            horizontalLineTo(8f)
            verticalLineTo(13f)
            horizontalLineTo(18.17f)
            lineTo(15.59f, 15.58f)
            lineTo(17f, 17f)
            lineTo(22f, 12f)
            close()
            moveTo(4f, 5f)
            horizontalLineTo(12f)
            verticalLineTo(3f)
            horizontalLineTo(4f)
            curveTo(2.9f, 3f, 2f, 3.9f, 2f, 5f)
            verticalLineTo(19f)
            curveTo(2f, 20.1f, 2.9f, 21f, 4f, 21f)
            horizontalLineTo(12f)
            verticalLineTo(19f)
            horizontalLineTo(4f)
            verticalLineTo(5f)
            close()
        }
    }.build()
}

val SearchIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Search",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15.5f, 14f)
            horizontalLineTo(14.71f)
            lineTo(14.43f, 13.73f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveTo(11.11f, 16f, 12.59f, 15.41f, 13.73f, 14.43f)
            lineTo(14f, 14.71f)
            verticalLineTo(15.5f)
            lineTo(19f, 20.49f)
            lineTo(20.49f, 19f)
            lineTo(15.5f, 14f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
    }.build()
}

val DeleteIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Delete",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 19f)
            curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
            horizontalLineTo(16f)
            curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
            verticalLineTo(7f)
            horizontalLineTo(6f)
            verticalLineTo(19f)
            close()
            moveTo(19f, 4f)
            horizontalLineTo(15.5f)
            lineTo(14.5f, 3f)
            horizontalLineTo(9.5f)
            lineTo(8.5f, 4f)
            horizontalLineTo(5f)
            verticalLineTo(6f)
            horizontalLineTo(19f)
            verticalLineTo(4f)
            close()
        }
    }.build()
}

val AddIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Add",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 13f)
            horizontalLineTo(13f)
            verticalLineTo(19f)
            horizontalLineTo(11f)
            verticalLineTo(13f)
            horizontalLineTo(5f)
            verticalLineTo(11f)
            horizontalLineTo(11f)
            verticalLineTo(5f)
            horizontalLineTo(13f)
            verticalLineTo(11f)
            horizontalLineTo(19f)
            verticalLineTo(13f)
            close()
        }
    }.build()
}

val CloseIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Close",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(19f, 6.41f)
            lineTo(17.59f, 5f)
            lineTo(12f, 10.59f)
            lineTo(6.41f, 5f)
            lineTo(5f, 6.41f)
            lineTo(10.59f, 12f)
            lineTo(5f, 17.59f)
            lineTo(6.41f, 19f)
            lineTo(12f, 13.41f)
            lineTo(17.59f, 19f)
            lineTo(19f, 17.59f)
            lineTo(13.41f, 12f)
            close()
        }
    }.build()
}

val HardwarePlaceholderIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Memory",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(15f, 9f)
            horizontalLineTo(9f)
            verticalLineTo(15f)
            horizontalLineTo(15f)
            verticalLineTo(9f)
            close()
            moveTo(13f, 13f)
            horizontalLineTo(11f)
            verticalLineTo(11f)
            horizontalLineTo(13f)
            verticalLineTo(13f)
            close()
            moveTo(21f, 11f)
            verticalLineTo(9f)
            horizontalLineTo(19f)
            verticalLineTo(7f)
            curveTo(19f, 5.9f, 18.1f, 5f, 17f, 5f)
            horizontalLineTo(15f)
            verticalLineTo(3f)
            horizontalLineTo(13f)
            verticalLineTo(5f)
            horizontalLineTo(11f)
            verticalLineTo(3f)
            horizontalLineTo(9f)
            verticalLineTo(5f)
            horizontalLineTo(7f)
            curveTo(5.9f, 5f, 5f, 5.9f, 5f, 7f)
            verticalLineTo(9f)
            horizontalLineTo(3f)
            verticalLineTo(11f)
            horizontalLineTo(5f)
            verticalLineTo(13f)
            horizontalLineTo(3f)
            verticalLineTo(15f)
            horizontalLineTo(5f)
            verticalLineTo(17f)
            curveTo(5f, 18.1f, 5.9f, 19f, 7f, 19f)
            horizontalLineTo(9f)
            verticalLineTo(21f)
            horizontalLineTo(11f)
            verticalLineTo(19f)
            horizontalLineTo(13f)
            verticalLineTo(21f)
            horizontalLineTo(15f)
            verticalLineTo(19f)
            horizontalLineTo(17f)
            curveTo(18.1f, 19f, 19f, 18.1f, 19f, 17f)
            verticalLineTo(15f)
            horizontalLineTo(21f)
            verticalLineTo(13f)
            horizontalLineTo(19f)
            verticalLineTo(11f)
            horizontalLineTo(21f)
            close()
            moveTo(17f, 17f)
            horizontalLineTo(7f)
            verticalLineTo(7f)
            horizontalLineTo(17f)
            verticalLineTo(17f)
            close()
        }
    }.build()
}

val ArrowBackIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ArrowBack",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 11f)
            horizontalLineTo(7.83f)
            lineTo(13.42f, 5.41f)
            lineTo(12f, 4f)
            lineTo(4f, 12f)
            lineTo(12f, 20f)
            lineTo(13.41f, 18.59f)
            lineTo(7.83f, 13f)
            horizontalLineTo(20f)
            verticalLineTo(11f)
            close()
        }
    }.build()
}

val GalleryIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PhotoLibrary",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(22f, 16f)
            verticalLineTo(4f)
            curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
            horizontalLineTo(8f)
            curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f)
            verticalLineTo(16f)
            curveTo(6f, 17.1f, 6.9f, 18f, 8f, 18f)
            horizontalLineTo(20f)
            curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f)
            close()
            moveTo(11f, 12f)
            lineTo(13.03f, 14.71f)
            lineTo(16f, 11f)
            lineTo(20f, 16f)
            horizontalLineTo(8f)
            lineTo(11f, 12f)
            close()
            moveTo(2f, 6f)
            verticalLineTo(20f)
            curveTo(2f, 21.1f, 2.9f, 22f, 4f, 22f)
            horizontalLineTo(18f)
            verticalLineTo(20f)
            horizontalLineTo(4f)
            verticalLineTo(6f)
            horizontalLineTo(2f)
            close()
        }
    }.build()
}

val HomeIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Home",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(10f, 20f)
            verticalLineTo(14f)
            horizontalLineTo(14f)
            verticalLineTo(20f)
            horizontalLineTo(19f)
            verticalLineTo(12f)
            horizontalLineTo(22f)
            lineTo(12f, 3f)
            lineTo(2f, 12f)
            horizontalLineTo(5f)
            verticalLineTo(20f)
            close()
        }
    }.build()
}

val CategoryGridIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Category",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2f)
            lineTo(6.5f, 11f)
            horizontalLineTo(17.5f)
            close()
            moveTo(17.5f, 13f)
            curveTo(15.01f, 13f, 13f, 15.01f, 13f, 17.5f)
            reflectiveCurveTo(15.01f, 22f, 17.5f, 22f)
            reflectiveCurveTo(22f, 19.99f, 22f, 17.5f)
            reflectiveCurveTo(19.99f, 13f, 17.5f, 13f)
            close()
            moveTo(3f, 21.5f)
            horizontalLineTo(11f)
            verticalLineTo(13.5f)
            horizontalLineTo(3f)
            verticalLineTo(21.5f)
            close()
        }
    }.build()
}

val ChatIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Chat",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 2f)
            horizontalLineTo(4f)
            curveTo(2.9f, 2f, 2f, 2.9f, 2f, 4f)
            verticalLineTo(22f)
            lineTo(6f, 18f)
            horizontalLineTo(20f)
            curveTo(21.1f, 18f, 22f, 17.1f, 22f, 16f)
            verticalLineTo(4f)
            curveTo(22f, 2.9f, 21.1f, 2f, 20f, 2f)
            close()
        }
    }.build()
}

val AccountIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Person",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 12f)
            curveTo(14.21f, 12f, 16f, 10.21f, 16f, 8f)
            reflectiveCurveTo(14.21f, 4f, 12f, 4f)
            reflectiveCurveTo(8f, 5.79f, 8f, 8f)
            reflectiveCurveTo(9.79f, 12f, 12f, 12f)
            close()
            moveTo(12f, 14f)
            curveTo(9.33f, 14f, 4f, 15.34f, 4f, 18f)
            verticalLineTo(20f)
            horizontalLineTo(20f)
            verticalLineTo(18f)
            curveTo(20f, 15.34f, 14.67f, 14f, 12f, 14f)
            close()
        }
    }.build()
}

val StarIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Star",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineTo(16.54f, 13.97f)
            lineTo(22f, 9.24f)
            lineTo(14.81f, 8.63f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineTo(7.46f, 13.97f)
            lineTo(5.82f, 21f)
            close()
        }
    }.build()
}

val BoltIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Bolt",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11f, 21f)
            horizontalLineTo(10f)
            lineTo(11f, 14f)
            horizontalLineTo(7.5f)
            curveTo(6.92f, 14f, 6.72f, 13.68f, 6.95f, 13.18f)
            lineTo(12.2f, 3f)
            horizontalLineTo(13f)
            lineTo(12f, 10f)
            horizontalLineTo(15.5f)
            curveTo(16.09f, 10f, 16.29f, 10.33f, 16.03f, 10.83f)
            lineTo(11f, 21f)
            close()
        }
    }.build()
}
