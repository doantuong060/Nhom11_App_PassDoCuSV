package vn.edu.ute.apppasscsinhvin_nhom11.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductTest {

    @Test
    fun `default values are initialized correctly`() {
        val product = Product(
            id = "p1",
            title = "Giáo trình Giải tích 1",
            price = 35000L,
            condition = "Mới 95%",
            location = "Sảnh Thư viện",
            timeAgo = "15p trước"
        )

        assertTrue(product.isVerifiedSeller)
        assertFalse(product.isFree)
        assertFalse(product.isFavorite)
        assertEquals("u_hoangnam", product.sellerId)
        assertEquals("books", product.categoryId)
        assertEquals("campus_bk", product.campusId)
        assertEquals("SINGLE", product.listingType)
        assertEquals("", product.description)
        assertEquals("ACTIVE", product.status)
        assertNull(product.originalPrice)
        assertNull(product.discountPercent)
        assertNull(product.imageResId)
        assertNull(product.imageUrl)
        assertNull(product.imageUri)
    }

    @Test
    fun `isFavorite can be toggled`() {
        val product = Product(
            id = "p2",
            title = "Máy tính Casio fx-580VN X",
            price = 350000L,
            condition = "Như mới",
            location = "Cổng KTX",
            timeAgo = "Hôm nay",
            isFavorite = false
        )

        product.isFavorite = true
        assertTrue(product.isFavorite)
    }
}
