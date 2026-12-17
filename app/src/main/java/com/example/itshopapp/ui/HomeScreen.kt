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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.itshopapp.data.ITShopRepository
import com.example.itshopapp.data.Product
import com.example.itshopapp.data.User
import com.example.itshopapp.data.productCategories
import com.example.itshopapp.ui.theme.ITShopAppTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    products: List<Product> = ITShopRepository.products,
    cartQuantities: Map<Int, Int> = ITShopRepository.cartQuantities,
    currentUser: User? = null,
    onLoginClick: () -> Unit = {},
    onLogout: () -> Unit = {},
    onRequireLoginForCheckout: () -> Unit = onLoginClick,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showCartDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val trimmedQuery = searchQuery.trim()
    val filteredProducts = remember(selectedCategory, trimmedQuery, products.toList()) {
        products.filter { product ->
            val matchesCategory = selectedCategory == "All" ||
                product.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = trimmedQuery.isEmpty() ||
                product.name.contains(trimmedQuery, ignoreCase = true) ||
                product.spec.contains(trimmedQuery, ignoreCase = true) ||
                product.category.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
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
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (currentUser != null) {
                                "${currentUser.name} (${currentUser.email})"
                            } else {
                                "โหมดผู้เยี่ยมชม (Guest)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                            },
                        ) {
                            Icon(
                                imageVector = ShoppingCartIcon,
                                contentDescription = "ตะกร้าสินค้า",
                            )
                        }
                    }

                    if (currentUser == null) {
                        FilledTonalButton(
                            onClick = onLoginClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.padding(end = 8.dp),
                        ) {
                            Text(
                                text = "เข้าสู่ระบบ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    } else {
                        IconButton(onClick = onLogout) {
                            Icon(
                                imageVector = LogoutIcon,
                                contentDescription = "ออกจากระบบ",
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ค้นหาสินค้า เช่น RTX, Core i7, DDR5...") },
                leadingIcon = {
                    Icon(
                        imageVector = SearchIcon,
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = CloseIcon,
                                contentDescription = "ล้างคำค้นหา",
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
            )

            CategoryFilterBar(
                categories = productCategories,
                selectedCategory = selectedCategory,
                onCategorySelected = { selectedCategory = it },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (selectedCategory == "All") {
                        "สินค้าแนะนำทั้งหมด"
                    } else {
                        "หมวดหมู่: $selectedCategory"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${filteredProducts.size} รายการ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (filteredProducts.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "ไม่พบสินค้าที่ตรงกับเงื่อนไข",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ลองเปลี่ยนคำค้นหาหรือเลือกหมวดหมู่ All เพื่อดูสินค้าทั้งหมด",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = filteredProducts,
                        key = { it.id },
                    ) { product ->
                        ProductCard(
                            product = product,
                            quantityInCart = cartQuantities[product.id] ?: 0,
                            onAddToCart = {
                                val nextQty = ITShopRepository.addToCart(product.id)
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(
                                        message = "เพิ่ม ${product.name} ลงตะกร้าแล้ว (จำนวน $nextQty)",
                                        duration = SnackbarDuration.Short,
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showCartDialog) {
        CartSummaryDialog(
            products = products,
            cartQuantities = cartQuantities,
            isLoggedIn = currentUser != null,
            onPlaceOrder = { summary, total ->
                if (currentUser == null) {
                    showCartDialog = false
                    onRequireLoginForCheckout()
                } else {
                    ITShopRepository.addOrder(
                        customerEmail = currentUser.email,
                        itemsSummary = summary,
                        totalAmount = total,
                    )
                    ITShopRepository.clearCart()
                    showCartDialog = false
                    coroutineScope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = "ส่งคำสั่งซื้อเรียบร้อยแล้ว (${formatBaht(total)})",
                            duration = SnackbarDuration.Short,
                        )
                    }
                }
            },
            onClearCart = {
                ITShopRepository.clearCart()
                showCartDialog = false
            },
            onDismiss = { showCartDialog = false },
        )
    }
}

@Composable
private fun CategoryFilterBar(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories) { category ->
            val selected = category == selectedCategory
            FilterChip(
                selected = selected,
                onClick = { onCategorySelected(category) },
                label = {
                    Text(
                        text = category,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    )
                },
                leadingIcon = if (selected) {
                    {
                        Icon(
                            imageVector = CheckIcon,
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    quantityInCart: Int,
    onAddToCart: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        onClick = { expanded = !expanded },
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            ProductImage(
                imageUrl = product.imageUrl,
                contentDescription = product.name,
                category = product.category,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryBadge(category = product.category)

                if (quantityInCart > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "ในตะกร้า $quantityInCart",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = product.spec,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "ราคา",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatBaht(product.price),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Button(
                    onClick = onAddToCart,
                    modifier = Modifier.semantics {
                        contentDescription = "เพิ่ม ${product.name} ลงตะกร้า"
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Icon(
                        imageVector = AddShoppingCartIcon,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "เพิ่มลงตะกร้า",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CartSummaryDialog(
    products: List<Product>,
    cartQuantities: Map<Int, Int>,
    isLoggedIn: Boolean,
    onPlaceOrder: (summary: String, totalAmount: Int) -> Unit,
    onClearCart: () -> Unit,
    onDismiss: () -> Unit,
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
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            if (itemsInCart.isEmpty()) {
                Text(
                    text = "ยังไม่มีสินค้าในตะกร้า กด \"เพิ่มลงตะกร้า\" เพื่อเลือกซื้อสินค้าไอทีได้เลย",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsInCart.forEach { (product, qty) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "x$qty • ${formatBaht(product.price)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = formatBaht(product.price * qty),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "ยอดรวมทั้งหมด",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = formatBaht(totalPrice),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (!isLoggedIn) {
                        Text(
                            text = "* กรุณาเข้าสู่ระบบเพื่อยืนยันคำสั่งซื้อ (สินค้าในตะกร้าจะถูกเก็บไว้)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (itemsInCart.isNotEmpty()) {
                Button(
                    onClick = {
                        val summary = itemsInCart.joinToString(", ") { (product, qty) ->
                            "${product.name} x$qty"
                        }
                        onPlaceOrder(summary, totalPrice)
                    },
                ) {
                    Text("สั่งซื้อ")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("ปิด")
                }
            }
        },
        dismissButton = {
            if (itemsInCart.isNotEmpty()) {
                Row {
                    TextButton(onClick = onClearCart) {
                        Text(
                            text = "ล้างตะกร้า",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    TextButton(onClick = onDismiss) {
                        Text("ปิด")
                    }
                }
            }
        },
    )
}

@Preview(name = "IT Shop Guest Home", showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    ITShopAppTheme(dynamicColor = false) {
        HomeScreen()
    }
}
