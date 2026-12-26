package vn.edu.ute.apppasscsinhvin_nhom11

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository

class ListingValidationUnitTest {

    @Test
    fun validListing_passesValidation() {
        val res = ProductRepository.validateListingInput(
            title = "Giáo trình Giải tích 1 & 2",
            priceText = "45000",
            isFree = false,
            description = "Sách còn mới 95%, đầy đủ ghi chú và bài tập."
        )
        assertTrue(res.isValid)
    }

    @Test
    fun shortTitleNegativePriceShortDesc_failValidation() {
        val res = ProductRepository.validateListingInput(
            title = "123",
            priceText = "-5000",
            isFree = false,
            description = "Ngắn quá"
        )
        assertFalse(res.isValid)
        assertNotNull(res.titleError)
        assertNotNull(res.priceError)
        assertNotNull(res.descriptionError)
    }
}
