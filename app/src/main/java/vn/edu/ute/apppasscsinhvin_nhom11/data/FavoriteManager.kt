package vn.edu.ute.apppasscsinhvin_nhom11.data

import vn.edu.ute.apppasscsinhvin_nhom11.R
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product

object FavoriteManager {
    // Lưu các Product yêu thích trong LinkedHashMap để giữ thứ tự và tránh trùng lặp
    private val favoriteMap = LinkedHashMap<String, Product>()

    init {
        // Dữ liệu mẫu ban đầu trong tab Yêu thích
        val initialFavorites = listOf(
            Product(
                id = "fav1",
                title = "Giáo trình Giải tích 1 & 2 – NXB ĐHQG",
                price = 45000,
                originalPrice = 120000,
                discountPercent = 62,
                condition = "Mới 95%",
                isVerifiedSeller = true,
                isFavorite = true,
                location = "Sảnh Thư viện",
                timeAgo = "15p trước",
                imageResId = R.drawable.img_product_giai_tich
            ),
            Product(
                id = "fav2",
                title = "Máy tính Casio fx-580VN X",
                price = 320000,
                originalPrice = 650000,
                discountPercent = 51,
                condition = "Tốt",
                isVerifiedSeller = true,
                isFavorite = true,
                location = "Giảng đường B",
                timeAgo = "1 giờ trước",
                imageResId = R.drawable.img_search_res_2
            ),
            Product(
                id = "fav3",
                title = "Nồi cơm điện mini 1L Lock&Lock",
                price = 180000,
                originalPrice = 350000,
                discountPercent = 48,
                condition = "Tốt",
                isVerifiedSeller = true,
                isFavorite = true,
                location = "Ký túc xá",
                timeAgo = "Hôm qua",
                imageResId = R.drawable.img_product_noi_com_dien
            ),
            Product(
                id = "fav4",
                title = "Bàn học gấp gọn sinh viên",
                price = 220000,
                condition = "Như mới",
                isVerifiedSeller = true,
                isFavorite = true,
                location = "Sảnh A1",
                timeAgo = "Hôm nay",
                imageResId = R.drawable.img_product_ban_hoc_gap
            )
        )
        for (item in initialFavorites) {
            favoriteMap[item.id] = item
            favoriteMap[item.title] = item
        }
    }

    fun isFavorite(product: Product): Boolean {
        return favoriteMap.containsKey(product.id) || favoriteMap.containsKey(product.title)
    }

    fun isFavorite(id: String, title: String): Boolean {
        return (id.isNotEmpty() && favoriteMap.containsKey(id)) ||
                (title.isNotEmpty() && favoriteMap.containsKey(title))
    }

    fun isFavorite(key: String): Boolean {
        return favoriteMap.containsKey(key)
    }

    fun setFavorite(product: Product, isFav: Boolean) {
        product.isFavorite = isFav
        if (isFav) {
            val copy = product.copy(isFavorite = true)
            favoriteMap[product.id] = copy
            favoriteMap[product.title] = copy
        } else {
            favoriteMap.remove(product.id)
            favoriteMap.remove(product.title)
        }
    }

    fun setFavorite(id: String, title: String, isFav: Boolean) {
        if (!isFav) {
            if (id.isNotEmpty()) favoriteMap.remove(id)
            if (title.isNotEmpty()) favoriteMap.remove(title)
        } else {
            if (!isFavorite(id, title)) {
                val imgRes = when {
                    title.contains("casio", true) || title.contains("máy tính", true) -> R.drawable.img_search_res_2
                    title.contains("đại số", true) -> R.drawable.img_detail_rel_1
                    title.contains("giải tích", true) -> R.drawable.img_product_giai_tich
                    title.contains("vật lý", true) || title.contains("vở", true) -> R.drawable.img_detail_rel_3
                    title.contains("combo", true) || title.contains("đề thi", true) -> R.drawable.img_detail_rel_4
                    title.contains("bình", true) || title.contains("lock", true) -> R.drawable.img_product_binh_giu_nhiet
                    title.contains("nồi cơm", true) -> R.drawable.img_product_noi_com_dien
                    title.contains("bàn", true) -> R.drawable.img_product_ban_hoc_gap
                    title.contains("tai nghe", true) -> R.drawable.img_product_tai_nghe
                    title.contains("triết", true) -> R.drawable.img_product_tai_lieu_triet
                    title.contains("dụng cụ", true) || title.contains("vẽ", true) -> R.drawable.img_product_dung_cu_ve
                    title.contains("cấu trúc", true) -> R.drawable.img_search_res_4
                    else -> R.drawable.img_product_giai_tich
                }
                val dummy = Product(
                    id = if (id.isNotEmpty()) id else "fav_${System.currentTimeMillis()}",
                    title = title,
                    price = 100000L,
                    condition = "Tốt",
                    isFavorite = true,
                    location = "Ký túc xá",
                    timeAgo = "Vừa xong",
                    imageResId = imgRes
                )
                favoriteMap[dummy.id] = dummy
                favoriteMap[dummy.title] = dummy
            }
        }
    }

    fun toggleFavorite(product: Product): Boolean {
        val newState = !isFavorite(product)
        setFavorite(product, newState)
        return newState
    }

    fun toggleFavorite(id: String, title: String): Boolean {
        val newState = !isFavorite(id, title)
        setFavorite(id, title, newState)
        return newState
    }

    /**
     * Trả về danh sách tất cả các Product yêu thích độc nhất để hiển thị trong tab Yêu thích
     */
    fun getAllFavorites(): List<Product> {
        return favoriteMap.values.distinctBy { it.title }.toList()
    }

    /**
     * Trả về tổng số sản phẩm yêu thích hiện tại
     */
    fun getFavoriteCount(): Int {
        return getAllFavorites().size
    }
}
