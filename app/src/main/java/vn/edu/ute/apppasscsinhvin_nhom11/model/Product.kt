package vn.edu.ute.apppasscsinhvin_nhom11.model

import android.content.Context
import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DrawableResolver
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity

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
    var isFavorite: Boolean = false,
    val sellerId: String = "u_hoangnam",
    val categoryId: String = "books",
    val campusId: String = "campus_bk",
    val listingType: String = "SINGLE",
    val description: String = "",
    val imageUri: String? = null,
    val status: String = "ACTIVE"
)

fun ListingEntity.toProduct(
    context: Context,
    isVerifiedSeller: Boolean = true,
    isFavorite: Boolean = false
): Product {
    val resolvedImg = DrawableResolver.resolveDrawableId(
        context,
        primaryImageResName,
        R.drawable.img_product_giai_tich
    )
    return Product(
        id = id,
        title = title,
        price = price,
        originalPrice = originalPrice,
        discountPercent = discountPercent,
        condition = condition,
        isVerifiedSeller = isVerifiedSeller,
        isFree = isFree || price == 0L,
        location = hubName,
        timeAgo = timeAgoLabel,
        imageResId = resolvedImg,
        imageUrl = primaryImageUri,
        isFavorite = isFavorite,
        sellerId = sellerId,
        categoryId = categoryId,
        campusId = campusId,
        listingType = listingType,
        description = description,
        imageUri = primaryImageUri,
        status = status
    )
}
