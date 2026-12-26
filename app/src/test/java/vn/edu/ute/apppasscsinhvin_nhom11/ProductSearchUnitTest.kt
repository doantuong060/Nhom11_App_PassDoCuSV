package vn.edu.ute.apppasscsinhvin_nhom11

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product

class ProductSearchUnitTest {

    private val sampleProducts = listOf(
        Product(
            id = "p1",
            title = "Giáo trình Giải tích 1",
            price = 45000,
            condition = "Tốt",
            location = "KTX Khu A",
            timeAgo = "1h trước",
            categoryId = "books"
        ),
        Product(
            id = "p2",
            title = "Tai nghe Bluetooth Sony",
            price = 250000,
            condition = "Như mới",
            location = "Thư viện ĐHBK",
            timeAgo = "2h trước",
            categoryId = "electronics"
        ),
        Product(
            id = "p3",
            title = "Máy tính Casio fx-580VN X",
            price = 380000,
            condition = "Như mới",
            location = "Cổng chính",
            timeAgo = "3h trước",
            categoryId = "tools"
        )
    )

    @Test
    fun searchByProductName_supportsVietnameseWithoutAccents() {
        val result = ProductRepository.filterProductList(sampleProducts, query = "may tinh casio")
        assertEquals(1, result.size)
        assertEquals("p3", result.first().id)
    }

    @Test
    fun searchByCategoryKeywordInQuery_findsMatchingProducts() {
        val result = ProductRepository.filterProductList(sampleProducts, query = "Đồ điện tử")
        assertEquals(1, result.size)
        assertEquals("p2", result.first().id)
    }

    @Test
    fun filterByCategoryId_returnsOnlyItemsInCategory() {
        val result = ProductRepository.filterProductList(sampleProducts, categoryId = "books")
        assertEquals(1, result.size)
        assertEquals("p1", result.first().id)
    }

    @Test
    fun searchUnknownKeyword_returnsEmptyList() {
        val result = ProductRepository.filterProductList(sampleProducts, query = "may giat")
        assertTrue(result.isEmpty())
    }
}