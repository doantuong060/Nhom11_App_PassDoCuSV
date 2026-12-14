package vn.edu.ute.apppasscsinhvin_nhom11.data.local.entity

import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogEntitiesTest {

    @Test
    fun `CampusEntity khoi tao gia tri mac dinh dung`() {
        val campus = CampusEntity(
            id = "c1",
            name = "ĐH Sư phạm Kỹ thuật",
            shortName = "UTE",
            address = "1 Võ Văn Ngân"
        )

        assertEquals("c1", campus.id)
        assertEquals("UTE", campus.shortName)
        assertEquals(0, campus.sortOrder)
    }

    @Test
    fun `CampusHubEntity luu tru thong tin co so`() {
        val hub = CampusHubEntity(
            id = "h1",
            campusId = "c1",
            name = "Sảnh Thư viện"
        )

        assertEquals("c1", hub.campusId)
        assertEquals("", hub.description)
        assertEquals(0, hub.sortOrder)
    }
}
