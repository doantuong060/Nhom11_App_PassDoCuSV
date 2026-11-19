package vn.edu.ute.apppasscsinhvin_nhom11.model

data class Product(
    val id: String,
    val title: String,
    val price: Long,
    val originalPrice: Long? = null,
    val discountPercent: Int? = null,
    val condition: String, // "Mới 95%", "Tốt", "Khá", "Như mới"
    val isVerifiedSeller: Boolean = true,
    val isFree: Boolean = false,
    val location: String, // "Sảnh Thư viện", "Cổng KTX"...
    val timeAgo: String, // "15p trước", "Hôm nay"...
    val imageResId: Int? = null,
    val imageUrl: String? = null,
    var isFavorite: Boolean = false
)
