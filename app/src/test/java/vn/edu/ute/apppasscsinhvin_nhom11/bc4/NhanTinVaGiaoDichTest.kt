package vn.edu.ute.apppasscsinhvin_nhom11.bc4

import org.junit.Assert.assertEquals
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils

class NhanTinVaGiaoDichTest {

    @Test
    fun `kiem thu dinh dang gia tien trong giao dich`() {
        assertEquals("0 ₫ (Miễn phí)", SecurityUtils.formatVnd(0L))
        assertEquals(250000L, SecurityUtils.parseVnd("250.000 ₫"))
    }

    @Test
    fun `kiem thu chuan hoa noi dung tim kiem cuoc tro chuyen`() {
        val normalized = SecurityUtils.normalizeText("Lịch Hẹn Giao Dịch KTX")
        assertEquals("lich hen giao dich ktx", normalized)
    }
}
