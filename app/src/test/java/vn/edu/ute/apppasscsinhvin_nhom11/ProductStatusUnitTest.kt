package vn.edu.ute.apppasscsinhvin_nhom11

import org.junit.Assert
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository

class ProductStatusUnitTest {
    @Test
    fun lifecycleStatuses_acceptActiveSoldHiddenOnly() {
        Assert.assertTrue(ProductRepository.isValidLifecycleStatus("ACTIVE"))
        Assert.assertTrue(ProductRepository.isValidLifecycleStatus("SOLD"))
        Assert.assertTrue(ProductRepository.isValidLifecycleStatus("HIDDEN"))
        Assert.assertFalse(ProductRepository.isValidLifecycleStatus("UNKNOWN"))
    }

    @Test
    fun lifecycleStatusLabels_returnCorrectVietnameseText() {
        Assert.assertEquals("Đang bán", ProductRepository.getLifecycleStatusLabel("ACTIVE"))
        Assert.assertEquals("Đã bán", ProductRepository.getLifecycleStatusLabel("SOLD"))
        Assert.assertEquals("Đã ẩn", ProductRepository.getLifecycleStatusLabel("HIDDEN"))
    }
}