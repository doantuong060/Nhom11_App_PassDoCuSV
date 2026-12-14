package vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EngagementEntitiesTest {

    @Test
    fun `BuyDemandEntity khoi tao trang thai mac dinh`() {
        val demand = BuyDemandEntity(
            id = "d1",
            buyerId = "u1",
            itemName = "Giáo trình Mạng máy tính",
            categoryId = "books",
            categoryName = "Sách",
            minCondition = "Tốt",
            maxPrice = 50000L
        )

        assertTrue(demand.acceptCombo)
        assertEquals(14, demand.durationDays)
        assertEquals("PUBLIC", demand.visibility)
        assertEquals("ACTIVE", demand.status)
        assertFalse(demand.isAlertPaused)
        assertFalse(demand.aiFlagged)
    }
}
