package vn.edu.ute.apppasscsinhvin_nhom11.data

import vn.edu.ute.apppasscsinhvin_nhom11.model.Product

object FavoriteManager {
    private val favoriteIds = mutableSetOf<String>()
    private val favoriteTitles = mutableSetOf<String>()

    init {
        // Dữ liệu mock yêu thích khởi tạo ban đầu
        favoriteIds.addAll(listOf("fav1", "fav2", "fav3", "fav4", "fav5"))
        favoriteTitles.addAll(
            listOf(
                "Giáo trình Giải tích 1 & 2 – NXB ĐHQG",
                "Máy tính Casio fx-580VN X",
                "Nồi cơm điện mini 1L Lock&Lock",
                "Bàn học gấp gọn sinh viên",
                "Đèn bàn LED chống cận Rạng Đông"
            )
        )
    }

    fun isFavorite(product: Product): Boolean {
        return favoriteIds.contains(product.id) || favoriteTitles.contains(product.title)
    }

    fun isFavorite(id: String, title: String): Boolean {
        return (id.isNotEmpty() && favoriteIds.contains(id)) ||
                (title.isNotEmpty() && favoriteTitles.contains(title))
    }

    fun isFavorite(key: String): Boolean {
        return favoriteIds.contains(key) || favoriteTitles.contains(key)
    }

    fun setFavorite(product: Product, isFav: Boolean) {
        setFavorite(product.id, product.title, isFav)
        product.isFavorite = isFav
    }

    fun setFavorite(id: String, title: String, isFav: Boolean) {
        if (isFav) {
            if (id.isNotEmpty()) favoriteIds.add(id)
            if (title.isNotEmpty()) favoriteTitles.add(title)
        } else {
            if (id.isNotEmpty()) favoriteIds.remove(id)
            if (title.isNotEmpty()) favoriteTitles.remove(title)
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
}
