package vn.edu.ute.apppasscsinhvin_nhom11.bc4

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.AdminSystemPrefs
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder

class QuanTriVienTest {

    @Test
    fun `kiem thu cau hinh he thong quan tri vien`() {
        assertNotNull(AdminSystemPrefs)
        assertTrue(DatabaseSeeder.ADMIN_USER_ID.isNotBlank())
    }
}
