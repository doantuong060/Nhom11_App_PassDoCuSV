package vn.edu.ute.apppasscsinhvin_nhom11.bc4

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.BuyDemandEntity
import vn.edu.ute.apppasscsinhvin_nhom11.model.Product

class DangTinVaNhuCauTest {

    @Test
    fun `kiem thu khoi tao tin dang san pham ca nhan`() {
        val product = Product(
            id = "tin_01",
            title = "Giáo trình Lập trình Di động",
            price = 45000L,
            condition = "Mới 95%",
            location = "Sảnh Thư viện",
            timeAgo = "Vừa xong"
        )

        assertEquals("ACTIVE", product.status)
        assertEquals("SINGLE", product.listingType)
        assertFalse(product.isFree)
    }

    @Test
    fun `kiem thu tao nhu cau tim mua va khop tu dong`() {
        val demand = BuyDemandEntity(
            id = "nc_01",
            buyerId = "u_cuong",
            itemName = "Máy tính Casio fx-580VN X",
            categoryId = "electronics",
            categoryName = "Đồ điện tử",
            minCondition = "Tốt",
            maxPrice = 350000L
        )

        assertTrue(demand.acceptCombo)
        assertEquals("PUBLIC", demand.visibility)
        assertEquals("ACTIVE", demand.status)
    }
}
