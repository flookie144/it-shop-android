package com.example.itshopapp.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.itshopapp.data.Product
import com.example.itshopapp.data.productCategories
import com.example.itshopapp.data.sampleProducts
import com.example.itshopapp.ui.theme.ITShopAppTheme
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    products: List<Product> = sampleProducts
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val cartQuantities = remember { mutableStateMapOf<Int, Int>() }
    var showCartDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val filteredProducts = remember(selectedCategory, products) {
        if (selectedCategory == "All") {
            products
        } else {
            products.filter { it.category.equals(selectedCategory, ignoreCase = true) }
        }
    }

    val totalCartItems = cartQuantities.values.sum()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "IT Shop",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "PC Hardware & Gaming Gear",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showCartDialog = true }) {
                        BadgedBox(
                            badge = {
                                if (totalCartItems > 0) {
                                    Badge {
                                        Text(text = totalCartItems.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = ShoppingCartIcon,
                                contentDescription = "ตะกร้าสินค้า"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CategoryFilterBar(
                categories = productCategories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedCategory == "All") {
                        "สินค้าแนะนำทั้งหมด"
                    } else {
                        "หมวดหมู่: $selectedCategory"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${filteredProducts.size} รายการ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredProducts,
                    key = { it.id }
                ) { product ->
                    ProductCard(
                        product = product,
                        quantityInCart = cartQuantities[product.id] ?: 0,
                        onAddToCart = {
                            val nextQty = (cartQuantities[product.id] ?: 0) + 1
                            cartQuantities[product.id] = nextQty
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = "เพิ่ม ${product.name} ลงตะกร้าแล้ว (จำนวน $nextQty)",
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    if (showCartDialog) {
        CartSummaryDialog(
            products = products,
            cartQuantities = cartQuantities,
            onClearCart = {
                cartQuantities.clear()
                showCartDialog = false
            },
            onDismiss = { showCartDialog = false }
        )
    }
}

@Composable
private fun CategoryFilterBar(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val selected = category == selectedCategory
            FilterChip(
                selected = selected,
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = category,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            imageVector = CheckIcon,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                } else {
                    null
                },
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    quantityInCart: Int,
    onAddToCart: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(category = product.category)

                if (quantityInCart > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ในตะกร้า $quantityInCart",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = product.spec,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ราคา",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatBaht(product.price),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onAddToCart,
                    modifier = Modifier.semantics {
                        contentDescription = "เพิ่ม ${product.name} ลงตะกร้า"
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = AddShoppingCartIcon,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "เพิ่มลงตะกร้า",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBadge(category: String) {
    val (containerColor, contentColor) = when (category.uppercase()) {
        "CPU" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "GPU" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        "RAM" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CartSummaryDialog(
    products: List<Product>,
    cartQuantities: Map<Int, Int>,
    onClearCart: () -> Unit,
    onDismiss: () -> Unit
) {
    val itemsInCart = products.mapNotNull { product ->
        val qty = cartQuantities[product.id] ?: 0
        if (qty > 0) product to qty else null
    }
    val totalPrice = itemsInCart.sumOf { (product, qty) -> product.price * qty }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "ตะกร้าสินค้า",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (itemsInCart.isEmpty()) {
                Text(
                    text = "ยังไม่มีสินค้าในตะกร้า กด \"เพิ่มลงตะกร้า\" เพื่อเลือกซื้อสินค้าไอทีได้เลย",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsInCart.forEach { (product, qty) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "x$qty • ${formatBaht(product.price)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatBaht(product.price * qty),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ยอดรวมทั้งหมด",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatBaht(totalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ปิด")
            }
        },
        dismissButton = {
            if (itemsInCart.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Text(
                        text = "ล้างตะกร้า",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    )
}

private fun formatBaht(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return "฿${formatter.format(amount)}"
}

private val ShoppingCartIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "ShoppingCart",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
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

private val AddShoppingCartIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "AddShoppingCart",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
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
            lineTo(19.41f, 4f)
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

private val CheckIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Check",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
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

@Preview(name = "IT Shop Home", showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    ITShopAppTheme(dynamicColor = false) {
        HomeScreen()
    }
}
