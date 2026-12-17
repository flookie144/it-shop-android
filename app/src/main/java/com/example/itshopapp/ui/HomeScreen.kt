package com.example.itshopapp.ui

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.itshopapp.data.ITShopRepository
import com.example.itshopapp.data.Product
import com.example.itshopapp.data.User
import com.example.itshopapp.ui.theme.ITShopAppTheme
import com.example.itshopapp.ui.theme.InkBlack
import com.example.itshopapp.ui.theme.LightBackground
import com.example.itshopapp.ui.theme.LightGrayBorder
import com.example.itshopapp.ui.theme.LightGrayCanvas
import com.example.itshopapp.ui.theme.LightSlateContainer
import com.example.itshopapp.ui.theme.LightSurface
import com.example.itshopapp.ui.theme.MutedGray
import com.example.itshopapp.ui.theme.RedDarkText
import com.example.itshopapp.ui.theme.RedPrimary
import com.example.itshopapp.ui.theme.RedSoftContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

private val FreeShipTeal = Color(0xFF0D9488)
private val FreeShipBg = Color(0xFFCCFBF1)
private val OfficialAmber = Color(0xFFB45309)
private val OfficialBg = Color(0xFFFEF3C7)
private val StarGold = Color(0xFFF59E0B)

private val homeFilterChips = listOf(
    "ทั้งหมด",
    "ซีพียู",
    "การ์ดจอ",
    "แรม",
    "คอมพิวเตอร์",
    "อุปกรณ์เสริม",
)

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
    var selectedBottomTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedChip by remember { mutableStateOf("ทั้งหมด") }
    var couponsCollected by remember { mutableStateOf(false) }
    var selectedProductForDetail by remember { mutableStateOf<Product?>(null) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        val window = (LocalContext.current as? Activity)?.window
        DisposableEffect(window) {
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = true
            }
            onDispose {}
        }
    }

    // Countdown starting at 09:51:33 (35,493 seconds)
    var flashSaleRemainingSeconds by remember { mutableIntStateOf(9 * 3600 + 51 * 60 + 33) }
    LaunchedEffect(Unit) {
        while (flashSaleRemainingSeconds > 0) {
            delay(1.seconds)
            flashSaleRemainingSeconds -= 1
        }
    }

    LaunchedEffect(currentUser) {
        if (currentUser == null && selectedBottomTab == 4) {
            selectedBottomTab = 0
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val totalCartItems = cartQuantities.values.sum()

    val trimmedQuery = searchQuery.trim()
    val filteredProducts = remember(selectedChip, trimmedQuery, products.toList()) {
        products.filter { product ->
            val matchesChip = when (selectedChip) {
                "ทั้งหมด" -> true
                "ซีพียู" -> product.category.equals("CPU", ignoreCase = true) ||
                    product.name.contains("Core", ignoreCase = true) ||
                    product.name.contains("Ryzen", ignoreCase = true)
                "การ์ดจอ" -> product.category.equals("GPU", ignoreCase = true) ||
                    product.name.contains("RTX", ignoreCase = true) ||
                    product.name.contains("RX", ignoreCase = true)
                "แรม" -> product.category.equals("RAM", ignoreCase = true) ||
                    product.name.contains("DDR", ignoreCase = true)
                "คอมพิวเตอร์" -> product.category.uppercase() in setOf("CPU", "GPU", "RAM", "STORAGE")
                "อุปกรณ์เสริม" -> product.category.equals("Gear", ignoreCase = true)
                else -> product.category.equals(selectedChip, ignoreCase = true)
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                product.name.contains(trimmedQuery, ignoreCase = true) ||
                product.spec.contains(trimmedQuery, ignoreCase = true) ||
                product.category.contains(trimmedQuery, ignoreCase = true)
            matchesChip && matchesQuery
        }
    }

    fun showQuickMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    fun addProductToCart(product: Product) {
        val nextQty = ITShopRepository.addToCart(product.id)
        showQuickMessage("เพิ่ม ${product.name} ลงรถเข็นแล้ว (จำนวน $nextQty)")
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = LightGrayCanvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            HomeBottomNavigationBar(
                selectedTab = selectedBottomTab,
                totalCartItems = totalCartItems,
                isLoggedIn = currentUser != null,
                onTabSelected = { index ->
                    if (index == 4 && currentUser == null) {
                        onLoginClick()
                    } else {
                        selectedBottomTab = index
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (selectedBottomTab) {
                0 -> HomeFeedContent(
                    products = products,
                    filteredProducts = filteredProducts,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedChip = selectedChip,
                    onChipSelected = { selectedChip = it },
                    couponsCollected = couponsCollected,
                    onCollectAllCoupons = {
                        couponsCollected = true
                        showQuickMessage("เก็บคูปองส่วนลดทั้งหมดแล้ว!")
                    },
                    flashSaleSeconds = flashSaleRemainingSeconds,
                    currentUser = currentUser,
                    onLoginClick = onLoginClick,
                    onLogout = onLogout,
                    onProductClick = { selectedProductForDetail = it },
                    onAddToCart = ::addProductToCart,
                )

                1 -> CategoryBrowserTab(
                    products = products,
                    onSelectChipAndBrowse = { chip ->
                        selectedChip = chip
                        selectedBottomTab = 0
                    },
                )

                2 -> MessagesInboxTab()

                3 -> CartTabContent(
                    products = products,
                    cartQuantities = cartQuantities,
                    currentUser = currentUser,
                    onIncrement = { ITShopRepository.addToCart(it.id) },
                    onDecrement = { ITShopRepository.decrementFromCart(it.id) },
                    onRemove = { ITShopRepository.removeFromCart(it.id) },
                    onClearCart = { ITShopRepository.clearCart() },
                    onCheckoutClick = { summary, total ->
                        if (currentUser == null) {
                            onRequireLoginForCheckout()
                        } else {
                            ITShopRepository.addOrder(
                                customerEmail = currentUser.email,
                                itemsSummary = summary,
                                totalAmount = total,
                            )
                            ITShopRepository.clearCart()
                            showQuickMessage("ส่งคำสั่งซื้อเรียบร้อยแล้ว (${formatBaht(total)})")
                        }
                    },
                    onBrowseProducts = { selectedBottomTab = 0 },
                )

                4 -> AccountProfileTab(
                    user = currentUser,
                    orderCount = ITShopRepository.orders.count {
                        it.customerEmail.equals(currentUser?.email, ignoreCase = true)
                    },
                    onLoginClick = onLoginClick,
                    onLogout = {
                        selectedBottomTab = 0
                        onLogout()
                    },
                )
            }
        }
    }

    val detailProduct = selectedProductForDetail
    if (detailProduct != null) {
        ProductDetailDialog(
            product = detailProduct,
            onAddToCart = {
                addProductToCart(detailProduct)
                selectedProductForDetail = null
            },
            onDismiss = { selectedProductForDetail = null },
        )
    }
}

@Composable
private fun HomeFeedContent(
    products: List<Product>,
    filteredProducts: List<Product>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedChip: String,
    onChipSelected: (String) -> Unit,
    couponsCollected: Boolean,
    onCollectAllCoupons: () -> Unit,
    flashSaleSeconds: Int,
    currentUser: User?,
    onLoginClick: () -> Unit,
    onLogout: () -> Unit,
    onProductClick: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val flashSaleItems = remember(products.toList()) {
        products.sortedByDescending { it.discountPercent }.take(4)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayCanvas),
    ) {
        // White Edge-to-Edge Header: background paints under Status Bar, single statusBarsPadding below it
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightSurface)
                .statusBarsPadding()
                .padding(top = 8.dp, bottom = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = RedPrimary,
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "IT",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "IT Shop",
                        color = InkBlack,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = LightSlateContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = currentUser?.name ?: "Guest",
                            color = MutedGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }

                if (currentUser == null) {
                    Surface(
                        onClick = onLoginClick,
                        color = RedSoftContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, RedPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.semantics {
                            contentDescription = "เข้าสู่ระบบบัญชี IT Shop"
                        },
                    ) {
                        Text(
                            text = "เข้าสู่ระบบ",
                            color = RedDarkText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                } else {
                    Surface(
                        onClick = onLogout,
                        color = LightSlateContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, LightGrayBorder),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Icon(
                                imageVector = LogoutIcon,
                                contentDescription = "ออกจากระบบ",
                                tint = InkBlack,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Logout",
                                color = InkBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Red-bordered Search Box with right "ค้นหา" button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(LightBackground)
                    .border(1.5.dp, RedPrimary, RoundedCornerShape(22.dp))
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = SearchIcon,
                    contentDescription = null,
                    tint = MutedGray,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "ค้นหา RTX 4070, Core i7, RAM...",
                            color = MutedGray,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = InkBlack,
                            fontSize = 13.sp,
                        ),
                        cursorBrush = SolidColor(RedPrimary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = { keyboardController?.hide() },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = CloseIcon,
                            contentDescription = "ล้างคำค้นหา",
                            tint = MutedGray,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Surface(
                    onClick = { keyboardController?.hide() },
                    color = RedPrimary,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Text(
                            text = "ค้นหา",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Category / Keyword Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(homeFilterChips) { chip ->
                    val selected = chip == selectedChip
                    Surface(
                        onClick = { onChipSelected(chip) },
                        color = if (selected) RedPrimary else LightSlateContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = if (selected) null else BorderStroke(1.dp, LightGrayBorder),
                    ) {
                        Text(
                            text = chip,
                            color = if (selected) Color.White else InkBlack,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = LightGrayBorder, thickness = 1.dp)

        // Scrollable Body: Coupons -> Flash Sale -> 2-Column Product Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                CouponBannerStrip(
                    collected = couponsCollected,
                    onCollectAll = onCollectAllCoupons,
                )
            }

            if (flashSaleItems.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    FlashSaleSection(
                        items = flashSaleItems,
                        remainingSeconds = flashSaleSeconds,
                        onProductClick = onProductClick,
                    )
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (selectedChip == "ทั้งหมด") {
                            "สินค้าแนะนำสำหรับคุณ"
                        } else {
                            "หมวดหมู่: $selectedChip"
                        },
                        color = InkBlack,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${filteredProducts.size} รายการ",
                        color = MutedGray,
                        fontSize = 12.sp,
                    )
                }
            }

            if (filteredProducts.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        color = LightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LightGrayBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "ไม่พบสินค้าที่ตรงกับคำค้นหา",
                                color = InkBlack,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ลองเปลี่ยนคำค้นหาหรือเลือก \"ทั้งหมด\"",
                                color = MutedGray,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredProducts,
                    key = { it.id },
                ) { product ->
                    GridProductCard(
                        product = product,
                        onCardClick = { onProductClick(product) },
                        onAddToCart = { onAddToCart(product) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CouponBannerStrip(
    collected: Boolean,
    onCollectAll: () -> Unit,
) {
    Surface(
        color = LightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LightGrayBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "คูปองส่วนลดสำหรับคุณ",
                    color = InkBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    onClick = { if (!collected) onCollectAll() },
                    color = if (collected) LightSlateContainer else RedPrimary,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = if (collected) "เก็บแล้ว ✓" else "เก็บทั้งหมด",
                        color = if (collected) MutedGray else Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CouponCard(
                    discountTitle = "ลด ฿500",
                    condition = "ขั้นต่ำ ฿5,000",
                    accentColor = RedPrimary,
                    tintColor = RedSoftContainer.copy(alpha = 0.55f),
                    collected = collected,
                    modifier = Modifier.weight(1f),
                )
                CouponCard(
                    discountTitle = "ส่งฟรี ฿0",
                    condition = "ไม่มีขั้นต่ำ",
                    accentColor = FreeShipTeal,
                    tintColor = FreeShipBg.copy(alpha = 0.55f),
                    collected = collected,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CouponCard(
    discountTitle: String,
    condition: String,
    accentColor: Color,
    tintColor: Color,
    collected: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = tintColor,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = discountTitle,
                    color = accentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = condition,
                    color = MutedGray,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = if (collected) "พร้อมใช้" else "คูปอง",
                color = accentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun FlashSaleSection(
    items: List<Product>,
    remainingSeconds: Int,
    onProductClick: (Product) -> Unit,
) {
    val hours = remainingSeconds / 3600
    val minutes = (remainingSeconds % 3600) / 60
    val seconds = remainingSeconds % 60

    Surface(
        color = LightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LightGrayBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = BoltIcon,
                        contentDescription = null,
                        tint = RedPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Flash Sale",
                        color = RedPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TimerBox(String.format(Locale.US, "%02d", hours))
                    Text(":", color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    TimerBox(String.format(Locale.US, "%02d", minutes))
                    Text(":", color = InkBlack, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    TimerBox(String.format(Locale.US, "%02d", seconds))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items, key = { "flash-${it.id}" }) { product ->
                    val stockLeft = ((product.id * 3) % 7) + 2
                    val stockFraction = (stockLeft / 10f).coerceIn(0.25f, 0.9f)
                    Surface(
                        onClick = { onProductClick(product) },
                        color = LightSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LightGrayBorder),
                        modifier = Modifier.width(136.dp),
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box {
                                ProductImage(
                                    imageUrl = product.imageUrl,
                                    contentDescription = product.name,
                                    category = product.category,
                                    placeholderBackgroundColor = LightSlateContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(96.dp),
                                )
                                if (product.discountPercent > 0) {
                                    Surface(
                                        color = RedPrimary,
                                        shape = RoundedCornerShape(bottomEnd = 8.dp, topStart = 8.dp),
                                        modifier = Modifier.align(Alignment.TopStart),
                                    ) {
                                        Text(
                                            text = "-${product.discountPercent}%",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = product.name,
                                color = InkBlack,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = formatBaht(product.price),
                                color = RedPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(RedSoftContainer),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(stockFraction)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(RedPrimary),
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "เหลือ $stockLeft ชิ้น",
                                color = RedPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimerBox(value: String) {
    Surface(
        color = RedPrimary,
        shape = RoundedCornerShape(4.dp),
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun GridProductCard(
    product: Product,
    onCardClick: () -> Unit,
    onAddToCart: () -> Unit,
) {
    val reviewCount = (product.soldCount / 3).coerceAtLeast(15)

    Surface(
        onClick = onCardClick,
        color = LightSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LightGrayBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box {
                ProductImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.name,
                    category = product.category,
                    placeholderBackgroundColor = LightSlateContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(144.dp)
                        .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)),
                )

                if (product.discountPercent > 0) {
                    Surface(
                        color = RedPrimary,
                        shape = RoundedCornerShape(bottomStart = 8.dp),
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SmallTag(
                        text = "Official",
                        textColor = OfficialAmber,
                        bgColor = OfficialBg,
                    )
                    SmallTag(
                        text = "ส่งฟรี",
                        textColor = FreeShipTeal,
                        bgColor = FreeShipBg,
                    )
                    if (product.discountPercent >= 20) {
                        SmallTag(
                            text = "Flash",
                            textColor = RedDarkText,
                            bgColor = RedSoftContainer,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = product.name,
                    color = InkBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = formatBaht(product.price),
                    color = RedPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = StarIcon,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.1f (%d) • %d ขายแล้ว",
                            product.rating,
                            reviewCount,
                            product.soldCount,
                        ),
                        color = MutedGray,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onAddToCart,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedPrimary,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "เพิ่ม ${product.name} ลงตะกร้า"
                        },
                ) {
                    Icon(
                        imageVector = AddShoppingCartIcon,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "เพิ่มลงตะกร้า",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallTag(
    text: String,
    textColor: Color,
    bgColor: Color,
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(4.dp),
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
        )
    }
}

@Composable
private fun HomeBottomNavigationBar(
    selectedTab: Int,
    totalCartItems: Int,
    isLoggedIn: Boolean,
    onTabSelected: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = LightGrayBorder, thickness = 1.dp)
        NavigationBar(
            containerColor = LightSurface,
            contentColor = InkBlack,
        ) {
            val itemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = RedPrimary,
                selectedTextColor = RedPrimary,
                unselectedIconColor = MutedGray,
                unselectedTextColor = MutedGray,
                indicatorColor = RedSoftContainer,
            )

            NavigationBarItem(
                selected = selectedTab == 0,
                onClick = { onTabSelected(0) },
                icon = { Icon(HomeIcon, contentDescription = null) },
                label = { Text("สำหรับคุณ", fontSize = 10.sp, maxLines = 1) },
                colors = itemColors,
            )
            NavigationBarItem(
                selected = selectedTab == 1,
                onClick = { onTabSelected(1) },
                icon = { Icon(CategoryGridIcon, contentDescription = null) },
                label = { Text("หมวดหมู่", fontSize = 10.sp, maxLines = 1) },
                colors = itemColors,
            )
            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { onTabSelected(2) },
                icon = { Icon(ChatIcon, contentDescription = null) },
                label = { Text("ข้อความ", fontSize = 10.sp, maxLines = 1) },
                colors = itemColors,
            )
            NavigationBarItem(
                selected = selectedTab == 3,
                onClick = { onTabSelected(3) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (totalCartItems > 0) {
                                Badge(
                                    containerColor = RedPrimary,
                                    contentColor = Color.White,
                                ) {
                                    Text(totalCartItems.toString())
                                }
                            }
                        },
                    ) {
                        Icon(ShoppingCartIcon, contentDescription = null)
                    }
                },
                label = { Text("รถเข็น", fontSize = 10.sp, maxLines = 1) },
                colors = itemColors,
            )
            NavigationBarItem(
                selected = selectedTab == 4,
                onClick = { onTabSelected(4) },
                icon = { Icon(AccountIcon, contentDescription = null) },
                label = {
                    Text(
                        text = if (isLoggedIn) "บัญชี" else "เข้าสู่ระบบ",
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                modifier = Modifier.semantics {
                    contentDescription = if (isLoggedIn) "แท็บบัญชีผู้ใช้" else "แท็บเข้าสู่ระบบ"
                },
                colors = itemColors,
            )
        }
    }
}

@Composable
private fun CategoryBrowserTab(
    products: List<Product>,
    onSelectChipAndBrowse: (String) -> Unit,
) {
    val categoryEntries = listOf(
        Triple("ซีพียู", "CPU", "โปรเซสเซอร์ Intel & AMD"),
        Triple("การ์ดจอ", "GPU", "การ์ดจอเล่นเกม & งานกราฟิก"),
        Triple("แรม", "RAM", "หน่วยความจำ DDR5 ความเร็วสูง"),
        Triple("คอมพิวเตอร์", "Storage", "SSD NVMe & อุปกรณ์ประกอบพีซี"),
        Triple("อุปกรณ์เสริม", "Gear", "คีย์บอร์ดและเมาส์เกมมิ่ง"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayCanvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightSurface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "หมวดหมู่สินค้าไอที",
                color = InkBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "เลือกหมวดหมู่เพื่อดูสินค้าในหน้าร้าน",
                color = MutedGray,
                fontSize = 13.sp,
            )
        }
        HorizontalDivider(color = LightGrayBorder)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(categoryEntries) { (chipName, categoryCode, subtitle) ->
                val count = if (chipName == "คอมพิวเตอร์") {
                    products.count { it.category.uppercase() in setOf("CPU", "GPU", "RAM", "STORAGE") }
                } else {
                    products.count { it.category.equals(categoryCode, ignoreCase = true) }
                }

                Surface(
                    onClick = { onSelectChipAndBrowse(chipName) },
                    color = LightSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightGrayBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chipName,
                                color = InkBlack,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                color = MutedGray,
                                fontSize = 12.sp,
                            )
                        }
                        Surface(
                            color = RedSoftContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = "$count รายการ",
                                color = RedDarkText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MessagesInboxTab() {
    val messages = listOf(
        Triple("IT Shop Flash Sale", "ลดสูงสุด 31% สำหรับ SSD และ DDR5 วันนี้เท่านั้น!", "เมื่อสักครู่"),
        Triple("คูปองส่วนลดใหม่", "เก็บคูปองลด ฿500 และส่งฟรีได้ทันทีที่หน้าแรก", "1 ชม. ที่แล้ว"),
        Triple("บริการแชทกับร้านค้า", "สอบถามสเปกการจัดสเปกคอมพิวเตอร์ได้ตลอด 24 ชม.", "เมื่อวาน"),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayCanvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightSurface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "ข้อความและการแจ้งเตือน",
                color = InkBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        HorizontalDivider(color = LightGrayBorder)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages) { (title, body, time) ->
                Surface(
                    color = LightSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LightGrayBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = title,
                                color = InkBlack,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )
                            Text(
                                text = time,
                                color = MutedGray,
                                fontSize = 11.sp,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = body,
                            color = MutedGray,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartTabContent(
    products: List<Product>,
    cartQuantities: Map<Int, Int>,
    currentUser: User?,
    onIncrement: (Product) -> Unit,
    onDecrement: (Product) -> Unit,
    onRemove: (Product) -> Unit,
    onClearCart: () -> Unit,
    onCheckoutClick: (summary: String, totalAmount: Int) -> Unit,
    onBrowseProducts: () -> Unit,
) {
    val itemsInCart = products.mapNotNull { product ->
        val qty = cartQuantities[product.id] ?: 0
        if (qty > 0) product to qty else null
    }
    val totalPrice = itemsInCart.sumOf { (product, qty) -> product.price * qty }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayCanvas),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightSurface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "รถเข็นสินค้า (${itemsInCart.sumOf { it.second }})",
                color = InkBlack,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            if (itemsInCart.isNotEmpty()) {
                Text(
                    text = "ล้างทั้งหมด",
                    color = RedPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onClearCart() },
                )
            }
        }
        HorizontalDivider(color = LightGrayBorder)

        if (itemsInCart.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    imageVector = ShoppingCartIcon,
                    contentDescription = null,
                    tint = MutedGray,
                    modifier = Modifier.size(56.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "ยังไม่มีสินค้าในรถเข็น",
                    color = InkBlack,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "เลือกดูสินค้าไอทีและอุปกรณ์เกมมิ่งได้เลย",
                    color = MutedGray,
                    fontSize = 13.sp,
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onBrowseProducts,
                    colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("เลือกซื้อสินค้า", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(itemsInCart, key = { it.first.id }) { (product, qty) ->
                    Surface(
                        color = LightSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LightGrayBorder),
                        shadowElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProductImage(
                                imageUrl = product.imageUrl,
                                contentDescription = product.name,
                                category = product.category,
                                placeholderBackgroundColor = LightSlateContainer,
                                modifier = Modifier.size(72.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    color = InkBlack,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatBaht(product.price),
                                    color = RedPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    QtyButton("-", onClick = { onDecrement(product) })
                                    Text(
                                        text = qty.toString(),
                                        color = InkBlack,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    )
                                    QtyButton("+", onClick = { onIncrement(product) })
                                }
                            }
                            IconButton(onClick = { onRemove(product) }) {
                                Icon(
                                    imageVector = DeleteIcon,
                                    contentDescription = "ลบสินค้า",
                                    tint = MutedGray,
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = LightSurface,
                border = BorderStroke(1.dp, LightGrayBorder),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (currentUser == null) {
                        Text(
                            text = "* กดสั่งซื้อเพื่อเข้าสู่ระบบและดำเนินการต่อ (สินค้าในรถเข็นจะถูกเก็บไว้)",
                            color = MutedGray,
                            fontSize = 11.sp,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("ยอดรวมทั้งหมด", color = MutedGray, fontSize = 12.sp)
                            Text(
                                text = formatBaht(totalPrice),
                                color = RedPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Button(
                            onClick = {
                                val summary = itemsInCart.joinToString(", ") { (p, q) ->
                                    "${p.name} x$q"
                                }
                                onCheckoutClick(summary, totalPrice)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = "สั่งซื้อ",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QtyButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = LightSlateContainer,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, LightGrayBorder),
        modifier = Modifier.size(28.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = InkBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun AccountProfileTab(
    user: User?,
    orderCount: Int,
    onLoginClick: () -> Unit,
    onLogout: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGrayCanvas),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LightSurface)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "บัญชีผู้ใช้",
                color = InkBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        HorizontalDivider(color = LightGrayBorder)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (user == null) {
                Surface(
                    color = LightSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LightGrayBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "คุณกำลังใช้งานในโหมดผู้เยี่ยมชม",
                            color = InkBlack,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onLoginClick,
                            colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("เข้าสู่ระบบ", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Surface(
                    color = LightSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LightGrayBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = RedSoftContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(56.dp),
                        ) {
                            Icon(
                                imageVector = AccountIcon,
                                contentDescription = null,
                                tint = RedPrimary,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = user.name,
                                color = InkBlack,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = user.email,
                                color = MutedGray,
                                fontSize = 13.sp,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = RedSoftContainer,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = user.role.displayName,
                                    color = RedDarkText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }

                Surface(
                    color = LightSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LightGrayBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "คำสั่งซื้อของคุณ",
                            color = InkBlack,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            text = "$orderCount รายการ",
                            color = RedPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, RedPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Icon(
                        imageVector = LogoutIcon,
                        contentDescription = null,
                        tint = RedPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ออกจากระบบ (กลับสู่โหมด Guest)",
                        color = RedPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductDetailDialog(
    product: Product,
    onAddToCart: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightSurface,
        titleContentColor = InkBlack,
        textContentColor = InkBlack,
        title = {
            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProductImage(
                    imageUrl = product.imageUrl,
                    contentDescription = product.name,
                    category = product.category,
                    placeholderBackgroundColor = LightSlateContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SmallTag(
                        text = product.category,
                        textColor = RedDarkText,
                        bgColor = RedSoftContainer,
                    )
                    Text(
                        text = formatBaht(product.price),
                        color = RedPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
                Surface(
                    color = LightSlateContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = product.spec,
                        color = InkBlack,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp),
                    )
                }
                HorizontalDivider(color = LightGrayBorder)
                Text(
                    text = product.description,
                    color = MutedGray,
                    fontSize = 13.sp,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAddToCart,
                colors = ButtonDefaults.buttonColors(containerColor = RedPrimary),
            ) {
                Text("เพิ่มลงตะกร้า", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ปิด", color = MutedGray)
            }
        },
    )
}

@Preview(name = "IT Shop Light White-Red", showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    ITShopAppTheme {
        HomeScreen()
    }
}
