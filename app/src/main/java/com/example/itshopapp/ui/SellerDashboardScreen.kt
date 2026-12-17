package com.example.itshopapp.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.itshopapp.data.ITShopRepository
import com.example.itshopapp.data.Product
import com.example.itshopapp.data.editableCategories
import com.example.itshopapp.ui.theme.ITShopAppTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SellerDashboardScreen(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    currentUserEmail: String = "seller@itshop.com",
    products: List<Product> = ITShopRepository.products,
) {
    val context = LocalContext.current

    var showAddForm by remember { mutableStateOf(true) }
    var nameInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(editableCategories.first()) }
    var priceInput by remember { mutableStateOf("") }
    var specInput by remember { mutableStateOf("") }
    var imageUrlInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    var productPendingDelete by remember { mutableStateOf<Product?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // Transient URI grants from some Photo Picker providers remain readable in-session.
            }
            imageUrlInput = uri.toString()
        }
    }

    fun submitNewProduct() {
        val trimmedName = nameInput.trim()
        val parsedPrice = priceInput.trim().toIntOrNull()
        val trimmedSpec = specInput.trim()

        when {
            trimmedName.isEmpty() -> formError = "กรุณากรอกชื่อสินค้า"
            parsedPrice == null || parsedPrice <= 0 -> formError = "กรุณากรอกราคาเป็นตัวเลขมากกว่า 0"
            trimmedSpec.isEmpty() -> formError = "กรุณากรอกสเปกสินค้า"
            else -> {
                val created = ITShopRepository.addProduct(
                    name = trimmedName,
                    category = selectedCategory,
                    price = parsedPrice,
                    spec = trimmedSpec,
                    description = descriptionInput,
                    imageUrl = imageUrlInput,
                )
                nameInput = ""
                priceInput = ""
                specInput = ""
                imageUrlInput = ""
                descriptionInput = ""
                formError = null
                coroutineScope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = "เพิ่มสินค้า \"${created.name}\" สำเร็จแล้ว",
                        duration = SnackbarDuration.Short,
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Seller Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "ผู้ขาย: $currentUserEmail",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = LogoutIcon,
                            contentDescription = "ออกจากระบบ",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "คลังสินค้าหน้าร้าน",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "สินค้าทั้งหมด ${products.size} รายการ (ซิงค์กับหน้าผู้ซื้อ)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    FilledTonalButton(
                        onClick = { showAddForm = !showAddForm },
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(
                            imageVector = if (showAddForm) CloseIcon else AddIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (showAddForm) "ซ่อนฟอร์ม" else "เพิ่มสินค้า")
                    }
                }
            }

            item {
                AnimatedVisibility(visible = showAddForm) {
                    ElevatedCard(
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "เพิ่มสินค้าใหม่",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = {
                                    nameInput = it
                                    formError = null
                                },
                                label = { Text("ชื่อสินค้า *") },
                                placeholder = { Text("เช่น AMD Ryzen 7 9800X3D") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Text(
                                text = "หมวดหมู่",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                editableCategories.forEach { category ->
                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = { selectedCategory = category },
                                        label = { Text(category) },
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = priceInput,
                                onValueChange = { input ->
                                    priceInput = input.filter { it.isDigit() }
                                    formError = null
                                },
                                label = { Text("ราคา (บาท) *") },
                                placeholder = { Text("เช่น 18900") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = specInput,
                                onValueChange = {
                                    specInput = it
                                    formError = null
                                },
                                label = { Text("สเปกย่อ *") },
                                placeholder = { Text("เช่น 8 Cores / 16 Threads • 96MB L3 Cache") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            Text(
                                text = "รูปภาพสินค้า",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly,
                                            ),
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = GalleryIcon,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("เลือกรูปจากเครื่อง")
                                }

                                if (imageUrlInput.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { imageUrlInput = "" },
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("ลบรูป")
                                    }
                                }
                            }

                            if (imageUrlInput.isNotBlank()) {
                                ProductImage(
                                    imageUrl = imageUrlInput,
                                    contentDescription = "ตัวอย่างรูปสินค้า",
                                    category = selectedCategory,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                )
                            }

                            OutlinedTextField(
                                value = imageUrlInput,
                                onValueChange = { imageUrlInput = it },
                                label = { Text("หรือใส่ URL รูปภาพ (ไม่บังคับ)") },
                                placeholder = { Text("https://...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = descriptionInput,
                                onValueChange = { descriptionInput = it },
                                label = { Text("รายละเอียดเพิ่มเติม (ไม่บังคับ)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            if (formError != null) {
                                Text(
                                    text = formError.orEmpty(),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }

                            Button(
                                onClick = { submitNewProduct() },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .widthIn(max = 320.dp)
                                    .fillMaxWidth()
                                    .align(Alignment.CenterHorizontally)
                                    .height(48.dp),
                            ) {
                                Icon(
                                    imageVector = AddIcon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "เพิ่มสินค้าลงหน้าร้าน",
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }

            items(
                items = products,
                key = { it.id },
            ) { product ->
                SellerProductItemCard(
                    product = product,
                    onDeleteClick = { productPendingDelete = product },
                )
            }
        }
    }

    val targetToDelete = productPendingDelete
    if (targetToDelete != null) {
        AlertDialog(
            onDismissRequest = { productPendingDelete = null },
            title = { Text("ยืนยันการลบสินค้า") },
            text = { Text("ต้องการลบ \"${targetToDelete.name}\" ออกจากระบบหรือไม่?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        ITShopRepository.deleteProduct(targetToDelete.id)
                        productPendingDelete = null
                        coroutineScope.launch {
                            snackbarHostState.currentSnackbarData?.dismiss()
                            snackbarHostState.showSnackbar(
                                message = "ลบ \"${targetToDelete.name}\" แล้ว",
                                duration = SnackbarDuration.Short,
                            )
                        }
                    },
                ) {
                    Text("ลบสินค้า", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { productPendingDelete = null }) {
                    Text("ยกเลิก")
                }
            },
        )
    }
}

@Composable
private fun SellerProductItemCard(
    product: Product,
    onDeleteClick: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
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
                modifier = Modifier.size(84.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                CategoryBadge(category = product.category)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.spec,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatBaht(product.price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = DeleteIcon,
                    contentDescription = "ลบ ${product.name}",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Preview(name = "Seller Dashboard", showSystemUi = true)
@Composable
private fun SellerDashboardScreenPreview() {
    ITShopAppTheme(dynamicColor = false) {
        SellerDashboardScreen(onLogout = {})
    }
}
