package com.example.itshopapp.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap

/**
 * Shared in-memory repository holding products, cart state, users, and orders across all user roles.
 */
object ITShopRepository {
    val products: SnapshotStateList<Product> = mutableStateListOf<Product>().apply {
        addAll(sampleProducts)
    }

    val cartQuantities: SnapshotStateMap<Int, Int> = mutableStateMapOf()

    val users: SnapshotStateList<User> = mutableStateListOf<User>().apply {
        addAll(sampleUsers)
    }

    val orders: SnapshotStateList<MockOrder> = mutableStateListOf<MockOrder>().apply {
        addAll(sampleOrders)
    }

    private var nextProductId: Int = (sampleProducts.maxOfOrNull { it.id } ?: 0) + 1
    private var nextOrderNumber: Int = 202605

    fun authenticate(email: String, password: String): User? {
        val normalizedEmail = email.trim()
        return users.firstOrNull { user ->
            user.email.equals(normalizedEmail, ignoreCase = true) &&
                user.password == password &&
                user.isActive
        }
    }

    fun isAccountDisabled(email: String, password: String): Boolean {
        val normalizedEmail = email.trim()
        return users.any { user ->
            user.email.equals(normalizedEmail, ignoreCase = true) &&
                user.password == password &&
                !user.isActive
        }
    }

    fun addToCart(productId: Int): Int {
        val nextQty = (cartQuantities[productId] ?: 0) + 1
        cartQuantities[productId] = nextQty
        return nextQty
    }

    fun decrementFromCart(productId: Int) {
        val current = cartQuantities[productId] ?: 0
        if (current <= 1) {
            cartQuantities.remove(productId)
        } else {
            cartQuantities[productId] = current - 1
        }
    }

    fun removeFromCart(productId: Int) {
        cartQuantities.remove(productId)
    }

    fun clearCart() {
        cartQuantities.clear()
    }

    fun addProduct(
        name: String,
        category: String,
        price: Int,
        spec: String,
        description: String,
        imageUrl: String,
        rating: Double = 5.0,
        soldCount: Int = 0,
        discountPercent: Int = 0,
    ): Product {
        val newProduct = Product(
            id = nextProductId++,
            name = name.trim(),
            category = category.trim(),
            price = price,
            spec = spec.trim(),
            description = description.trim().ifEmpty { "สินค้าไอทีคุณภาพจากร้าน IT Shop" },
            imageUrl = imageUrl.trim(),
            rating = rating,
            soldCount = soldCount,
            discountPercent = discountPercent,
        )
        products.add(0, newProduct)
        return newProduct
    }

    fun deleteProduct(productId: Int) {
        products.removeAll { it.id == productId }
        cartQuantities.remove(productId)
    }

    fun toggleUserActive(userId: Int) {
        val index = users.indexOfFirst { it.id == userId }
        if (index >= 0) {
            val user = users[index]
            if (user.role != UserRole.ADMIN) {
                users[index] = user.copy(isActive = !user.isActive)
            }
        }
    }

    fun addOrder(customerEmail: String, itemsSummary: String, totalAmount: Int) {
        val order = MockOrder(
            orderId = "ORD-${nextOrderNumber++}",
            customerEmail = customerEmail,
            itemsSummary = itemsSummary,
            totalAmount = totalAmount,
            status = "รอดำเนินการ",
        )
        orders.add(0, order)
    }
}
