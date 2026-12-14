package vn.edu.ute.apppasscsinhvin_nhom11.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTest {

    @Test
    fun `category defaults to unselected`() {
        val category = Category(id = "books", name = "Sách & Giáo trình")

        assertEquals("books", category.id)
        assertEquals("Sách & Giáo trình", category.name)
        assertFalse(category.isSelected)
    }

    @Test
    fun `category selection state can be updated`() {
        val category = Category(id = "electronics", name = "Đồ điện tử", isSelected = false)

        category.isSelected = true
        assertTrue(category.isSelected)
    }
}
