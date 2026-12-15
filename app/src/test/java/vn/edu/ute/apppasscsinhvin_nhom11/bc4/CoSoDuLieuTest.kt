package vn.edu.ute.apppasscsinhvin_nhom11.bc4

import org.junit.Assert.assertEquals
import org.junit.Test
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.CampusEntity
import vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity.UserEntity

class CoSoDuLieuTest {

    @Test
    fun `kiem thu cau truc thuc the nguoi dung va co so`() {
        val campus = CampusEntity("c1", "ĐH SPKT", "UTE", "1 Võ Văn Ngân")
        val user = UserEntity(
            id = "u_cuong",
            email = "cuong@ute.edu.vn",
            passwordHash = "hash",
            fullName = "Nguyễn Đăng Mạnh Cường",
            nickname = "Cuong",
            studentId = "2415053122303",
            university = "ĐH SPKT",
            campusId = campus.id,
            faculty = "CNTT",
            batch = "24T3",
            bio = "",
            preferredAddress = "KTX",
            phone = "0900000000",
            avatarResName = "ic_avatar"
        )

        assertEquals(campus.id, user.campusId)
        assertEquals("VERIFIED", user.verificationStatus)
    }
}
