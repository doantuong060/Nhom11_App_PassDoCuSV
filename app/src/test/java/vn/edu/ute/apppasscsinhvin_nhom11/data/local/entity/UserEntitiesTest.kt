package vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UserEntitiesTest {

    @Test
    fun `UserEntity khoi tao thong tin sinh vien mac dinh`() {
        val user = UserEntity(
            id = "u1",
            email = "sv@ute.edu.vn",
            passwordHash = "hash",
            fullName = "Nguyễn Văn A",
            nickname = "VanA",
            studentId = "21110001",
            university = "ĐH SPKT",
            campusId = "c1",
            faculty = "CNTT",
            batch = "K21",
            bio = "",
            preferredAddress = "KTX",
            phone = "0900000000",
            avatarResName = "ic_avatar"
        )

        assertEquals("VERIFIED", user.verificationStatus)
        assertFalse(user.isAdmin)
        assertTrue(user.isTwoFactorEnabled)
        assertEquals(4.8, user.ratingAvg, 0.01)
    }
}
