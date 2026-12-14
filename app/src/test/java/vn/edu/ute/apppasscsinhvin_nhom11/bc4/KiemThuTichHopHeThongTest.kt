package vn.edu.ute.apppasscsinhvin_nhom11.bc4

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.EngagementRepository

class KiemThuTichHopHeThongTest {

    @Test
    fun `kiem thu san sang cac kho du lieu chinh`() {
        assertNotNull(ProductRepository)
        assertNotNull(EngagementRepository)
    }

    @Test
    fun `kiem thu tai khoan mac dinh va quan tri vien`() {
        assertTrue(DatabaseSeeder.DEFAULT_USER_ID.isNotBlank())
        assertTrue(DatabaseSeeder.ADMIN_USER_ID.isNotBlank())
    }
}
