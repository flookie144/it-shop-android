package com.example.itshopapp.data

enum class UserRole(val displayName: String) {
    BUYER("ผู้ซื้อ (Buyer)"),
    SELLER("ผู้ขาย (Seller)"),
    ADMIN("แอดมิน (Admin)"),
}

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val isActive: Boolean = true,
)

data class MockOrder(
    val orderId: String,
    val customerEmail: String,
    val itemsSummary: String,
    val totalAmount: Int,
    val status: String,
)

val sampleUsers = listOf(
    User(
        id = 1,
        name = "Somchai Buyer",
        email = "buyer@itshop.com",
        password = "1234",
        role = UserRole.BUYER,
    ),
    User(
        id = 2,
        name = "Nattapong Seller",
        email = "seller@itshop.com",
        password = "1234",
        role = UserRole.SELLER,
    ),
    User(
        id = 3,
        name = "IT Shop Admin",
        email = "admin@itshop.com",
        password = "1234",
        role = UserRole.ADMIN,
    ),
)

val sampleOrders = listOf(
    MockOrder(
        orderId = "ORD-202601",
        customerEmail = "buyer@itshop.com",
        itemsSummary = "Intel Core i7-14700K x1",
        totalAmount = 14900,
        status = "จัดส่งแล้ว",
    ),
    MockOrder(
        orderId = "ORD-202602",
        customerEmail = "gamer.th@mail.com",
        itemsSummary = "RTX 4070 SUPER 12GB x1, DDR5 32GB x1",
        totalAmount = 28490,
        status = "กำลังแพ็กสินค้า",
    ),
    MockOrder(
        orderId = "ORD-202603",
        customerEmail = "dev.studio@mail.com",
        itemsSummary = "Keychron K2 Pro x2, Samsung 990 PRO 1TB x1",
        totalAmount = 10870,
        status = "รอชำระเงิน",
    ),
    MockOrder(
        orderId = "ORD-202604",
        customerEmail = "esports.team@mail.com",
        itemsSummary = "Logitech G PRO X SUPERLIGHT 2 x3",
        totalAmount = 14970,
        status = "สำเร็จ",
    ),
)
