package com.example.itshopapp.data

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Int,
    val spec: String,
    val description: String,
    val imageUrl: String,
)

val productCategories = listOf("All", "CPU", "GPU", "RAM", "Gear")
val editableCategories = listOf("CPU", "GPU", "RAM", "Storage", "Gear")

val sampleProducts = listOf(
    Product(
        id = 1,
        name = "Intel Core i7-14700K",
        category = "CPU",
        price = 14900,
        spec = "20 Cores (8P+12E) / 28 Threads • Up to 5.6 GHz • LGA1700",
        description = "โปรเซสเซอร์รุ่นท็อปสำหรับเล่นเกมและงานตัดต่อ รองรับแรม DDR5 และ PCIe 5.0 ประสิทธิภาพสูงแบบมัลติเธรด",
        imageUrl = "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?auto=format&fit=crop&w=800&q=80",
    ),
    Product(
        id = 2,
        name = "NVIDIA GeForce RTX 4070 SUPER 12GB",
        category = "GPU",
        price = 23900,
        spec = "12GB GDDR6X • 7168 CUDA Cores • DLSS 3.5 • Ray Tracing",
        description = "การ์ดจอเล่นเกมระดับ 1440p เฟรมเรตลื่นไหล พร้อมเทคโนโลยี DLSS 3.5 และ Ray Tracing เต็มรูปแบบ",
        imageUrl = "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?auto=format&fit=crop&w=800&q=80",
    ),
    Product(
        id = 3,
        name = "Corsair Vengeance RGB 32GB (2x16GB) DDR5",
        category = "RAM",
        price = 4590,
        spec = "32GB (16GBx2) • DDR5-6000 MT/s • CL36 • Intel XMP 3.0",
        description = "หน่วยความจำ DDR5 ความเร็วสูง พร้อมไฟ RGB ปรับแต่งได้ผ่านซอฟต์แวร์ iCUE และฮีตซิงค์ระบายความร้อนอะลูมิเนียม",
        imageUrl = "https://images.unsplash.com/photo-1562976540-1502c2145186?auto=format&fit=crop&w=800&q=80",
    ),
    Product(
        id = 4,
        name = "Samsung 990 PRO NVMe M.2 SSD 1TB",
        category = "Storage",
        price = 3890,
        spec = "1TB • PCIe 4.0 x4 NVMe 2.0 • Read 7,450 MB/s • Write 6,900 MB/s",
        description = "SSD ความเร็วระดับเรือธงสำหรับโหลดเกมและโอนย้ายไฟล์ขนาดใหญ่ได้อย่างรวดเร็ว พร้อมระบบควบคุมความร้อนอัจฉริยะ",
        imageUrl = "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?auto=format&fit=crop&w=800&q=80",
    ),
    Product(
        id = 5,
        name = "Keychron K2 Pro Mechanical Keyboard",
        category = "Gear",
        price = 3490,
        spec = "75% Layout • Hot-Swappable Red Switch • Wireless / USB-C • QMK/VIA",
        description = "คีย์บอร์ดแมคคานิคอลไร้สายโครงสร้างแข็งแรง รองรับการเปลี่ยนสวิตช์และตั้งค่าปุ่มได้อิสระทั้ง macOS และ Windows",
        imageUrl = "https://images.unsplash.com/photo-1618384887929-16ec33fab9ef?auto=format&fit=crop&w=800&q=80",
    ),
    Product(
        id = 6,
        name = "Logitech G PRO X SUPERLIGHT 2",
        category = "Gear",
        price = 4990,
        spec = "60g Ultra-Lightweight • HERO 2 32K DPI • LIGHTSPEED Wireless",
        description = "เมาส์เกมมิ่งไร้สายน้ำหนักเบาพิเศษระดับอีสปอร์ต เซ็นเซอร์ความแม่นยำสูง ตอบสนองไวและแบตเตอรี่ใช้งานยาวนาน",
        imageUrl = "https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=800&q=80",
    ),
)
