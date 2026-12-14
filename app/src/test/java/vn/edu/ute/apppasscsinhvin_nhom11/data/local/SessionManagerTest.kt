package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {

    @Test
    fun `ma nguoi dung mac dinh va admin phai khac nhau`() {
        assertTrue(DatabaseSeeder.DEFAULT_USER_ID.isNotBlank())
        assertTrue(DatabaseSeeder.ADMIN_USER_ID.isNotBlank())
        assertNotEquals(DatabaseSeeder.DEFAULT_USER_ID, DatabaseSeeder.ADMIN_USER_ID)
    }
}
