package vn.edu.ute.apppasscsinhvin_nhom11.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SecurityUtilsTest {

    @Test
    fun `hashPassword tao chuoi SHA-256 on dinh`() {
        val hash1 = SecurityUtils.hashPassword("MatKhau123")
        val hash2 = SecurityUtils.hashPassword("MatKhau123")
        val hashOther = SecurityUtils.hashPassword("KhacNhau")

        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
        assertNotEquals(hash1, hashOther)
    }

    @Test
    fun `normalizeText loai bo dau tieng Viet va viet thuong`() {
        assertEquals("giao trinh giai tich", SecurityUtils.normalizeText("  Giáo Trình Giải Tích  "))
        assertEquals("do dien tu", SecurityUtils.normalizeText("Đồ Điện Tử"))
    }

    @Test
    fun `formatVnd va parseVnd xu ly gia tien chinh xac`() {
        assertEquals("0 ₫ (Miễn phí)", SecurityUtils.formatVnd(0L))
        assertEquals("0 ₫ (Miễn phí)", SecurityUtils.formatVnd(50000L, isFree = true))
        assertEquals(150000L, SecurityUtils.parseVnd("150.000 ₫"))
        assertEquals(0L, SecurityUtils.parseVnd("Không có số"))
    }
}
