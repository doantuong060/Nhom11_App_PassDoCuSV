package vn.edu.ute.apppasscsinhvin_nhom11

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.ProductRepository
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.DatabaseSeeder
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.SecurityUtils
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminAuditLogEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminModeratorEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.AdminReasonTemplateEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.ListingEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.repository.AdminChartPoint

class ModerationSyncUnitTest {

    @Test
    fun cleanListing_passesAiPrecheck() {
        val (flagged, reason) = ProductRepository.evaluateListingAiModeration(
            title = "Giáo trình Giải tích 1 & 2 - ĐH Bách khoa",
            description = "Sách còn mới 95%, đầy đủ bài tập ôn tập cuối kỳ.",
            price = 45000L
        )
        assertFalse(flagged)
        assertNull(reason)
    }

    @Test
    fun prohibitedKeyword_triggersAiFlagForAdminReview() {
        val (flagged, reason) = ProductRepository.evaluateListingAiModeration(
            title = "Bán đề thi Giải tích 1 kèm phao thi",
            description = "Tài liệu ôn thi chuẩn",
            price = 50000L
        )
        assertTrue(flagged)
        assertNotNull(reason)
        assertTrue(reason!!.contains("đề thi", ignoreCase = true))
    }

    @Test
    fun baitPriceUnder1000Vnd_triggersAiFlag() {
        val (flagged, reason) = ProductRepository.evaluateListingAiModeration(
            title = "Máy tính Casio fx-580VN X mới",
            description = "Còn bảo hành chính hãng 2 năm",
            price = 500L
        )
        assertTrue(flagged)
        assertNotNull(reason)
    }

    @Test
    fun freeItemZeroPrice_doesNotTriggerBaitPriceFlag() {
        val (flagged, reason) = ProductRepository.evaluateListingAiModeration(
            title = "Tặng bộ vở ghi chép Giải tích 1",
            description = "Ghi chú sạch đẹp dành cho tân sinh viên khóa mới",
            price = 0L
        )
        assertFalse(flagged)
        assertNull(reason)
    }

    @Test
    fun buildListingAiSummary_respectsExistingFlagAndCleanStatus() {
        val cleanListing = ListingEntity(
            id = "p_test_1",
            sellerId = DatabaseSeeder.DEFAULT_USER_ID,
            categoryId = "books",
            campusId = "campus_bk",
            hubName = "Cổng chính ĐHBK",
            title = "Sách Vật lý Đại cương 1",
            normalizedTitle = SecurityUtils.normalizeText("Sách Vật lý Đại cương 1"),
            description = "Sách in rõ đẹp, không rách trang.",
            condition = "Tốt",
            price = 35000L,
            status = "PENDING",
            aiFlagged = false
        )
        val (isFlagged, summary) = ProductRepository.buildListingAiSummary(cleanListing)
        assertFalse(isFlagged)
        assertTrue(summary.contains("hợp lệ", ignoreCase = true))
    }

    @Test
    fun adminConstants_matchSeededAccount() {
        assertEquals("u_admin", DatabaseSeeder.ADMIN_USER_ID)
        assertEquals("admin", DatabaseSeeder.ADMIN_USERNAME)
        assertEquals("admin@ute.udn.vn", DatabaseSeeder.ADMIN_EMAIL)
        assertEquals("Admin@123", DatabaseSeeder.ADMIN_DEFAULT_PASSWORD)
        assertEquals(
            "e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7",
            SecurityUtils.hashPassword(DatabaseSeeder.ADMIN_DEFAULT_PASSWORD)
        )
    }

    @Test
    fun adminChartPoint_sumsListingsAndTransactions() {
        val point = AdminChartPoint(label = "T6", listingsCount = 5, transactionsCount = 3)
        assertEquals(8, point.total)
    }

    @Test
    fun systemPolicyToggles_canDisableKeywordAndPriceChecks() {
        val (flaggedWithKeywordOff, _) = ProductRepository.evaluateListingAiModeration(
            title = "Bán đề thi Giải tích 1",
            description = "Tài liệu tham khảo sạch",
            price = 50000L,
            checkKeywords = false,
            checkPrice = true
        )
        assertFalse(flaggedWithKeywordOff)

        val (flaggedWithPriceOff, _) = ProductRepository.evaluateListingAiModeration(
            title = "Máy tính Casio fx-580VN X",
            description = "Đầy đủ phụ kiện",
            price = 500L,
            checkKeywords = true,
            checkPrice = false
        )
        assertFalse(flaggedWithPriceOff)
    }

    @Test
    fun adminExtensionEntities_preserveDefaultsAndPermissions() {
        val audit = AdminAuditLogEntity(
            id = "audit_t1",
            actorName = "Admin",
            actorRole = "SUPER_ADMIN",
            actionType = "APPROVE_LISTING",
            targetType = "LISTING",
            targetId = "p_1",
            targetTitle = "Sách",
            detailNote = "Duyệt"
        )
        assertEquals("APPROVE_LISTING", audit.actionType)

        val tpl = AdminReasonTemplateEntity(
            id = "tpl_t1",
            category = "LISTING_REVISION",
            title = "Ảnh mờ",
            body = "Chụp rõ hơn"
        )
        assertEquals("MEDIUM", tpl.severity)
        assertEquals(0, tpl.usageCount)

        val mod = AdminModeratorEntity(
            id = "mod_t1",
            fullName = "CTV Test",
            email = "ctv@ute.udn.vn",
            studentId = "241505001",
            campusName = "ĐH SPKT",
            roleTitle = "MOD_LISTING"
        )
        assertTrue(mod.canApproveListings)
        assertFalse(mod.canEditPolicy)
        assertTrue(mod.isActive)
    }
}
